package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyState;
import VRM.main.GamePanel;

/** Nemico resistente che alterna pause e brevi cariche verso il giocatore. */
public final class HeavyEnemy extends Enemy {

    private EnemyState state = EnemyState.PAUSED;
    private int stateCounter;
    private double preciseX;
    private double preciseY;
    private double chargeX;
    private double chargeY;

    public HeavyEnemy(GamePanel gp, int worldX, int worldY) {
        super(gp, "nemico resistente", Variable.HEAVY_ENEMY_LIFE,
                Variable.HEAVY_ENEMY_ATTACK, 0);
        this.worldX = worldX;
        this.worldY = worldY;
        preciseX = worldX;
        preciseY = worldY;
        speed = Variable.HEAVY_ENEMY_CHARGE_SPEED;
        solidArea = new Rectangle(
                0, 0, Variable.HEAVY_ENEMY_SIZE, Variable.HEAVY_ENEMY_SIZE);
    }

    public void update() {
        if (dying) {
            updateTemporaryStates();
            return;
        }

        if (!isPlayerInRange()) {
            state = EnemyState.PAUSED;
            stateCounter = 0;
            checkStandingContact();
        } else if (state == EnemyState.PAUSED) {
            checkStandingContact();
            if (++stateCounter >= Math.max(0, Variable.HEAVY_ENEMY_PAUSE_FRAMES)) {
                aimAtPlayer();
                changeState(EnemyState.CHASING);
            }
        } else {
            // Il vettore resta bloccato durante la carica e permette di schivarla.
            if (!moveCharge()
                    || ++stateCounter >= Math.max(1, Variable.HEAVY_ENEMY_CHARGE_FRAMES)) {
                changeState(EnemyState.PAUSED);
            }
        }
        updateTemporaryStates();
    }

    private boolean isPlayerInRange() {
        long deltaX = playerCenterX() - enemyCenterX();
        long deltaY = playerCenterY() - enemyCenterY();
        long range = Math.max(0, Variable.HEAVY_ENEMY_DETECTION_RANGE);
        return deltaX * deltaX + deltaY * deltaY <= range * range;
    }

    private void aimAtPlayer() {
        double deltaX = playerCenterX() - enemyCenterX();
        double deltaY = playerCenterY() - enemyCenterY();
        double length = Math.hypot(deltaX, deltaY);
        if (length == 0) {
            deltaX = 1;
            length = 1;
        }
        // La normalizzazione evita accelerazioni involontarie nelle diagonali.
        chargeX = deltaX / length * Variable.HEAVY_ENEMY_CHARGE_SPEED;
        chargeY = deltaY / length * Variable.HEAVY_ENEMY_CHARGE_SPEED;
        preciseX = worldX;
        preciseY = worldY;
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            direction = deltaX < 0 ? Direction.LEFT : Direction.RIGHT;
        } else {
            direction = deltaY < 0 ? Direction.UP : Direction.DOWN;
        }
    }

    private boolean moveCharge() {
        boolean movedX = moveOnAxis(chargeX, true);
        boolean movedY = moveOnAxis(chargeY, false);
        return movedX || movedY;
    }

    private boolean moveOnAxis(double movement, boolean horizontal) {
        double nextPrecise = (horizontal ? preciseX : preciseY) + movement;
        int nextCoordinate = (int) Math.round(nextPrecise);
        int deltaX = horizontal ? nextCoordinate - worldX : 0;
        int deltaY = horizontal ? 0 : nextCoordinate - worldY;
        if (deltaX == 0 && deltaY == 0) {
            return true;
        }

        boolean blocked = gp.cChecker.isRoomMovementBlocked(
                this, gp.getCurrentRoom(), deltaX, deltaY)
                || gp.cChecker.isEntityMovementBlocked(
                        this, gp.entityManager.getMonsters(),
                        Variable.ENEMY_MIN_SEPARATION, deltaX, deltaY);
        if (wouldTouchPlayer(deltaX, deltaY)) {
            gp.player.receiveDamage(attack);
            blocked = true;
        }

        if (blocked) {
            if (horizontal) {
                preciseX = worldX;
            } else {
                preciseY = worldY;
            }
            return false;
        }

        if (horizontal) {
            preciseX = nextPrecise;
            worldX = nextCoordinate;
        } else {
            preciseY = nextPrecise;
            worldY = nextCoordinate;
        }
        return true;
    }

    private boolean wouldTouchPlayer(int deltaX, int deltaY) {
        Rectangle nextBounds = new Rectangle(
                worldX + solidArea.x + deltaX,
                worldY + solidArea.y + deltaY,
                solidArea.width,
                solidArea.height);
        Rectangle playerBounds = new Rectangle(
                gp.player.worldX + gp.player.solidArea.x,
                gp.player.worldY + gp.player.solidArea.y,
                gp.player.solidArea.width,
                gp.player.solidArea.height);
        return nextBounds.intersects(playerBounds);
    }

    private int enemyCenterX() {
        return worldX + solidArea.x + solidArea.width / 2;
    }

    private int enemyCenterY() {
        return worldY + solidArea.y + solidArea.height / 2;
    }

    private int playerCenterX() {
        return gp.player.worldX + gp.player.solidArea.x
                + gp.player.solidArea.width / 2;
    }

    private int playerCenterY() {
        return gp.player.worldY + gp.player.solidArea.y
                + gp.player.solidArea.height / 2;
    }

    private void changeState(EnemyState newState) {
        state = newState;
        stateCounter = 0;
    }

    public void draw(Graphics2D g2) {
        if (dying) {
            dyingAnimation(g2);
        } else if (invincible && invincibleCounter % 12 < 6) {
            g2.setComposite(AlphaComposite.getInstance(
                    AlphaComposite.SRC_OVER, 0.45F));
        }

        int size = Variable.HEAVY_ENEMY_SIZE;
        int warningStart = Math.max(0, Variable.HEAVY_ENEMY_PAUSE_FRAMES - 15);
        if (state == EnemyState.PAUSED && stateCounter >= warningStart) {
            int pulse = 5 + stateCounter % 7;
            g2.setColor(new Color(245, 120, 65, 150));
            g2.drawOval(worldX - pulse, worldY - pulse,
                    size + pulse * 2, size + pulse * 2);
        }
        g2.setColor(new Color(65, 38, 35));
        g2.fillOval(worldX - 2, worldY - 2, size + 4, size + 4);
        g2.setColor(isHitFlashing()
                ? Color.WHITE
                : state == EnemyState.PAUSED
                ? new Color(155, 92, 54)
                : new Color(205, 78, 48));
        g2.fillOval(worldX, worldY, size, size);
        g2.setColor(new Color(246, 205, 145));
        g2.fillRect(worldX + 11, worldY + 15, size - 22, 8);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }
}
