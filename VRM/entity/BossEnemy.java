package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.entity.EntityEnums.ProjectileAppearance;
import VRM.main.GamePanel;

/** Boss con comportamento e schemi di attacco differenziati per piano. */
public final class BossEnemy extends Enemy {

    private final int floorNumber;
    private final EnemySprite bodyTexture;
    private final FinalBossSprite finalBossTexture;
    private final BufferedImage floor1MaskTexture;
    private int shotCounter;
    private int attackSequence;
    private int movementCounter;
    private int dashCounter;
    private int dashCooldown;
    private boolean strafeClockwise = true;
    private boolean finalPhase;
    private int visualAnimationFrame;

    public BossEnemy(GamePanel gp, int worldX, int worldY, int floorNumber) {
        super(gp, "Custode del piano " + floorNumber,
                lifeForFloor(floorNumber),
                Variable.BOSS_ATTACK, 0, EnemyRarity.BOSS);
        this.worldX = worldX;
        this.worldY = worldY;
        this.floorNumber = floorNumber;
        bodyTexture = floorNumber == 2
                ? new EnemySprite(gp, "boss", Variable.BOSS_SIZE, floorNumber) : null;
        finalBossTexture = floorNumber == 3
                ? new FinalBossSprite(gp, Variable.BOSS_SIZE, worldX, worldY) : null;
        speed = speedForFloor(floorNumber);
        direction = floorNumber == 2 ? Direction.RIGHT : Direction.DOWN;
        solidArea = new Rectangle(0, 0, Variable.BOSS_SIZE, Variable.BOSS_SIZE);
        floor1MaskTexture = floorNumber == 1
                ? gp.resourceLoader.loadImage(
                        Constants.FLOOR1_BOSS_MASK_TEXTURE,
                        Variable.BOSS_SIZE,
                        Variable.BOSS_SIZE)
                : null;
    }

    public void update() {
        visualAnimationFrame++;
        if (dying) {
            updateTemporaryStates();
            updateFinalBossAnimation();
            return;
        }

        updateFinalPhase();
        updateFloorMovement();
        if (++shotCounter >= getShotInterval()) {
            fireFloorAttack();
            shotCounter = 0;
        }
        updateTemporaryStates();
        updateFinalBossAnimation();
    }

    private void updateFinalBossAnimation() {
        if (finalBossTexture != null) {
            finalBossTexture.update(worldX, worldY,
                    EnemySprite.warningProgress(shotCounter, getShotInterval(), 16),
                    dashCounter > 0, dying);
        }
    }

    private void updateFloorMovement() {
        switch (floorNumber) {
            case 1 -> updateChaserMovement();
            case 2 -> updatePatrolMovement();
            default -> updateFinalBossMovement();
        }
    }

    private static int speedForFloor(int floorNumber) {
        return switch (floorNumber) {
            case 1 -> Variable.BOSS_FLOOR_1_SPEED;
            case 2 -> Variable.BOSS_FLOOR_2_SPEED;
            default -> Variable.BOSS_FLOOR_3_SPEED;
        };
    }

    private void updateChaserMovement() {
        int telegraphStart = Math.max(0,
                getShotInterval() - Variable.BOSS_AIMED_TELEGRAPH_FRAMES);
        boolean nextAttackIsAimed = attackSequence % 2 == 1;
        if (nextAttackIsAimed && shotCounter >= telegraphStart) {
            // Prima del colpo mirato il boss si ferma e rende leggibile l'attacco.
            return;
        }
        moveTowardPlayer();
    }

    private void moveTowardPlayer() {
        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        direction = cardinalDirection(deltaX, deltaY, true);
        tryMove();
    }

    private void updatePatrolMovement() {
        int pauseStart = Math.max(0, getShotInterval() - Variable.BOSS_PATROL_PAUSE_FRAMES);
        if (shotCounter >= pauseStart) {
            // Il guardiano si arresta prima di ogni raffica, rendendo leggibile l'attacco.
            return;
        }

        movementCounter++;
        if (movementCounter >= Math.max(1, Variable.BOSS_PATROL_DIRECTION_FRAMES)) {
            direction = rotateClockwise(direction);
            movementCounter = 0;
        }
        if (!tryMove()) {
            direction = rotateClockwise(direction);
            movementCounter = 0;
        }
    }

