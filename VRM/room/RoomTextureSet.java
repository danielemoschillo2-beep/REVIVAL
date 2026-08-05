package VRM.room;

import java.awt.image.BufferedImage;

import VRM.config.Constants;
import VRM.main.GamePanel;

public final class RoomTextureSet {

    private final BufferedImage groundTexture;
    private final BufferedImage[] wallTiles = new BufferedImage[Constants.NUM_WALL_TILES];

    public RoomTextureSet(GamePanel gp, int floorNumber, int textureType,
            int groundTextureNumber) {
        if (floorNumber <= 0 || textureType <= 0 || groundTextureNumber <= 0) {
            throw new IllegalArgumentException(
                    "Piano, tipo e numero della texture devono essere positivi");
        }

        String floorPath = Constants.ROOM_TEXTURE_BASE_PATH + "floor" + floorNumber;
        int groundWidth = gp.tileSize * Constants.GROUND_BLOCK_COLUMNS;
        int groundHeight = gp.tileSize * Constants.GROUND_BLOCK_ROWS;

        groundTexture = gp.resourceLoader.loadImage(
                floorPath + "/grounds/ground_0" + groundTextureNumber + ".png",
                groundWidth,
                groundHeight);

        String wallPath = floorPath + "/type" + textureType;
        for (int index = 0; index < wallTiles.length; index++) {
            wallTiles[index] = gp.resourceLoader.loadImage(
                    wallPath + "/tile-" + (index + 1) + ".png",
                    gp.tileSize,
                    gp.tileSize);
        }
    }

    public BufferedImage getGroundTexture() {
        return groundTexture;
    }

    public BufferedImage getWallTile(int index) {
        if (index < 0 || index >= wallTiles.length) {
            throw new IllegalArgumentException("Indice del tile di parete non valido: " + index);
        }
        return wallTiles[index];
    }
}
