package VRM.entity;

import java.awt.AlphaComposite;
//import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
//import java.io.File;
import java.util.ArrayList;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;
import VRM.main.KeyHandler;
import VRM.oggetti.OBJ_Key;
import VRM.oggetti.OBJ_Shield_Wood;
import VRM.oggetti.OBJ_Sword_Normal;

public class Player extends Entity {

    KeyHandler keyHandler;

    public final int screenX;
    public final int screenY;
    int standCounter = 0;
    public boolean attackCanceled = false;
    public ArrayList<Entity> inventory = new ArrayList<>();
    public final int maxInventorySize = Constants.INVENTORY_CAPACITY;
    private float projectileDamage;
    private float projectileSpeed;
    private float projectileRange;
    private float fireRate;
    private int projectileSize;
    private int shotCooldown;

    public Player(GamePanel gp, KeyHandler keyHandler) {

        super(gp);
        this.keyHandler = keyHandler;
        type = EntityType.PLAYER;

        screenX = gp.logicalWidth / 2 - (gp.tileSize / 2);
        screenY = gp.logicalHeight / 2 - (gp.tileSize / 2);

        solidArea = new Rectangle();
        solidArea.x = Constants.PLAYER_COLLISION_X;
        solidArea.y = Constants.PLAYER_COLLISION_Y;
        solidAreaDefaultX = solidArea.x;
        solidAreaDefaultY = solidArea.y;
        solidArea.width = Constants.PLAYER_COLLISION_WIDTH;
        solidArea.height = Constants.PLAYER_COLLISION_HEIGHT;

        attackArea.width = Constants.PLAYER_ATTACK_AREA_SIZE;
        attackArea.height = Constants.PLAYER_ATTACK_AREA_SIZE;

        setDefaultValues();
        getPlayerImage();
        getPlayerAttackImage();
        setItems();
    }

    public void setDefaultValues() {

        worldX = gp.logicalWidth / 2 - gp.tileSize / 2;
        worldY = gp.logicalHeight / 2 - gp.tileSize / 2;
        speed = Variable.PLAYER_START_SPEED;
        direction = Direction.DOWN;

        // Stato del player
        maxLife = Variable.PLAYER_MAX_LIFE;
        life = maxLife;
        strength = Variable.PLAYER_STRENGTH; // più sei forte più danno fai
        dexterity = Variable.PLAYER_DEXTERITY; // più alto meno difesa
        coin = Variable.PLAYER_START_COINS;
        currentWeapon = new OBJ_Sword_Normal(gp);
        currentShield = new OBJ_Shield_Wood(gp);
        attack = getAttack();
        defense = getDefence();
        projectileDamage = Variable.PLAYER_DAMAGE;
        projectileSpeed = Variable.PLAYER_FIRE_SPEED;
        projectileRange = Variable.PLAYER_RANGE;
        fireRate = Variable.PLAYER_FIRE_RATE;
        projectileSize = Math.round(Variable.PROJECTILE_SIZE);
    }

    public void setItems() {

        inventory.add(currentWeapon);
        inventory.add(currentShield);
        inventory.add(new OBJ_Key(gp));
        inventory.add(new OBJ_Key(gp));

    }

    public int getAttack() {
        return attack = strength * currentWeapon.attackValue;
    }

    public int getDefence() {
        return defense = dexterity * currentShield.defenseValue;
    }

    public void getPlayerImage() {

        up1 = setup("/VRM/res/player/boy_up_1", gp.tileSize, gp.tileSize);
        up2 = setup("/VRM/res/player/boy_up_2", gp.tileSize, gp.tileSize);
        down1 = setup("/VRM/res/player/boy_down_1", gp.tileSize, gp.tileSize);
        down2 = setup("/VRM/res/player/boy_down_2", gp.tileSize, gp.tileSize);
        left1 = setup("/VRM/res/player/boy_left_1", gp.tileSize, gp.tileSize);
        left2 = setup("/VRM/res/player/boy_left_2", gp.tileSize, gp.tileSize);
        right1 = setup("/VRM/res/player/boy_right_1", gp.tileSize, gp.tileSize);
        right2 = setup("/VRM/res/player/boy_right_2", gp.tileSize, gp.tileSize);

    }

