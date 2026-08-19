package VRM.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;

import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/** Uscita provvisoria generata dopo la sconfitta del boss. */
public final class FloorExit extends Entity {

    public FloorExit(GamePanel gp, int worldX, int worldY) {
        super(gp);
        this.worldX = worldX;
        this.worldY = worldY;
        name = "Discesa";
        type = EntityType.OBJECT;
        solidArea = new Rectangle(0, 0, 44, 34);
    }

    public void draw(Graphics2D g2) {
        g2.setColor(new Color(18, 15, 22));
        g2.fillOval(worldX, worldY, 44, 34);
        g2.setColor(new Color(135, 115, 145));
        g2.drawOval(worldX, worldY, 44, 34);
        for (int step = 0; step < 3; step++) {
            g2.drawLine(worldX + 9 + step * 4, worldY + 11 + step * 5,
                    worldX + 35 - step * 4, worldY + 11 + step * 5);
        }
    }
}
