package VRM.main;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.Entity;
import VRM.oggetti.OBJ_Heart;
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

    public UI(GamePanel gp) {
        this.gp = gp;

        arial_40 = new Font("Arial", Font.PLAIN, 30);
        arial_80B = new Font("Arial", Font.BOLD, 80);

        // HUB OGGETTI

        Entity heart = new OBJ_Heart(gp);
        heart_full = heart.image;
        heart_half = heart.image2;
        heart_blank = heart.image3;
    }

    public void addMessage(String text) {

        message.add(text);
        messageCounter.add(0);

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
            drawMinimap();
            drawMessage();
        }
        // Pausa
        if (gp.gameState == gp.pauseState) {
            drawPlayerLife();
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

        int messageX = gp.tileSize;
        int messageY = gp.tileSize * 4;
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 32F));

        for (int i = 0; i < message.size(); i++) {

            if (message.get(i) != null) {

                g2.setColor(Color.white);
                g2.drawString(message.get(i), messageX, messageY);

                int counter = messageCounter.get(i) + 1;
                messageCounter.set(i, counter); // set il contattore a seconda dell'array
                messageY += 50;

                if (messageCounter.get(i) > 180) {
                    message.remove(i);
                    messageCounter.remove(i);
                }
            }

        }

    }

    public void drawTitleScreen() {

        g2.setColor(Color.black);
        g2.fillRect(0, 0, gp.logicalWidth, gp.logicalHeight);

        // Titolo
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 80F));
        String text = "PANICO F REAL";
        int x = getXforCenteredText(text);
        int y = gp.tileSize * 3;

        // Ombra
        g2.setColor(Color.gray);
        g2.drawString(text, x + 5, y + 5);

        // Testo
        g2.setColor(Color.white);
        g2.drawString(text, x, y);

        // Immagine
        x = gp.logicalWidth / 2 - (gp.tileSize * 2) / 2;
        y += gp.tileSize * 2;
        g2.drawImage(gp.player.down1, x, y, gp.tileSize * 2, gp.tileSize * 2, null);

        // MENU
        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 48F));

        text = "NUOVO GIOCO";
        x = getXforCenteredText(text);
        y += gp.tileSize * 3.5;
        g2.drawString(text, x, y);
        if (commandNum == 0) {
            g2.drawString(">", x - gp.tileSize, y);
        }

        text = "CARICA PARTITA";
        x = getXforCenteredText(text);
        y += gp.tileSize;
        g2.drawString(text, x, y);
        if (commandNum == 1) {
            g2.drawString(">", x - gp.tileSize, y);
        }

        text = "ESCI";
        x = getXforCenteredText(text);
        y += gp.tileSize;
        g2.drawString(text, x, y);
        if (commandNum == 2) {
            g2.drawString(">", x - gp.tileSize, y);
        }
    }

    public void drawPauseScreen() {

        g2.setFont(g2.getFont().deriveFont(Font.BOLD, 80F));
        String text = "PAUSED";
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

        // Creare un quadretto
        final int frameX = gp.tileSize;
        final int frameY = gp.tileSize;
        final int frameWidth = gp.tileSize * 5;
        final int frameHeight = gp.tileSize * 10;
        drawSubWindow(frameX, frameY, frameWidth, frameHeight);

        // Testo
        g2.setColor(Color.white);
        g2.setFont(g2.getFont().deriveFont(25F));

        int textX = frameX + 20;
        int textY = frameY + gp.tileSize;
        final int lineHeight = 38;
        final int equipmentGap = 10;

        // Nomi
        g2.drawString("Level", textX, textY);
        textY += lineHeight;
        g2.drawString("Life", textX, textY);
        textY += lineHeight;
        g2.drawString("Strength", textX, textY);
        textY += lineHeight;
        g2.drawString("Dexterity", textX, textY);
        textY += lineHeight;
        g2.drawString("Attack", textX, textY);
        textY += lineHeight;
        g2.drawString("Defence", textX, textY);
        textY += lineHeight;
        g2.drawString("Exp", textX, textY);
        textY += lineHeight;
        g2.drawString("Next Level", textX, textY);
        textY += lineHeight;
        g2.drawString("Coin", textX, textY);
        textY += lineHeight + equipmentGap;
        g2.drawString("Weapon", textX, textY);
        textY += lineHeight;
        g2.drawString("Shield", textX, textY);
        textY += lineHeight;

        // Valori
        int tailX = (frameX + frameWidth) - 30;
        // Reset textY
        textY = frameY + gp.tileSize;
        String value;

        value = String.valueOf(gp.player.level);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.life + "/" + gp.player.maxLife);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.strength);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.dexterity);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.attack);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.defense);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.exp);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.nextLevelExp);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight;

        value = String.valueOf(gp.player.coin);
        textX = getXforAlignToRightText(value, tailX);
        g2.drawString(value, textX, textY);
        textY += lineHeight + equipmentGap;

        g2.drawImage(gp.player.currentWeapon.down1,
                tailX - gp.tileSize,
                textY - gp.tileSize + 10,
                null);
        textY += lineHeight;
        g2.drawImage(gp.player.currentShield.down1,
                tailX - gp.tileSize,
                textY - gp.tileSize + 10,
                null);

    }

    public void drawInventory() {

        // Quadretto
        int frameX = gp.tileSize * 9;
        int frameY = gp.tileSize;
        int frameHeight = gp.tileSize * 5;
        int frameWidth = gp.tileSize * 6;
        drawSubWindow(frameX, frameY, frameWidth, frameHeight);

        // slot
        final int slotColumns = Constants.INVENTORY_COLUMNS;
        final int slotRows = Constants.INVENTORY_ROWS;
        int slotSize = gp.tileSize + 3;
        int gridWidth = (slotColumns - 1) * slotSize + gp.tileSize;
        int gridHeight = (slotRows - 1) * slotSize + gp.tileSize;
        final int slotXstart = frameX + (frameWidth - gridWidth) / 2;
        final int slotYstart = frameY + (frameHeight - gridHeight) / 2;

        // Items
        for (int i = 0; i < gp.player.inventory.size(); i++) {
            int itemCol = i % slotColumns;
            int itemRow = i / slotColumns;
            int itemX = slotXstart + itemCol * slotSize;
            int itemY = slotYstart + itemRow * slotSize;

            g2.drawImage(gp.player.inventory.get(i).down1, itemX, itemY, null);
        }

        // cursore
        int cursorX = slotXstart + (slotSize * slotCol);
        int cursorY = slotYstart + (slotSize * slotRow);
        int cursorWidth = gp.tileSize;
        int cursorHeight = gp.tileSize;
        // Disegna cursore
        g2.setColor(Color.white);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(cursorX, cursorY, cursorWidth, cursorHeight, 10, 10);

        // descrizione
        int dFrameX = frameX;
        int dFrameY = frameY + frameHeight;
        int dFrameWidth = frameWidth;
        int dFrameHeight = gp.tileSize * 3;

        int itemIndex = getItemIndexOnSlot();

        if (itemIndex < gp.player.inventory.size()) {

            drawSubWindow(dFrameX, dFrameY, dFrameWidth, dFrameHeight);

            String description = gp.player.inventory.get(itemIndex).description;
            String[] sections = description.split("\n", 2);
            String title = sections[0];
            String body = sections.length > 1 ? sections[1] : "";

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
        }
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
