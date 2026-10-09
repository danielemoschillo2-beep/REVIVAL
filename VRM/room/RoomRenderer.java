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
    private final RoomBackground[] floor1Backgrounds = new RoomBackground[3];
    private final RoomBackground floor2Background;
    private final BufferedImage[] shopBackgrounds = new BufferedImage[3];
    private final BufferedImage floor2DoorOpen;
    private final BufferedImage floor2DoorClosed;
    private final Map<DoorDirection, DoorTextureSet> floor1Doors =
            new EnumMap<>(DoorDirection.class);

    public RoomRenderer(GamePanel gp) {
        this.gp = gp;
        for (int floor = 2; floor <= shopBackgrounds.length; floor++) {
            shopBackgrounds[floor - 1] = gp.resourceLoader.loadImage(
                    "/VRM/res/room/shops/floor" + floor + "-shop.png", 816, 528);
        }
        loadFloor1Doors();
        int[][] schoolFloorBounds = {
                {90, 104, 728, 424}, {82, 86, 732, 438}, {76, 80, 740, 442}
        };
        for (int variant = 0; variant < floor1Backgrounds.length; variant++) {
            int[] bounds = schoolFloorBounds[variant];
            floor1Backgrounds[variant] = new RoomBackground(gp.resourceLoader.loadImage(
                    "/VRM/res/room/floor1_school/refined/room-" + (variant + 1) + ".png",
                    816, 528), bounds[0], bounds[1], bounds[2], bounds[3]);
        }
        String floor2Path = "/VRM/res/room/floor2_revival/";
        floor2Background = new RoomBackground(gp.resourceLoader.loadImage(
                floor2Path + "background.png", 816, 528),
                74, 78, 740, 430);
        BufferedImage doors = gp.resourceLoader.loadImage(
                floor2Path + "doors-atlas.png", 1254, 1254);
        // Solo telaio metallico e soglia: la muratura resta quella del fondale.
        // Si escludono la cornice beige esterna e il pavimento extra dell'atlante.
        floor2DoorOpen = doors.getSubimage(60, 100, 510, 600);
        floor2DoorClosed = doors.getSubimage(687, 100, 510, 600);
    }

    public void draw(Graphics2D g2, Room room) {
        RoomGeometry geometry = room.getGeometry();
        Rectangle walkableBounds = geometry.getWalkableBounds();
        Color floorColor = getFloorColor(room.getType());
        int roomOffsetX = gp.getRoomOffsetX();
        int roomOffsetY = gp.getRoomOffsetY();
        boolean useSchoolBackground = gp.getCurrentFloor().getFloorNumber() == 1;
        boolean useShopBackground = room.getType() == RoomType.SHOP && !useSchoolBackground;
        boolean useFloor2Background = gp.getCurrentFloor().getFloorNumber() == 2;

        RoomTextureSet textureSet = useShopBackground || useSchoolBackground || useFloor2Background
                ? null : getTextureSet(room);
        if (useShopBackground) {
            g2.drawImage(shopBackgrounds[gp.getCurrentFloor().getFloorNumber() - 1],
                    roomOffsetX, roomOffsetY, null);
        } else if (useFloor2Background) {
            drawBackground(g2, floor2Background, roomOffsetX, roomOffsetY);
        } else if (useSchoolBackground) {
            int variant = Math.floorMod(room.getTextureType() - 1, floor1Backgrounds.length);
            drawBackground(g2, floor1Backgrounds[variant], roomOffsetX, roomOffsetY);
        } else {
            drawFloor(g2, walkableBounds, floorColor, roomOffsetX, roomOffsetY, textureSet);
        }
        drawObstacles(g2, room, roomOffsetX, roomOffsetY);

        if (!useShopBackground && !useSchoolBackground && !useFloor2Background) {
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

    private void drawBackground(Graphics2D g2, RoomBackground background,
            int offsetX, int offsetY) {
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

    private void drawObstacles(Graphics2D g2, Room room, int offsetX, int offsetY) {
        for (Rectangle obstacle : room.getLayout().getObstacles()) {
            int x = offsetX + obstacle.x * gp.tileSize;
            int y = offsetY + obstacle.y * gp.tileSize;
            int width = obstacle.width * gp.tileSize;
            int height = obstacle.height * gp.tileSize;

            if (gp.getCurrentFloor().getFloorNumber() == 1) {
                drawSchoolFurniture(g2, x, y, width, height);
                continue;
            }

            // Rappresentazione provvisoria sostituibile con rocce o arredi texturizzati.
            g2.setColor(new Color(20, 18, 22, 125));
            g2.fillRoundRect(x + 5, y + 8, width - 8, height - 8, 12, 12);
            g2.setColor(new Color(82, 73, 72));
            g2.fillRoundRect(x + 4, y + 3, width - 8, height - 10, 12, 12);
            g2.setColor(new Color(145, 125, 112));
            g2.drawRoundRect(x + 4, y + 3, width - 8, height - 10, 12, 12);
        }
    }

    private void drawSchoolFurniture(Graphics2D g2, int x, int y, int width, int height) {
        g2.setColor(new Color(22, 26, 24, 110));
        g2.fillRect(x + 4, y + 8, width - 4, height - 8);
        g2.setColor(new Color(0x1c303c));
        g2.fillRect(x + 4, y + 4, width - 8, height - 8);
        g2.setColor(new Color(0x365b68));
        g2.fillRect(x + 4, y + 4, width - 8, height - 16);
        g2.setColor(new Color(0xd1a767));
        g2.fillRect(x + 8, y + 8, width - 16, height - 24);
        g2.setColor(new Color(0xf3d49a));
        g2.fillRect(x + 8, y + 8, width - 16, 4);
        g2.setColor(new Color(0x9e784e));
        for (int row = y + 24; row < y + height - 16; row += 24) {
            g2.fillRect(x + 8, row, width - 16, 4);
        }
        g2.setColor(new Color(224, 209, 159));
        g2.fillRect(x + 12, y + 16, 16, 12);
        g2.setColor(new Color(60, 91, 82));
        g2.fillRect(x + width - 24, y + 16, 12, 16);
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

        if (gp.getCurrentFloor().getFloorNumber() == 2) {
            drawFloor2Door(g2, direction, doorBounds, doorState, roomOffsetX, roomOffsetY);
            return;
        }

        if (gp.getCurrentFloor().getFloorNumber() == 1) {
            Room connectedRoom = room.getConnectedRoom(direction);
            boolean leadsToBoss = room.getType() == RoomType.BOSS
                    || connectedRoom != null && connectedRoom.getType() == RoomType.BOSS;
            boolean isOpen = doorState == DoorState.OPEN;
            DoorTextureSet textures = floor1Doors.get(direction);
            BufferedImage image = textures.select(leadsToBoss, isOpen);
            Rectangle visualBounds = doorBounds;

            // Telaio e soglia mantengono lo stesso ingombro in entrambi gli stati.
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

    private void drawFloor2Door(Graphics2D g2, DoorDirection direction,
            Rectangle bounds, DoorState state, int offsetX, int offsetY) {
        BufferedImage image = state == DoorState.OPEN ? floor2DoorOpen : floor2DoorClosed;
        Graphics2D doorGraphics = (Graphics2D) g2.create();
        try {
            doorGraphics.translate(offsetX + bounds.getCenterX(), offsetY + bounds.getCenterY());
            double angle = switch (direction) {
                case UP -> 0;
                case DOWN -> Math.PI;
                case LEFT -> -Math.PI / 2;
                case RIGHT -> Math.PI / 2;
            };
            doorGraphics.rotate(angle);
            // Mantiene continua la fascia esterna del muro. Nel riferimento UP
            // il telaio parte a 36 px dal bordo e la soglia termina a 96 px.
            // La rotazione applica lo stesso raccordo alle altre tre direzioni.
            int wallDepth = Constants.ROOM_WALL_THICKNESS * gp.tileSize;
            // Il bordo inferiore del fondale è più spesso: preserva anche lì
            // la fascia beige, senza farla coprire dalla lampada del telaio.
            int outerMargin = direction == DoorDirection.DOWN
                    ? gp.tileSize : gp.tileSize * 3 / 4;
            int depth = wallDepth - outerMargin;
            int width = gp.tileSize * 3 / 2;
            doorGraphics.drawImage(image, -width / 2, -wallDepth / 2 + outerMargin,
                    width, depth, null);
        } finally {
            doorGraphics.dispose();
        }
    }

    private void loadFloor1Doors() {
        for (DoorDirection direction : DoorDirection.values()) {
            floor1Doors.put(direction, new DoorTextureSet(
                    createSchoolDoor(direction, false, true),
                    createSchoolDoor(direction, false, false),
                    createSchoolDoor(direction, true, true),
                    createSchoolDoor(direction, true, false)));
        }
    }

    /** Telaio fisso; la fascia esterna della parete resta visibile sopra la porta. */
    private BufferedImage createSchoolDoor(DoorDirection direction, boolean boss, boolean open) {
        int width = 36;
        int depth = 48;
        int top = 16;
        BufferedImage pixels = new BufferedImage(width, depth, BufferedImage.TYPE_INT_ARGB);
        Graphics2D art = pixels.createGraphics();
        art.setColor(new Color(0x203b3d));
        art.fillRect(0, top, width, depth - top);
        art.setColor(new Color(boss ? 0x745342 : 0x456260));
        art.fillRect(1, top + 1, width - 2, depth - top - 1);
        art.setColor(new Color(boss ? 0xc29a65 : 0x9da797));
        art.fillRect(1, top + 1, width - 2, 1);
        art.fillRect(1, top + 2, 1, depth - top - 3);
        art.setColor(new Color(0x172827));
        art.fillRect(5, top + 4, 26, depth - top - 4);
        art.setColor(new Color(0x263c3b));
        art.fillRect(3, top + 3, 2, depth - top - 3);
        art.fillRect(31, top + 3, 2, depth - top - 3);
        if (open) {
            art.setColor(new Color(0x3a4540));
            art.fillRect(6, depth - 7, 24, 1);
            art.setColor(new Color(0x8e7452));
            art.fillRect(6, depth - 6, 24, 6);
            art.setColor(new Color(0xba9a6c));
            art.fillRect(6, depth - 5, 24, 4);
            art.setColor(new Color(0xd1b381));
            art.fillRect(6, depth - 5, 24, 1);
        } else {
            art.setColor(new Color(boss ? 0x69493d : 0x846543));
            art.fillRect(6, top + 4, 24, depth - top - 5);
            art.setColor(new Color(boss ? 0x936650 : 0xac895d));
            art.fillRect(8, top + 6, 20, 10);
            art.fillRect(8, top + 19, 20, 10);
            art.setColor(new Color(boss ? 0xb38260 : 0xc2a077));
            art.fillRect(8, top + 6, 20, 1);
            art.fillRect(8, top + 19, 20, 1);
            art.setColor(new Color(0x58442e));
            art.fillRect(27, top + 15, 2, 3);
            art.setColor(new Color(0xd5bc81));
            art.fillRect(27, top + 15, 1, 2);
            art.setColor(new Color(0xbaa27a));
            art.fillRect(6, depth - 1, 24, 1);
        }
        if (boss) {
            art.setColor(new Color(0xd3a04b));
            art.fillRect(15, top, 6, 1);
        }
        art.dispose();
        boolean horizontal = direction == DoorDirection.LEFT || direction == DoorDirection.RIGHT;
        BufferedImage oriented = new BufferedImage(horizontal ? depth : width,
                horizontal ? width : depth, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < depth; y++) {
            for (int x = 0; x < width; x++) {
                int color = pixels.getRGB(x, y);
                switch (direction) {
                    case UP -> oriented.setRGB(x, y, color);
                    case DOWN -> oriented.setRGB(x, depth - 1 - y, color);
                    case LEFT -> oriented.setRGB(y, width - 1 - x, color);
                    case RIGHT -> oriented.setRGB(depth - 1 - y, x, color);
                }
            }
        }
        return new VRM.main.UtilityTool().scaleImage(oriented,
                oriented.getWidth() * 2, oriented.getHeight() * 2);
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
