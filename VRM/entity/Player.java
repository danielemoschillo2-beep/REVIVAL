package VRM.entity;

import java.awt.AlphaComposite;
//import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;
import VRM.main.KeyHandler;
import VRM.item.Item;
import VRM.item.CoinPickup;
import VRM.item.HealthPickup;
import VRM.item.ShopOffer;
import VRM.item.ShopOffer.PurchaseResult;

public class Player extends Entity {

    KeyHandler keyHandler;

    public final int screenX;
    public final int screenY;
    int standCounter = 0;
    public boolean attackCanceled = false;
    private final List<Item> collectedItems = new ArrayList<>();
    private final Map<String, Integer> itemStacks = new LinkedHashMap<>();
    public final int maxInventorySize = Constants.INVENTORY_CAPACITY;
    private float projectileDamage;
    private float projectileSpeed;
    private float projectileRange;
    private float fireRate;
    private int projectileSize;
    private int shotCooldown;
    private final Random itemEffectRandom;
    private int projectileBounces;
    private int coinDropChanceBonus;
    private boolean coincidenceEnabled;
    private boolean frictionEnabled;
    private boolean reserveEnabled;
    private long reserveConsumedRoom = Long.MIN_VALUE;
    private double preciseWorldX;
    private double preciseWorldY;
    private BufferedImage upWalk2;
    private BufferedImage downWalk2;

    public Player(GamePanel gp, KeyHandler keyHandler) {

        super(gp);
        this.keyHandler = keyHandler;
        itemEffectRandom = new Random(Variable.SEED ^ 0xA24BAED4963EE407L);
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
    }

    public void setDefaultValues() {

        worldX = gp.logicalWidth / 2 - gp.tileSize / 2;
        worldY = gp.logicalHeight / 2 - gp.tileSize / 2;
        preciseWorldX = worldX;
        preciseWorldY = worldY;
        speed = Variable.PLAYER_START_SPEED;
        direction = Direction.DOWN;

        // Stato del player
        maxLife = Variable.PLAYER_MAX_LIFE;
        life = maxLife;
        coin = Variable.PLAYER_START_COINS;
        attack = 1; // Valore mantenuto soltanto per l'attacco ravvicinato provvisorio.
        defense = 0;
        projectileDamage = Variable.PLAYER_DAMAGE;
        projectileSpeed = Variable.PLAYER_FIRE_SPEED;
        projectileRange = Variable.PLAYER_RANGE;
        fireRate = Variable.PLAYER_FIRE_RATE;
        projectileSize = Math.round(Variable.PROJECTILE_SIZE);
    }

