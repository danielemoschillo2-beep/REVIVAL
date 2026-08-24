package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyState;
import VRM.main.GamePanel;

/** Primo nemico concreto: alterna inseguimento e brevi pause. */
public final class BasicEnemy extends Enemy {

    private EnemyState state = EnemyState.IDLE;
    private int stateCounter;

    public BasicEnemy(GamePanel gp, int worldX, int worldY) {
        super(gp, "nemico base", Variable.BASIC_ENEMY_LIFE,
                Variable.BASIC_ENEMY_ATTACK, Variable.BASIC_ENEMY_DEFENSE);
        this.worldX = worldX;
        this.worldY = worldY;
        speed = Variable.BASIC_ENEMY_SPEED;
        solidArea = new Rectangle(
                0, 0, Variable.BASIC_ENEMY_SIZE, Variable.BASIC_ENEMY_SIZE);
    }

    @Override
    public void update() {
        if (dying) {
            updateTemporaryStates();
            return;
        }

        if (!isPlayerInDetectionRange()) {
            state = EnemyState.IDLE;
            stateCounter = 0;
            checkStandingContact();
        } else if (state == EnemyState.PAUSED) {
            checkStandingContact();
            if (++stateCounter >= Math.max(0, Variable.BASIC_ENEMY_PAUSE_FRAMES)) {
                changeState(EnemyState.CHASING);
            }
        } else {
            state = EnemyState.CHASING;
            moveTowardPlayer();
            if (++stateCounter >= Math.max(1, Variable.BASIC_ENEMY_MOVE_FRAMES)) {
                changeState(EnemyState.PAUSED);
            }
        }
        updateTemporaryStates();
    }

    private boolean isPlayerInDetectionRange() {
        int enemyCenterX = worldX + solidArea.x + solidArea.width / 2;
        int enemyCenterY = worldY + solidArea.y + solidArea.height / 2;
        int playerCenterX = gp.player.worldX + gp.player.solidArea.x
                + gp.player.solidArea.width / 2;
        int playerCenterY = gp.player.worldY + gp.player.solidArea.y
                + gp.player.solidArea.height / 2;
        long deltaX = playerCenterX - enemyCenterX;
        long deltaY = playerCenterY - enemyCenterY;
        long range = Math.max(0, Variable.BASIC_ENEMY_DETECTION_RANGE);
        return deltaX * deltaX + deltaY * deltaY <= range * range;
    }

    private void moveTowardPlayer() {
        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        Direction horizontal = deltaX < 0 ? Direction.LEFT : Direction.RIGHT;
        Direction vertical = deltaY < 0 ? Direction.UP : Direction.DOWN;

        // Se l'asse principale è bloccato, prova l'altro per aggirare l'ostacolo.
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            direction = horizontal;
            if (!tryMove() && deltaY != 0) {
                direction = vertical;
                tryMove();
            }
        } else {
            direction = vertical;
            if (!tryMove() && deltaX != 0) {
                direction = horizontal;
                tryMove();
            }
        }
    }

    private void changeState(EnemyState newState) {
        state = newState;
        stateCounter = 0;
    }

    @Override
    public void draw(Graphics2D g2) {
        if (dying) {
            dyingAnimation(g2);
        } else if (invincible && invincibleCounter % 12 < 6) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45F));
        }

        int size = Variable.BASIC_ENEMY_SIZE;
        g2.setColor(isHitFlashing() ? Color.WHITE : new Color(180, 48, 56));
        g2.fillRoundRect(worldX, worldY, size, size, 8, 8);
        g2.setColor(new Color(255, 220, 180));
        g2.drawLine(worldX + 8, worldY + 8, worldX + size - 8, worldY + size - 8);
        g2.drawLine(worldX + size - 8, worldY + 8, worldX + 8, worldY + size - 8);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }
}
