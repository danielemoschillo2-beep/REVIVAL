package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.entity.EntityEnums.ProjectileAppearance;
import VRM.main.GamePanel;

/** Nemico fragile che controlla la distanza e utilizza proiettili mirati. */
public final class RangedEnemy extends Enemy {

    private final EnemySprite texture;

    private int shotCounter;

    public RangedEnemy(GamePanel gp, int worldX, int worldY) {
        this(gp, worldX, worldY, 1);
    }

    public RangedEnemy(GamePanel gp, int worldX, int worldY, int floorNumber) {
        super(gp, "nemico a distanza", Variable.RANGED_ENEMY_LIFE,
                Variable.RANGED_ENEMY_CONTACT_ATTACK, 0, EnemyRarity.COMMON);
        texture = new EnemySprite(gp, "shooter", Variable.RANGED_ENEMY_SIZE, floorNumber);
        this.worldX = worldX;
        this.worldY = worldY;
        speed = Variable.RANGED_ENEMY_SPEED;
        solidArea = new Rectangle(
                0, 0, Variable.RANGED_ENEMY_SIZE, Variable.RANGED_ENEMY_SIZE);
    }

    @Override
    public void update() {
        if (dying) {
            updateTemporaryStates();
            return;
        }
        if (shouldPauseForSlow()) {
            updateTemporaryStates();
            return;
        }

        double distance = distanceFromPlayer();
        shotCounter++;
        int interval = Math.max(1, Variable.RANGED_ENEMY_SHOT_INTERVAL_FRAMES);
        int telegraphStart = Math.max(0,
                interval - Variable.RANGED_ENEMY_TELEGRAPH_FRAMES);

        // Durante il preavviso resta fermo, così il tiro può essere anticipato.
        if (shotCounter < telegraphStart) {
            updateDistanceMovement(distance);
        } else {
            checkStandingContact();
        }

        if (shotCounter >= interval) {
            fireAtPlayer();
            shotCounter = 0;
        }
        updateTemporaryStates();
    }

    private double distanceFromPlayer() {
        double deltaX = playerCenterX() - enemyCenterX();
        double deltaY = playerCenterY() - enemyCenterY();
        return Math.hypot(deltaX, deltaY);
    }

    private void updateDistanceMovement(double distance) {
        int preferred = Math.max(0, Variable.RANGED_ENEMY_PREFERRED_DISTANCE);
        int tolerance = Math.max(0, Variable.RANGED_ENEMY_DISTANCE_TOLERANCE);
        if (distance > preferred + tolerance) {
            chooseDirection(true);
            tryMove();
        } else if (distance < Math.max(0, preferred - tolerance)) {
            chooseDirection(false);
            tryMove();
        } else {
            checkStandingContact();
        }
    }

    private void chooseDirection(boolean towardPlayer) {
        double deltaX = playerCenterX() - enemyCenterX();
        double deltaY = playerCenterY() - enemyCenterY();
        if (!towardPlayer) {
            deltaX = -deltaX;
            deltaY = -deltaY;
        }
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            direction = deltaX < 0 ? Direction.LEFT : Direction.RIGHT;
        } else {
            direction = deltaY < 0 ? Direction.UP : Direction.DOWN;
        }
    }

    private void fireAtPlayer() {
        markVisualAttack();
        double deltaX = playerCenterX() - enemyCenterX();
        double deltaY = playerCenterY() - enemyCenterY();
        double length = Math.hypot(deltaX, deltaY);
        double unitX = length == 0 ? 1 : deltaX / length;
        double unitY = length == 0 ? 0 : deltaY / length;
        int muzzleDistance = Variable.RANGED_ENEMY_SIZE / 2
                + Variable.RANGED_ENEMY_PROJECTILE_SIZE / 2 + 4;
        int projectileCenterX = (int) Math.round(enemyCenterX() + unitX * muzzleDistance);
        int projectileCenterY = (int) Math.round(enemyCenterY() + unitY * muzzleDistance);

        // Come per il giocatore, il colpo nasce davanti allo sprite dello Shooter.
        gp.entityManager.addProjectile(new EnemyProjectile(
                gp, projectileCenterX, projectileCenterY,
                deltaX, deltaY,
                Variable.RANGED_ENEMY_PROJECTILE_DAMAGE,
                Variable.RANGED_ENEMY_PROJECTILE_SIZE,
                Variable.RANGED_ENEMY_PROJECTILE_SPEED,
                Variable.RANGED_ENEMY_PROJECTILE_RANGE,
                ProjectileAppearance.SHOOTER));
    }

    private double enemyCenterX() {
        return worldX + solidArea.x + solidArea.width / 2.0;
    }

    private double enemyCenterY() {
        return worldY + solidArea.y + solidArea.height / 2.0;
    }

    private double playerCenterX() {
        return gp.player.worldX + gp.player.solidArea.x
                + gp.player.solidArea.width / 2.0;
    }

    private double playerCenterY() {
        return gp.player.worldY + gp.player.solidArea.y
                + gp.player.solidArea.height / 2.0;
    }

    public void draw(Graphics2D g2) {
        if (dying) {
            dyingAnimation(g2);
        } else if (invincible && invincibleCounter % 12 < 6) {
            g2.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, 0.45F));
        }

        int size = Variable.RANGED_ENEMY_SIZE;
        int telegraphStart = Math.max(0, Variable.RANGED_ENEMY_SHOT_INTERVAL_FRAMES
                - Variable.RANGED_ENEMY_TELEGRAPH_FRAMES);
        if (shotCounter >= telegraphStart) {
            int pulse = 5 + shotCounter % 6;
            g2.setColor(new Color(130, 235, 250, 145));
            g2.drawOval(worldX - pulse, worldY - pulse,
                    size + pulse * 2, size + pulse * 2);
        }
        float warning = EnemySprite.warningProgress(shotCounter,
                Variable.RANGED_ENEMY_SHOT_INTERVAL_FRAMES, Variable.RANGED_ENEMY_TELEGRAPH_FRAMES);
        EnemySprite.Motion motion = warning > 0F ? EnemySprite.Motion.WINDUP
                : visuallyMoving() ? EnemySprite.Motion.MOVE : EnemySprite.Motion.IDLE;
        texture.draw(g2, worldX, worldY, isHitFlashing(), animationTicks(),
                motion, warning, visualRecoilFrames(), direction, dying);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }
}