    public void getPlayerAttackImage() {

        attackUp1 = setup("/VRM/res/player/boy_attack_up_1", gp.tileSize, gp.tileSize * 2);
        attackUp2 = setup("/VRM/res/player/boy_attack_up_2", gp.tileSize, gp.tileSize * 2);
        attackDown1 = setup("/VRM/res/player/boy_attack_down_1", gp.tileSize, gp.tileSize * 2);
        attackDown2 = setup("/VRM/res/player/boy_attack_down_2", gp.tileSize, gp.tileSize * 2);
        attackLeft1 = setup("/VRM/res/player/boy_attack_left_1", gp.tileSize * 2, gp.tileSize);
        attackLeft2 = setup("/VRM/res/player/boy_attack_left_2", gp.tileSize * 2, gp.tileSize);
        attackRight1 = setup("/VRM/res/player/boy_attack_right_1", gp.tileSize * 2, gp.tileSize);
        attackRight2 = setup("/VRM/res/player/boy_attack_right_2", gp.tileSize * 2, gp.tileSize);
    }

    public void update() {

        updateShooting();

        if (attacking == true) {

            attacking();
            return;

        }

        if (keyHandler.moveUp == true || keyHandler.moveRight == true ||
                keyHandler.moveDown == true || keyHandler.moveLeft == true || keyHandler.enterPressed == true) {

            if (keyHandler.moveUp == true) {
                direction = Direction.UP;

            } else if (keyHandler.moveDown == true) {
                direction = Direction.DOWN;

            } else if (keyHandler.moveRight == true) {
                direction = Direction.RIGHT;

            } else if (keyHandler.moveLeft == true) {
                direction = Direction.LEFT;

            }
            // Collisione con la geometria della stanza corrente
            collisionOn = false;
            gp.cChecker.checkRoom(this, gp.getCurrentRoom());

            // se la collsione è false il giocatore non deve potersi muovere
            if (collisionOn == false && keyHandler.enterPressed == false) {
                switch (direction) {
                    case UP:
                        worldY -= speed;
                        break;
                    case DOWN:
                        worldY += speed;
                        break;
                    case RIGHT:
                        worldX += speed;
                        break;
                    case LEFT:
                        worldX -= speed;
                        break;
                }

            }

            if (keyHandler.enterPressed == true && attackCanceled == false) {
                gp.playSE(7);
                attacking = true;
                spriteCounter = 0;
            }

            attackCanceled = false;
            gp.keyHandler.enterPressed = false;

            spriteCounter++;
            if (spriteCounter > 13) { // fa cambiare l'immagine
                if (spriteNum == 1) {
                    spriteNum = 2;
                } else if (spriteNum == 2) {
                    spriteNum = 1;
                }
                spriteCounter = 0;
            }

        } else {
            standCounter++;

            if (standCounter == 20) {
                spriteNum = 1;
                standCounter = 0;
            }
        }

        // fuori dallo stato dei testi
        if (invincible == true) {
            invincibleCounter++;
            if (invincibleCounter > 60) {
                invincible = false;
                invincibleCounter = 0;
            }
        }

    }

    private void updateShooting() {
        if (shotCooldown > 0) {
            shotCooldown--;
        }

        Direction shotDirection = keyHandler.getShootDirection();
        if (shotDirection == null || shotCooldown > 0) {
            return;
        }

        Projectile projectile = new Projectile(
                gp, this, shotDirection,
                Math.max(1, Math.round(projectileDamage)),
                Math.max(1, projectileSize),
                Math.max(1F, projectileSpeed),
                Math.max(1F, projectileRange));
        gp.entityManager.addProjectile(projectile);
        shotCooldown = Math.max(1,
                Math.round(Variable.TARGET_FPS / Math.max(0.1F, fireRate)));
    }

    // Gli oggetti potranno modificare queste statistiche senza conoscere Projectile.
    public void addProjectileDamage(float amount) {
        projectileDamage = Math.max(0F, projectileDamage + amount);
    }

    public void addProjectileSpeed(float amount) {
        projectileSpeed = Math.max(1F, projectileSpeed + amount);
    }

    public void addProjectileRange(float amount) {
        projectileRange = Math.max(1F, projectileRange + amount);
    }

    public void addFireRate(float amount) {
        fireRate = Math.max(0.1F, fireRate + amount);
    }

    public void addProjectileSize(int amount) {
        projectileSize = Math.max(1, projectileSize + amount);
    }

