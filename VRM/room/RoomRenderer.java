package VRM.room;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.config.Constants;
import VRM.main.GamePanel;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.DoorState;
import VRM.room.RoomEnums.RoomType;

public class RoomRenderer {

    private final GamePanel gp;
    private final RoomBackground[] floor1Backgrounds = new RoomBackground[3];
    private final RoomBackground[] floor2Backgrounds = new RoomBackground[3];
    private final RoomBackground floor2ShopBackground;
    private final RoomBackground[] floor3Backgrounds = new RoomBackground[3];
    private final RoomBackground floor3ShopBackground;
    private final DoorSprites doors;

    public RoomRenderer(GamePanel gp) {
        this.gp = gp;
        floor3ShopBackground = loadBackground("/VRM/res/room/shops/floor3-shop.png");
        doors = new DoorSprites();
        floor2ShopBackground = loadBackground("/VRM/res/room/shops/floor2-shop.png");
        for (int variant = 0; variant < floor1Backgrounds.length; variant++) {
            floor1Backgrounds[variant] = loadBackground(
                    "/VRM/res/room/floor1_school/refined/room-" + (variant + 1) + ".png");
        }
        for (int variant = 0; variant < floor2Backgrounds.length; variant++) {
            floor2Backgrounds[variant] = loadBackground(
                    "/VRM/res/room/floor2_revival/room-" + (variant + 1) + ".png");
        }

        for (int variant = 0; variant < floor3Backgrounds.length; variant++) {
            floor3Backgrounds[variant] = loadBackground(
                    "/VRM/res/room/floor3_office/room-" + (variant + 1) + ".png");
        }

    }

    private RoomBackground loadBackground(String path) {
        // Tutti i fondali condividono gli stessi riferimenti di proiezione:
        // il pavimento sorgente viene raccordato alla medesima fascia di muro.
        return new RoomBackground(gp.resourceLoader.loadImage(path, 816, 528),
                80, 88, 734, 436);
    }

    public void draw(Graphics2D g2, Room room) {
        RoomGeometry geometry = room.getGeometry();
        int roomOffsetX = gp.getRoomOffsetX();
        int roomOffsetY = gp.getRoomOffsetY();
        int floor = gp.getCurrentFloor().getFloorNumber();
        if (room.getType() == RoomType.SHOP && floor != 1) {
            if (floor == 2) {
                drawBackground(g2, floor2ShopBackground, roomOffsetX, roomOffsetY);
            } else {
                drawBackground(g2, floor3ShopBackground, roomOffsetX, roomOffsetY);
            }
        } else {
            RoomBackground background = switch (floor) {
                case 1 -> floor1Backgrounds[Math.floorMod(room.getTextureType() - 1, floor1Backgrounds.length)];
                case 2 -> floor2Backgrounds[Math.floorMod(room.getTextureType() - 1, floor2Backgrounds.length)];
                case 3 -> floor3Backgrounds[Math.floorMod(room.getTextureType() - 1, floor3Backgrounds.length)];
                default -> throw new IllegalArgumentException("Piano non valido");
            };
            drawBackground(g2, background, roomOffsetX, roomOffsetY);
        }
        drawObstacles(g2, room, roomOffsetX, roomOffsetY);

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

            drawInstitutionalFurniture(g2, x, y, width, height,
                    gp.getCurrentFloor().getFloorNumber() == 2);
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

    private void drawInstitutionalFurniture(Graphics2D g2, int x, int y, int width, int height, boolean blue) {
        g2.setColor(new Color(30, 28, 30, 100));
        g2.fillRect(x + 6, y + 8, width - 8, height - 8);
        g2.setColor(new Color(0x2b2c32));
        g2.fillRect(x + 4, y + 4, width - 8, height - 8);
        g2.setColor(new Color(blue ? 0x394954 : 0x5f6863));
        g2.fillRect(x + 6, y + 6, width - 12, height - 14);
        g2.setColor(new Color(blue ? 0x849799 : 0x939d94));
        g2.fillRect(x + 6, y + 6, width - 12, 2);
        if (height > width) {
            g2.setColor(new Color(blue ? 0x4a6676 : 0x727a72));
            g2.fillRect(x + 8, y + 10, width - 16, height / 2 - 12);
            g2.fillRect(x + 8, y + height / 2 + 2, width - 16, height / 2 - 12);
            g2.setColor(new Color(blue ? 0xc9b78d : 0xb5b9ab));
            g2.fillRect(x + width / 2 - 6, y + height / 4, 12, 2);
            g2.fillRect(x + width / 2 - 6, y + height * 3 / 4, 12, 2);
        } else {
            g2.setColor(new Color(blue ? 0xe4dcc6 : 0xc8cec2));
            g2.fillRect(x + 12, y + 14, 20, 14);
            g2.setColor(new Color(blue ? 0x496675 : 0x6e766e));
            g2.fillRect(x + width - 24, y + 14, 10, 18);
        }
    }

    private void drawDoor(Graphics2D g2, Room room, DoorDirection direction,
            Rectangle doorBounds, DoorState doorState, int roomOffsetX, int roomOffsetY) {
        int floor = gp.getCurrentFloor().getFloorNumber();
        Room connectedRoom = room.getConnectedRoom(direction);
        boolean leadsToBoss = room.getType() == RoomType.BOSS
                || connectedRoom != null && connectedRoom.getType() == RoomType.BOSS;
        BufferedImage image = doors.get(floor, direction, leadsToBoss, doorState == DoorState.OPEN);
        // Il vano coincide con la collisione; gli stipiti occupano il muro ai suoi lati.
        Rectangle visualBounds = new Rectangle(doorBounds);
        boolean vertical = direction == DoorDirection.UP || direction == DoorDirection.DOWN;
        if (vertical) {
            visualBounds.x -= gp.tileSize / 4;
            visualBounds.width += gp.tileSize / 2;
        } else {
            int frameHeight = image.getHeight() * doorBounds.width / image.getWidth();
            visualBounds.y -= (frameHeight - doorBounds.height) / 2;
            visualBounds.height = frameHeight;
        }
        g2.drawImage(image, roomOffsetX + visualBounds.x, roomOffsetY + visualBounds.y,
                visualBounds.width, visualBounds.height, null);
    }

    private record RoomBackground(BufferedImage image, int left, int top,
            int right, int bottom) {
    }

}
