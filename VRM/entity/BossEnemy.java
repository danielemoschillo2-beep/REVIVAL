package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.main.GamePanel;

/** Boss provvisorio con inseguimento lento e attacco radiale periodico. */
public final class BossEnemy extends Enemy {

    private final int floorNumber;
    private int shotCounter;

    public BossEnemy(GamePanel gp, int worldX, int worldY, int floorNumber) {
        super(gp, "Custode del piano " + floorNumber,
                Variable.BOSS_BASE_LIFE
                        + Math.max(0, floorNumber - 1) * Variable.BOSS_LIFE_PER_FLOOR,
                Variable.BOSS_ATTACK, 0);
        this.worldX = worldX;
        this.worldY = worldY;
        this.floorNumber = floorNumber;
        speed = Variable.BOSS_SPEED;
        solidArea = new Rectangle(0, 0, Variable.BOSS_SIZE, Variable.BOSS_SIZE);
    }

    public void update() {
        if (dying) {
            updateTemporaryStates();
            return;
        }

        moveTowardPlayer();
        if (++shotCounter >= Math.max(1, Variable.BOSS_SHOT_INTERVAL_FRAMES)) {
            fireRadialAttack();
            shotCounter = 0;
        }
        updateTemporaryStates();
    }

    private void moveTowardPlayer() {
        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            direction = deltaX < 0 ? Direction.LEFT : Direction.RIGHT;
        } else {
            direction = deltaY < 0 ? Direction.UP : Direction.DOWN;
        }
        tryMove();
    }

    private void fireRadialAttack() {
        int centerX = worldX + solidArea.width / 2;
        int centerY = worldY + solidArea.height / 2;
        for (Direction shotDirection : Direction.values()) {
            gp.entityManager.addProjectile(new EnemyProjectile(
                    gp, centerX, centerY, shotDirection,
                    Variable.BOSS_PROJECTILE_DAMAGE,
                    Variable.BOSS_PROJECTILE_SIZE,
                    Variable.BOSS_PROJECTILE_SPEED,
                    Variable.BOSS_PROJECTILE_RANGE));
        }
    }

    public void draw(Graphics2D g2) {
        if (dying) {
            dyingAnimation(g2);
        } else if (invincible && invincibleCounter % 12 < 6) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45F));
        }

        Color bodyColor = switch (floorNumber) {
            case 1 -> new Color(115, 58, 135);
            case 2 -> new Color(55, 105, 145);
            default -> new Color(145, 48, 65);
        };
        int size = Variable.BOSS_SIZE;
        g2.setColor(new Color(25, 20, 30));
        g2.fillOval(worldX - 3, worldY - 3, size + 6, size + 6);
        g2.setColor(bodyColor);
        g2.fillOval(worldX, worldY, size, size);
        g2.setColor(new Color(245, 220, 195));
        g2.fillOval(worldX + 17, worldY + 22, 10, 12);
        g2.fillOval(worldX + size - 27, worldY + 22, 10, 12);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }
}
