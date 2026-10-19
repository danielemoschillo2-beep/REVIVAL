package VRM.entity;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;

import VRM.entity.EntityEnums.EntityType;
import VRM.main.GamePanel;

/** Botola aperta generata dopo la sconfitta del boss. */
public final class FloorExit extends Entity {

    public static final int WIDTH = 64;
    public static final int HEIGHT = 48;
    private static final int TEXTURE_SIZE = 64;
    private final BufferedImage texture;

    public FloorExit(GamePanel gp, int worldX, int worldY) {
        super(gp);
        this.worldX = worldX;
        this.worldY = worldY;
        name = "Botola";
        type = EntityType.OBJECT;
        solidArea = new Rectangle(0, 0, WIDTH, HEIGHT);
        texture = gp.resourceLoader.loadImage(
                "/VRM/res/objects/floor_exit.png", TEXTURE_SIZE, TEXTURE_SIZE);
    }

    @Override
    public void draw(Graphics2D g2) {
        // Il coperchio sollevato sporge sopra l'ingombro della botola sul pavimento.
        g2.drawImage(texture, worldX, worldY - (TEXTURE_SIZE - HEIGHT), null);
    }
}
