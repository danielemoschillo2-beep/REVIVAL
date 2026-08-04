package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.IOException;

import javax.imageio.ImageIO;

import VRM.main.GamePanel;
import VRM.main.UtilityTool;

public class Entity {

    protected GamePanel gp;
    public int worldX, worldY;
    public int speed;

    public BufferedImage up1, up2, down1, down2, left1, left2, right1, right2;
    public String direzione = "Giu";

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

    int dyingCounter = 0;

    public boolean attacking = false;

    public String dialogues[] = new String[20];
    public int dialogueIndex = 0;

    public BufferedImage image, image2, image3;
    public String name;
    public boolean collision = false;

    public int type; // 0=player 1=npc 2=mostri

    // Stati del personaggio
    public int maxLife;
    public int life;
    public int dexterity;
    public int attack;
    public int defense;
    public int exp;
    public int nextLevelExp;
    public int coin;
    public int level;
    public int strength;
    public Entity currentWeapon;
    public Entity currentShield;

    // Oggetti Panics
    public int attackValue;
    public int defenseValue;
    public String description = "";

    public Entity(GamePanel gp) {
        this.gp = gp;
    }

    public void setAction() {
        // da implementare
    }

    public void damageReaction() {

    }

    public void speak() {

        if (dialogues[dialogueIndex] == null) {
            dialogueIndex = 0;
        }
        gp.ui.currentDialogue = dialogues[dialogueIndex];
        dialogueIndex++;

        switch (gp.player.direzione) {
            case "Su":
                direzione = "Giu";
                break;
            case "Giu":
                direzione = "Su";
                break;
            case "Sinistra":
                direzione = "Destra";
                break;
            case "Destra":
                direzione = "Sinistra";
                break;
        }

    }

    public void update() {

        setAction();

        collisionOn = false;
        gp.cChecker.checkTile(this);
        gp.cChecker.checkObject(this, false);
        gp.cChecker.checkEntity(this, gp.npc);
        gp.cChecker.checkEntity(this, gp.monster);
        boolean contactPlayer = gp.cChecker.checkPlayer(this);

        if (this.type == 2 && contactPlayer == true) {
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

            switch (direzione) {
                case "Su":
                    worldY -= speed;
                    break;
                case "Giu":
                    worldY += speed;
                    break;
                case "Sinistra":
                    worldX -= speed;
                    break;
                case "Destra":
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

    public void draw(Graphics2D g2) {

        BufferedImage image = null;

        int screenX = worldX - gp.player.worldX + gp.player.screenX;
        int screenY = worldY - gp.player.worldY + gp.player.screenY;

        if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                worldY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                worldY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

            switch (direzione) {
                case "Giu":
                    if (spriteNum == 1) {
                        image = down1;
                    }
                    if (spriteNum == 2) {
                        image = down2;
                    }
                    break;
                case "Su":
                    if (spriteNum == 1) {
                        image = up1;
                    }
                    if (spriteNum == 2) {
                        image = up2;
                    }
                    break;
                case "Sinistra":
                    if (spriteNum == 1) {
                        image = left1;
                    }
                    if (spriteNum == 2) {
                        image = left2;
                    }
                    break;
                case "Destra":
                    if (spriteNum == 1) {
                        image = right1;
                    }
                    if (spriteNum == 2) {
                        image = right2;
                    }
                    break;
            }

            // Barra della vita dei mostri
            if (type == 2 && hpBarOn == true) {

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

        UtilityTool uTool = new UtilityTool();
        BufferedImage image = null;

        try {

            System.out.println(imagePath + ".png");
            image = ImageIO.read(getClass().getResourceAsStream(imagePath + ".png"));
            image = uTool.scaleImage(image, width, height);

        } catch (IOException e) {
            e.printStackTrace();
        }
        return image;
    }
}
