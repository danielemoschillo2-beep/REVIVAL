package VRM.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/** Proiettile ostile usato dagli avversari senza dipendere dal Player. */
public final class EnemyProjectile extends Entity {

    private final float movementSpeed;
    private final float maxRange;
    private final int damage;
    private final int size;
    private double preciseX;
    private double preciseY;
    private float travelledDistance;

    public EnemyProjectile(GamePanel gp, int centerX, int centerY,
            Direction direction, int damage, int size, float speed, float range) {
        super(gp);
        this.direction = direction;
        this.damage = Math.max(0, damage);
        this.size = Math.max(1, size);
        movementSpeed = Math.max(1F, speed);
        maxRange = Math.max(movementSpeed, range);
        this.speed = Math.max(1, (int) Math.ceil(movementSpeed));
        worldX = centerX - this.size / 2;
        worldY = centerY - this.size / 2;
        preciseX = worldX;
        preciseY = worldY;
        type = EntityType.PROJECTILE;
        solidArea = new Rectangle(0, 0, this.size, this.size);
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

        switch (direction) {
            case UP -> preciseY -= movementSpeed;
            case DOWN -> preciseY += movementSpeed;
            case LEFT -> preciseX -= movementSpeed;
            case RIGHT -> preciseX += movementSpeed;
        }
        worldX = (int) Math.round(preciseX);
        worldY = (int) Math.round(preciseY);
        travelledDistance += movementSpeed;
        if (travelledDistance >= maxRange) {
            alive = false;
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.setColor(new Color(110, 25, 135));
        g2.fillOval(worldX, worldY, size, size);
        g2.setColor(new Color(235, 135, 255));
        g2.drawOval(worldX, worldY, size, size);
    }
}
