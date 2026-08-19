package VRM.item;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.entity.Entity;
import VRM.entity.EntityEnums.EntityType;
import VRM.entity.Player;
import VRM.main.GamePanel;

/** Moneta fisica generata come ricompensa di una stanza COMBAT. */
public final class CoinPickup extends Entity {

    private final int value;
    private boolean collected;

    public CoinPickup(GamePanel gp, int worldX, int worldY, int value) {
        super(gp);
        this.worldX = worldX;
        this.worldY = worldY;
        this.value = Math.max(1, value);
        name = "Moneta";
        type = EntityType.ITEM;
        solidArea = new Rectangle(0, 0, 24, 24);
    }

    public boolean collect(Player player) {
        if (collected) {
            return false;
        }
        player.coin += value;
        collected = true;
        alive = false;
        return true;
    }

    public void draw(Graphics2D g2) {
        g2.setColor(new Color(110, 72, 22));
        g2.fillOval(worldX, worldY, 24, 24);
        g2.setColor(new Color(245, 195, 55));
        g2.fillOval(worldX + 3, worldY + 3, 18, 18);
        g2.setColor(new Color(255, 235, 145));
        g2.drawOval(worldX + 5, worldY + 5, 14, 14);
    }
}
