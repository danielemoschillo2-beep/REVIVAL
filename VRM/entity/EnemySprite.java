package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;
import VRM.entity.EntityEnums.Direction;
import VRM.main.GamePanel;

/** Quattro pose precalcolate alla dimensione logica: nessun filtro nel draw. */
final class EnemySprite {
    enum Motion { IDLE, MOVE, WINDUP, CHARGE }
    private record Frames(BufferedImage[][] images, BufferedImage[][] hits) {}
    private static final Map<String, Frames> CACHE = new HashMap<>();
    private final Frames frames;
    private final boolean floating;
    private boolean facingLeft;

    EnemySprite(GamePanel gp, String name, int size, int floor) {
        floating = name.equals("shooter") || name.equals("trickster");
        String path = "/VRM/res/monster/fears/floor" + floor + "/" + name + "-simple-atlas.png";
        frames = CACHE.computeIfAbsent(path + "|" + size, key -> loadFrames(gp, path, size));
    }

    private static BufferedImage hitFrame(BufferedImage pose, int size) {
        BufferedImage hit = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = hit.createGraphics();
        graphics.drawImage(pose, 0, 0, null);
        graphics.setComposite(AlphaComposite.SrcAtop);
        graphics.setColor(new Color(255, 255, 255, 190));
        graphics.fillRect(0, 0, size, size);
        graphics.dispose();
        return hit;
    }

    private static Frames loadFrames(GamePanel gp, String path, int size) {
        BufferedImage atlas = gp.resourceLoader.loadImage(path, size * 2, size * 2);
        BufferedImage[][] images = new BufferedImage[2][4];
        BufferedImage[][] hits = new BufferedImage[2][4];
        for (int index = 0; index < 4; index++) {
            BufferedImage pose = atlas.getSubimage((index % 2) * size, (index / 2) * size, size, size);
            BufferedImage hit = hitFrame(pose, size);
            images[0][index] = pose;
            hits[0][index] = hit;
            images[1][index] = mirrorHorizontally(pose);
            hits[1][index] = mirrorHorizontally(hit);
        }
        return new Frames(images, hits);
    }

    /** La testa resta in alto: gli atlanti frontali si specchiano solo sull'asse X. */
    private static BufferedImage mirrorHorizontally(BufferedImage source) {
        int width = source.getWidth();
        int height = source.getHeight();
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                result.setRGB(width - 1 - x, y, source.getRGB(x, y));
            }
        }
        return result;
    }

    static float warningProgress(int counter, int interval, int duration) {
        interval = Math.max(1, interval);
        int start = Math.max(0, interval - Math.max(1, duration));
        return Math.max(0F, Math.min(1F, (counter - start) / (float) Math.max(1, interval - start)));
    }

    void draw(Graphics2D graphics, int x, int y, boolean hit, int ticks,
            Motion motion, float warning, int recoil, Direction direction, boolean dying) {
        int frame = switch (motion) {
            case IDLE -> 0;
            case WINDUP -> 3;
            case MOVE -> switch ((ticks / 7) % 4) { case 0 -> 1; case 2 -> 2; default -> 0; };
            case CHARGE -> (ticks / 5) % 2 == 0 ? 3 : 1 + (ticks / 10) % 2;
        };
        if (dying) frame = 0;
        // Spostamenti interi: restano netti i pixel e immutata la hitbox.
        if (floating && !dying) y += (ticks / 10) % 4 == 1 ? -1 : (ticks / 10) % 4 == 3 ? 1 : 0;
        if (recoil > 4 && !dying) {
            switch (direction) {
                case UP -> y++;
                case DOWN -> y--;
                case LEFT -> x++;
                case RIGHT -> x--;
            }
        }
        // Nei movimenti verticali conserva il verso laterale, senza ribaltare il corpo.
        if (direction == Direction.LEFT) facingLeft = true;
        else if (direction == Direction.RIGHT) facingLeft = false;
        int facing = facingLeft ? 1 : 0;
        graphics.drawImage(hit ? frames.hits()[facing][frame] : frames.images()[facing][frame], x, y, null);
    }
}
