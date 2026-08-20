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
    private final double velocityX;
    private final double velocityY;
    private double preciseX;
    private double preciseY;
    private float travelledDistance;

    public EnemyProjectile(GamePanel gp, int centerX, int centerY,
            Direction direction, int damage, int size, float speed, float range) {
        this(gp, centerX, centerY,
                direction == Direction.LEFT ? -1 : direction == Direction.RIGHT ? 1 : 0,
                direction == Direction.UP ? -1 : direction == Direction.DOWN ? 1 : 0,
                damage, size, speed, range);
        this.direction = direction;
    }

    public EnemyProjectile(GamePanel gp, int centerX, int centerY,
            double directionX, double directionY, int damage, int size,
            float speed, float range) {
        super(gp);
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
