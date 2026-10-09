package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Random;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.main.GamePanel;

/** Elite resistente che alterna inseguimenti, finte, cariche e attacchi radiali. */
public final class ArmoredEnemy extends Enemy {

    private final EnemySprite texture;

    private enum Action { PREPARING, CHASING, CHARGING, FEINTING }

    private final Random behaviorRandom;
    private Action action = Action.PREPARING;
    private int actionCounter;
    private double preciseX;
    private double preciseY;
    private double movementX;
    private double movementY;

    public ArmoredEnemy(GamePanel gp, int worldX, int worldY, long behaviorSeed) {
        this(gp, worldX, worldY, behaviorSeed, 2);
    }

    public ArmoredEnemy(GamePanel gp, int worldX, int worldY, long behaviorSeed, int floorNumber) {
        super(gp, "corazzato instabile", Variable.ARMORED_ENEMY_LIFE,
                Variable.ARMORED_ENEMY_ATTACK, 0, EnemyRarity.RARE);
        texture = new EnemySprite(gp, "armored", Variable.ARMORED_ENEMY_SIZE, floorNumber);
        this.worldX = worldX;
        this.worldY = worldY;
        preciseX = worldX;
        preciseY = worldY;
        behaviorRandom = new Random(behaviorSeed);
        speed = Variable.ARMORED_ENEMY_SPEED;
        solidArea = new Rectangle(0, 0,
                Variable.ARMORED_ENEMY_SIZE, Variable.ARMORED_ENEMY_SIZE);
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
        switch (action) {
            case PREPARING -> {
                checkStandingContact();
                if (++actionCounter >= Math.max(1, Variable.ARMORED_ENEMY_PREPARE_FRAMES)) {
                    chooseNextAction();
                }
            }
            case CHASING -> {
                moveTowardPlayer();
                if (++actionCounter >= Variable.ARMORED_ENEMY_ACTION_FRAMES) prepare();
            }
            case CHARGING -> {
                if (!moveVector()
                        || ++actionCounter >= Variable.ARMORED_ENEMY_CHARGE_FRAMES) prepare();
            }
            case FEINTING -> {
                moveVector();
                if (++actionCounter >= Variable.ARMORED_ENEMY_FEINT_FRAMES) {
                    aimVectorAtPlayer(Variable.ARMORED_ENEMY_CHARGE_SPEED);
                    changeAction(Action.CHARGING);
                }
            }
        }
        updateTemporaryStates();
    }

    private void chooseNextAction() {
        int choice = behaviorRandom.nextInt(4);
        if (choice == 0) {
            changeAction(Action.CHASING);
        } else if (choice == 1) {
            aimVectorAtPlayer(Variable.ARMORED_ENEMY_CHARGE_SPEED);
            changeAction(Action.CHARGING);
        } else if (choice == 2) {
            aimFeintVector();
            changeAction(Action.FEINTING);
        } else if (distanceFromPlayer() <= Variable.ARMORED_ENEMY_RADIAL_DISTANCE) {
            fireRadialAttack();
            prepare();
        } else {
            changeAction(Action.CHASING);
        }
    }

    private void moveTowardPlayer() {
        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        direction = Math.abs(deltaX) > Math.abs(deltaY)
                ? (deltaX < 0 ? Direction.LEFT : Direction.RIGHT)
                : (deltaY < 0 ? Direction.UP : Direction.DOWN);
        tryMove();
    }

    private void aimVectorAtPlayer(double vectorSpeed) {
        setVector(playerCenterX() - enemyCenterX(), playerCenterY() - enemyCenterY(), vectorSpeed);
    }

    private void aimFeintVector() {
        double deltaX = playerCenterX() - enemyCenterX();
        double deltaY = playerCenterY() - enemyCenterY();
        boolean clockwise = behaviorRandom.nextBoolean();
        setVector(clockwise ? -deltaY : deltaY,
                clockwise ? deltaX : -deltaX,
                Variable.ARMORED_ENEMY_CHARGE_SPEED);
    }

