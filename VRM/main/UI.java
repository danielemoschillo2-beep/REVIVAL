package VRM.main;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Arc2D;
import java.awt.geom.Point2D;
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
        int timer = gp.getVictoryTimer();
        float opening = Math.min(1F, timer / 165F);
        float easedOpening = 1F - (float) Math.pow(1F - opening, 3);
        int openingWidth = Math.round(gp.logicalWidth * easedOpening);
        int openingHeight = Math.round(gp.logicalHeight * easedOpening);
        int openingX = (gp.logicalWidth - openingWidth) / 2;
        int openingY = (gp.logicalHeight - openingHeight) / 2;

        // I quattro pannelli della stanza arretrano fino a lasciare spazio all'esterno.
        g2.setColor(new Color(7, 9, 16, 248));
        g2.fillRect(0, 0, gp.logicalWidth, openingY);
        g2.fillRect(0, openingY + openingHeight, gp.logicalWidth,
                gp.logicalHeight - openingY - openingHeight);
        g2.fillRect(0, openingY, openingX, openingHeight);
        g2.fillRect(openingX + openingWidth, openingY,
                gp.logicalWidth - openingX - openingWidth, openingHeight);

        if (openingWidth > 0 && openingHeight > 0) {
            g2.setPaint(new GradientPaint(
                    openingX, openingY, new Color(105, 142, 174),
                    openingX, openingY + openingHeight, new Color(237, 191, 142)));
            g2.fillRect(openingX, openingY, openingWidth, openingHeight);
            drawVictoryHorizon(openingX, openingY, openingWidth, openingHeight);
            drawBrokenLimits(openingX, openingY, openingWidth, openingHeight);
        }

        if (timer < 80) {
            return;
        }

        float textAlpha = Math.min(1F, (timer - 80) / 50F);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, textAlpha));
        int panelX = 118;
        int panelY = 138;
        int panelWidth = gp.logicalWidth - panelX * 2;
        int panelHeight = 252;
        g2.setColor(new Color(10, 14, 24, 192));
        g2.fillRoundRect(panelX, panelY, panelWidth, panelHeight, 30, 30);
        g2.setColor(new Color(244, 219, 181, 125));
        g2.setStroke(new BasicStroke(1.5F));
        g2.drawRoundRect(panelX, panelY, panelWidth, panelHeight, 30, 30);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 50F));
        g2.setColor(new Color(250, 239, 218));
        String title = "OLTRE I LIMITI";
        g2.drawString(title, getXforCenteredText(title), 218);

        g2.setColor(new Color(222, 171, 116));
        g2.fillRoundRect(gp.logicalWidth / 2 - 46, 238, 92, 3, 3, 3);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 18F));
        g2.setColor(new Color(224, 225, 224));
        String ending = "Le stanze non sono scomparse. Hai smesso di lasciarti definire da esse.";
        g2.drawString(ending, getXforCenteredText(ending), 282);

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 14F));
        g2.setColor(new Color(192, 198, 203));
        String summary = "SEED " + gp.getDungeon().getRunSeed()
                + "  ·  OGGETTI " + gp.player.getCollectedItems().size()
                + "  ·  MONETE " + gp.player.coin;
        g2.drawString(summary, getXforCenteredText(summary), 327);

        if (gp.isVictoryRestartAvailable()) {
            String restart = "INVIO   INIZIA UNA NUOVA RINASCITA";
            g2.setFont(g2.getFont().deriveFont(Font.BOLD, 16F));
            int buttonWidth = g2.getFontMetrics().stringWidth(restart) + 54;
            int buttonX = (gp.logicalWidth - buttonWidth) / 2;
            g2.setColor(new Color(204, 130, 92));
            g2.fillRoundRect(buttonX, 348, buttonWidth, 34, 17, 17);
            g2.setColor(new Color(255, 245, 228));
            g2.drawString(restart, getXforCenteredText(restart), 371);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1F));
    }

    private void drawBrokenLimits(int x, int y, int width, int height) {
        g2.setColor(new Color(252, 229, 194, 115));
        g2.setStroke(new BasicStroke(2F));
        int centerX = gp.logicalWidth / 2;
        int centerY = gp.logicalHeight / 2;
        // Crepe geometriche disegnate via codice, senza richiedere nuove texture.
        g2.drawLine(x, y + height / 3, centerX - width / 5, centerY - 18);
        g2.drawLine(x + width, y + height / 4, centerX + width / 6, centerY - 8);
        g2.drawLine(x + width / 4, y + height, centerX - 30, centerY + height / 6);
        g2.drawLine(x + width * 3 / 4, y, centerX + 20, centerY - height / 7);
        g2.setStroke(new BasicStroke(1F));
    }

    private void drawVictoryHorizon(int x, int y, int width, int height) {
        int horizonY = y + Math.round(height * 0.63F);
        g2.setColor(new Color(245, 205, 151, 95));
        g2.fillOval(gp.logicalWidth / 2 - 105, horizonY - 52, 210, 104);
        g2.setColor(new Color(35, 48, 63, 150));
        g2.fillPolygon(
                new int[] { x, x + width / 4, x + width / 2, x + width * 3 / 4, x + width },
                new int[] { y + height, horizonY - 10, horizonY + 25, horizonY - 6, y + height },
                5);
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
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 15F));
        g2.setColor(new Color(235, 230, 220));
        String status = "PIANO " + gp.getCurrentFloor().getFloorNumber()
                + "/" + Constants.NUM_FLOORS
                + "   OGGETTI " + gp.player.getCollectedItems().size()
                + "   MONETE " + gp.player.coin;
        g2.drawString(status, gp.tileSize / 2, gp.tileSize + 22);

        if (gp.getCurrentRoom().getType() == RoomType.SHOP) {
            String shopHint = "Avvicinati a un oggetto e premi INVIO per acquistarlo";
            g2.setColor(new Color(245, 220, 155));
            g2.drawString(shopHint, getXforCenteredText(shopHint), gp.logicalHeight - 18);
        } else if (gp.entityManager.getReward() instanceof FloorExit) {
            String exitHint = "Avvicinati alla discesa e premi INVIO";
            g2.setColor(new Color(205, 185, 225));
            g2.drawString(exitHint, getXforCenteredText(exitHint), gp.logicalHeight - 18);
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
        int messageY = 104;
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
        g2.setPaint(new GradientPaint(0, 0, new Color(8, 12, 23),
                gp.logicalWidth, gp.logicalHeight, new Color(47, 28, 39)));
        g2.fillRect(0, 0, gp.logicalWidth, gp.logicalHeight);

        drawTitleAtmosphere();
        drawRevivalEmblem(205, 250);

        int contentX = 382;
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 67F));
        String title = "REVIVAL";
        g2.setColor(new Color(3, 5, 11, 165));
        g2.drawString(title, contentX + 4, 114 + 5);
        g2.setColor(new Color(246, 232, 211));
        g2.drawString(title, contentX, 114);

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 16F));
        String subtitle = "ROMPERE IL CICLO, STANZA DOPO STANZA";
        g2.setColor(new Color(194, 168, 166));
        g2.drawString(subtitle, contentX + 3, 146);
        g2.setColor(new Color(201, 126, 104));
        g2.fillRoundRect(contentX + 3, 163, 78, 3, 3, 3);

        String[] options = { "NUOVA PARTITA", "SEED PERSONALIZZATO", "ESCI" };
        int menuY = 228;
        int menuWidth = 330;
        for (int index = 0; index < options.length; index++) {
            boolean selected = commandNum == index;
            int optionY = menuY + index * 59;
            g2.setFont(g2.getFont().deriveFont(selected ? Font.BOLD : Font.PLAIN, 19F));
            if (selected) {
                g2.setColor(new Color(184, 94, 84, 205));
                g2.fillRoundRect(contentX, optionY - 30, menuWidth, 43, 12, 12);
                g2.setColor(new Color(255, 242, 222));
                g2.fillRoundRect(contentX + 14, optionY - 10, 18, 2, 2, 2);
            } else {
                g2.setColor(new Color(18, 20, 31, 155));
                g2.fillRoundRect(contentX, optionY - 30, menuWidth, 43, 12, 12);
                g2.setColor(new Color(170, 168, 174));
            }
            g2.drawString(options[index], contentX + 45, optionY);
        }

        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 12F));
        g2.setColor(new Color(145, 142, 150));
        g2.drawString("SEED ATTUALE  " + Variable.SEED, contentX + 4, 404);

        g2.setColor(new Color(255, 255, 255, 24));
        g2.fillRect(0, gp.logicalHeight - 55, gp.logicalWidth, 55);
        g2.setFont(g2.getFont().deriveFont(Font.PLAIN, 13F));
        g2.setColor(new Color(168, 164, 169));
        String controls = "WASD  MOVIMENTO     FRECCE  SPARO     F11  SCHERMO INTERO";
        g2.drawString(controls, getXforCenteredText(controls), gp.logicalHeight - 24);
        if (seedEditing) {
            drawSeedEditor();
        }
        g2.setStroke(new BasicStroke(1F));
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

    private void drawTitleAtmosphere() {
        RadialGradientPaint glow = new RadialGradientPaint(
                new Point2D.Float(205, 250), 270F,
                new float[] { 0F, 0.55F, 1F },
                new Color[] {
                        new Color(184, 105, 91, 90),
                        new Color(73, 52, 72, 38),
                        new Color(7, 10, 19, 0)
                });
        g2.setPaint(glow);
        g2.fillRect(0, 0, 470, gp.logicalHeight);

        g2.setColor(new Color(225, 210, 195, 17));
        g2.setStroke(new BasicStroke(1F));
        for (int x = 18; x < gp.logicalWidth; x += 38) {
            g2.drawLine(x, 0, x, gp.logicalHeight - 55);
        }
        for (int y = 18; y < gp.logicalHeight - 55; y += 38) {
            g2.drawLine(0, y, gp.logicalWidth, y);
        }
    }

    private void drawRevivalEmblem(int centerX, int centerY) {
        g2.setStroke(new BasicStroke(9F, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(8, 10, 18, 145));
        g2.draw(new Arc2D.Float(centerX - 108, centerY - 108, 216, 216,
                38, 274, Arc2D.OPEN));
        g2.setStroke(new BasicStroke(6F, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.setColor(new Color(232, 204, 177, 220));
        g2.draw(new Arc2D.Float(centerX - 104, centerY - 104, 208, 208,
                38, 106, Arc2D.OPEN));
        g2.draw(new Arc2D.Float(centerX - 104, centerY - 104, 208, 208,
                169, 143, Arc2D.OPEN));

        g2.setColor(new Color(201, 112, 94));
        g2.fillRoundRect(centerX - 38, centerY - 58, 76, 118, 38, 38);
        g2.setColor(new Color(21, 20, 29));
        g2.fillRoundRect(centerX - 21, centerY - 37, 42, 97, 21, 21);
        g2.setColor(new Color(244, 212, 174));
        g2.fillOval(centerX - 5, centerY + 5, 10, 10);

        // Il segmento aperto dell'anello anticipa il tema della liberazione.
        g2.setStroke(new BasicStroke(3F));
        g2.drawLine(centerX + 70, centerY - 82, centerX + 104, centerY - 116);
        g2.drawLine(centerX + 82, centerY - 57, centerX + 125, centerY - 70);
        g2.setStroke(new BasicStroke(1F));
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
                gp.player.life + "/" + gp.player.maxLife,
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
            String title = item.getDisplayName();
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
