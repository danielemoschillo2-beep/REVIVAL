package VRM.room;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.EnumMap;
import java.util.Map;
import VRM.main.UtilityTool;
import VRM.room.RoomEnums.DoorDirection;

/** Stipiti esterni al passaggio: stessa cornice per porta aperta, chiusa e bloccata. */
final class DoorSprites {
    private record States(BufferedImage normalOpen, BufferedImage normalClosed,
            BufferedImage bossOpen, BufferedImage bossClosed) {
        BufferedImage select(boolean boss, boolean open) {
            return boss ? (open ? bossOpen : bossClosed) : (open ? normalOpen : normalClosed);
        }
    }

    private final Map<DoorDirection, States> school = new EnumMap<>(DoorDirection.class);
    private final Map<DoorDirection, States> growth = new EnumMap<>(DoorDirection.class);
    private final Map<DoorDirection, States> office = new EnumMap<>(DoorDirection.class);

    DoorSprites() {
        for (DoorDirection direction : DoorDirection.values()) {
            school.put(direction, new States(
                    orient(school(false, true), direction), orient(school(false, false), direction),
                    orient(school(true, true), direction), orient(school(true, false), direction)));
            growth.put(direction, new States(
                    orient(institutional(true, false, true), direction), orient(institutional(true, false, false), direction),
                    orient(institutional(true, true, true), direction), orient(institutional(true, true, false), direction)));
            office.put(direction, new States(
                    orient(institutional(false, false, true), direction), orient(institutional(false, false, false), direction),
                    orient(institutional(false, true, true), direction), orient(institutional(false, true, false), direction)));
        }
    }

    BufferedImage get(int floor, DoorDirection direction, boolean boss, boolean open) {
        Map<DoorDirection, States> set = switch (floor) {
            case 1 -> school;
            case 2 -> growth;
            case 3 -> office;
            default -> throw new IllegalArgumentException("Piano non valido");
        };
        return set.get(direction).select(boss, open);
    }

    private static BufferedImage school(boolean boss, boolean open) {
        BufferedImage pixels = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = pixels.createGraphics();
        int top = 16;
        fill(g, 0x203b3d, 0, top, 48, 32);
        fill(g, boss ? 0x753e3c : 0x456260, 1, top + 1, 46, 31);
        fill(g, boss ? 0xd3ac6d : 0x9da797, 1, top + 1, 46, 1);
        fill(g, boss ? 0xd3ac6d : 0x9da797, 1, top + 2, 1, 29);
        fill(g, 0x172827, 6, top + 4, 36, 28);
        if (open) {
            fill(g, 0x3a4540, 6, 41, 36, 1);
            fill(g, 0x8e7452, 6, 42, 36, 6);
            fill(g, 0xba9a6c, 6, 43, 36, 4);
            fill(g, 0xd1b381, 6, 43, 36, 1);
        } else {
            fill(g, boss ? 0x583033 : 0x846543, 6, top + 4, 36, 27);
            if (boss) {
                fill(g, 0x8a4745, 8, 22, 14, 23);
                fill(g, 0x8a4745, 26, 22, 14, 23);
                fill(g, 0xc7a16b, 8, 25, 32, 2);
                fill(g, 0xc7a16b, 8, 39, 32, 2);
                fill(g, 0xe0c18a, 21, 32, 1, 3);
                fill(g, 0xe0c18a, 26, 32, 1, 3);
            } else {
                fill(g, 0xac895d, 8, top + 6, 32, 10);
                fill(g, 0xac895d, 8, top + 19, 32, 10);
                fill(g, 0xc2a077, 8, top + 6, 32, 1);
                fill(g, 0xc2a077, 8, top + 19, 32, 1);
                fill(g, 0x58442e, 39, top + 15, 2, 3);
                fill(g, 0xd5bc81, 39, top + 15, 1, 2);
            }
            fill(g, 0xbaa27a, 6, 47, 36, 1);
        }
        if (boss) {
            // Questi rinforzi e il sigillo restano visibili anche a vano aperto.
            fill(g, 0xd3ac6d, 3, top + 4, 1, 28);
            fill(g, 0xd3ac6d, 44, top + 4, 1, 28);
            fill(g, 0xd3ac6d, 1, 29, 5, 2);
            fill(g, 0xd3ac6d, 42, 29, 5, 2);
            fill(g, 0x352a2b, 17, 10, 14, 10);
            fill(g, 0xb68d56, 18, 11, 12, 8);
            fill(g, 0x653b3a, 19, 12, 10, 6);
            mask(g, 21, 13, 1);
        }
        g.dispose();
        return new UtilityTool().scaleImage(pixels, 96, 96);
    }

