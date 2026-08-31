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
    private final RoomBackground[] floor1ExperimentalBackgrounds;
    private final BufferedImage normalDoorOpen;
    private final BufferedImage normalDoorClosed;
    private final BufferedImage bossDoorOpen;
    private final BufferedImage bossDoorClosed;

    public RoomRenderer(GamePanel gp) {
        this.gp = gp;
        floor1ExperimentalBackgrounds = loadFloor1ExperimentalBackgrounds();
        String doorPath = Constants.FLOOR1_EXPERIMENTAL_DOOR_PATH;
        normalDoorOpen = loadDoor(doorPath + "normal_open_48x96.png");
        normalDoorClosed = loadDoor(doorPath + "normal_closed_48x96.png");
        bossDoorOpen = loadDoor(doorPath + "boss_open_48x96.png");
        bossDoorClosed = loadDoor(doorPath + "boss_closed_48x96.png");
    }

    public void draw(Graphics2D g2, Room room) {
        RoomGeometry geometry = room.getGeometry();
        Rectangle walkableBounds = geometry.getWalkableBounds();
        Color floorColor = getFloorColor(room.getType());
        int roomOffsetX = gp.getRoomOffsetX();
        int roomOffsetY = gp.getRoomOffsetY();
        RoomTextureSet textureSet = getTextureSet(room);

        boolean useExperimentalBackground = usesFloor1ExperimentalBackground();
        if (useExperimentalBackground) {
            drawFloor1ExperimentalBackground(g2, room, roomOffsetX, roomOffsetY);
        } else {
            drawFloor(g2, walkableBounds, floorColor, roomOffsetX, roomOffsetY, textureSet);
        }
        drawObstacles(g2, room, roomOffsetX, roomOffsetY);

        if (!useExperimentalBackground) {
            for (int row = 0; row < geometry.getRows(); row++) {
                for (int col = 0; col < geometry.getColumns(); col++) {
                    int screenX = roomOffsetX + col * gp.tileSize;
                    int screenY = roomOffsetY + row * gp.tileSize;

                    if (!walkableBounds.contains(col, row)) {
                        drawWallTile(g2, col, row, screenX, screenY, textureSet);
                    }
                }
            }
        }

        for (DoorDirection direction : room.getDoors()) {
            drawDoor(g2, room, direction,
                    geometry.getDoorPixelBounds(direction, gp.tileSize),
                    room.getDoorState(direction), roomOffsetX, roomOffsetY);
        }
    }

    private boolean usesFloor1ExperimentalBackground() {
        return Constants.USE_FLOOR1_EXPERIMENTAL_BACKGROUND
                && gp.getCurrentFloor().getFloorNumber() == 1;
    }

    private void drawFloor1ExperimentalBackground(Graphics2D g2, Room room,
            int offsetX, int offsetY) {
        // Il nine-slice allinea il bordo visivo ai due tile usati dalle collisioni.
        int variantIndex = Math.floorMod(room.getTextureType() - 1,
                floor1ExperimentalBackgrounds.length);
        RoomBackground background = floor1ExperimentalBackgrounds[variantIndex];
        BufferedImage image = background.image();
        int targetLeft = Constants.ROOM_WALL_THICKNESS * gp.tileSize;
        int targetTop = Constants.ROOM_WALL_THICKNESS * gp.tileSize;
        int targetRight = Constants.ORIGINAL_WIDTH - targetLeft;
        int targetBottom = Constants.ORIGINAL_HEIGHT - targetTop;

        int[] sourceX = { 0, background.left(), background.right(), image.getWidth() };
        int[] sourceY = { 0, background.top(), background.bottom(), image.getHeight() };
        int[] targetX = { offsetX, offsetX + targetLeft, offsetX + targetRight,
                offsetX + Constants.ORIGINAL_WIDTH };
        int[] targetY = { offsetY, offsetY + targetTop, offsetY + targetBottom,
                offsetY + Constants.ORIGINAL_HEIGHT };

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                g2.drawImage(image,
                        targetX[col], targetY[row], targetX[col + 1], targetY[row + 1],
                        sourceX[col], sourceY[row], sourceX[col + 1], sourceY[row + 1], null);
            }
        }
    }

    private RoomBackground[] loadFloor1ExperimentalBackgrounds() {
        String path = Constants.FLOOR1_EXPERIMENTAL_BACKGROUND_PATH;
        return new RoomBackground[] {
                loadRoomBackground(path + "room_variant_1_816x528.png", 67, 68, 749, 459),
                loadRoomBackground(path + "room_variant_2_816x528.png", 72, 87, 736, 456),
                loadRoomBackground(path + "room_variant_3_816x528.png", 67, 57, 750, 475)
        };
    }

    private RoomBackground loadRoomBackground(String path, int left, int top,
            int right, int bottom) {
        BufferedImage image = gp.resourceLoader.loadImage(
                path, Constants.ORIGINAL_WIDTH, Constants.ORIGINAL_HEIGHT);
        return new RoomBackground(image, left, top, right, bottom);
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

    private void drawDoor(Graphics2D g2, Room room, DoorDirection direction,
            Rectangle doorBounds, DoorState doorState, int roomOffsetX, int roomOffsetY) {
        int screenX = roomOffsetX + doorBounds.x;
        int screenY = roomOffsetY + doorBounds.y;

        if (usesFloor1ExperimentalBackground()) {
            Room connectedRoom = room.getConnectedRoom(direction);
            boolean leadsToBoss = room.getType() == RoomType.BOSS
                    || connectedRoom != null && connectedRoom.getType() == RoomType.BOSS;
            boolean isOpen = doorState == DoorState.OPEN;
            BufferedImage image = leadsToBoss
                    ? (isOpen ? bossDoorOpen : bossDoorClosed)
                    : (isOpen ? normalDoorOpen : normalDoorClosed);
            drawRotatedDoor(g2, image, direction, screenX, screenY,
                    doorBounds.width, doorBounds.height);
            return;
        }

        // Colori temporanei ancora usati dai piani privi di un set definitivo.
        g2.setColor(switch (doorState) {
            case OPEN -> OPEN_DOOR_COLOR;
            case CLOSED -> CLOSED_DOOR_COLOR;
            case LOCKED -> LOCKED_DOOR_COLOR;
        });
        g2.fillRect(screenX, screenY, doorBounds.width, doorBounds.height);
    }

    private BufferedImage loadDoor(String path) {
        return gp.resourceLoader.loadImage(path, gp.tileSize,
                gp.tileSize * Constants.ROOM_WALL_THICKNESS);
    }

    private void drawRotatedDoor(Graphics2D g2, BufferedImage image,
            DoorDirection direction, int x, int y, int width, int height) {
        double rotation = switch (direction) {
            case UP -> 0.0;
            case RIGHT -> Math.PI / 2.0;
            case DOWN -> Math.PI;
            case LEFT -> -Math.PI / 2.0;
        };

        Graphics2D doorGraphics = (Graphics2D) g2.create();
        doorGraphics.translate(x + width / 2.0, y + height / 2.0);
        doorGraphics.rotate(rotation);
        doorGraphics.drawImage(image, -image.getWidth() / 2, -image.getHeight() / 2, null);
        doorGraphics.dispose();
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

    private record RoomBackground(BufferedImage image, int left, int top,
            int right, int bottom) {
    }
}