    public void attacking() {

        spriteCounter++;

        if (spriteCounter <= 5) {
            spriteNum = 1;
        }
        if (spriteCounter > 5 && spriteCounter <= 25) {
            spriteNum = 2;

            int currentWorldX = worldX;
            int currentWorldY = worldY;
            int solidAreaWidth = solidArea.width;
            int solidAreaHeight = solidArea.height;

            switch (direction) {
                case UP:
                    worldY -= attackArea.height;
                    break;
                case DOWN:
                    worldY += attackArea.height;
                    break;
                case LEFT:
                    worldX -= attackArea.width;
                    break;
                case RIGHT:
                    worldX += attackArea.width;
                    break;
            }
            // area solida dell'attacco
            solidArea.width = attackArea.width;
            solidArea.height = attackArea.height;
            // check della collisione dell'attacco
            Entity monster = gp.cChecker.checkEntity(this, gp.entityManager.getMonsters());
            damageMonster(monster);

            worldX = currentWorldX;
            worldY = currentWorldY;
            solidArea.width = solidAreaWidth;
            solidArea.height = solidAreaHeight;

        }
        if (spriteCounter > 25) {
            spriteNum = 1;
            spriteCounter = 0;
            attacking = false;
        }
    }

    public void pickUpObject(Entity object) {
        if (object != null) {

        }
    }

    public void interactNPC(Entity npc) {

        if (gp.keyHandler.enterPressed == true) {

            if (npc != null) {
                attackCanceled = true;
                gp.gameState = gp.dialogueState;
                npc.speak();

            }
        }
    }

    public void contactMonster(Entity monster) {

        if (monster != null) {

            if (invincible == false) {
                gp.playSE(5);
                int damage = monster.attack - defense;
                if (damage < 0) {
                    damage = 0;
                }
                life -= damage;
                invincible = true;
            }
        }
    }

    public void damageMonster(Entity monster) {

        damageMonster(monster, attack);
    }

    public void damageMonster(Entity monster, int damageValue) {

        if (monster != null) {

            if (monster.invincible == false) {

                gp.playSE(6);

                int damage = damageValue - monster.defense;
                if (damage < 0) {
                    damage = 0;
                }
                monster.life -= damage;
                gp.ui.addMessage(damage + " di danno!");
                monster.invincible = true;
                monster.damageReaction();

                if (monster.life <= 0) {
                    monster.dying = true;
                    gp.ui.addMessage("Kill the " + monster.name + "!");
                }
            }
        }

    }

    public void draw(Graphics2D g2) {

        // g2.setColor(Color.WHITE);

        // g2.fillRect(x, y, gp.tileSize, gp.tileSize);

        BufferedImage image = null;

        int tempScreenX = worldX;
        int tempScreenY = worldY;

        switch (direction) {
            case UP:
                if (attacking == false) {
                    if (spriteNum == 1) {
                        image = up1;
                    }
                    if (spriteNum == 2) {
                        image = up2;
                    }
                }
                if (attacking == true) {
                    tempScreenY = worldY - gp.tileSize;
                    if (spriteNum == 1) {
                        image = attackUp1;
                    }
                    if (spriteNum == 2) {
                        image = attackUp2;
                    }
                }
                break;
            case DOWN:
                if (attacking == false) {
                    if (spriteNum == 1) {
                        image = down1;
                    }
                    if (spriteNum == 2) {
                        image = down2;
                    }
                }
                if (attacking == true) {
                    if (spriteNum == 1) {
                        image = attackDown1;
                    }
                    if (spriteNum == 2) {
                        image = attackDown2;
                    }
                }
                break;
            case RIGHT:
                if (attacking == false) {
                    if (spriteNum == 1) {
                        image = right1;
                    }
                    if (spriteNum == 2) {
                        image = right2;
                    }
                }
                if (attacking == true) {
                    if (spriteNum == 1) {
                        image = attackRight1;
                    }
                    if (spriteNum == 2) {
                        image = attackRight2;
                    }
                }
                break;
            case LEFT:
                if (attacking == false) {
                    if (spriteNum == 1) {
                        image = left1;
                    }
                    if (spriteNum == 2) {
                        image = left2;
                    }
                }
                if (attacking == true) {
                    tempScreenX = worldX - gp.tileSize;
                    if (spriteNum == 1) {
                        image = attackLeft1;
                    }
                    if (spriteNum == 2) {
                        image = attackLeft2;
                    }
                }
                break;
        }

        if (invincible == true) {
            if (invincibleCounter % 20 < 10) {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.3f));
            } else {
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
            }
        }

        g2.drawImage(image, tempScreenX, tempScreenY, null);

        // reset AlphaComposite
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

    }
}
