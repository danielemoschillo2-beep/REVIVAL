package VRM.item;

import java.awt.Color;

import VRM.config.Variable;
import VRM.entity.Player;
import VRM.main.GamePanel;

/** Cura acquistabile che viene consumata immediatamente. */
public final class HealingItem extends Item {

    public HealingItem(GamePanel gp, int worldX, int worldY) {
        super(gp, "HEALING", "Tregua",
                "Recupera un cuore senza occupare l'inventario.",
                "+1 cuore", new Color(205, 80, 100),
                "/VRM/res/items/healing.png", worldX, worldY);
    }

    protected void applyEffect(Player player) {
        player.heal(Variable.ITEM_HEALING_AMOUNT);
    }

    public boolean canBeCollected(Player player) {
        return super.canBeCollected(player) && player.life < player.maxLife;
    }

    public boolean isStoredInInventory() {
        return false;
    }
}
