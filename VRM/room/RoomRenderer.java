package VRM.room;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import VRM.config.Constants;
import VRM.main.GamePanel;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.DoorState;
import VRM.room.RoomEnums.RoomType;

public class RoomRenderer {

    private static final Color WALL_COLOR = new Color(45, 38, 42);
    private static final Color OPEN_DOOR_COLOR = new Color(184, 137, 82);
    private static final Color CLOSED_DOOR_COLOR = new Color(105, 53, 42);
    private static final Color LOCKED_DOOR_COLOR = new Color(190, 157, 54);

    private final GamePanel gp;
    private final Map<TextureKey, RoomTextureSet> textureSets = new HashMap<>();

    public RoomRenderer(GamePanel gp) {
        this.gp = gp;
    }

    public void draw(Graphics2D g2, Room room) {
        RoomGeometry geometry = room.getGeometry();
        Rectangle walkableBounds = geometry.getWalkableBounds();
        Color floorColor = getFloorColor(room.getType());
        int roomOffsetX = gp.getRoomOffsetX();
        int roomOffsetY = gp.getRoomOffsetY();
        RoomTextureSet textureSet = getTextureSet(room);

        drawFloor(g2, walkableBounds, floorColor, roomOffsetX, roomOffsetY, textureSet);
        drawObstacles(g2, room, roomOffsetX, roomOffsetY);

        for (int row = 0; row < geometry.getRows(); row++) {
            for (int col = 0; col < geometry.getColumns(); col++) {
                int screenX = roomOffsetX + col * gp.tileSize;
                int screenY = roomOffsetY + row * gp.tileSize;

                if (!walkableBounds.contains(col, row)) {
                    drawWallTile(g2, col, row, screenX, screenY, textureSet);
                }
            }
        }

        for (DoorDirection direction : room.getDoors()) {
            drawDoor(g2, geometry.getDoorPixelBounds(direction, gp.tileSize),
                    room.getDoorState(direction), roomOffsetX, roomOffsetY);
        }
    }

    private void drawObstacles(Graphics2D g2, Room room, int offsetX, int offsetY) {
        for (Rectangle obstacle : room.getLayout().getObstacles()) {
            int x = offsetX + obstacle.x * gp.tileSize;
            int y = offsetY + obstacle.y * gp.tileSize;
            int width = obstacle.width * gp.tileSize;
            int height = obstacle.height * gp.tileSize;

            // Rappresentazione provvisoria sostituibile con rocce o arredi texturizzati.
            g2.setColor(new Color(20, 18, 22, 125));
            g2.fillRoundRect(x + 5, y + 8, width - 8, height - 8, 12, 12);
            g2.setColor(new Color(82, 73, 72));
            g2.fillRoundRect(x + 4, y + 3, width - 8, height - 10, 12, 12);
            g2.setColor(new Color(145, 125, 112));
            g2.drawRoundRect(x + 4, y + 3, width - 8, height - 10, 12, 12);
        }
    }

    private void drawFloor(Graphics2D g2, Rectangle walkableBounds, Color fallbackColor,
            int roomOffsetX, int roomOffsetY, RoomTextureSet textureSet) {
        int floorX = roomOffsetX + walkableBounds.x * gp.tileSize;
        int floorY = roomOffsetY + walkableBounds.y * gp.tileSize;
        int blockWidth = gp.tileSize * Constants.GROUND_BLOCK_COLUMNS;
        int blockHeight = gp.tileSize * Constants.GROUND_BLOCK_ROWS;
        int horizontalOverlap = gp.tileSize;
        int verticalOverlap = gp.tileSize;
        int rightX = floorX + blockWidth - horizontalOverlap;
        int bottomY = floorY + blockHeight - verticalOverlap;

        g2.setColor(fallbackColor);
        g2.fillRect(
                floorX,
                floorY,
                walkableBounds.width * gp.tileSize,
                walkableBounds.height * gp.tileSize);

        BufferedImage groundTexture = textureSet.getGroundTexture();
        int sourceWidth = groundTexture.getWidth();
        int sourceHeight = groundTexture.getHeight();

        g2.drawImage(groundTexture,
                floorX, floorY, floorX + blockWidth, floorY + blockHeight,
                0, 0, sourceWidth, sourceHeight, null);
        g2.drawImage(groundTexture,
                rightX, floorY, rightX + blockWidth, floorY + blockHeight,
                sourceWidth, 0, 0, sourceHeight, null);
        g2.drawImage(groundTexture,
                floorX, bottomY, floorX + blockWidth, bottomY + blockHeight,
                0, sourceHeight, sourceWidth, 0, null);
        g2.drawImage(groundTexture,
                rightX, bottomY, rightX + blockWidth, bottomY + blockHeight,
                sourceWidth, sourceHeight, 0, 0, null);
    }

    private void drawWallTile(Graphics2D g2, int col, int row, int screenX, int screenY,
            RoomTextureSet textureSet) {
        g2.setColor(WALL_COLOR);
        g2.fillRect(screenX, screenY, gp.tileSize, gp.tileSize);

        boolean mirrorHorizontally = col > Constants.ROOM_COLUMNS / 2;
        boolean mirrorVertically = row > Constants.ROOM_ROWS / 2;
        int tileIndex = Constants.WALL_TILE_INDEX[row][col];
        BufferedImage wallTile = textureSet.getWallTile(tileIndex);

        int sourceLeft = mirrorHorizontally ? wallTile.getWidth() : 0;
        int sourceRight = mirrorHorizontally ? 0 : wallTile.getWidth();
        int sourceTop = mirrorVertically ? wallTile.getHeight() : 0;
        int sourceBottom = mirrorVertically ? 0 : wallTile.getHeight();

        g2.drawImage(
                wallTile,
                screenX,
                screenY,
                screenX + gp.tileSize,
                screenY + gp.tileSize,
                sourceLeft,
                sourceTop,
                sourceRight,
                sourceBottom,
                null);
    }

    private void drawDoor(Graphics2D g2, Rectangle doorBounds, DoorState doorState,
            int roomOffsetX, int roomOffsetY) {
        int screenX = roomOffsetX + doorBounds.x;
        int screenY = roomOffsetY + doorBounds.y;

        // Colori temporanei per distinguere gli stati prima delle texture definitive.
        g2.setColor(switch (doorState) {
            case OPEN -> OPEN_DOOR_COLOR;
            case CLOSED -> CLOSED_DOOR_COLOR;
            case LOCKED -> LOCKED_DOOR_COLOR;
        });
        g2.fillRect(screenX, screenY, doorBounds.width, doorBounds.height);
    }

    private Color getFloorColor(RoomType roomType) {
        return switch (roomType) {
            case START -> new Color(72, 91, 78);
            case COMBAT -> new Color(100, 67, 67);
            case REWARD -> new Color(105, 92, 55);
            case SHOP -> new Color(65, 78, 105);
            case BOSS -> new Color(72, 48, 76);
        };
    }

    private RoomTextureSet getTextureSet(Room room) {
        int floorNumber = gp.getCurrentFloor().getFloorNumber();
        TextureKey key = new TextureKey(
                floorNumber, room.getTextureType(), room.getGroundTextureNumber());
        // La cache evita di ricaricare le stesse immagini a ogni fotogramma.
        return textureSets.computeIfAbsent(key, unused -> new RoomTextureSet(
                gp, key.floorNumber(), key.textureType(), key.groundTextureNumber()));
    }

    private record TextureKey(int floorNumber, int textureType, int groundTextureNumber) {
    }
}
