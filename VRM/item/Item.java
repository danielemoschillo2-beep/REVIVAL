package VRM.item;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.entity.Entity;
import VRM.entity.EntityEnums.EntityType;
import VRM.entity.Player;
import VRM.config.Variable;
import VRM.main.GamePanel;

/**
 * Oggetto passivo raccolto una sola volta e conservato per l'intera partita.
 */
public abstract class Item extends Entity {

    private final String id;
    private final String displayName;
    private final String itemDescription;
    private final String bonusDescription;
    private final Color color;
    private final BufferedImage icon;
    private boolean collected;

    protected Item(GamePanel gp, String id, String displayName,
            String itemDescription, String bonusDescription,
            Color color, String texturePath, int worldX, int worldY) {
        super(gp);
        this.id = id;
        this.displayName = displayName;
        this.itemDescription = itemDescription;
        this.bonusDescription = bonusDescription;
        this.color = color;
        this.icon = texturePath == null ? null
                : gp.resourceLoader.loadImage(texturePath,
                        Variable.DROPPED_ITEM_SIZE, Variable.DROPPED_ITEM_SIZE);
        this.worldX = worldX;
        this.worldY = worldY;
        name = displayName;
        type = EntityType.ITEM;
        solidArea = new Rectangle(0, 0,
                Variable.DROPPED_ITEM_SIZE, Variable.DROPPED_ITEM_SIZE);
    }

    public final boolean collect(Player player) {
        if (collected || !canBeCollected(player)) {
            return false;
        }
        applyEffect(player);
        collected = true;
        alive = false;
        return true;
    }

    protected abstract void applyEffect(Player player);

    @Override
    public final void update() {
        updateDropAnimation();
    }

    public boolean canBeCollected(Player player) {
        return !collected;
    }

    public final void draw(Graphics2D g2) {
        drawIcon(g2, getDropDrawX(), getDropDrawY(), solidArea.width);
    }

    public final void drawIcon(Graphics2D g2, int x, int y, int iconSize) {
        if (icon != null) {
            g2.drawImage(icon, x, y, iconSize, iconSize, null);
            return;
        }
        int padding = Math.max(3, iconSize / 7);
        g2.setColor(new Color(20, 22, 32, 210));
        g2.fillRoundRect(x, y, iconSize, iconSize, 12, 12);
        g2.setColor(color);
        g2.fillOval(x + padding, y + padding,
                iconSize - padding * 2, iconSize - padding * 2);
        g2.setColor(Color.WHITE);
        g2.drawOval(x + padding, y + padding,
                iconSize - padding * 2, iconSize - padding * 2);
    }

    public String getId() {
        return id;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getItemDescription() {
        return itemDescription;
    }

    public String getBonusDescription() {
        return bonusDescription;
    }

    public int getMaxStacks() {
        return 1;
    }

    /**
     * Le cure hanno effetto immediato e non occupano uno spazio nell'inventario.
     */
    public boolean isStoredInInventory() {
        return true;
    }
}