    private void updateFinalBossMovement() {
        if (dashCounter > 0) {
            speed = Variable.BOSS_FINAL_DASH_SPEED;
            tryMove();
            dashCounter--;
            if (dashCounter == 0) {
                speed = finalPhase
                        ? Variable.BOSS_FINAL_PHASE_SPEED
                        : Variable.BOSS_FLOOR_3_SPEED;
            }
            return;
        }

        int dashInterval = finalPhase
                ? Variable.BOSS_FINAL_PHASE_DASH_INTERVAL_FRAMES
                : Variable.BOSS_FINAL_DASH_INTERVAL_FRAMES;
        if (++dashCooldown >= Math.max(1, dashInterval)) {
            // Lo scatto prosegue lateralmente e non coincide con un inseguimento diretto.
            direction = perpendicularDirection(strafeClockwise);
            dashCounter = Math.max(1, Variable.BOSS_FINAL_DASH_DURATION_FRAMES);
            dashCooldown = 0;
            strafeClockwise = !strafeClockwise;
            return;
        }

        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        double distance = Math.hypot(deltaX, deltaY);
        int preferred = Math.max(0, Variable.BOSS_FINAL_PREFERRED_DISTANCE);
        int tolerance = Math.max(0, Variable.BOSS_FINAL_DISTANCE_TOLERANCE);

        if (distance > preferred + tolerance) {
            direction = cardinalDirection(deltaX, deltaY, true);
        } else if (distance < Math.max(0, preferred - tolerance)) {
            direction = cardinalDirection(deltaX, deltaY, false);
        } else {
            if (++movementCounter >= Math.max(1, Variable.BOSS_FINAL_STRAFE_CHANGE_FRAMES)) {
                strafeClockwise = !strafeClockwise;
                movementCounter = 0;
            }
            direction = perpendicularDirection(strafeClockwise);
        }

        if (!tryMove()) {
            strafeClockwise = !strafeClockwise;
        }
    }

    private Direction cardinalDirection(int deltaX, int deltaY, boolean towardPlayer) {
        if (!towardPlayer) {
            deltaX = -deltaX;
            deltaY = -deltaY;
        }
        if (Math.abs(deltaX) > Math.abs(deltaY)) {
            return deltaX < 0 ? Direction.LEFT : Direction.RIGHT;
        }
        return deltaY < 0 ? Direction.UP : Direction.DOWN;
    }

    private Direction perpendicularDirection(boolean clockwise) {
        int deltaX = gp.player.worldX - worldX;
        int deltaY = gp.player.worldY - worldY;
        int perpendicularX = clockwise ? -deltaY : deltaY;
        int perpendicularY = clockwise ? deltaX : -deltaX;
        return cardinalDirection(perpendicularX, perpendicularY, true);
    }

    private Direction rotateClockwise(Direction currentDirection) {
        return switch (currentDirection) {
            case UP -> Direction.RIGHT;
            case RIGHT -> Direction.DOWN;
            case DOWN -> Direction.LEFT;
            case LEFT -> Direction.UP;
        };
    }

    private static int lifeForFloor(int floorNumber) {
        return switch (floorNumber) {
            case 1 -> Variable.BOSS_FLOOR_1_LIFE;
            case 2 -> Variable.BOSS_FLOOR_2_LIFE;
            default -> Variable.BOSS_FLOOR_3_LIFE;
        };
    }

    private void updateFinalPhase() {
        // Il boss finale entra una sola volta nella seconda fase a meta vita.
        if (floorNumber >= 3 && !finalPhase && life <= maxLife / 2) {
            finalPhase = true;
            speed = Variable.BOSS_FINAL_PHASE_SPEED;
        }
    }

    private int getShotInterval() {
        int interval = switch (floorNumber) {
            case 1 -> Variable.BOSS_SHOT_INTERVAL_FRAMES;
            case 2 -> Variable.BOSS_FLOOR_2_SHOT_INTERVAL_FRAMES;
            default -> finalPhase
                    ? Variable.BOSS_FINAL_PHASE_SHOT_INTERVAL_FRAMES
                    : Variable.BOSS_FLOOR_3_SHOT_INTERVAL_FRAMES;
        };
        return Math.max(1, interval);
    }

