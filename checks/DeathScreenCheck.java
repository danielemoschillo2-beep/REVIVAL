import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import VRM.entity.Entity;
import VRM.entity.Player;
import VRM.main.GamePanel;
import VRM.room.Room;

/** Dopo build.sh: javac -cp bin:. -d /tmp checks/DeathScreenCheck.java
 *  java -Djava.awt.headless=true -cp bin:/tmp:. DeathScreenCheck [anteprima.png]
 */
public final class DeathScreenCheck {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static void press(GamePanel gp, int code) {
        gp.keyHandler.keyPressed(new KeyEvent(gp, KeyEvent.KEY_PRESSED,
                0, 0, code, KeyEvent.CHAR_UNDEFINED));
        gp.keyHandler.keyReleased(new KeyEvent(gp, KeyEvent.KEY_RELEASED,
                0, 0, code, KeyEvent.CHAR_UNDEFINED));
    }

    public static void main(String[] args) throws Exception {
        GamePanel gp = new GamePanel();
        gp.setSize(816, 528);
        gp.gameState = gp.playState;
        Player originalPlayer = gp.player;
        Room originalRoom = gp.getCurrentRoom();
        long seed = gp.getDungeon().getRunSeed();
        int x = gp.player.worldX, y = gp.player.worldY;
        gp.player.coin = 37;
        gp.player.life = 1;
        int[] updates = {0};
        Entity lethal = new Entity(gp) {
            @Override public void update() {
                updates[0]++;
                gp.player.receiveDamage(gp.player.maxLife + 10);
            }
        };
        gp.entityManager.addNpc(lethal);
        gp.keyHandler.moveRight = true;
        gp.keyHandler.shootUp = true;
        gp.keyHandler.enterPressed = true;
        gp.update();
        require(gp.gameState == gp.deathState && gp.player.life == 0, "Lethal damage did not trigger death");
        require(!gp.keyHandler.moveRight && !gp.keyHandler.shootUp && !gp.keyHandler.enterPressed,
                "Gameplay input remains held");
        int deathX = gp.player.worldX, deathY = gp.player.worldY;
        for (int tick = 0; tick < 90; tick++) gp.update();
        press(gp, KeyEvent.VK_W);
        press(gp, KeyEvent.VK_Q);
        require(updates[0] == 1 && gp.player.worldX == deathX && gp.player.worldY == deathY,
                "World kept updating while dead");
        require(gp.getCurrentRoom() == originalRoom, "Debug floor key worked while dead");

        if (args.length > 0) {
            BufferedImage image = new BufferedImage(816, 528, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = image.createGraphics();
            gp.paint(g); g.dispose();
            ImageIO.write(image, "png", Path.of(args[0]).toFile());
        }

        gp.entityManager.addProjectile(new Entity(gp));
        press(gp, KeyEvent.VK_R);
        require(gp.gameState == gp.playState && gp.player.life == gp.player.maxLife, "R did not revive");
        require(gp.player == originalPlayer && gp.getCurrentRoom() == originalRoom
                && gp.getDungeon().getRunSeed() == seed && gp.player.coin == 37,
                "Debug continue lost run progress");
        require(gp.player.worldX == deathX && gp.player.worldY == deathY, "Revive changed position");
        require(gp.player.invincible && gp.player.invincibleCounter == 0, "Missing revive protection");
        require(gp.entityManager.getProjectiles().isEmpty(), "Projectiles were not cleared");
        require(!gp.player.receiveDamage(100), "Damage bypassed revive protection");
        gp.entityManager.clearNpcs();
        for (int tick = 0; tick < 61; tick++) gp.update();
        require(!gp.player.invincible, "Revive protection never expires");

        gp.player.life = -5;
        gp.update();
        require(gp.gameState == gp.deathState && gp.player.life == 0, "Negative health did not trigger death");
        press(gp, KeyEvent.VK_ENTER);
        require(gp.gameState == gp.playState && gp.player != originalPlayer
                && gp.player.life == gp.player.maxLife, "Enter did not start a fresh run");
        gp.player.life = 1;
        gp.debugContinueAfterDeath();
        require(gp.player.life == 1, "Debug revive should only work on the death screen");
        System.out.println("PASS: lethal damage, frozen death state, input reset, R revive with progress preserved, temporary protection and Enter restart.");
    }
}
