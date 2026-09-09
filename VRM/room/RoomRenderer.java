package VRM.room;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

import VRM.config.Constants;
import VRM.config.Variable;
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
    private final Map<DoorDirection, DoorTextureSet> floor1Doors =
            new EnumMap<>(DoorDirection.class);

    public RoomRenderer(GamePanel gp) {
        this.gp = gp;
        floor1ExperimentalBackgrounds = loadFloor1ExperimentalBackgrounds();
        loadFloor1Doors();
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
        RoomBackground background = getFloor1Background(room);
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
        // Tagli misurati sul primo pixel del parquet, non nel battiscopa scuro.
        // Così la soglia a 96 px tocca il pavimento anche cambiando variante.
        RoomBackground[] backgrounds = new RoomBackground[Constants.FLOOR1_EXPERIMENTAL_VARIANTS];
        for (int index = 0; index < backgrounds.length; index++) {
            int[] bounds = Constants.FLOOR1_FLOOR_SOURCE_BOUNDS[index];
            int[] samples = Constants.FLOOR1_DOOR_WALL_SAMPLES[index];
            backgrounds[index] = new RoomBackground(
                    gp.resourceLoader.loadImage(path + "room_variant_" + (index + 1)
                            + "_816x528.png", Constants.ORIGINAL_WIDTH, Constants.ORIGINAL_HEIGHT),
                    bounds[0], bounds[1], bounds[2], bounds[3],
                    samples[0], samples[1], samples[2], samples[3]);
        }
        return backgrounds;
    }

    private RoomBackground getFloor1Background(Room room) {
        return floor1ExperimentalBackgrounds[Math.floorMod(room.getTextureType() - 1,
                floor1ExperimentalBackgrounds.length)];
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
            DoorTextureSet textures = floor1Doors.get(direction);
            BufferedImage image = textures.select(leadsToBoss, isOpen);
            Rectangle visualBounds = getDoorVisualBounds(direction, doorBounds);

            drawDoorWallPatch(g2, getFloor1Background(room), direction,
                    doorBounds, roomOffsetX, roomOffsetY);

            // Il margine mantiene il telaio entro lo spessore visivo della parete.
            g2.drawImage(image,
                    roomOffsetX + visualBounds.x,
                    roomOffsetY + visualBounds.y,
                    visualBounds.width, visualBounds.height, null);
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

    private void drawDoorWallPatch(Graphics2D g2, RoomBackground background,
            DoorDirection direction, Rectangle bounds, int offsetX, int offsetY) {
        BufferedImage wall = background.image();
        Rectangle sample = switch (direction) {
            case UP -> new Rectangle(background.upSampleX(), 0, 1, background.top());
            case DOWN -> new Rectangle(background.downSampleX(), background.bottom(),
                    1, wall.getHeight() - background.bottom());
            case LEFT -> new Rectangle(0, background.leftSampleY(), background.left(), 1);
            case RIGHT -> new Rectangle(background.right(), background.rightSampleY(),
                    wall.getWidth() - background.right(), 1);
        };
        // Intonaco della stessa parete: le giunte non proseguono sopra il vano.
        // Il raccordo viene applicato solo dove esiste una porta, senza toccare il parquet.
        g2.drawImage(wall,
                offsetX + bounds.x, offsetY + bounds.y,
                offsetX + bounds.x + bounds.width, offsetY + bounds.y + bounds.height,
                sample.x, sample.y, sample.x + sample.width, sample.y + sample.height, null);
    }

    private Rectangle getDoorVisualBounds(DoorDirection direction,
            Rectangle doorBounds) {
        int margin = Math.max(0, Variable.FLOOR1_DOOR_OUTER_MARGIN);
        Rectangle visualBounds = new Rectangle(doorBounds);

        // Si rimuove spazio soltanto dal bordo esterno del muro: il lato interno
        // resta coincidente con il pavimento e la porta non appare sospesa.
        switch (direction) {
            case UP -> {
                margin = Math.min(margin, visualBounds.height - 1);
                visualBounds.y += margin;
                visualBounds.height -= margin;
            }
            case DOWN -> {
                margin = Math.min(margin, visualBounds.height - 1);
                visualBounds.height -= margin;
            }
            case LEFT -> {
                margin = Math.min(margin, visualBounds.width - 1);
                visualBounds.x += margin;
                visualBounds.width -= margin;
            }
            case RIGHT -> {
                margin = Math.min(margin, visualBounds.width - 1);
                visualBounds.width -= margin;
            }
        }
        return visualBounds;
    }

    private void loadFloor1Doors() {
        loadFloor1DoorDirection(DoorDirection.UP, "up", gp.tileSize,
                gp.tileSize * Constants.ROOM_WALL_THICKNESS);
        loadFloor1DoorDirection(DoorDirection.DOWN, "down", gp.tileSize,
                gp.tileSize * Constants.ROOM_WALL_THICKNESS);
        loadFloor1DoorDirection(DoorDirection.LEFT, "left",
                gp.tileSize * Constants.ROOM_WALL_THICKNESS, gp.tileSize);
        loadFloor1DoorDirection(DoorDirection.RIGHT, "right",
                gp.tileSize * Constants.ROOM_WALL_THICKNESS, gp.tileSize);
    }

    private void loadFloor1DoorDirection(DoorDirection direction, String suffix,
            int width, int height) {
        String path = Constants.FLOOR1_EXPERIMENTAL_DOOR_PATH;
        String dimensions = width + "x" + height + ".png";
        floor1Doors.put(direction, new DoorTextureSet(
                gp.resourceLoader.loadImage(
                        path + "normal_open_" + suffix + "_" + dimensions, width, height),
                gp.resourceLoader.loadImage(
                        path + "normal_closed_" + suffix + "_" + dimensions, width, height),
                gp.resourceLoader.loadImage(
                        path + "boss_open_" + suffix + "_" + dimensions, width, height),
                gp.resourceLoader.loadImage(
                        path + "boss_closed_" + suffix + "_" + dimensions, width, height)));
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
            int right, int bottom, int upSampleX, int downSampleX,
            int leftSampleY, int rightSampleY) {
    }

    private record DoorTextureSet(BufferedImage normalOpen,
            BufferedImage normalClosed, BufferedImage bossOpen,
            BufferedImage bossClosed) {

        private BufferedImage select(boolean boss, boolean open) {
            if (boss) {
                return open ? bossOpen : bossClosed;
            }
            return open ? normalOpen : normalClosed;
        }
    }
}
