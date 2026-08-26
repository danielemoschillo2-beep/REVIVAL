package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/**
 * Proiettile configurabile: conserva le statistiche possedute al momento dello
 * sparo.
 */
public final class Projectile extends Entity {

    private static final String FIREBALL_TEXTURE = "/VRM/res/projectile/player_fireball.png";
    private final Player owner;
    private final int damage;
    private final float movementSpeed;
    private final float maxRange;
    private final int size;
    private final BufferedImage texture;
    private double preciseX;
    private double preciseY;
    private float travelledDistance;
    private int animationFrame;
    private int remainingBounces;

    public Projectile(GamePanel gp, Player owner, Direction direction,
            int damage, int size, float speed, float maxRange) {
        this(gp, owner, direction, damage, size, speed, maxRange, 0);
    }

    public Projectile(GamePanel gp, Player owner, Direction direction,
            int damage, int size, float speed, float maxRange, int lateralOffset) {
        super(gp);
        this.owner = owner;
        this.direction = direction;
        this.damage = Math.max(0, damage);
        this.size = Math.max(1, size);
        movementSpeed = Math.max(1F, speed);
        this.speed = Math.max(1, (int) Math.ceil(movementSpeed));
        this.maxRange = Math.max(movementSpeed, maxRange);
        remainingBounces = Math.max(0, owner.getProjectileBounces());
        type = EntityType.PROJECTILE;
        solidArea = new Rectangle(0, 0, this.size, this.size);
        texture = gp.resourceLoader.loadImage(FIREBALL_TEXTURE, this.size, this.size);
        placeInFrontOfOwner(lateralOffset);
    }

    private void placeInFrontOfOwner(int lateralOffset) {
        int ownerCenterX = owner.worldX + gp.tileSize / 2;
        int ownerCenterY = owner.worldY + gp.tileSize / 2;
        int muzzleDistance = gp.tileSize / 2 + size / 2 + 4;

        // Il colpo nasce oltre il bordo dello sprite e non rimane coperto dal
        // giocatore.
        int projectileCenterX = ownerCenterX;
        int projectileCenterY = ownerCenterY;
        switch (direction) {
            case UP -> {
                projectileCenterY -= muzzleDistance;
                projectileCenterX += lateralOffset;
            }
            case DOWN -> {
                projectileCenterY += muzzleDistance;
                projectileCenterX += lateralOffset;
            }
            case LEFT -> {
                projectileCenterX -= muzzleDistance;
                projectileCenterY += lateralOffset;
            }
            case RIGHT -> {
                projectileCenterX += muzzleDistance;
                projectileCenterY += lateralOffset;
            }
        }

        worldX = projectileCenterX - size / 2;
        worldY = projectileCenterY - size / 2;
        preciseX = worldX;
        preciseY = worldY;
    }

    public void update() {
        collisionOn = false;
        gp.cChecker.checkRoom(this, gp.getCurrentRoom());
        if (collisionOn) {
            if (remainingBounces > 0) {
                direction = opposite(direction);
                remainingBounces--;
                collisionOn = false;
                return;
            }
            alive = false;
            return;
        }

        Entity hitEnemy = gp.cChecker.checkEntity(this, gp.entityManager.getMonsters());
        if (hitEnemy != null) {
            owner.damageMonster(hitEnemy, damage);
            alive = false;
            return;
        }

        switch (direction) {
            case UP -> preciseY -= movementSpeed;
            case DOWN -> preciseY += movementSpeed;
            case LEFT -> preciseX -= movementSpeed;
            case RIGHT -> preciseX += movementSpeed;
        }

        worldX = (int) Math.round(preciseX);
        worldY = (int) Math.round(preciseY);
        travelledDistance += movementSpeed;
        animationFrame++;
        if (travelledDistance >= maxRange) {
            alive = false;
        }
    }

    private Direction opposite(Direction currentDirection) {
        return switch (currentDirection) {
            case UP -> Direction.DOWN;
            case DOWN -> Direction.UP;
            case LEFT -> Direction.RIGHT;
            case RIGHT -> Direction.LEFT;
        };
    }

    @Override
    public void draw(Graphics2D g2) {
        int wave = Math.round((float) Math.sin(animationFrame * 0.32F)
                * Variable.PROJECTILE_WAVE_AMPLITUDE);
        int drawX = worldX;
        int drawY = worldY;

        // La fiamma ondeggia solo visivamente: hitbox e traiettoria restano stabili.
        if (direction == Direction.UP || direction == Direction.DOWN) {
            drawX += wave;
        } else {
            drawY += wave;
        }

        int trailX = drawX;
        int trailY = drawY;
        switch (direction) {
            case UP -> trailY += 6;
            case DOWN -> trailY -= 6;
            case LEFT -> trailX += 6;
            case RIGHT -> trailX -= 6;
        }

        int trailSize = Math.max(2, size / 2);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.30F));
        g2.setColor(new Color(255, 105, 20));
        g2.fillOval(trailX + (size - trailSize) / 2,
                trailY + (size - trailSize) / 2, trailSize, trailSize);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));

        int pulse = Math.round((float) Math.sin(animationFrame * 0.48F)
                * Variable.PROJECTILE_FLAME_PULSE);
        int drawSize = Math.max(1, size + pulse);
        int centeredX = drawX - (drawSize - size) / 2;
        int centeredY = drawY - (drawSize - size) / 2;
        double rotation = switch (direction) {
            case UP -> 0D;
            case RIGHT -> Math.PI / 2D;
            case DOWN -> Math.PI;
            case LEFT -> -Math.PI / 2D;
        };

        // La texture originale punta verso l'alto e viene ruotata in fase di disegno.
        Graphics2D fireGraphics = (Graphics2D) g2.create();
        fireGraphics.rotate(rotation, drawX + size / 2D, drawY + size / 2D);
        fireGraphics.drawImage(texture, centeredX, centeredY, drawSize, drawSize, null);
        fireGraphics.dispose();
    }
}
