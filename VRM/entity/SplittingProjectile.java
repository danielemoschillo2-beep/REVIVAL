package VRM.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/** Proiettile lento che, dopo un preavviso, genera quattro colpi cardinali. */
public final class SplittingProjectile extends Entity {

    private final double velocityX;
    private final double velocityY;
    private double preciseX;
    private double preciseY;
    private int frameCounter;
    private float travelledDistance;

    public SplittingProjectile(GamePanel gp, int centerX, int centerY,
            double directionX, double directionY) {
        super(gp);
        int size = Variable.SPLITTING_PROJECTILE_SIZE;
        double length = Math.hypot(directionX, directionY);
        if (length == 0) {
            directionX = 1;
            length = 1;
        }
        velocityX = directionX / length * Variable.SPLITTING_PROJECTILE_SPEED;
        velocityY = directionY / length * Variable.SPLITTING_PROJECTILE_SPEED;
        direction = Math.abs(velocityX) > Math.abs(velocityY)
                ? (velocityX < 0 ? Direction.LEFT : Direction.RIGHT)
                : (velocityY < 0 ? Direction.UP : Direction.DOWN);
        speed = Math.max(1, (int) Math.ceil(Variable.SPLITTING_PROJECTILE_SPEED));
        worldX = centerX - size / 2;
        worldY = centerY - size / 2;
        preciseX = worldX;
        preciseY = worldY;
        solidArea = new Rectangle(0, 0, size, size);
        type = EntityType.PROJECTILE;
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
            gp.player.receiveDamage(Variable.SPLIT_PROJECTILE_DAMAGE);
            alive = false;
            return;
        }

        preciseX += velocityX;
        preciseY += velocityY;
        worldX = (int) Math.round(preciseX);
        worldY = (int) Math.round(preciseY);
        travelledDistance += Variable.SPLITTING_PROJECTILE_SPEED;
        if (++frameCounter >= Math.max(1, Variable.SPLITTING_PROJECTILE_SPLIT_FRAMES)
                || travelledDistance >= Variable.SPLITTING_PROJECTILE_RANGE) {
            split();
            alive = false;
        }
    }

    private void split() {
        int centerX = worldX + solidArea.width / 2;
        int centerY = worldY + solidArea.height / 2;
        for (Direction splitDirection : Direction.values()) {
            gp.entityManager.addProjectile(new EnemyProjectile(
                    gp, centerX, centerY, splitDirection,
                    Variable.SPLIT_PROJECTILE_DAMAGE,
                    Variable.SPLIT_PROJECTILE_SIZE,
                    Variable.SPLIT_PROJECTILE_SPEED,
                    Variable.SPLIT_PROJECTILE_RANGE));
        }
    }

    @Override
    public void draw(Graphics2D g2) {
        int size = Variable.SPLITTING_PROJECTILE_SIZE;
        int pulse = 2 + frameCounter % 5;
        g2.setColor(new Color(175, 70, 205, 95));
        g2.fillOval(worldX - pulse, worldY - pulse, size + pulse * 2, size + pulse * 2);
        g2.setColor(new Color(220, 125, 245));
        g2.fillOval(worldX, worldY, size, size);
        g2.setColor(Color.WHITE);
        g2.drawOval(worldX + 4, worldY + 4, size - 8, size - 8);
    }
}
