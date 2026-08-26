package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.main.GamePanel;
import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;

public class Entity {

    protected GamePanel gp;
    public int worldX, worldY;
    public int speed;

    public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
    public Direction direction = Direction.DOWN;

    public BufferedImage attackUp1, attackUp2, attackDown1, attackDown2,
            attackLeft1, attackLeft2, attackRight1, attackRight2;

    public int spriteCounter = 0;
    public int spriteNum = 1;

    public Rectangle solidArea = new Rectangle(0, 0, 48, 48);
    public Rectangle attackArea = new Rectangle(0, 0, 0, 0);
    public int solidAreaDefaultX, solidAreaDefaultY;
    public boolean collisionOn = false;
    public int actionLockCounter = 0;

    public boolean alive = true;
    public boolean dying = false;

    boolean hpBarOn = false;
    int hpBarCounter = 0;

    public boolean invincible = false;
    public int invincibleCounter = 0;
    protected int hitFlashCounter;

    private boolean dropAnimationPlaying;
    private int dropAnimationCounter;
    private int dropStartOffsetX;
    private int dropStartOffsetY;

    int dyingCounter = 0;

    public boolean attacking = false;

    public String dialogues[] = new String[20];
    public int dialogueIndex = 0;

    public BufferedImage image, image2, image3;
    public String name;
    public boolean collision = false;

    public EntityType type = EntityType.OBJECT;

    // Stati del personaggio
    public int maxLife;
    public int life;
    public int dexterity;
    public int attack;
    public int defense;
    public int coin;

    public Entity(GamePanel gp) {
        this.gp = gp;
    }

    public void setAction() {
        // da implementare
    }

    public void damageReaction() {
        hitFlashCounter = 8;
    }

    protected final boolean isHitFlashing() {
        return hitFlashCounter > 0;
    }

    /** Indica se l'entita usa un breve intervallo di invulnerabilita dopo un colpo. */
    public boolean usesDamageInvulnerability() {
        return true;
    }

    public void speak() {

        if (dialogues[dialogueIndex] == null) {
            dialogueIndex = 0;
        }
        gp.ui.currentDialogue = dialogues[dialogueIndex];
        dialogueIndex++;

        switch (gp.player.direction) {
            case UP:
                direction = Direction.DOWN;
                break;
            case DOWN:
                direction = Direction.UP;
                break;
            case LEFT:
                direction = Direction.RIGHT;
                break;
            case RIGHT:
                direction = Direction.LEFT;
                break;
        }

    }

    public void update() {

        setAction();

        collisionOn = false;
        gp.cChecker.checkTile(this);
        gp.cChecker.checkObject(this, false);
        gp.cChecker.checkEntity(this, gp.entityManager.getNpcs());
        gp.cChecker.checkEntity(this, gp.entityManager.getMonsters());
        boolean contactPlayer = gp.cChecker.checkPlayer(this);

        if (type == EntityType.MONSTER && contactPlayer == true) {
            if (gp.player.invincible == false) {
                int damage = attack - gp.player.defense;
                if (damage < 0) {
                    damage = 0;
                }
                gp.player.life -= damage;
                gp.player.invincible = true;
            }
        }

        if (collisionOn == false) {

            switch (direction) {
                case UP:
                    worldY -= speed;
                    break;
                case DOWN:
                    worldY += speed;
                    break;
                case LEFT:
                    worldX -= speed;
                    break;
                case RIGHT:
                    worldX += speed;
                    break;
            }
        }

        if (invincible == true) {
            invincibleCounter++;
            if (invincibleCounter > 38) {
                invincible = false;
                invincibleCounter = 0;
            }
        }
    }

    /** Fa partire il bottino dal centro del nemico e lo accompagna al punto finale. */
    public final void startDropAnimation(int sourceX, int sourceY) {
        dropAnimationPlaying = true;
        dropAnimationCounter = 0;
        dropStartOffsetX = sourceX - worldX;
        dropStartOffsetY = sourceY - worldY;
    }

    protected final void updateDropAnimation() {
        if (!dropAnimationPlaying) {
            return;
        }
        dropAnimationCounter++;
        int totalFrames = Math.max(1, Variable.DROP_ANIMATION_FRAMES)
                + Math.max(0, Variable.DROP_BOUNCE_FRAMES);
        if (dropAnimationCounter >= totalFrames) {
            dropAnimationPlaying = false;
            dropAnimationCounter = 0;
        }
    }