    public void getPlayerImage() {
        String basePath = "/VRM/res/player/revival/";
        up1 = setup(basePath + "player_up_idle", gp.tileSize, gp.tileSize);
        up2 = setup(basePath + "player_up_walk_1", gp.tileSize, gp.tileSize);
        upWalk2 = setup(basePath + "player_up_walk_2", gp.tileSize, gp.tileSize);
        down1 = setup(basePath + "player_down_idle", gp.tileSize, gp.tileSize);
        down2 = setup(basePath + "player_down_walk_1", gp.tileSize, gp.tileSize);
        downWalk2 = setup(basePath + "player_down_walk_2", gp.tileSize, gp.tileSize);
        left1 = setup(basePath + "player_left_idle", gp.tileSize, gp.tileSize);
        left2 = setup(basePath + "player_left_walk_1", gp.tileSize, gp.tileSize);
        right1 = setup(basePath + "player_right_idle", gp.tileSize, gp.tileSize);
        right2 = setup(basePath + "player_right_walk_1", gp.tileSize, gp.tileSize);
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

        boolean moving = updateMovement();
        collectRewardCoinIfPresent();
        collectFloorCoins();
        if (keyHandler.enterPressed
                && (interactWithDrop() || interactWithFloorExit() || interactWithShop())) {
            keyHandler.enterPressed = false;
        }
        if (moving || keyHandler.enterPressed) {

            if (keyHandler.enterPressed == true && attackCanceled == false) {
                gp.playSE(7);
                attacking = true;
                spriteCounter = 0;
                spriteNum = 1;
            }

            attackCanceled = false;
            gp.keyHandler.enterPressed = false;

            spriteCounter++;
            if (spriteCounter >= Math.max(1, Variable.PLAYER_WALK_FRAME_DELAY)) {
                // Sequenza: fermo, primo passo, fermo, secondo passo.
                spriteNum = spriteNum >= 4 ? 1 : spriteNum + 1;
                spriteCounter = 0;
            }

        } else {
            spriteNum = 1;
            spriteCounter = 0;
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

    private boolean updateMovement() {
        int inputX = (keyHandler.moveRight ? 1 : 0) - (keyHandler.moveLeft ? 1 : 0);
        int inputY = (keyHandler.moveDown ? 1 : 0) - (keyHandler.moveUp ? 1 : 0);
        if (inputX == 0 && inputY == 0) {
            return false;
        }

        updateAnimationDirection(inputX, inputY);
        double length = Math.sqrt(inputX * inputX + inputY * inputY);
        double movementX = speed * inputX / length;
        double movementY = speed * inputY / length;

        // Gli assi separati permettono di scorrere lungo una parete in diagonale.
        moveOnXAxis(movementX);
        moveOnYAxis(movementY);
        return true;
    }

    private void updateAnimationDirection(int inputX, int inputY) {
        // Le texture attuali hanno quattro direzioni: in diagonale prevale quella verticale.
        if (inputY < 0) {
            direction = Direction.UP;
        } else if (inputY > 0) {
            direction = Direction.DOWN;
        } else if (inputX < 0) {
            direction = Direction.LEFT;
        } else if (inputX > 0) {
            direction = Direction.RIGHT;
        }
    }

    private void moveOnXAxis(double movement) {
        double nextPreciseX = preciseWorldX + movement;
        int nextWorldX = (int) Math.round(nextPreciseX);
        int deltaX = nextWorldX - worldX;

        if (!gp.cChecker.isRoomMovementBlocked(this, gp.getCurrentRoom(), deltaX, 0)) {
            preciseWorldX = nextPreciseX;
            worldX = nextWorldX;
        } else {
            preciseWorldX = worldX;
        }
    }

    private void moveOnYAxis(double movement) {
        double nextPreciseY = preciseWorldY + movement;
        int nextWorldY = (int) Math.round(nextPreciseY);
        int deltaY = nextWorldY - worldY;

        if (!gp.cChecker.isRoomMovementBlocked(this, gp.getCurrentRoom(), 0, deltaY)) {
            preciseWorldY = nextPreciseY;
            worldY = nextWorldY;
        } else {
            preciseWorldY = worldY;
        }
    }

    public void setWorldPosition(int worldX, int worldY) {
        this.worldX = worldX;
        this.worldY = worldY;
        preciseWorldX = worldX;
        preciseWorldY = worldY;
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
        if (coincidenceEnabled
                && itemEffectRandom.nextInt(100) < Variable.COINCIDENZA_SECOND_SHOT_CHANCE) {
            gp.entityManager.addProjectile(new Projectile(
                    gp, this, shotDirection,
                    Math.max(1, Math.round(projectileDamage)),
                    Math.max(1, projectileSize),
                    Math.max(1F, projectileSpeed),
                    Math.max(1F, projectileRange), gp.tileSize / 3));
        }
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

    public void addMovementSpeed(int amount) {
        speed = Math.max(1, speed + amount);
    }

    public void addMaxLife(int amount, boolean healAddedLife) {
        int increase = Math.max(0, amount);
        maxLife += increase;
        if (healAddedLife) {
            life = Math.min(maxLife, life + increase);
        }
    }

    public boolean heal(int amount) {
        if (life >= maxLife || amount <= 0) {
            return false;
        }
        life = Math.min(maxLife, life + amount);
        return true;
    }

    public void addProjectileBounce() {
        projectileBounces++;
    }

    public void enableCoincidence() {
        coincidenceEnabled = true;
    }

    public void enableFriction() {
        frictionEnabled = true;
    }

    public void enableReserve() {
        reserveEnabled = true;
    }

    public void addCoinDropChance(int amount) {
        coinDropChanceBonus = Math.max(0, coinDropChanceBonus + amount);
    }

    public int getProjectileBounces() {
        return projectileBounces;
    }

    public int getCoinDropChanceBonus() {
        return coinDropChanceBonus;
    }

    private void collectRewardCoinIfPresent() {
        Entity reward = gp.entityManager.getReward();
        if (!(reward instanceof CoinPickup coin) || reward.isDropAnimationPlaying()) {
            return;
        }

        Rectangle playerBounds = new Rectangle(
                worldX + solidArea.x, worldY + solidArea.y,
                solidArea.width, solidArea.height);
        Rectangle itemBounds = new Rectangle(
                reward.worldX + reward.solidArea.x,
                reward.worldY + reward.solidArea.y,
                reward.solidArea.width, reward.solidArea.height);

        if (!playerBounds.intersects(itemBounds)) {
            return;
        }

        if (coin.collect(this)) {
            gp.entityManager.takeReward();
            gp.ui.addMessage("Moneta raccolta");
            gp.ui.showPickupFeedback();
            gp.playSE(1);
        }
    }

    public boolean acquireItem(Item item) {
        if (!canAcquireItem(item) || !item.collect(this)) {
            return false;
        }
        if (item.isStoredInInventory()) {
            int previousCount = itemStacks.getOrDefault(item.getId(), 0);
            itemStacks.put(item.getId(), previousCount + 1);
            // Una nuova copia aggiorna il contatore senza consumare un altro slot.
            if (previousCount == 0) {
                collectedItems.add(item);
            }
        }
        return true;
    }

    public boolean canAcquireItem(Item item) {
        if (item == null || !item.canBeCollected(this)) {
            return false;
        }
        if (!item.isStoredInInventory()) {
            return true;
        }
        int currentStacks = getItemStackCount(item.getId());
        if (currentStacks >= item.getMaxStacks()) {
            return false;
        }
        return currentStacks > 0 || collectedItems.size() < maxInventorySize;
    }

    public int getItemStackCount(String itemId) {
        return itemStacks.getOrDefault(itemId, 0);
    }

    public int getItemStackCount(Item item) {
        return item == null ? 0 : getItemStackCount(item.getId());
    }

    private void collectFloorCoins() {
        Rectangle playerBounds = new Rectangle(
                worldX + solidArea.x, worldY + solidArea.y,
                solidArea.width, solidArea.height);

        for (Entity drop : new ArrayList<>(gp.entityManager.getObjects())) {
            if (!(drop instanceof CoinPickup coinPickup) || drop.isDropAnimationPlaying()) {
                continue;
            }
            Rectangle dropBounds = new Rectangle(
                    drop.worldX + drop.solidArea.x, drop.worldY + drop.solidArea.y,
                    drop.solidArea.width, drop.solidArea.height);
            if (!playerBounds.intersects(dropBounds)) {
                continue;
            }

            if (coinPickup.collect(this)) {
                gp.entityManager.removeObject(drop);
                gp.ui.addMessage("Raccolto: " + drop.name);
                gp.ui.showPickupFeedback();
                gp.playSE(2);
            }
        }
    }

    private boolean interactWithDrop() {
        Rectangle interactionArea = new Rectangle(
                worldX + solidArea.x, worldY + solidArea.y,
                solidArea.width, solidArea.height);
        int margin = Math.max(0, Variable.DROP_INTERACTION_DISTANCE);
        interactionArea.grow(margin, margin);

        // Anche le ricompense a terra seguono la stessa regola dei drop dei nemici.
        List<Entity> candidates = new ArrayList<>(gp.entityManager.getObjects());
        Entity reward = gp.entityManager.getReward();
        if (reward != null) {
            candidates.add(reward);
        }
        Entity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (Entity drop : candidates) {
            if (!(drop instanceof Item || drop instanceof HealthPickup)
                    || drop.isDropAnimationPlaying()) {
                continue;
            }
            Rectangle bounds = new Rectangle(
                    drop.worldX + drop.solidArea.x, drop.worldY + drop.solidArea.y,
                    drop.solidArea.width, drop.solidArea.height);
            if (!interactionArea.intersects(bounds)) {
                continue;
            }
            double dx = bounds.getCenterX() - interactionArea.getCenterX();
            double dy = bounds.getCenterY() - interactionArea.getCenterY();
            double distance = dx * dx + dy * dy;
            if (distance < nearestDistance) {
                nearest = drop;
                nearestDistance = distance;
            }
        }
        if (nearest == null) {
            return false;
        }

        boolean collected = nearest instanceof HealthPickup health
                ? health.collect(this) : acquireItem((Item) nearest);
        if (collected) {
            if (nearest == reward) {
                gp.entityManager.takeReward();
            } else {
                gp.entityManager.removeObject(nearest);
            }
            gp.ui.addMessage("Raccolto: " + nearest.name);
            gp.ui.showPickupFeedback();
            gp.playSE(2);
        } else {
            gp.ui.addMessage(nearest instanceof HealthPickup ? "Vita già al massimo"
                    : "Oggetto non raccoglibile: limite raggiunto o inventario pieno");
        }
        // Consuma Invio anche se la raccolta fallisce: niente attacchi o acquisti involontari.
        return true;
    }

    private boolean interactWithShop() {
        Rectangle interactionArea = new Rectangle(
                worldX + solidArea.x, worldY + solidArea.y,
                solidArea.width, solidArea.height);
        interactionArea.grow(
                Math.max(0, Variable.SHOP_INTERACTION_DISTANCE),
                Math.max(0, Variable.SHOP_INTERACTION_DISTANCE));

        for (ShopOffer offer : new ArrayList<>(gp.entityManager.getShopOffers())) {
            Rectangle offerBounds = new Rectangle(
                    offer.worldX + offer.solidArea.x,
                    offer.worldY + offer.solidArea.y,
                    offer.solidArea.width, offer.solidArea.height);
            if (!interactionArea.intersects(offerBounds)) {
                continue;
            }

            PurchaseResult result = offer.purchase(this);
            switch (result) {
                case PURCHASED -> {
                    gp.entityManager.removeShopOffer(offer);
                    gp.ui.addMessage("Acquistato: " + offer.getItem().getDisplayName());
                }
                case NOT_ENOUGH_COINS -> gp.ui.addMessage("Monete insufficienti");
                case INVENTORY_FULL -> gp.ui.addMessage("Inventario pieno");
                case ITEM_LIMIT -> gp.ui.addMessage("Limite dell'oggetto raggiunto");
                case CANNOT_USE -> gp.ui.addMessage("Non puoi usare questa offerta ora");
                case ALREADY_SOLD -> { }
            }
            return true;
        }
        return false;
    }

    private boolean interactWithFloorExit() {
        Entity reward = gp.entityManager.getReward();
        if (!(reward instanceof FloorExit)) {
            return false;
        }

        Rectangle interactionArea = new Rectangle(
                worldX + solidArea.x, worldY + solidArea.y,
                solidArea.width, solidArea.height);
        interactionArea.grow(16, 16);
        Rectangle exitBounds = new Rectangle(
                reward.worldX + reward.solidArea.x,
                reward.worldY + reward.solidArea.y,
                reward.solidArea.width, reward.solidArea.height);
        if (!interactionArea.intersects(exitBounds)) {
            return false;
        }

        if (gp.advanceToNextFloor()) {
            gp.ui.addMessage("Discesa al piano " + gp.getCurrentFloor().getFloorNumber());
        }
        return true;
    }

    public List<Item> getCollectedItems() {
        return Collections.unmodifiableList(collectedItems);
    }

    public float getProjectileDamage() {
        return projectileDamage;
    }

    public float getProjectileSpeed() {
        return projectileSpeed;
    }

    public float getProjectileRange() {
        return projectileRange;
    }

    public float getFireRate() {
        return fireRate;
    }

    public boolean receiveDamage(int rawDamage) {
        if (invincible) {
            return false;
        }
        int adjustedDamage = rawDamage;
        long roomKey = ((long) gp.getCurrentFloor().getFloorNumber() << 32)
                ^ gp.getCurrentRoom().getId();
        if (reserveEnabled && reserveConsumedRoom != roomKey && adjustedDamage > 0) {
            adjustedDamage--;
            reserveConsumedRoom = roomKey;
            gp.ui.addMessage("Riserva assorbe mezzo cuore");
        }
        int damage = Math.max(0, adjustedDamage - defense);
        life = Math.max(0, life - damage);
        invincible = true;
        gp.playSE(6);
        if (damage > 0) {
            gp.ui.showDamageFeedback();
        }
        return true;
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
                gp.playSE(6);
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

            if (!monster.invincible || !monster.usesDamageInvulnerability()) {

                gp.playSE(5);

                int damage = damageValue - monster.defense;
                if (damage < 0) {
                    damage = 0;
                }
                monster.life -= damage;
                gp.ui.addMessage("Danno: " + damage);
                // Solo le entita che prevedono i-frame diventano temporaneamente invulnerabili.
                monster.invincible = monster.usesDamageInvulnerability();
                monster.damageReaction();
                if (frictionEnabled && monster instanceof Enemy enemy) {
                    enemy.applySlow(Variable.ATTRITO_SLOW_FRAMES);
                }

                if (monster.life <= 0) {
                    if (monster instanceof Enemy enemy) {
                        enemy.defeat();
                    } else {
                        monster.dying = true;
                    }
                    gp.ui.addMessage("Eliminato: " + monster.name);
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
                    image = selectWalkImage(up1, up2, upWalk2);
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
                    image = selectWalkImage(down1, down2, downWalk2);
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
                    // Le pose laterali alternano fermo e passo senza frame disallineati.
                    image = selectWalkImage(right1, right2, right2);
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
                    image = selectWalkImage(left1, left2, left2);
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

    private BufferedImage selectWalkImage(
            BufferedImage idle, BufferedImage firstStep, BufferedImage secondStep) {
        if (spriteNum == 2) {
            return firstStep;
        }
        if (spriteNum == 4) {
            return secondStep;
        }
        return idle;
    }
}
