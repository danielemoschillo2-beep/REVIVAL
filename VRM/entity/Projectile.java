package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/** Proiettile configurabile: conserva le statistiche possedute al momento dello sparo. */
public final class Projectile extends Entity {

    private final Player owner;
    private final int damage;
    private final float movementSpeed;
    private final float maxRange;
    private final int size;
    private double preciseX;
    private double preciseY;
    private float travelledDistance;
    private int animationFrame;

    public Projectile(GamePanel gp, Player owner, Direction direction,
            int damage, int size, float speed, float maxRange) {
        super(gp);
        this.owner = owner;
        this.direction = direction;
        this.damage = Math.max(0, damage);
        this.size = Math.max(1, size);
        movementSpeed = Math.max(1F, speed);
        this.speed = Math.max(1, (int) Math.ceil(movementSpeed));
        this.maxRange = Math.max(movementSpeed, maxRange);
        type = EntityType.PROJECTILE;
        solidArea = new Rectangle(0, 0, this.size, this.size);
        placeInFrontOfOwner();
    }

    private void placeInFrontOfOwner() {
        int ownerCenterX = owner.worldX + gp.tileSize / 2;
        int ownerCenterY = owner.worldY + gp.tileSize / 2;
        int muzzleDistance = gp.tileSize / 2 + size / 2 + 4;

        // Il colpo nasce oltre il bordo dello sprite e non rimane coperto dal giocatore.
        int projectileCenterX = ownerCenterX;
        int projectileCenterY = ownerCenterY;
        switch (direction) {
            case UP -> projectileCenterY -= muzzleDistance;
            case DOWN -> projectileCenterY += muzzleDistance;
            case LEFT -> projectileCenterX -= muzzleDistance;
            case RIGHT -> projectileCenterX += muzzleDistance;
        }

        worldX = projectileCenterX - size / 2;
        worldY = projectileCenterY - size / 2;
        preciseX = worldX;
        preciseY = worldY;
    }

    @Override
    public void update() {
        collisionOn = false;
        gp.cChecker.checkRoom(this, gp.getCurrentRoom());
        if (collisionOn) {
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

    @Override
    public void draw(Graphics2D g2) {
        float progress = Math.min(1F, travelledDistance / maxRange);
        int wave = Math.round((float) Math.sin(animationFrame * 0.32F)
                * Variable.PROJECTILE_WAVE_AMPLITUDE);
        int arc = Math.round((float) Math.sin(progress * Math.PI)
                * Variable.PROJECTILE_ARC_HEIGHT);
        int drawX = worldX;
        int drawY = worldY - arc;

        // Una lieve oscillazione perpendicolare evita una traiettoria visivamente rigida.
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

        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.25F));
        g2.setColor(new Color(90, 170, 225));
        g2.fillOval(trailX + 3, trailY + 3, Math.max(2, size - 6), Math.max(2, size - 6));
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
        g2.setColor(new Color(120, 205, 255));
        g2.fillOval(drawX, drawY, size, size);
        g2.setColor(new Color(225, 250, 255));
        g2.drawOval(drawX, drawY, size, size);
    }
}
