package VRM.entity;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import VRM.entity.EntityEnums.Direction;
import VRM.main.GamePanel;

/** Ciclo a sei passi registrato ai piedi e scandito dalla distanza percorsa. */
final class FinalBossSprite {
    private record Frames(BufferedImage[][] normal, BufferedImage[][] hit) {}
    private static final Map<Integer, Frames> CACHE = new HashMap<>();
    private static final String[] VIEWS = {"front", "left", "right", "back"};
    private final Frames frames;
    private final int size;
    private int lastX, lastY, turnTicks, stillTicks, ticks;
    private Direction facing = Direction.DOWN, pendingFacing = Direction.DOWN;
    private double walkDistance;
    private float anticipation, dashLean;
    private boolean moving, dying;

    FinalBossSprite(GamePanel gp, int size, int x, int y) {
        this.size = size;
        lastX = x;
        lastY = y;
        frames = CACHE.computeIfAbsent(size, key -> load(gp, size));
    }

    private static Frames load(GamePanel gp, int size) {
        BufferedImage[][] normal = new BufferedImage[4][8];
        BufferedImage[][] hit = new BufferedImage[4][8];
        for (int view = 0; view < 4; view++) {
            BufferedImage sheet = gp.resourceLoader.loadOriginalImage(
                    "/VRM/res/monster/fears/floor3/boss-" + VIEWS[view] + "-walk-v2.png");
            int w = sheet.getWidth() / 2, h = sheet.getHeight() / 4;
            BufferedImage[] poses = new BufferedImage[8];
            int[][] bounds = new int[8][];
            int[] heights = new int[8];
            int widest = 1;
            for (int pose = 0; pose < 8; pose++) {
                poses[pose] = sheet.getSubimage(pose % 2 * w, pose / 2 * h, w, h);
                bounds[pose] = bounds(poses[pose]);
                heights[pose] = bounds[pose][3] - bounds[pose][1] + 1;
                widest = Math.max(widest, bounds[pose][2] - bounds[pose][0] + 1);
            }
            Arrays.sort(heights);
            // Una sola scala per l'intera direzione: il corpo non cambia dimensione a ogni posa.
            double scale = Math.min(size * 0.83 / heights[4], size * 0.94 / widest);
            for (int pose = 0; pose < 8; pose++) {
                normal[view][pose] = register(poses[pose], bounds[pose], size, scale);
                BufferedImage flash = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = flash.createGraphics();
                g.drawImage(normal[view][pose], 0, 0, null);
                g.setComposite(AlphaComposite.SrcAtop);
                g.setColor(new Color(255, 255, 255, 190));
                g.fillRect(0, 0, size, size);
                g.dispose();
                hit[view][pose] = flash;
            }
        }
        return new Frames(normal, hit);
    }

    private static int[] bounds(BufferedImage image) {
        int minX = image.getWidth(), minY = image.getHeight(), maxX = -1, maxY = -1;
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++) {
            if ((image.getRGB(x, y) >>> 24) < 96) continue;
            minX = Math.min(minX, x); minY = Math.min(minY, y);
            maxX = Math.max(maxX, x); maxY = Math.max(maxY, y);
        }
        if (maxX < 0) throw new IllegalArgumentException("Posa del boss vuota");
        return new int[]{minX, minY, maxX, maxY};
    }

    private static BufferedImage register(BufferedImage image, int[] b, int size, double scale) {
        int height = b[3] - b[1] + 1;
        // La testa è il riferimento orizzontale: valigetta e fogli possono oscillare.
        long sumX = 0, count = 0;
        for (int y = b[1]; y < b[1] + Math.max(1, height / 5); y++) {
            for (int x = b[0]; x <= b[2]; x++) {
                if ((image.getRGB(x, y) >>> 24) < 96) continue;
                sumX += x; count++;
            }
        }
        double anchorX = count == 0 ? (b[0] + b[2]) / 2.0 : sumX / (double) count;
        int footY = b[3];
        int radius = Math.max(1, (b[2] - b[0]) / 4);
        outer: for (int y = b[3]; y >= b[1] + height * 2 / 3; y--) {
            for (int x = Math.max(b[0], (int) anchorX - radius);
                    x <= Math.min(b[2], (int) anchorX + radius); x++) {
                if ((image.getRGB(x, y) >>> 24) >= 96) { footY = y; break outer; }
            }
        }
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = result.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        AffineTransform transform = AffineTransform.getTranslateInstance(
                Math.round(size / 2.0 - anchorX * scale), Math.round(size * 0.94 - footY * scale));
        transform.scale(scale, scale);
        g.drawImage(image, transform, null);
        g.dispose();
        return result;
    }

    void update(int x, int y, float warning, boolean dashing, boolean dying) {
        int dx = x - lastX, dy = y - lastY;
        lastX = x; lastY = y;
        this.dying = dying;
        if (dying) { moving = false; return; }
        ticks++;
        boolean wasMoving = moving;
        moving = dx != 0 || dy != 0;
        stillTicks = moving ? 0 : stillTicks + 1;
        if (moving) {
            if (!wasMoving) walkDistance = 0;
            // Un ciclo ogni 40 pixel a dimensione 64: le gambe accelerano durante lo scatto.
            walkDistance = (walkDistance + Math.hypot(dx, dy)) % (size * 0.625);
            Direction actual = Math.abs(dx) > Math.abs(dy)
                    ? (dx < 0 ? Direction.LEFT : Direction.RIGHT)
                    : (dy < 0 ? Direction.UP : Direction.DOWN);
            if (actual != pendingFacing) { pendingFacing = actual; turnTicks = 1; }
            else turnTicks++;
            // Filtra le inversioni di un solo tick quando il boss aggira un ostacolo.
            if (dashing || turnTicks >= 3) facing = actual;
        } else {
            pendingFacing = facing;
            turnTicks = 0;
        }
        anticipation += (warning - anticipation) * 0.25F;
        dashLean += ((dashing ? 1F : 0F) - dashLean) * 0.3F;
    }

    void draw(Graphics2D graphics, int x, int y, boolean hit) {
        int view = switch (facing) { case DOWN -> 0; case LEFT -> 1; case RIGHT -> 2; case UP -> 3; };
        int pose = dying ? 0 : moving ? 1 + (int) (walkDistance * 6 / (size * 0.625))
                : stillTicks >= 4 && anticipation > 0.65F ? 7 : 0;
        Graphics2D g = (Graphics2D) graphics.create();
        g.setColor(new Color(14, 17, 22, 65));
        g.fillOval(x + size / 4, y + (int) (size * 0.90), size / 2, Math.max(3, size / 10));
        double squash = dying ? 0 : dashLean * 0.035 + anticipation * 0.015;
        double breathe = !moving && !dying ? Math.sin(ticks * 0.065) * 0.007 : 0;
        g.translate(x + size / 2.0, y + size * 0.94);
        g.scale(1 + squash, 1 - squash + breathe);
        g.translate(-size / 2.0, -size * 0.94);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        g.drawImage(hit ? frames.hit()[view][pose] : frames.normal()[view][pose], 0, 0, null);
        g.dispose();
    }
}
