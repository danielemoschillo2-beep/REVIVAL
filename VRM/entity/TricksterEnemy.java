package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.util.Random;

import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.main.GamePanel;

/** Elite fragile che si riposiziona e genera proiettili capaci di dividersi. */
public final class TricksterEnemy extends Enemy {

    private final Random behaviorRandom;
    private int shotCounter;
    private int repositionCounter;
    private Direction repositionDirection = Direction.LEFT;

    public TricksterEnemy(GamePanel gp, int worldX, int worldY, long behaviorSeed) {
        super(gp, "ingannatore", Variable.TRICKSTER_ENEMY_LIFE,
                Variable.TRICKSTER_ENEMY_ATTACK, 0, EnemyRarity.RARE);
        this.worldX = worldX;
        this.worldY = worldY;
        behaviorRandom = new Random(behaviorSeed);
        speed = Variable.TRICKSTER_ENEMY_SPEED;
        solidArea = new Rectangle(0, 0,
                Variable.TRICKSTER_ENEMY_SIZE, Variable.TRICKSTER_ENEMY_SIZE);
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
        if (repositionCounter > 0) {
            direction = repositionDirection;
            if (!tryMove()) repositionDirection = opposite(repositionDirection);
            repositionCounter--;
        } else {
            maintainDistance();
        }

        if (++shotCounter >= Math.max(1, Variable.TRICKSTER_SHOT_INTERVAL_FRAMES)) {
            fireSplittingProjectile();
            chooseRepositionDirection();
            repositionCounter = Variable.TRICKSTER_REPOSITION_FRAMES;
            shotCounter = 0;
        }
        updateTemporaryStates();
    }

    private void maintainDistance() {
        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        double distance = Math.hypot(deltaX, deltaY);
        if (Math.abs(distance - Variable.TRICKSTER_PREFERRED_DISTANCE) < 30) {
            checkStandingContact();
            return;
        }
        boolean toward = distance > Variable.TRICKSTER_PREFERRED_DISTANCE;
        if (!toward) {
            deltaX = -deltaX;
            deltaY = -deltaY;
        }
        direction = Math.abs(deltaX) > Math.abs(deltaY)
                ? (deltaX < 0 ? Direction.LEFT : Direction.RIGHT)
                : (deltaY < 0 ? Direction.UP : Direction.DOWN);
        tryMove();
    }

    private void fireSplittingProjectile() {
        int centerX = worldX + solidArea.width / 2;
        int centerY = worldY + solidArea.height / 2;
        double deltaX = gp.player.worldX + gp.player.solidArea.width / 2.0 - centerX;
        double deltaY = gp.player.worldY + gp.player.solidArea.height / 2.0 - centerY;
        gp.entityManager.addProjectile(
                new SplittingProjectile(gp, centerX, centerY, deltaX, deltaY));
    }

    private void chooseRepositionDirection() {
        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        boolean clockwise = behaviorRandom.nextBoolean();
        int sideX = clockwise ? -deltaY : deltaY;
        int sideY = clockwise ? deltaX : -deltaX;
        repositionDirection = Math.abs(sideX) > Math.abs(sideY)
                ? (sideX < 0 ? Direction.LEFT : Direction.RIGHT)
                : (sideY < 0 ? Direction.UP : Direction.DOWN);
    }

    private Direction opposite(Direction value) {
        return switch (value) {
            case UP -> Direction.DOWN;
            case DOWN -> Direction.UP;
            case LEFT -> Direction.RIGHT;
            case RIGHT -> Direction.LEFT;
        };
    }

    @Override
    public void draw(Graphics2D g2) {
        if (dying) dyingAnimation(g2);
        int size = Variable.TRICKSTER_ENEMY_SIZE;
        int centerX = worldX + size / 2;
        int centerY = worldY + size / 2;
        int warningStart = Variable.TRICKSTER_SHOT_INTERVAL_FRAMES
                - Variable.TRICKSTER_TELEGRAPH_FRAMES;
        if (shotCounter >= warningStart) {
            g2.setColor(new Color(205, 105, 235, 145));
            g2.drawOval(worldX - 6, worldY - 6, size + 12, size + 12);
        }
        Polygon body = new Polygon(
                new int[] { centerX, worldX + size, centerX, worldX },
                new int[] { worldY, centerY, worldY + size, centerY }, 4);
        g2.setColor(isHitFlashing() ? Color.WHITE : new Color(130, 55, 165));
        g2.fillPolygon(body);
        g2.setColor(new Color(245, 190, 255));
        g2.drawPolygon(body);
        g2.fillOval(centerX - 3, centerY - 3, 6, 6);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }
}