    public final boolean isDropAnimationPlaying() {
        return dropAnimationPlaying;
    }

    protected final int getDropDrawX() {
        float progress = mainDropProgress();
        return worldX + Math.round(dropStartOffsetX * (1F - progress));
    }

    protected final int getDropDrawY() {
        int mainFrames = Math.max(1, Variable.DROP_ANIMATION_FRAMES);
        if (dropAnimationCounter <= mainFrames) {
            float progress = mainDropProgress();
            int travelOffset = Math.round(dropStartOffsetY * (1F - progress));
            int arcOffset = Math.round(-4F * Variable.DROP_ANIMATION_HEIGHT
                    * progress * (1F - progress));
            return worldY + travelOffset + arcOffset;
        }

        // Dopo il primo contatto con il terreno viene eseguito un rimbalzo minore.
        int bounceFrames = Math.max(1, Variable.DROP_BOUNCE_FRAMES);
        float bounceProgress = Math.min(1F,
                (dropAnimationCounter - mainFrames) / (float) bounceFrames);
        int bounceOffset = Math.round(-4F * Variable.DROP_BOUNCE_HEIGHT
                * bounceProgress * (1F - bounceProgress));
        return worldY + bounceOffset;
    }

    private float mainDropProgress() {
        if (!dropAnimationPlaying) {
            return 1F;
        }
        return Math.min(1F, dropAnimationCounter
                / (float) Math.max(1, Variable.DROP_ANIMATION_FRAMES));
    }

    public void draw(Graphics2D g2) {

        BufferedImage image = null;

        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

            switch (direction) {
                case DOWN:
                    if (spriteNum == 1) {
                        image = down1;
                    }
                    if (spriteNum == 2) {
                        image = down2;
                    }
                    break;
                case UP:
                    if (spriteNum == 1) {
                        image = up1;
                    }
                    if (spriteNum == 2) {
                        image = up2;
                    }
                    break;
                case LEFT:
                    if (spriteNum == 1) {
                        image = left1;
                    }
                    if (spriteNum == 2) {
                        image = left2;
                    }
                    break;
                case RIGHT:
                    if (spriteNum == 1) {
                        image = right1;
                    }
                    if (spriteNum == 2) {
                        image = right2;
                    }
                    break;
            }

            // Barra della vita dei mostri
            if (type == EntityType.MONSTER && hpBarOn == true) {

                double oneScale = (double) gp.tileSize / maxLife;
                double hpBarValue = oneScale * life;

                g2.setColor(new Color(35, 35, 35));
                g2.fillRect(screenX - 1, screenY - 16, gp.tileSize + 2, 8);

                g2.setColor(new Color(255, 0, 30));
                g2.fillRect(screenX, screenY - 15, (int) hpBarValue, 6);

                hpBarCounter++;

                if (hpBarCounter > 600) {
                    hpBarCounter = 0;
                    hpBarOn = false;
                }
            }

            spriteCounter++;

            if (spriteCounter > 12) {

                if (spriteNum == 1) {
                    spriteNum = 2;
                } else if (spriteNum == 2) {
                    spriteNum = 1;
                }

                spriteCounter = 0;
            }

            if (invincible == true) {
                hpBarOn = true;
                hpBarCounter = 0;
                if (invincibleCounter % 20 < 10) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.4f));
                } else {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
                }
            }
            if (dying == true) {

                dyingAnimation(g2);

            }

            g2.drawImage(image, screenX, screenY, null);

            // reset AlphaComposite
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }

    }

    public void dyingAnimation(Graphics2D g2) {

        dyingCounter++;

        // Lampeggio tra visibile e quasi trasparente
        if (dyingCounter % 10 < 5) {

            g2.setComposite(
                    AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER,
                            0.15f));

        } else {

            g2.setComposite(
                    AlphaComposite.getInstance(
                            AlphaComposite.SRC_OVER,
                            1f));
        }

        // Dopo circa 1 secondo il mostro viene eliminato
        if (dyingCounter > 60) {

            dying = false;
            alive = false;
            dyingCounter = 0;
        }
    }

    public BufferedImage setup(String imagePath, int width, int height) {

        return gp.resourceLoader.loadImage(imagePath + ".png", width, height);
    }
}