    private void fireFloorAttack() {
        markVisualAttack();
        if (floorNumber == 1) {
            if (attackSequence++ % 2 == 0) {
                fireCardinalAttack();
            } else {
                fireAimedAttack();
            }
        } else if (floorNumber == 2) {
            switch (attackSequence++ % 3) {
                case 0 -> fireCardinalAttack();
                case 1 -> fireDiagonalAttack();
                default -> fireAimedSpreadAttack();
            }
            // Ogni raffica modifica il percorso di pattugliamento.
            direction = rotateClockwise(direction);
            movementCounter = 0;
        } else {
            // Nel terzo piano vengono alternati tre pattern riconoscibili.
            switch (attackSequence++ % 3) {
                case 0 -> fireCardinalAttack();
                case 1 -> fireDiagonalAttack();
                default -> fireEightDirectionAttack();
            }
        }
    }

    private void fireCardinalAttack() {
        fireProjectile(0, -1);
        fireProjectile(0, 1);
        fireProjectile(-1, 0);
        fireProjectile(1, 0);
    }

    private void fireDiagonalAttack() {
        fireProjectile(-1, -1);
        fireProjectile(1, -1);
        fireProjectile(-1, 1);
        fireProjectile(1, 1);
    }

    private void fireEightDirectionAttack() {
        fireCardinalAttack();
        fireDiagonalAttack();
    }

    private void fireAimedAttack() {
        double angle = angleToPlayer();
        fireProjectile(Math.cos(angle), Math.sin(angle));
    }

    private void fireAimedSpreadAttack() {
        double centerAngle = angleToPlayer();
        double spread = Math.toRadians(Variable.BOSS_AIMED_SPREAD_DEGREES);
        fireProjectile(Math.cos(centerAngle - spread), Math.sin(centerAngle - spread));
        fireProjectile(Math.cos(centerAngle), Math.sin(centerAngle));
        fireProjectile(Math.cos(centerAngle + spread), Math.sin(centerAngle + spread));
    }

    private double angleToPlayer() {
        double bossCenterX = worldX + solidArea.width / 2.0;
        double bossCenterY = worldY + solidArea.height / 2.0;
        double playerCenterX = gp.player.worldX + gp.player.solidArea.x
                + gp.player.solidArea.width / 2.0;
        double playerCenterY = gp.player.worldY + gp.player.solidArea.y
                + gp.player.solidArea.height / 2.0;
        return Math.atan2(playerCenterY - bossCenterY, playerCenterX - bossCenterX);
    }

    private void fireProjectile(double directionX, double directionY) {
        int projectileSize = floorNumber == 1
                ? Variable.BOSS_FLOOR_1_PROJECTILE_SIZE
                : Variable.BOSS_PROJECTILE_SIZE;
        ProjectileAppearance appearance = floorNumber == 1
                ? ProjectileAppearance.FLOOR_1_BOSS
                : ProjectileAppearance.DEFAULT;
        double length = Math.hypot(directionX, directionY);
        double unitX = length == 0 ? 1 : directionX / length;
        double unitY = length == 0 ? 0 : directionY / length;
        int muzzleDistance = floorNumber == 1
                ? Variable.BOSS_SIZE / 2 + projectileSize / 2 + 3
                : 0;
        int centerX = worldX + solidArea.width / 2
                + (int) Math.round(unitX * muzzleDistance);
        int centerY = worldY + solidArea.height / 2
                + (int) Math.round(unitY * muzzleDistance);
        gp.entityManager.addProjectile(new EnemyProjectile(
                gp, centerX, centerY, directionX, directionY,
                Variable.BOSS_PROJECTILE_DAMAGE,
                projectileSize,
                Variable.BOSS_PROJECTILE_SPEED,
                Variable.BOSS_PROJECTILE_RANGE,
                appearance));
    }

    @Override
    public boolean usesDamageInvulnerability() {
        // I colpi consecutivi devono sempre danneggiare il boss.
        return false;
    }

