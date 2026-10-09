package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyState;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.main.GamePanel;

/** Primo nemico concreto: alterna inseguimento e brevi pause. */
public final class BasicEnemy extends Enemy {

    private final EnemySprite fearTexture;
    private EnemyState state = EnemyState.IDLE;
    private int stateCounter;
    private int walkAnimationCounter;
    private final BufferedImage idleTexture;
    private final BufferedImage walkTexture1;
    private final BufferedImage walkTexture2;

    public BasicEnemy(GamePanel gp, int worldX, int worldY) {
        this(gp, worldX, worldY, 1);
    }

    public BasicEnemy(GamePanel gp, int worldX, int worldY, int floorNumber) {
        super(gp, "nemico base", Variable.BASIC_ENEMY_LIFE,
                Variable.BASIC_ENEMY_ATTACK, Variable.BASIC_ENEMY_DEFENSE,
                EnemyRarity.COMMON);
        this.worldX = worldX;
        this.worldY = worldY;
        speed = Variable.BASIC_ENEMY_SPEED;
        solidArea = new Rectangle(
                0, 0, Variable.BASIC_ENEMY_SIZE, Variable.BASIC_ENEMY_SIZE);
        fearTexture = floorNumber == 1 ? null
                : new EnemySprite(gp, "basic", Variable.BASIC_ENEMY_SIZE, floorNumber);
        String texturePath = Constants.RUNNER_TEXTURE_PATH;
        idleTexture = loadTexture(texturePath + "spider_idle.png");
        walkTexture1 = loadTexture(texturePath + "spider_walk_1.png");
        walkTexture2 = loadTexture(texturePath + "spider_walk_2.png");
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

        if (state == EnemyState.PAUSED) {
            checkStandingContact();
            if (++stateCounter >= Math.max(0, Variable.BASIC_ENEMY_PAUSE_FRAMES)) {
                changeState(EnemyState.CHASING);
            }
        } else {
            state = EnemyState.CHASING;
            walkAnimationCounter++;
            moveTowardPlayer();
            if (++stateCounter >= Math.max(1, Variable.BASIC_ENEMY_MOVE_FRAMES)) {
                changeState(EnemyState.PAUSED);
            }
        }
        updateTemporaryStates();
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

        if (fearTexture != null) {
            EnemySprite.Motion motion = visuallyMoving() ? EnemySprite.Motion.MOVE : EnemySprite.Motion.IDLE;
            fearTexture.draw(g2, worldX, worldY, isHitFlashing(), animationTicks(),
                    motion, 0F, 0, direction, dying);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
            return;
        }
        BufferedImage texture = selectTexture();
        double rotation = switch (direction) {
            case DOWN -> 0D;
            case UP -> Math.PI;
            case LEFT -> Math.PI / 2D;
            case RIGHT -> -Math.PI / 2D;
        };

        int size = Variable.BASIC_ENEMY_SIZE;
        Graphics2D spiderGraphics = (Graphics2D) g2.create();
        spiderGraphics.rotate(rotation, worldX + size / 2D, worldY + size / 2D);
        spiderGraphics.drawImage(texture, worldX, worldY, size, size, null);
        spiderGraphics.dispose();

        if (isHitFlashing()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.35F));
            g2.setColor(Color.WHITE);
            g2.fillOval(worldX + size / 4, worldY + size / 4,
                    size / 2, size / 2);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }

    private BufferedImage loadTexture(String path) {
        return gp.resourceLoader.loadImage(
                path, Variable.BASIC_ENEMY_SIZE, Variable.BASIC_ENEMY_SIZE);
    }

    private BufferedImage selectTexture() {
        if (state != EnemyState.CHASING) {
            return idleTexture;
        }
        int interval = Math.max(1, Variable.BASIC_ENEMY_ANIMATION_INTERVAL);
        return (walkAnimationCounter / interval) % 2 == 0
                ? walkTexture1
                : walkTexture2;
    }
}
