package VRM.item;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.entity.Entity;
import VRM.entity.EntityEnums.EntityType;
import VRM.entity.Player;
import VRM.config.Variable;
import VRM.main.GamePanel;

/** Piccola cura raccolta direttamente dal pavimento della stanza. */
public final class HealthPickup extends Entity {

    private final int healingAmount;
    private final BufferedImage texture;
    private boolean collected;

    public HealthPickup(GamePanel gp, int worldX, int worldY, int healingAmount) {
        super(gp);
        this.worldX = worldX;
        this.worldY = worldY;
        this.healingAmount = Math.max(1, healingAmount);
        name = "Scheggia";
        type = EntityType.ITEM;
        int size = Math.max(1, Variable.DROPPED_PICKUP_SIZE);
        solidArea = new Rectangle(0, 0, size, size);
        texture = gp.resourceLoader.loadImage(
                "/VRM/res/items/health_pickup.png", size, size);
    }

    public boolean collect(Player player) {
        if (collected || !player.heal(healingAmount)) {
            return false;
        }
        collected = true;
        alive = false;
        return true;
    }

    @Override
    public void update() {
        updateDropAnimation();
    }

    @Override
    public void draw(Graphics2D g2) {
        g2.drawImage(texture, getDropDrawX(), getDropDrawY(), null);
    }
}
