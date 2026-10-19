package VRM.entity;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.HashSet;
import java.util.Set;
import javax.imageio.*;
import javax.imageio.metadata.*;
import javax.imageio.stream.ImageOutputStream;
import VRM.main.GamePanel;

/** Dopo build.sh: javac -cp bin:. -d /tmp checks/VRM/entity/FinalBossAnimationCheck.java
 *  java -Djava.awt.headless=true -cp bin:/tmp:. VRM.entity.FinalBossAnimationCheck [anteprima.gif]
 */
public final class FinalBossAnimationCheck {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static BufferedImage render(FinalBossSprite sprite) {
        BufferedImage image = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        sprite.draw(g, 0, 0, false);
        g.dispose();
        return image;
    }

    private static long hash(BufferedImage image) {
        long result = 1;
        for (int y = 0; y < image.getHeight(); y++) for (int x = 0; x < image.getWidth(); x++)
            result = result * 31 + image.getRGB(x, y);
        return result;
    }

    public static void main(String[] args) throws Exception {
        GamePanel gp = new GamePanel();
        FinalBossSprite slow = new FinalBossSprite(gp, 64, 0, 0);
        FinalBossSprite fast = new FinalBossSprite(gp, 64, 0, 0);
        for (int i = 1; i <= 20; i++) slow.update(0, i, 0, false, false);
        for (int i = 1; i <= 10; i++) fast.update(0, i * 2, 0, false, false);
        require(hash(render(slow)) == hash(render(fast)), "Gait depends on time rather than distance");
        long beforeDraws = hash(render(slow));
        for (int i = 0; i < 100; i++) render(slow);
        require(hash(render(slow)) == beforeDraws, "Repainting advances animation");

        FinalBossSprite jitter = new FinalBossSprite(gp, 64, 0, 0);
        FinalBossSprite straight = new FinalBossSprite(gp, 64, 0, 0);
        for (int i = 1; i <= 20; i++) {
            jitter.update(i % 2, 0, 0, false, false);
            straight.update(0, i, 0, false, false);
        }
        require(hash(render(jitter)) == hash(render(straight)), "One-tick turns flicker between sides");

        FinalBossSprite walk = new FinalBossSprite(gp, 64, 0, 0);
        Set<Long> poses = new HashSet<>();
        for (int i = 1; i <= 40; i++) {
            walk.update(0, i, 0, false, false);
            poses.add(hash(render(walk)));
        }
        require(poses.size() == 6, "Walk should have six distinct poses, found " + poses.size());
        walk.update(0, 40, 0, false, true);
        long frozen = hash(render(walk));
        for (int i = 0; i < 30; i++) walk.update(i, 40, 1, true, true);
        require(hash(render(walk)) == frozen, "Dying sprite keeps animating");

        for (int floor = 1; floor <= 3; floor++) {
            BossEnemy boss = new BossEnemy(gp, 350, 240, floor);
            for (int tick = 0; tick < 120; tick++) {
                boss.update();
                BufferedImage canvas = new BufferedImage(816, 528, BufferedImage.TYPE_INT_ARGB);
                Graphics2D g = canvas.createGraphics(); boss.draw(g); g.dispose();
            }
            gp.entityManager.clearProjectiles();
        }
        if (args.length > 0) preview(gp, args[0]);
        System.out.println("PASS: six walk poses, distance-based gait, stable repaint, direction jitter filtering, death freeze, all three bosses updated and rendered.");
    }

    private static void preview(GamePanel gp, String path) throws Exception {
        FinalBossSprite[] sprites = new FinalBossSprite[4];
        int[] dx = {0, -1, 1, 0}, dy = {1, 0, 0, -1};
        for (int d = 0; d < 4; d++) {
            sprites[d] = new FinalBossSprite(gp, 64, 0, 0);
            for (int tick = 1; tick <= 40; tick++) sprites[d].update(dx[d] * tick, dy[d] * tick, 0, false, false);
        }
        ImageWriter writer = ImageIO.getImageWritersByFormatName("gif").next();
        BufferedImage contact = new BufferedImage(1152, 768, BufferedImage.TYPE_INT_ARGB);
        Graphics2D cg = contact.createGraphics();
        cg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        try (ImageOutputStream out = ImageIO.createImageOutputStream(new File(path))) {
            writer.setOutput(out); writer.prepareWriteSequence(null);
            for (int step = 0; step < 40; step++) {
                BufferedImage image = new BufferedImage(768, 230, BufferedImage.TYPE_INT_RGB);
                Graphics2D g = image.createGraphics();
                g.setColor(new Color(125, 132, 128)); g.fillRect(0, 0, 768, 230);
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
                g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
                String[] labels = {"DAVANTI", "SINISTRA", "DESTRA", "DIETRO"};
                for (int d = 0; d < 4; d++) {
                    sprites[d].update(dx[d] * (41 + step), dy[d] * (41 + step), 0, false, false);
                    BufferedImage sprite = render(sprites[d]);
                    g.drawImage(sprite, d * 192, 25, 192, 192, null);
                    int[] sampleTicks = {0, 7, 14, 20, 27, 34};
                    for (int column = 0; column < sampleTicks.length; column++) {
                        if (step == sampleTicks[column]) cg.drawImage(sprite, column * 192, d * 192, 192, 192, null);
                    }
                    g.setColor(Color.WHITE); g.drawString(labels[d], d * 192 + 55, 20);
                }
                g.dispose();
                IIOMetadata meta = writer.getDefaultImageMetadata(ImageTypeSpecifier.createFromRenderedImage(image), null);
                String format = meta.getNativeMetadataFormatName();
                IIOMetadataNode root = (IIOMetadataNode) meta.getAsTree(format);
                IIOMetadataNode control = (IIOMetadataNode) root.getElementsByTagName("GraphicControlExtension").item(0);
                control.setAttribute("delayTime", step % 3 == 2 ? "1" : "2");
                control.setAttribute("disposalMethod", "none");
                if (step == 0) {
                    IIOMetadataNode apps = new IIOMetadataNode("ApplicationExtensions");
                    IIOMetadataNode loop = new IIOMetadataNode("ApplicationExtension");
                    loop.setAttribute("applicationID", "NETSCAPE"); loop.setAttribute("authenticationCode", "2.0");
                    loop.setUserObject(new byte[]{1, 0, 0}); apps.appendChild(loop); root.appendChild(apps);
                }
                meta.setFromTree(format, root);
                writer.writeToSequence(new IIOImage(image, null, meta), null);
                if (step == 0) ImageIO.write(image, "png", new File(path + ".png"));
            }
            writer.endWriteSequence();
        } finally { writer.dispose(); cg.dispose(); }
        ImageIO.write(contact, "png", new File(path + "-poses.png"));
    }
}