    public void draw(Graphics2D g2) {
        if (dying) {
            dyingAnimation(g2);
        } else if (invincible && invincibleCounter % 12 < 6) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45F));
        }

        int size = Variable.BOSS_SIZE;
        int warningStart = Math.max(0, getShotInterval() - 16);
        if (floorNumber == 1) {
            drawFloor1Mask(g2, size, warningStart);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
            return;
        }

        Color bodyColor = switch (floorNumber) {
            case 1 -> new Color(115, 58, 135);
            case 2 -> new Color(55, 105, 145);
            default -> new Color(145, 48, 65);
        };
        if (shotCounter >= warningStart) {
            int pulse = 7 + shotCounter % 8;
            g2.setColor(new Color(245, 175, 195, 135));
            g2.drawOval(worldX - pulse, worldY - pulse,
                    size + pulse * 2, size + pulse * 2);
        }
        if (finalBossTexture != null) {
            finalBossTexture.draw(g2, worldX, worldY, isHitFlashing());
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
            return;
        }
        if (bodyTexture != null) {
            float warning = EnemySprite.warningProgress(shotCounter,
                    getShotInterval(), Variable.BOSS_PATROL_PAUSE_FRAMES);
            EnemySprite.Motion motion = warning > 0F ? EnemySprite.Motion.WINDUP
                    : visuallyMoving() ? EnemySprite.Motion.MOVE : EnemySprite.Motion.IDLE;
            bodyTexture.draw(g2, worldX, worldY, isHitFlashing(), animationTicks(),
                    motion, warning, visualRecoilFrames(), direction, dying);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
            return;
        }
        g2.setColor(new Color(25, 20, 30));
        g2.fillOval(worldX - 3, worldY - 3, size + 6, size + 6);
        g2.setColor(isHitFlashing() ? Color.WHITE : bodyColor);
        g2.fillOval(worldX, worldY, size, size);
        g2.setColor(new Color(245, 220, 195));
        g2.fillOval(worldX + 17, worldY + 22, 10, 12);
        g2.fillOval(worldX + size - 27, worldY + 22, 10, 12);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }

    private void drawFloor1Mask(Graphics2D g2, int size, int warningStart) {
        float idleWave = (float) Math.sin(visualAnimationFrame * 0.075F);
        int floatOffset = Math.round(idleWave * Variable.BOSS_MASK_FLOAT_AMPLITUDE);
        int pulse = Math.round((float) Math.sin(visualAnimationFrame * 0.11F)
                * Variable.BOSS_MASK_PULSE);
        int drawSize = Math.max(1, size + pulse);
        int drawX = worldX - (drawSize - size) / 2;
        int drawY = worldY + floatOffset - (drawSize - size) / 2;

        // L'ombra resta a terra mentre la maschera fluttua sopra di essa.
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.28F));
        g2.setColor(new Color(20, 15, 25));
        g2.fillOval(worldX + size / 6, worldY + size - 10,
                size * 2 / 3, 15);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));

        if (shotCounter >= warningStart) {
            float warningProgress = (shotCounter - warningStart + 1F)
                    / Math.max(1F, getShotInterval() - warningStart);
            int warningRadius = 5 + Math.round(warningProgress * 9F);
            g2.setColor(new Color(235, 65, 45, 105));
            g2.drawOval(worldX - warningRadius, worldY - warningRadius,
                    size + warningRadius * 2, size + warningRadius * 2);
        }

        // La maschera guarda sempre il giocatore: ruota solo di pochi gradi in idle.
        double tilt = Math.toRadians(idleWave * Variable.BOSS_MASK_TILT_DEGREES);
        Graphics2D maskGraphics = (Graphics2D) g2.create();
        maskGraphics.rotate(tilt, worldX + size / 2D, worldY + size / 2D);
        maskGraphics.drawImage(floor1MaskTexture, drawX, drawY, drawSize, drawSize, null);
        maskGraphics.dispose();

        if (isHitFlashing()) {
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.30F));
            g2.setColor(Color.WHITE);
            g2.fillOval(drawX + 8, drawY + 6, drawSize - 16, drawSize - 12);
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
        }
    }
}
