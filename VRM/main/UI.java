package VRM.main;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.RenderingHints;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.BossEnemy;
import VRM.entity.FloorExit;
import VRM.item.Item;
import VRM.item.ShopOffer;
import VRM.room.Room;
import VRM.room.RoomEnums.RoomType;
import VRM.room.RoomEnums.RoomVisibility;

public class UI {

    GamePanel gp;
    Graphics2D g2;
    Font arial_40, arial_80B;
    Font arial_30;
    BufferedImage heart_full, heart_half, heart_blank;
    private final BufferedImage coinIcon;
    private final BufferedImage titleBackground;
    private final BufferedImage victoryBackground;
    private final BufferedImage victoryPlayer;
    public boolean messageOn = false;
    ArrayList<String> message = new ArrayList<>();
    ArrayList<Integer> messageCounter = new ArrayList<>();
    public boolean gameFinished = false;
    public String currentDialogue = "";
    public int commandNum = 0;
    public int slotCol = 0;
    public int slotRow = 0;
    private ShopOffer displayedShopOffer;
    private float shopTooltipProgress;
    private boolean seedEditing;
    private String seedInput = "";
    private String seedError = "";
    private int damageFlashCounter;
    private int pickupFlashCounter;

    public UI(GamePanel gp) {
        this.gp = gp;

        arial_40 = new Font("Arial", Font.PLAIN, 30);
        arial_80B = new Font("Arial", Font.BOLD, 80);

        // HUB OGGETTI

        heart_full = gp.resourceLoader.loadImage(
                "/VRM/res/oggetti/heart_full.png", gp.tileSize, gp.tileSize);
        heart_half = gp.resourceLoader.loadImage(
                "/VRM/res/oggetti/heart_half.png", gp.tileSize, gp.tileSize);
        heart_blank = gp.resourceLoader.loadImage(
                "/VRM/res/oggetti/heart_blank.png", gp.tileSize, gp.tileSize);
        coinIcon = gp.resourceLoader.loadImage("/VRM/res/items/coin.png", 24, 24);
        titleBackground = gp.resourceLoader.loadImage(
                "/VRM/res/ui/title_screen.png", gp.logicalWidth, gp.logicalHeight);
        victoryBackground = createVictoryBackground();
        victoryPlayer = gp.resourceLoader.loadImage(
                "/VRM/res/player/revival/player_down_idle.png", 48, 48);
    }

    public void addMessage(String text) {

        message.add(text);
        messageCounter.add(0);

    }

    public void showDamageFeedback() {
        damageFlashCounter = 12;
    }

    public void showPickupFeedback() {
        pickupFlashCounter = 18;
    }

    private void drawCombatFeedback() {
        if (damageFlashCounter > 0) {
            float alpha = 0.22F * damageFlashCounter / 12F;
            g2.setColor(new Color(190, 35, 45, Math.round(alpha * 255)));
            g2.fillRect(0, 0, gp.logicalWidth, gp.logicalHeight);
            g2.setColor(new Color(245, 70, 75, Math.round(alpha * 255)));
            g2.setStroke(new BasicStroke(8F));
            g2.drawRect(4, 4, gp.logicalWidth - 8, gp.logicalHeight - 8);
            g2.setStroke(new BasicStroke(1F));
            damageFlashCounter--;
        }
        if (pickupFlashCounter > 0) {
            float alpha = 0.18F * pickupFlashCounter / 18F;
            g2.setColor(new Color(250, 215, 115, Math.round(alpha * 255)));
            int radius = 55 + (18 - pickupFlashCounter) * 3;
            int centerX = gp.player.worldX + gp.player.solidArea.width / 2;
            int centerY = gp.player.worldY + gp.player.solidArea.height / 2;
            g2.drawOval(centerX - radius / 2, centerY - radius / 2, radius, radius);
            pickupFlashCounter--;
        }
    }

    public void draw(Graphics2D g2) {

        this.g2 = g2;

        g2.setFont(arial_40);
        g2.setColor(java.awt.Color.white);

        // Stato di gioco

        // Titolo
        if (gp.gameState == gp.titleState) {

            drawTitleScreen();

        }
        // Play State
        if (gp.gameState == gp.playState) {
            drawPlayerLife();
            drawRunStatus();
            drawMinimap();
            drawBossHealth();
            drawMessage();
            drawShopTooltip();
            drawCombatFeedback();
        }
        // Pausa
        if (gp.gameState == gp.pauseState) {
            drawPlayerLife();
            drawRunStatus();
            drawMinimap();
            drawPauseScreen();
        }
        // Dialogo
        if (gp.gameState == gp.dialogueState) {
            drawPlayerLife();
            drawCoinCounter();
            drawDialogueScreen();
        }
        // STAZ
        if (gp.gameState == gp.characterState) {
            drawCharacterScreen();
            drawInventory();
        }
        if (gp.gameState == gp.victoryState) {
            drawVictoryScreen();
        }
        if (gp.gameState == gp.deathState) {
            drawDeathScreen();
        }
    }