    private void setVector(double deltaX, double deltaY, double vectorSpeed) {
        double length = Math.max(1D, Math.hypot(deltaX, deltaY));
        movementX = deltaX / length * vectorSpeed;
        movementY = deltaY / length * vectorSpeed;
        preciseX = worldX;
        preciseY = worldY;
        direction = Math.abs(movementX) > Math.abs(movementY)
                ? (movementX < 0 ? Direction.LEFT : Direction.RIGHT)
                : (movementY < 0 ? Direction.UP : Direction.DOWN);
    }

    private boolean moveVector() {
        return moveAxis(movementX, true) | moveAxis(movementY, false);
    }

    private boolean moveAxis(double amount, boolean horizontal) {
        double nextPrecise = (horizontal ? preciseX : preciseY) + amount;
        int next = (int) Math.round(nextPrecise);
        int deltaX = horizontal ? next - worldX : 0;
        int deltaY = horizontal ? 0 : next - worldY;
        if (deltaX == 0 && deltaY == 0) return true;
        boolean blocked = gp.cChecker.isRoomMovementBlocked(
                this, gp.getCurrentRoom(), deltaX, deltaY)
                || gp.cChecker.isEntityMovementBlocked(this,
                        gp.entityManager.getMonsters(), Variable.ENEMY_MIN_SEPARATION,
                        deltaX, deltaY);
        if (blocked) return false;
        if (horizontal) {
            preciseX = nextPrecise;
            worldX = next;
        } else {
            preciseY = nextPrecise;
            worldY = next;
        }
        checkStandingContact();
        return true;
    }

    private void fireRadialAttack() {
        markVisualAttack();
        for (Direction shotDirection : Direction.values()) {
            gp.entityManager.addProjectile(new EnemyProjectile(
                    gp, enemyCenterX(), enemyCenterY(), shotDirection,
                    Variable.ARMORED_RADIAL_PROJECTILE_DAMAGE,
                    Variable.ARMORED_RADIAL_PROJECTILE_SIZE,
                    Variable.ARMORED_RADIAL_PROJECTILE_SPEED,
                    Variable.ARMORED_RADIAL_PROJECTILE_RANGE));
        }
    }

    private double distanceFromPlayer() {
        return Math.hypot(playerCenterX() - enemyCenterX(), playerCenterY() - enemyCenterY());
    }

    private int enemyCenterX() { return worldX + solidArea.width / 2; }
    private int enemyCenterY() { return worldY + solidArea.height / 2; }
    private int playerCenterX() { return gp.player.worldX + gp.player.solidArea.x
            + gp.player.solidArea.width / 2; }
    private int playerCenterY() { return gp.player.worldY + gp.player.solidArea.y
            + gp.player.solidArea.height / 2; }

    private void prepare() { changeAction(Action.PREPARING); }
    private void changeAction(Action next) { action = next; actionCounter = 0; }

    @Override
    public void draw(Graphics2D g2) {
        if (dying) dyingAnimation(g2);
        int size = Variable.ARMORED_ENEMY_SIZE;
        if (action == Action.PREPARING
                && actionCounter >= Variable.ARMORED_ENEMY_PREPARE_FRAMES - 12) {
            int pulse = 5 + actionCounter % 7;
            g2.setColor(new Color(235, 165, 75, 145));
            g2.drawOval(worldX - pulse, worldY - pulse,
                    size + pulse * 2, size + pulse * 2);
        }
        float warning = action == Action.PREPARING
                ? EnemySprite.warningProgress(actionCounter, Variable.ARMORED_ENEMY_PREPARE_FRAMES, 12) : 0F;
        EnemySprite.Motion motion = action == Action.CHARGING ? EnemySprite.Motion.CHARGE
                : warning > 0F ? EnemySprite.Motion.WINDUP
                : visuallyMoving() ? EnemySprite.Motion.MOVE : EnemySprite.Motion.IDLE;
        texture.draw(g2, worldX, worldY, isHitFlashing(), animationTicks(),
                motion, warning, visualRecoilFrames(), direction, dying);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }
}
