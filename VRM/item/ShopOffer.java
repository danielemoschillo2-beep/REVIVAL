package VRM.item;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.entity.Entity;
import VRM.entity.EntityEnums.EntityType;
import VRM.entity.Player;
import VRM.main.GamePanel;

/** Associa un oggetto a prezzo e stato di vendita persistenti. */
public final class ShopOffer extends Entity {

    public enum PurchaseResult {
        PURCHASED, NOT_ENOUGH_COINS, INVENTORY_FULL, ITEM_LIMIT,
        CANNOT_USE, ALREADY_SOLD
    }

    private final Item item;
    private final int price;
    private boolean sold;

    public ShopOffer(GamePanel gp, Item item, int price) {
        super(gp);
        if (item == null) {
            throw new IllegalArgumentException("L'offerta deve contenere un oggetto");
        }
        this.item = item;
        this.price = Math.max(0, price);
        worldX = item.worldX;
        worldY = item.worldY;
        type = EntityType.ITEM;
        solidArea = new Rectangle(0, 0, item.solidArea.width, item.solidArea.height);
    }

    public PurchaseResult purchase(Player player) {
        if (sold) {
            return PurchaseResult.ALREADY_SOLD;
        }
        if (player.coin < price) {
            return PurchaseResult.NOT_ENOUGH_COINS;
        }
        if (!item.canBeCollected(player)) {
            return PurchaseResult.CANNOT_USE;
        }
        if (item.isStoredInInventory()
                && player.getItemStackCount(item) >= item.getMaxStacks()) {
            return PurchaseResult.ITEM_LIMIT;
        }
        if (!player.acquireItem(item)) {
            return PurchaseResult.INVENTORY_FULL;
        }
        player.coin -= price;
        sold = true;
        alive = false;
        return PurchaseResult.PURCHASED;
    }

    public void draw(Graphics2D g2) {
        if (sold) {
            return;
        }
        item.drawIcon(g2, worldX, worldY, solidArea.width);
        Font previousFont = g2.getFont();
        g2.setFont(previousFont.deriveFont(Font.BOLD, 15F));
        String label = price + " monete";
        int labelX = worldX + (solidArea.width - g2.getFontMetrics().stringWidth(label)) / 2;
        g2.setColor(new Color(20, 15, 12, 190));
        g2.fillRoundRect(labelX - 5, worldY + solidArea.height + 5,
                g2.getFontMetrics().stringWidth(label) + 10, 21, 8, 8);
        g2.setColor(new Color(250, 205, 70));
        g2.drawString(label, labelX, worldY + solidArea.height + 21);
        g2.setFont(previousFont);
    }

    public Item getItem() {
        return item;
    }

    public int getPrice() {
        return price;
    }

    public boolean isSold() {
        return sold;
    }
}