    private void drawDeathScreen() {
        Graphics2D saved = g2;
        g2 = (Graphics2D) saved.create();
        try {
            g2.setComposite(AlphaComposite.SrcOver);
            g2.setColor(new Color(12, 15, 21, 225));
            g2.fillRect(0, 0, gp.logicalWidth, gp.logicalHeight);
            int centerX = gp.logicalWidth / 2;
            int top = gp.logicalHeight / 2 - 176;
            g2.setColor(new Color(30, 28, 34));
            g2.fillRoundRect(centerX - 264, top, 528, 352, 16, 16);
            g2.setColor(new Color(117, 67, 74));
            g2.drawRoundRect(centerX - 264, top, 528, 352, 16, 16);
            g2.drawImage(heart_blank, centerX - gp.tileSize / 2, top + 24, null);

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 42));
            g2.setColor(new Color(233, 181, 174));
            victoryText("SEI CADUTO", top + 119);
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
            g2.setColor(new Color(192, 187, 191));
            victoryText("Il percorso si interrompe qui.", top + 151);
            victoryText("Piano " + gp.getCurrentFloor().getFloorNumber()
                    + " / " + Constants.NUM_FLOORS + "   ·   Monete " + gp.player.coin, top + 181);

            g2.setColor(new Color(227, 204, 165));
            g2.fillRoundRect(centerX - 216, top + 207, 432, 44, 8, 8);
            g2.setColor(new Color(30, 28, 34));
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 16));
            victoryText("[ INVIO ]  NUOVA PARTITA", top + 235);
        } finally {
            g2.dispose();
            g2 = saved;
        }
    }

    public void resetForNewRun() {
        message.clear();
        messageCounter.clear();
        displayedShopOffer = null;
        shopTooltipProgress = 0F;
        gameFinished = false;
        commandNum = 0;
        slotCol = 0;
        slotRow = 0;
        seedEditing = false;
        seedInput = "";
        seedError = "";
        damageFlashCounter = 0;
        pickupFlashCounter = 0;
    }

    private void drawVictoryScreen() {
        Graphics2D saved = g2;
        g2 = (Graphics2D) saved.create();
        try {
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);
            g2.drawImage(victoryBackground, 0, 0, null);
            int timer = gp.getVictoryTimer();
            int step = Math.min(24, timer / 5);
            g2.setColor(new Color(24, 29, 39));
            g2.fillRect(388, 318 - step, 40, 8);
            g2.drawImage(victoryPlayer, 384, 288 - step, null);

            g2.setColor(new Color(239, 199, 124));
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
            victoryText("—  IL PERCORSO È COMPIUTO  —", 37);
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 48));
            g2.setColor(new Color(255, 237, 194));
            g2.setColor(new Color(8, 13, 24));
            victoryText("RINASCITA", 93);
            g2.setColor(new Color(255, 237, 194));
            victoryText("RINASCITA", 89);
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
            g2.setColor(new Color(220, 218, 205));
            victoryText("Hai superato tutte le sfide.", 117);

            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
            g2.setColor(new Color(226, 197, 149));
            g2.drawString("SCUOLA", 120, 347);
            victoryText("CRESCITA", 347);
            g2.drawString("LAVORO", 653, 347);

            g2.setColor(new Color(94, 91, 91));
            g2.fillRect(120, 367, 576, 1);
            g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 19));
            g2.setColor(new Color(245, 220, 170));
            g2.drawString("03", 201, 399);
            victoryText(String.valueOf(gp.player.getCollectedItems().size()), 399);
            String coins = String.valueOf(gp.player.coin);
            g2.drawString(coins, 600 - g2.getFontMetrics().stringWidth(coins) / 2, 399);
            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
            g2.setColor(new Color(170, 178, 187));
            g2.drawString("PIANI", 198, 417);
            victoryText("OGGETTI", 417);
            g2.drawString("MONETE", 582, 417);
            g2.setColor(new Color(58, 66, 79));
            g2.fillRect(308, 383, 1, 34);
            g2.fillRect(508, 383, 1, 34);
            g2.setColor(new Color(116, 129, 146));
            victoryText("SEED  " + gp.getDungeon().getRunSeed(), 513);
            if (gp.isVictoryRestartAvailable()) {
                g2.setColor(new Color(239, 199, 124));
                g2.setColor(new Color(111, 82, 57));
                g2.fillRect(222, 440, 372, 46);
                g2.setColor(new Color(239, 199, 124));
                g2.fillRect(224, 438, 368, 42);
                g2.setColor(new Color(255, 225, 165));
                g2.fillRect(224, 438, 368, 2);
                g2.setColor(new Color(24, 30, 40));
                g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 15));
                victoryText("[ INVIO ]  UN NUOVO INIZIO", 465);
            } else {
                g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
                victoryText("UN MOMENTO PER RESPIRARE...", 465);
            }
        } finally {
            g2.dispose();
            g2 = saved;
        }
    }

    private void victoryText(String text, int y) {
        g2.drawString(text, getXforCenteredText(text), y);
    }

    /** Scena a bassa risoluzione, costruita una volta e ingrandita a pixel interi. */
    private BufferedImage createVictoryBackground() {
        BufferedImage pixels = new BufferedImage(204, 132, BufferedImage.TYPE_INT_RGB);
        Graphics2D art = pixels.createGraphics();
        art.setColor(new Color(0x161e2d));
        art.fillRect(0, 0, 204, 132);
        int[] sky = {0x273448, 0x3c4a60, 0x616377, 0x958080, 0xc69b87, 0xe6b995};
        for (int row = 0; row < sky.length; row++) {
            art.setColor(new Color(sky[row]));
            art.fillRect(8, 33 + row * 6, 188, 6);
        }
        art.setColor(new Color(0x566176));
        art.fillRect(15, 42, 24, 2); art.fillRect(24, 40, 18, 2);
        art.fillRect(159, 47, 32, 2); art.fillRect(150, 45, 26, 2);
        art.setColor(new Color(0xf9d9a1));
        art.fillRect(95, 49, 14, 15); art.fillRect(92, 53, 20, 8);
        art.setColor(new Color(0x565c6d));
        art.fillRect(8, 66, 188, 18);
        for (int x = 8; x < 196; x += 13) {
            art.fillRect(x, 61 - (x % 5), 8, 12);
        }
        art.setColor(new Color(0x323e50));
        art.fillRect(8, 73, 188, 18);
        art.setColor(new Color(0x232d3d));
        art.fillRect(0, 81, 204, 51);
        art.setColor(new Color(0x5a5962));
        art.fillPolygon(new int[]{99, 105, 128, 76}, new int[]{65, 65, 90, 90}, 4);
        art.setColor(new Color(0xa9907c));
        art.fillPolygon(new int[]{100, 104, 116, 88}, new int[]{65, 65, 90, 90}, 4);
        art.setColor(new Color(0xe2bd89));
        for (int y = 71; y < 90; y += 6) art.fillRect(101 - (y - 71) / 3, y, 2 + (y - 71) * 2 / 3, 1);
        // Ombre corte e davanzali ancorano le soglie al terreno.
        int[] positions = {23, 84, 147};
        int[] colors = {0x5e7982, 0xa68c74, 0x777d94};
        for (int i = 0; i < positions.length; i++) {
            int x = positions[i], top = i == 1 ? 38 : 44;
            art.setColor(new Color(0x131c2a));
            art.fillPolygon(new int[]{x - 3, x + 35, x + 43, x + 3}, new int[]{80, 80, 85, 85}, 4);
            art.fillRect(x - 2, top - 2, 38, 38 + (44 - top));
            // Le soglie laterali conservano i ricordi nella penombra.
            if (i == 1) {
                for (int row = 0; row < 6; row++) {
                    art.setColor(new Color(sky[row]));
                    art.fillRect(x + 3, top + 3 + row * 6, 28, 6);
                }
                art.setColor(new Color(0xf9d9a1));
                art.fillRect(x + 12, 51, 12, 14);
                art.fillRect(x + 10, 55, 16, 7);
                art.setColor(new Color(0x626171));
                art.fillRect(x + 3, 69, 28, 10);
                art.setColor(new Color(0xd1ae86));
                art.fillPolygon(new int[]{x + 16, x + 20, x + 28, x + 8},
                        new int[]{65, 65, 79, 79}, 4);
            } else {
                art.setColor(new Color(i == 0 ? 0x283e49 : 0x303749));
                art.fillRect(x + 4, top + 4, 26, 76 - top);
                art.setColor(new Color(i == 0 ? 0x72877e : 0xa38e7c));
                art.fillRect(x + 18, top + 8, 10, 10);
                art.setColor(new Color(0x384758));
                art.fillRect(x + 18, top + 19, 10, 1);
                art.fillRect(x + 23, top + 8, 1, 10);
                art.setColor(new Color(0x7b756e));
                art.fillRect(x + 17, 69, 13, 2);
                art.fillRect(x + 19, 71, 2, 5);
                if (i == 0) {
                    art.setColor(new Color(0xb4a181)); art.fillRect(x + 19, 67, 7, 2);
                } else {
                    art.setColor(new Color(0x182332)); art.fillRect(x + 19, 64, 8, 5);
                    art.setColor(new Color(0x9bb1ad)); art.fillRect(x + 20, 65, 6, 3);
                }
            }
            art.setColor(new Color(colors[i]));
            art.fillRect(x, top, 3, 80 - top); art.fillRect(x + 31, top, 3, 80 - top);
            art.fillRect(x, top, 34, 3);
            art.setColor(new Color(0xd9ba8a));
            art.fillRect(x + 1, top, 32, 1); art.fillRect(x + 1, top + 1, 1, 78 - top);
            art.setColor(new Color(0x333e50));
            art.fillPolygon(new int[]{x + 3, x + 12, x + 12, x + 3}, new int[]{top + 3, top + 7, 76, 80}, 4);
            art.setColor(new Color(colors[i]));
            art.fillPolygon(new int[]{x + 4, x + 11, x + 11, x + 4}, new int[]{top + 5, top + 8, 75, 78}, 4);
            art.setColor(new Color(0xe8c28e)); art.fillRect(x + 10, 64, 1, 3);
            if (i == 0) {
                art.setColor(new Color(0x253543));
                for (int y = 52; y < 60; y += 3) art.fillRect(x + 5, y, 5, 1);
            } else if (i == 1) {
                art.setColor(new Color(0x2b3546)); art.fillRect(x + 14, top - 1, 8, 5);
                art.setColor(new Color(0xe8c28e)); art.fillRect(x + 17, top, 2, 2);
            }
            art.setColor(new Color(0x867f79)); art.fillRect(x - 1, 79, 36, 2);
            art.setColor(new Color(0xc9ac84)); art.fillRect(x + 2, 79, 30, 1);
        }
        // Cornice discreta e pulviscolo luminoso a pixel interi.
        art.setColor(new Color(0x0c1422));
        art.fillRect(0, 0, 5, 132); art.fillRect(199, 0, 5, 132);
        art.fillRect(0, 0, 204, 2);
        art.setColor(new Color(0xb89d7d));
        for (int[] mote : new int[][]{{78,52},{123,46},{115,73},{89,62},{136,66}})
            art.fillRect(mote[0], mote[1], 1, 1);
        art.dispose();
        return new UtilityTool().scaleImage(pixels, gp.logicalWidth, gp.logicalHeight);
    }

    private void drawBossHealth() {
        if (gp.getCurrentRoom().getType() != RoomType.BOSS) {
            return;
        }

        BossEnemy boss = gp.entityManager.getMonsters().stream()
                .filter(entity -> entity instanceof BossEnemy && entity.alive)
                .map(entity -> (BossEnemy) entity)
                .findFirst()
                .orElse(null);
        if (boss == null) {
            return;
        }

        int barWidth = 400;
        int barHeight = 14;
        int x = (gp.logicalWidth - barWidth) / 2;
        int y = gp.logicalHeight - 42;
        int lifeWidth = Math.round(barWidth * Math.max(0F, (float) boss.life / boss.maxLife));

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 15F));
        g2.setColor(new Color(235, 225, 215));
        g2.drawString(boss.name, x, y - 6);
        g2.setColor(new Color(25, 20, 28, 220));
        g2.fillRoundRect(x, y, barWidth, barHeight, 8, 8);
        g2.setColor(new Color(165, 45, 65));
        g2.fillRoundRect(x, y, lifeWidth, barHeight, 8, 8);
        g2.setColor(new Color(235, 210, 195));
        g2.drawRoundRect(x, y, barWidth, barHeight, 8, 8);
    }

    private void drawShopTooltip() {
        ShopOffer nearestOffer = findNearestShopOffer();
        float animationSpeed = Math.max(0.01F, Variable.SHOP_TOOLTIP_ANIMATION_SPEED);

        if (nearestOffer != null) {
            displayedShopOffer = nearestOffer;
            shopTooltipProgress = Math.min(1F, shopTooltipProgress + animationSpeed);
        } else {
            shopTooltipProgress = Math.max(0F, shopTooltipProgress - animationSpeed);
            if (shopTooltipProgress == 0F) {
                displayedShopOffer = null;
            }
        }

        if (displayedShopOffer == null || shopTooltipProgress <= 0F) {
            return;
        }

        int fullWidth = 300;
        int fullHeight = 150;
        int offerCenterX = displayedShopOffer.worldX
                + displayedShopOffer.solidArea.width / 2;
        int fullX = Math.max(12, Math.min(
                gp.logicalWidth - fullWidth - 12, offerCenterX - fullWidth / 2));
        int fullY = Math.max(82, displayedShopOffer.worldY - fullHeight - 18);
        float easedProgress = 1F
                - (float) Math.pow(1F - shopTooltipProgress, 3);
        int width = Math.max(20, Math.round(fullWidth * easedProgress));
        int height = Math.max(14, Math.round(fullHeight * easedProgress));
        int x = fullX + (fullWidth - width) / 2;
        int y = fullY + fullHeight - height;

        g2.setComposite(AlphaComposite.getInstance(
                AlphaComposite.SRC_OVER, Math.min(0.96F, shopTooltipProgress)));
        g2.setColor(new Color(18, 17, 25));
        g2.fillRoundRect(x, y, width, height, 18, 18);
        g2.setColor(new Color(238, 218, 175));
        g2.setStroke(new BasicStroke(2F));
        g2.drawRoundRect(x, y, width, height, 18, 18);

        if (shopTooltipProgress > 0.72F) {
            drawShopTooltipText(fullX, fullY, fullWidth, displayedShopOffer);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
        g2.setStroke(new BasicStroke(1F));
    }

    private ShopOffer findNearestShopOffer() {
        if (gp.getCurrentRoom().getType() != RoomType.SHOP) {
            return null;
        }

        int playerCenterX = gp.player.worldX + gp.player.solidArea.x
                + gp.player.solidArea.width / 2;
        int playerCenterY = gp.player.worldY + gp.player.solidArea.y
                + gp.player.solidArea.height / 2;
        long maximumDistance = Math.max(0, Variable.SHOP_TOOLTIP_DISTANCE);
        long maximumSquaredDistance = maximumDistance * maximumDistance;
        long nearestSquaredDistance = Long.MAX_VALUE;
        ShopOffer nearest = null;

        for (ShopOffer offer : gp.entityManager.getShopOffers()) {
            int offerCenterX = offer.worldX + offer.solidArea.width / 2;
            int offerCenterY = offer.worldY + offer.solidArea.height / 2;
            long deltaX = offerCenterX - playerCenterX;
            long deltaY = offerCenterY - playerCenterY;
            long squaredDistance = deltaX * deltaX + deltaY * deltaY;
            if (squaredDistance <= maximumSquaredDistance
                    && squaredDistance < nearestSquaredDistance) {
                nearest = offer;
                nearestSquaredDistance = squaredDistance;
            }
        }
        return nearest;
    }

    private void drawShopTooltipText(int x, int y, int width, ShopOffer offer) {
        Item item = offer.getItem();
        int padding = 16;
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 20F));
        g2.setColor(Color.WHITE);
        g2.drawString(item.getDisplayName(), x + padding, y + 27);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 16F));
        g2.setColor(new Color(115, 215, 155));
        String bonus = item.getBonusDescription();
        g2.drawString(bonus, x + padding, y + 51);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 15F));
        g2.setColor(new Color(205, 200, 205));
        ArrayList<String> lines = wrapText(
                item.getItemDescription(), g2.getFontMetrics(), width - padding * 2);
        int textY = y + 76;
        for (String line : lines) {
            g2.drawString(line, x + padding, textY);
            textY += 18;
        }

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 15F));
        g2.setColor(new Color(245, 200, 65));
        String price = "Costo: " + offer.getPrice() + " monete";
        g2.drawString(price, x + (width - g2.getFontMetrics().stringWidth(price)) / 2, y + 117);
        String action = "INVIO per acquistare";
        g2.setColor(new Color(235, 225, 210));
        g2.drawString(action,
                x + (width - g2.getFontMetrics().stringWidth(action)) / 2, y + 141);
    }

    private void drawRunStatus() {
        drawCoinCounter();
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 15F));

        if (gp.getCurrentRoom().getType() == RoomType.SHOP) {
            String shopHint = "Avvicinati a un oggetto e premi INVIO per acquistarlo";
            g2.setColor(new Color(245, 220, 155));
            g2.drawString(shopHint, getXforCenteredText(shopHint), gp.logicalHeight - 18);
        } else if (gp.entityManager.getReward() instanceof FloorExit) {
            String exitHint = "Avvicinati alla botola e premi INVIO";
            g2.setColor(new Color(205, 185, 225));
            g2.drawString(exitHint, getXforCenteredText(exitHint), gp.logicalHeight - 18);
        }
    }

    private void drawCoinCounter() {
        Graphics2D counter = (Graphics2D) g2.create();
        try {
            int x = gp.tileSize / 2;
            int y = gp.tileSize + gp.tileSize / 2 + 6;
            String coins = String.valueOf(gp.player.coin);
            counter.setFont(new Font(Font.MONOSPACED, Font.BOLD, 20));
            int width = 42 + counter.getFontMetrics().stringWidth(coins);
            counter.setColor(new Color(15, 15, 20, 210));
            counter.fillRoundRect(x, y, width, 32, 8, 8);
            counter.drawImage(coinIcon, x + 4, y + 4, null);
            counter.setColor(new Color(255, 221, 120));
            counter.drawString(coins, x + 34, y + 23);
        } finally {
            counter.dispose();
        }
    }

    public void drawPlayerLife() {

        int x = gp.tileSize / 2;
        int y = gp.tileSize / 2;
        int i = 0;

        // Disegna max cuori
        while (i < gp.player.maxLife / 2) {

            g2.drawImage(heart_blank, x, y, null);
            i++;
            x += gp.tileSize;
        }

        // reset
        x = gp.tileSize / 2;
        y = gp.tileSize / 2;
        i = 0;

        // Disegna vita corrente
        while (i < gp.player.life) {

            g2.drawImage(heart_half, x, y, null);
            i++;
            if (i < gp.player.life) {
                g2.drawImage(heart_full, x, y, null);
            }
            i++;
            x += gp.tileSize;

        }
    }

    private void drawMinimap() {
        if (!Variable.SHOW_MINIMAP) {
            return;
        }

        int minX = gp.getRoomMap().getRooms().stream().mapToInt(Room::getMapX).min().orElse(0);
        int maxX = gp.getRoomMap().getRooms().stream().mapToInt(Room::getMapX).max().orElse(0);
        int minY = gp.getRoomMap().getRooms().stream().mapToInt(Room::getMapY).min().orElse(0);
        int mapWidth = (maxX - minX + 1) * (Constants.MINIMAP_ROOM_WIDTH
                + Constants.MINIMAP_ROOM_GAP) - Constants.MINIMAP_ROOM_GAP;
        int originX = gp.logicalWidth - Constants.MINIMAP_MARGIN - mapWidth;
        int originY = Constants.MINIMAP_MARGIN;

        // Le connessioni vengono disegnate prima dei rettangoli delle stanze.
        g2.setColor(new Color(115, 115, 115));
        for (Room room : gp.getRoomMap().getRooms()) {
            if (room.getVisibility() == RoomVisibility.HIDDEN) {
                continue;
            }
            int centerX = minimapX(room, minX, originX) + Constants.MINIMAP_ROOM_WIDTH / 2;
            int centerY = minimapY(room, minY, originY) + Constants.MINIMAP_ROOM_HEIGHT / 2;
            for (Room connected : room.getConnections().values()) {
                if (connected.getVisibility() == RoomVisibility.HIDDEN) {
                    continue;
                }
                int connectedX = minimapX(connected, minX, originX)
                        + Constants.MINIMAP_ROOM_WIDTH / 2;
                int connectedY = minimapY(connected, minY, originY)
                        + Constants.MINIMAP_ROOM_HEIGHT / 2;
                g2.drawLine(centerX, centerY, connectedX, connectedY);
            }
        }

        for (Room room : gp.getRoomMap().getRooms()) {
            if (room.getVisibility() == RoomVisibility.HIDDEN) {
                continue;
            }
            int roomX = minimapX(room, minX, originX);
            int roomY = minimapY(room, minY, originY);
            g2.setColor(room.getVisibility() == RoomVisibility.DISCOVERED
                    ? new Color(85, 85, 85)
                    : getMinimapColor(room.getType()));
            g2.fillRect(roomX, roomY, Constants.MINIMAP_ROOM_WIDTH, Constants.MINIMAP_ROOM_HEIGHT);

            if (room == gp.getCurrentRoom()) {
                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2F));
                g2.drawRect(roomX - 1, roomY - 1,
                        Constants.MINIMAP_ROOM_WIDTH + 2, Constants.MINIMAP_ROOM_HEIGHT + 2);
                g2.setStroke(new BasicStroke(1F));
            }
        }
    }

    private int minimapX(Room room, int minX, int originX) {
        return originX + (room.getMapX() - minX)
                * (Constants.MINIMAP_ROOM_WIDTH + Constants.MINIMAP_ROOM_GAP);
    }

    private int minimapY(Room room, int minY, int originY) {
        return originY + (room.getMapY() - minY)
                * (Constants.MINIMAP_ROOM_HEIGHT + Constants.MINIMAP_ROOM_GAP);
    }

    private Color getMinimapColor(RoomType type) {
        return switch (type) {
            case START -> new Color(80, 170, 105);
            case COMBAT -> new Color(135, 135, 135);
            case REWARD -> new Color(225, 190, 70);
            case SHOP -> new Color(80, 145, 210);
            case BOSS -> new Color(190, 65, 65);
        };
    }

    public void drawMessage() {

        int messageX = 24;
        int messageY = gp.tileSize + gp.tileSize / 2 + 65;
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 18F));

        for (int i = 0; i < message.size();) {

            if (message.get(i) != null) {
                int textWidth = g2.getFontMetrics().stringWidth(message.get(i));
                g2.setColor(new Color(15, 15, 20, 155));
                g2.fillRoundRect(messageX - 7, messageY - 18,
                        textWidth + 14, 24, 8, 8);
                g2.setColor(Color.white);
                g2.drawString(message.get(i), messageX, messageY);

                int counter = messageCounter.get(i) + 1;
                messageCounter.set(i, counter);
                messageY += 29;

                if (messageCounter.get(i) > 120) {
                    message.remove(i);
                    messageCounter.remove(i);
                    continue;
                }
            }
            i++;

        }

    }

    public void drawTitleScreen() {
        g2.drawImage(titleBackground, 0, 0, null);

        String[] options = { "NUOVA PARTITA", "SEED PERSONALIZZATO", "ESCI" };
        for (int index = 0; index < options.length; index++) {
            boolean selected = commandNum == index;
            Rectangle button = getTitleButtonBounds(index);
            g2.setFont(g2.getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, 19F));
            if (selected) {
                g2.setColor(new Color(194, 91, 54, 225));
            } else {
                g2.setColor(new Color(16, 18, 25, 205));
            }
            g2.fillRoundRect(button.x, button.y, button.width, button.height, 14, 14);
            g2.setColor(selected ? new Color(255, 244, 225) : new Color(220, 216, 210));
            int textX = button.x
                    + (button.width - g2.getFontMetrics().stringWidth(options[index])) / 2;
            int textY = button.y
                    + (button.height + g2.getFontMetrics().getAscent()
                            - g2.getFontMetrics().getDescent()) / 2;
            g2.drawString(options[index], textX, textY);
        }

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12F));
        g2.setColor(new Color(238, 231, 218));
        String seed = "SEED ATTUALE  " + Variable.SEED;
        g2.drawString(seed, getXforCenteredText(seed), 438);
        if (seedEditing) {
            drawSeedEditor();
        }
        g2.setStroke(new BasicStroke(1F));
    }

    /** Restituisce l'area cliccabile di un'opzione nella risoluzione logica. */
    public Rectangle getTitleButtonBounds(int index) {
        int width = 310;
        int height = 45;
        int x = (gp.logicalWidth - width) / 2;
        return new Rectangle(x, 220 + index * 58, width, height);
    }

    public void selectTitleButtonAt(int x, int y) {
        if (seedEditing) {
            return;
        }
        for (int index = 0; index < 3; index++) {
            if (getTitleButtonBounds(index).contains(x, y)) {
                commandNum = index;
                return;
            }
        }
    }

    public void clickTitleButtonAt(int x, int y) {
        if (seedEditing) {
            return;
        }
        for (int index = 0; index < 3; index++) {
            if (getTitleButtonBounds(index).contains(x, y)) {
                commandNum = index;
                activateTitleCommand();
                return;
            }
        }
    }

    public void activateTitleCommand() {
        if (commandNum == 0) {
            gp.gameState = gp.playState;
            gp.playMusic(0);
        } else if (commandNum == 1) {
            beginSeedEditing();
        } else if (commandNum == 2) {
            System.exit(0);
        }
    }

    public boolean isSeedEditing() {
        return seedEditing;
    }

    public boolean canInsertSeedMinus() {
        return seedInput.isEmpty();
    }

    public void beginSeedEditing() {
        seedEditing = true;
        seedInput = "";
        seedError = "";
    }

    public void cancelSeedEditing() {
        seedEditing = false;
        seedError = "";
    }

    public void appendSeedCharacter(char character) {
        if (seedInput.length() < 20) {
            seedInput += character;
            seedError = "";
        }
    }

    public void removeSeedCharacter() {
        if (!seedInput.isEmpty()) {
            seedInput = seedInput.substring(0, seedInput.length() - 1);
        }
        seedError = "";
    }

    public void confirmSeed() {
        try {
            long seed = Long.parseLong(seedInput);
            seedEditing = false;
            gp.startNewRun(seed);
        } catch (NumberFormatException exception) {
            seedError = "Inserisci un numero intero valido";
        }
    }

    private void drawSeedEditor() {
        g2.setColor(new Color(5, 7, 13, 225));
        g2.fillRect(0, 0, gp.logicalWidth, gp.logicalHeight);
        int width = 500;
        int height = 210;
        int x = (gp.logicalWidth - width) / 2;
        int y = (gp.logicalHeight - height) / 2;
        g2.setColor(new Color(24, 25, 37));
        g2.fillRoundRect(x, y, width, height, 24, 24);
        g2.setColor(new Color(204, 130, 92));
        g2.setStroke(new BasicStroke(2F));
        g2.drawRoundRect(x, y, width, height, 24, 24);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 25F));
        g2.setColor(new Color(246, 232, 211));
        String title = "SEED DELLA PARTITA";
        g2.drawString(title, getXforCenteredText(title), y + 45);
        g2.setColor(new Color(10, 12, 20));
        g2.fillRoundRect(x + 45, y + 72, width - 90, 48, 12, 12);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 22F));
        g2.setColor(Color.WHITE);
        g2.drawString(seedInput + "|", x + 62, y + 104);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 14F));
        g2.setColor(seedError.isEmpty()
                ? new Color(170, 168, 174)
                : new Color(235, 105, 105));
        String hint = seedError.isEmpty()
                ? "INVIO conferma  ·  ESC annulla  ·  BACKSPACE cancella"
                : seedError;
        g2.drawString(hint, getXforCenteredText(hint), y + 160);
        g2.setColor(new Color(190, 180, 180));
        String explanation = "Lo stesso valore ricrea struttura e contenuti della partita.";
        g2.drawString(explanation, getXforCenteredText(explanation), y + 188);
    }

    public void drawPauseScreen() {

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 80F));
        String text = "PAUSA";
        int x = getXforCenteredText(text);
        int y = gp.logicalHeight / 2;

        g2.drawString(text, x, y);
    }

    public void drawDialogueScreen() {

        // finestra
        int x = gp.tileSize * 2;
        int y = gp.tileSize / 2;
        int width = gp.logicalWidth - (gp.tileSize * 4);
        int height = gp.tileSize * 4;
        drawSubWindow(x, y, width, height);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 28F));
        x += gp.tileSize;
        y += gp.tileSize;

        for (String line : currentDialogue.split("\n")) {
            g2.drawString(line, x, y);
            y += 40;
        }

    }

    public void drawCharacterScreen() {
        final int frameX = gp.tileSize;
        final int frameY = gp.tileSize;
        final int frameWidth = gp.tileSize * 5;
        final int frameHeight = gp.tileSize * 8;
        drawSubWindow(frameX, frameY, frameWidth, frameHeight);

        g2.setColor(Color.WHITE);
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 26F));
        g2.drawString("STATISTICHE", frameX + 22, frameY + 42);

        String[] labels = {
                "Vita", "Danno", "Cadenza", "Gittata",
                "Vel. colpo", "Movimento", "Monete"
        };
        String[] values = {
                formatHeartUnits(gp.player.life) + "/" + formatHeartUnits(gp.player.maxLife),
                formatStat(gp.player.getProjectileDamage()),
                formatStat(gp.player.getFireRate()),
                formatStat(gp.player.getProjectileRange()),
                formatStat(gp.player.getProjectileSpeed()),
                String.valueOf(gp.player.speed),
                String.valueOf(gp.player.coin)
        };

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 20F));
        int textY = frameY + 88;
        int tailX = frameX + frameWidth - 24;
        for (int index = 0; index < labels.length; index++) {
            g2.setColor(new Color(190, 185, 190));
            g2.drawString(labels[index], frameX + 24, textY);
            g2.setColor(Color.WHITE);
            g2.drawString(values[index],
                    getXforAlignToRightText(values[index], tailX), textY);
            textY += 39;
        }
    }

    public void drawInventory() {
        int frameX = gp.tileSize * 7;
        int frameY = gp.tileSize;
        int frameHeight = gp.tileSize * 5;
        int frameWidth = gp.tileSize * 8;
        drawSubWindow(frameX, frameY, frameWidth, frameHeight);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 25F));
        g2.setColor(Color.WHITE);
        g2.drawString("OGGETTI PASSIVI", frameX + 24, frameY + 38);

        final int slotColumns = Constants.INVENTORY_COLUMNS;
        final int slotRows = Constants.INVENTORY_ROWS;
        int slotSize = gp.tileSize + 6;
        int gridWidth = (slotColumns - 1) * slotSize + gp.tileSize;
        int gridHeight = (slotRows - 1) * slotSize + gp.tileSize;
        final int slotXstart = frameX + (frameWidth - gridWidth) / 2;
        final int slotYstart = frameY + 55 + (frameHeight - 55 - gridHeight) / 2;

        g2.setStroke(new BasicStroke(1F));
        for (int row = 0; row < slotRows; row++) {
            for (int col = 0; col < slotColumns; col++) {
                int slotX = slotXstart + col * slotSize;
                int slotY = slotYstart + row * slotSize;
                g2.setColor(new Color(115, 110, 120, 90));
                g2.drawRoundRect(slotX, slotY, gp.tileSize, gp.tileSize, 10, 10);
            }
        }

        for (int i = 0; i < gp.player.getCollectedItems().size(); i++) {
            int itemCol = i % slotColumns;
            int itemRow = i / slotColumns;
            int itemX = slotXstart + itemCol * slotSize;
            int itemY = slotYstart + itemRow * slotSize;
            gp.player.getCollectedItems().get(i).drawIcon(
                    g2, itemX + 5, itemY + 5, gp.tileSize - 10);
            int stackCount = gp.player.getItemStackCount(
                    gp.player.getCollectedItems().get(i));
            if (stackCount > 1) {
                String stackLabel = "x" + stackCount;
                g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14F));
                int labelWidth = g2.getFontMetrics().stringWidth(stackLabel);
                int labelX = itemX + gp.tileSize - labelWidth - 2;
                int labelY = itemY + gp.tileSize - 3;
                g2.setColor(new Color(15, 15, 20, 220));
                g2.fillRoundRect(labelX - 3, labelY - 13,
                        labelWidth + 6, 17, 6, 6);
                g2.setColor(Color.WHITE);
                g2.drawString(stackLabel, labelX, labelY);
            }
        }

        int cursorX = slotXstart + (slotSize * slotCol);
        int cursorY = slotYstart + (slotSize * slotRow);
        g2.setColor(new Color(245, 225, 185));
        g2.setStroke(new BasicStroke(3F));
        g2.drawRoundRect(cursorX, cursorY, gp.tileSize, gp.tileSize, 10, 10);

        int dFrameX = frameX;
        int dFrameY = frameY + frameHeight;
        int dFrameWidth = frameWidth;
        int dFrameHeight = gp.tileSize * 3;
        int itemIndex = getItemIndexOnSlot();

        if (itemIndex < gp.player.getCollectedItems().size()) {
            drawSubWindow(dFrameX, dFrameY, dFrameWidth, dFrameHeight);
            Item item = gp.player.getCollectedItems().get(itemIndex);
            int stackCount = gp.player.getItemStackCount(item);
            String title = item.getDisplayName()
                    + (stackCount > 1 ? " ×" + stackCount : "");
            String body = item.getItemDescription();

            final int padding = 20;
            final int maxTextWidth = dFrameWidth - padding * 2;

            // Titolo centrato
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 22F));
            java.awt.FontMetrics titleMetrics = g2.getFontMetrics();
            int titleX = dFrameX + (dFrameWidth - titleMetrics.stringWidth(title)) / 2;
            int textY = dFrameY + padding + titleMetrics.getAscent();
            g2.drawString(title, titleX, textY);

            // Descrizione a sinistra, con ritorno a capo automatico
            float bodyFontSize = 20F;
            java.awt.FontMetrics bodyMetrics;
            ArrayList<String> wrappedLines;
            int availableBodyHeight = dFrameHeight - padding * 2 - titleMetrics.getHeight();

            do {
                g2.setFont(g2.getFont().deriveFont(Font.PLAIN, bodyFontSize));
                bodyMetrics = g2.getFontMetrics();
                wrappedLines = wrapText(body, bodyMetrics, maxTextWidth);

                if (wrappedLines.size() * bodyMetrics.getHeight() <= availableBodyHeight
                        || bodyFontSize <= 14F) {
                    break;
                }
                bodyFontSize--;
            } while (true);

            textY += titleMetrics.getDescent() + bodyMetrics.getHeight();
            for (String line : wrappedLines) {
                g2.drawString(line, dFrameX + padding, textY);
                textY += bodyMetrics.getHeight();
            }
        } else {
            drawSubWindow(dFrameX, dFrameY, dFrameWidth, dFrameHeight);
            g2.setColor(new Color(175, 170, 175));
            g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 19F));
            String emptyText = "Gli oggetti raccolti nelle stanze premio appariranno qui.";
            ArrayList<String> lines = wrapText(
                    emptyText, g2.getFontMetrics(), dFrameWidth - 40);
            int textY = dFrameY + 48;
            for (String line : lines) {
                g2.drawString(line, dFrameX + 20, textY);
                textY += g2.getFontMetrics().getHeight();
            }
        }
    }

    private String formatStat(float value) {
        return value == Math.round(value)
                ? String.valueOf(Math.round(value))
                : String.format(java.util.Locale.ROOT, "%.2f", value);
    }

    private String formatHeartUnits(int halfHearts) {
        return halfHearts % 2 == 0
                ? String.valueOf(halfHearts / 2)
                : (halfHearts / 2) + ".5";
    }

    private ArrayList<String> wrapText(String text, java.awt.FontMetrics metrics, int maxWidth) {

        ArrayList<String> lines = new ArrayList<>();
        StringBuilder currentLine = new StringBuilder();

        for (String word : text.trim().split("\\s+")) {
            String candidate = currentLine.length() == 0
                    ? word
                    : currentLine + " " + word;

            if (metrics.stringWidth(candidate) <= maxWidth) {
                currentLine.setLength(0);
                currentLine.append(candidate);
            } else {
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                }
                currentLine.setLength(0);
                currentLine.append(word);
            }
        }

        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }

        return lines;
    }

    public int getItemIndexOnSlot() {

        int itemIndex = slotCol + (slotRow * Constants.INVENTORY_COLUMNS);
        return itemIndex;

    }

    public void drawSubWindow(int x, int y, int width, int height) {

        Color c = new Color(0, 0, 0, 150); // colore nero con trasparenza
        g2.setColor(c);
        g2.fillRoundRect(x, y, width, height, 35, 35);

        c = new Color(255, 255, 255); // colore bianco
        g2.setColor(c);
        g2.setStroke(new java.awt.BasicStroke(5));
        g2.drawRoundRect(x + 5, y + 5, width - 10, height - 10, 25, 25);
    }

    public int getXforCenteredText(String text) {

        int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = gp.logicalWidth / 2 - length / 2;
        return x;
    }

    public int getXforAlignToRightText(String text, int tailX) {

        int length = (int) g2.getFontMetrics().getStringBounds(text, g2).getWidth();
        int x = tailX - length;
        return x;
    }

}
