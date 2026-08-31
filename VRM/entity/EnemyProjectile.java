package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;
import VRM.entity.EntityEnums.ProjectileAppearance;
import VRM.main.GamePanel;

/** Proiettile ostile usato dagli avversari senza dipendere dal Player. */
public final class EnemyProjectile extends Entity {

    private final float movementSpeed;
    private final float maxRange;
    private final int damage;
    private final int size;
    private final double velocityX;
    private final double velocityY;
    private final ProjectileAppearance appearance;
    private final BufferedImage texture;
    private double preciseX;
    private double preciseY;
    private float travelledDistance;
    private int animationFrame;

    public EnemyProjectile(GamePanel gp, int centerX, int centerY,
            Direction direction, int damage, int size, float speed, float range) {
        this(gp, centerX, centerY,
                direction == Direction.LEFT ? -1 : direction == Direction.RIGHT ? 1 : 0,
                direction == Direction.UP ? -1 : direction == Direction.DOWN ? 1 : 0,
                damage, size, speed, range, ProjectileAppearance.DEFAULT);
        this.direction = direction;
    }

    public EnemyProjectile(GamePanel gp, int centerX, int centerY,
            double directionX, double directionY, int damage, int size,
            float speed, float range) {
        this(gp, centerX, centerY, directionX, directionY,
                damage, size, speed, range, ProjectileAppearance.DEFAULT);
    }

    public EnemyProjectile(GamePanel gp, int centerX, int centerY,
            double directionX, double directionY, int damage, int size,
            float speed, float range, ProjectileAppearance appearance) {
        super(gp);
        this.appearance = appearance == null ? ProjectileAppearance.DEFAULT : appearance;
        this.damage = Math.max(0, damage);
        this.size = Math.max(1, size);
        movementSpeed = Math.max(1F, speed);
        maxRange = Math.max(movementSpeed, range);
        double length = Math.hypot(directionX, directionY);
        if (length == 0) {
            directionX = 1;
            length = 1;
        }
        // La normalizzazione mantiene uguale la velocita dei colpi diagonali.
        velocityX = directionX / length * movementSpeed;
        velocityY = directionY / length * movementSpeed;
        direction = Math.abs(velocityX) > Math.abs(velocityY)
                ? (velocityX < 0 ? Direction.LEFT : Direction.RIGHT)
                : (velocityY < 0 ? Direction.UP : Direction.DOWN);
        this.speed = Math.max(1, (int) Math.ceil(movementSpeed));
        worldX = centerX - this.size / 2;
        worldY = centerY - this.size / 2;
        preciseX = worldX;
        preciseY = worldY;
        type = EntityType.PROJECTILE;
        solidArea = new Rectangle(0, 0, this.size, this.size);
        String texturePath = switch (this.appearance) {
            case SHOOTER -> Constants.SHOOTER_PROJECTILE_TEXTURE;
            case FLOOR_1_BOSS -> Constants.FLOOR1_BOSS_PROJECTILE_TEXTURE;
            case DEFAULT -> null;
        };
        texture = texturePath == null
                ? null
                : gp.resourceLoader.loadImage(texturePath, this.size, this.size);
    }

    @Override
    public void update() {
        collisionOn = false;
        gp.cChecker.checkRoom(this, gp.getCurrentRoom());
        if (collisionOn) {
            alive = false;
            return;
        }

        if (gp.cChecker.checkPlayer(this, true)) {
            gp.player.receiveDamage(damage);
            alive = false;
            return;
        }

        preciseX += velocityX;
        preciseY += velocityY;
        worldX = (int) Math.round(preciseX);
        worldY = (int) Math.round(preciseY);
        travelledDistance += movementSpeed;
        animationFrame++;
        if (travelledDistance >= maxRange) {
            alive = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        switch (appearance) {
            case SHOOTER -> drawShooterProjectile(g2);
            case FLOOR_1_BOSS -> drawFloor1BossProjectile(g2);
            case DEFAULT -> drawDefaultProjectile(g2);
        }
    }

    private void drawDefaultProjectile(Graphics2D g2) {
        g2.setColor(new Color(110, 25, 135));
        g2.fillOval(worldX, worldY, size, size);
        g2.setColor(new Color(235, 135, 255));
        g2.drawOval(worldX, worldY, size, size);
    }

    private void drawShooterProjectile(Graphics2D g2) {
        double unitX = velocityX / movementSpeed;
        double unitY = velocityY / movementSpeed;
        int wave = Math.round((float) Math.sin(animationFrame * 0.32F)
                * Variable.RANGED_ENEMY_PROJECTILE_WAVE_AMPLITUDE);
        int drawX = worldX + (int) Math.round(-unitY * wave);
        int drawY = worldY + (int) Math.round(unitX * wave);

        // La scia resta opposta al vettore di tiro e non modifica la hitbox.
        int trailSize = Math.max(2, size / 3);
        int trailX = drawX - (int) Math.round(unitX * 6)
                + (size - trailSize) / 2;
        int trailY = drawY - (int) Math.round(unitY * 6)
                + (size - trailSize) / 2;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28F));
        g2.setColor(new Color(210, 225, 235));
        g2.fillOval(trailX, trailY, trailSize, trailSize);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));

        int pulse = Math.round((float) Math.sin(animationFrame * 0.48F)
                * Variable.RANGED_ENEMY_PROJECTILE_PULSE);
        int drawSize = Math.max(1, size + pulse);
        int centeredX = drawX - (drawSize - size) / 2;
        int centeredY = drawY - (drawSize - size) / 2;

        // Il PNG punta verso l'alto: l'angolo reale gestisce anche le diagonali.
        double rotation = Math.atan2(velocityY, velocityX) + Math.PI / 2D;
        Graphics2D projectileGraphics = (Graphics2D) g2.create();
        projectileGraphics.rotate(rotation, drawX + size / 2D, drawY + size / 2D);
        projectileGraphics.drawImage(
                texture, centeredX, centeredY, drawSize, drawSize, null);
        projectileGraphics.dispose();
    }

    private void drawFloor1BossProjectile(Graphics2D g2) {
        double unitX = velocityX / movementSpeed;
        double unitY = velocityY / movementSpeed;
        int pulse = Math.round((float) Math.sin(animationFrame * 0.40F)
                * Variable.BOSS_FLOOR_1_PROJECTILE_PULSE);
        int drawSize = Math.max(1, size + pulse);
        int drawX = worldX - (drawSize - size) / 2;
        int drawY = worldY - (drawSize - size) / 2;

        // Alone e scia rendono leggibile il colpo senza ampliare la hitbox.
        int trailSize = Math.max(3, size / 3);
        int trailX = worldX - (int) Math.round(unitX * 7)
                + (size - trailSize) / 2;
        int trailY = worldY - (int) Math.round(unitY * 7)
                + (size - trailSize) / 2;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.30F));
        g2.setColor(new Color(35, 225, 175));
        g2.fillOval(trailX, trailY, trailSize, trailSize);
        g2.fillOval(worldX - 3, worldY - 3, size + 6, size + 6);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));

        Graphics2D energyGraphics = (Graphics2D) g2.create();
        energyGraphics.rotate(animationFrame * 0.10D,
                worldX + size / 2D, worldY + size / 2D);
        energyGraphics.drawImage(texture, drawX, drawY, drawSize, drawSize, null);
        energyGraphics.dispose();
    }
}
