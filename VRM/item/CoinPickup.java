package VRM.item;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.entity.Entity;
import VRM.entity.EntityEnums.EntityType;
import VRM.entity.Player;
import VRM.config.Variable;
import VRM.main.GamePanel;

/** Moneta fisica generata come ricompensa di una stanza COMBAT. */
public final class CoinPickup extends Entity {

    private final int value;
    private final BufferedImage texture;
    private boolean collected;

    public CoinPickup(GamePanel gp, int worldX, int worldY, int value) {
        super(gp);
        this.worldX = worldX;
        this.worldY = worldY;
        this.value = Math.max(1, value);
        name = "Moneta";
        type = EntityType.ITEM;
        int size = Math.max(1, Variable.DROPPED_PICKUP_SIZE);
        solidArea = new Rectangle(0, 0, size, size);
        texture = gp.resourceLoader.loadImage("/VRM/res/items/coin.png", size, size);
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

    @Override
    public void update() {
        updateDropAnimation();
    }

    public void draw(Graphics2D g2) {
        g2.drawImage(texture, getDropDrawX(), getDropDrawY(), null);
    }
}