    private static void mask(Graphics2D g, int x, int y, int scale) {
        fill(g, 0xf0dfb5, x, y, 6 * scale, 4 * scale);
        fill(g, 0xf0dfb5, x + scale, y + 4 * scale, 4 * scale, scale);
        fill(g, 0x352a2b, x + scale, y + scale, scale, scale);
        fill(g, 0x352a2b, x + 4 * scale, y + scale, scale, scale);
    }

    private static BufferedImage institutional(boolean blue, boolean boss, boolean open) {
        BufferedImage image = new BufferedImage(48, 48, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        int bossFrame = blue ? 0x572e3c : 0x4c3e44;
        int bossTrim = blue ? 0xc2a26a : 0xb4aea0;
        int bossBase = blue ? 0x3e2732 : 0x393238;
        int bossPanel = blue ? 0x73394c : 0x60515b;
        int bossHighlight = blue ? 0x99596a : 0x887681;
        int bossHandle = blue ? 0xd1b47d : 0xc2beb0;
        fill(g, 0x292b30, 0, 16, 48, 32);
        fill(g, boss ? bossFrame : blue ? 0x435562 : 0x535c58, 1, 17, 46, 31);
        fill(g, boss ? bossTrim : blue ? 0x9babad : 0x99a29a, 1, 17, 46, 1);
        fill(g, boss ? bossTrim : blue ? 0x9babad : 0x99a29a, 1, 18, 1, 30);
        fill(g, 0x191e25, 6, 21, 36, 27);
        if (open) {
            fill(g, blue ? 0x626c6e : 0x5d6661, 6, 42, 36, 6);
            fill(g, blue ? 0xa4aaa3 : 0x969e96, 6, 43, 36, 4);
            fill(g, blue ? 0xc6cabe : 0xb6beb5, 6, 43, 36, 1);
        } else {
            fill(g, boss ? bossBase : blue ? 0x3e4d59 : 0x5a625d, 6, 21, 36, 26);
            fill(g, boss ? bossPanel : blue ? 0x728592 : 0x8c958d, 8, 23, 14, 22);
            fill(g, boss ? bossPanel : blue ? 0x728592 : 0x8c958d, 26, 23, 14, 22);
            fill(g, boss ? bossHighlight : blue ? 0xa2b2b6 : 0xafb6ab, 8, 23, 14, 1);
            fill(g, boss ? bossHighlight : blue ? 0xa2b2b6 : 0xafb6ab, 26, 23, 14, 1);
            fill(g, boss ? bossHandle : blue ? 0xd3c99d : 0x535c58, 20, 32, 1, 5);
            fill(g, boss ? bossHandle : blue ? 0xd3c99d : 0x535c58, 27, 32, 1, 5);
            fill(g, blue ? 0x9babad : 0x99a29a, 6, 47, 36, 1);
            if (boss) {
                fill(g, bossTrim, 8, 26, 32, 2);
                fill(g, bossTrim, 8, 40, 32, 2);
            }
        }
        if (boss) {
            fill(g, bossTrim, 3, 20, 1, 28);
            fill(g, bossTrim, 44, 20, 1, 28);
            fill(g, bossTrim, 1, 29, 5, 2);
            fill(g, bossTrim, 42, 29, 5, 2);
            fill(g, 0x292b30, 17, 10, 14, 11);
            fill(g, bossTrim, 18, 11, 12, 9);
            fill(g, bossFrame, 19, 12, 10, 7);
            mask(g, 21, 13, 1);
        }
        g.dispose();
        return new UtilityTool().scaleImage(image, 96, 96);
    }

    private static void fill(Graphics2D g, int color, int x, int y, int width, int height) {
        g.setColor(new Color(color));
        g.fillRect(x, y, width, height);
    }

    private static BufferedImage orient(BufferedImage source, DoorDirection direction) {
        int width = source.getWidth();
        int height = source.getHeight();
        boolean lateral = direction == DoorDirection.LEFT || direction == DoorDirection.RIGHT;
        BufferedImage result = new BufferedImage(lateral ? height : width,
                lateral ? width : height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) for (int x = 0; x < width; x++) {
            int color = source.getRGB(x, y);
            switch (direction) {
                case UP -> result.setRGB(x, y, color);
                case DOWN -> result.setRGB(width - 1 - x, height - 1 - y, color);
                case LEFT -> result.setRGB(y, width - 1 - x, color);
                case RIGHT -> result.setRGB(height - 1 - y, x, color);
            }
        }
        return result;
    }
}
