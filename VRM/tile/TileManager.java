package VRM.tile;

import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;

import javax.imageio.ImageIO;

import VRM.main.GamePanel;
import VRM.main.UtilityTool;

public class TileManager {

    GamePanel gp;
    public Tile[] tile;
    public int mapTileNum[][];

    public TileManager(GamePanel gp) {

        this.gp = gp;

        tile = new Tile[50];
        mapTileNum = new int[gp.maxWorldCol][gp.maxWorldRow];

        getTileImage();
        loadMap("/VRM/res/maps/worldV2.txt");
    }

    public void getTileImage() {

        setup(0, "grass00", false);
        setup(1, "grass00", false);
        setup(2, "grass00", false);
        setup(3, "grass00", false);
        setup(4, "grass00", false);
        setup(5, "grass00", false);
        setup(6, "grass00", false);
        setup(7, "grass00", false);
        setup(8, "grass00", false);
        setup(9, "grass00", false);

        setup(10, "grass00", false);
        setup(11, "grass01", false);
        setup(12, "water00", true);
        setup(13, "water01", true);
        setup(14, "water02", true);
        setup(15, "water03", true);
        setup(16, "water04", true);
        setup(17, "water05", true);
        setup(18, "water06", true);
        setup(19, "water07", true);
        setup(20, "water08", true);
        setup(21, "water09", true);
        setup(22, "water10", true);
        setup(23, "water11", true);
        setup(24, "water12", true);
        setup(25, "water13", true);
        setup(26, "road00", false);
        setup(27, "road01", false);
        setup(28, "road02", false);
        setup(29, "road03", false);
        setup(30, "road04", false);
        setup(31, "road05", false);
        setup(32, "road06", false);
        setup(33, "road07", false);
        setup(34, "road08", false);
        setup(35, "road09", false);
        setup(36, "road10", false);
        setup(37, "road11", false);
        setup(38, "road12", false);
        setup(39, "earth", false);
        setup(40, "wall", true);
        setup(41, "tree", true);

    }

    public void setup(int index, String imageName, boolean collision) {

        UtilityTool uTool = new UtilityTool();

        try {

            tile[index] = new Tile();
            tile[index].image = ImageIO.read(getClass().getResourceAsStream("/VRM/res/texture/" + imageName + ".png"));
            tile[index].image = uTool.scaleImage(tile[index].image, gp.tileSize, gp.tileSize);
            tile[index].collision = collision;

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void loadMap(String filePath) {

        InputStream input = getClass().getResourceAsStream(filePath);
        if (input == null) {
            throw new IllegalArgumentException("Mappa non trovata: " + filePath);
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(input))) {
            for (int row = 0; row < gp.maxWorldRow; row++) {
                String line = reader.readLine();
                if (line == null) {
                    throw new IllegalArgumentException(
                            "La mappa " + filePath + " termina alla riga " + row);
                }

                String[] numbers = line.trim().split("\\s+");
                if (numbers.length != gp.maxWorldCol) {
                    throw new IllegalArgumentException(
                            "La riga " + row + " della mappa " + filePath
                                    + " contiene " + numbers.length + " colonne invece di "
                                    + gp.maxWorldCol);
                }

                for (int col = 0; col < gp.maxWorldCol; col++) {
                    int tileNum = Integer.parseInt(numbers[col]);
                    if (tileNum < 0 || tileNum >= tile.length || tile[tileNum] == null) {
                        throw new IllegalArgumentException(
                                "Tile non valido " + tileNum + " alle coordinate ("
                                        + col + ", " + row + ")");
                    }
                    mapTileNum[col][row] = tileNum;
                }
            }
        } catch (IOException | NumberFormatException e) {
            throw new IllegalStateException("Impossibile caricare la mappa: " + filePath, e);
        }

    }

    /**
     * I tile esterni alla mappa sono considerati solidi, così nessuna entità può
     * provocare un accesso fuori dai limiti della matrice.
     */
    public boolean isCollisionTile(int col, int row) {
        if (col < 0 || col >= gp.maxWorldCol || row < 0 || row >= gp.maxWorldRow) {
            return true;
        }

        int tileNum = mapTileNum[col][row];
        return tileNum < 0 || tileNum >= tile.length || tile[tileNum] == null
                || tile[tileNum].collision;
    }

    public void draw(Graphics2D g2) {

        int worldCol = 0;
        int worldRow = 0;
        // int x = 0;
        // int y = 0;

        while (worldCol < gp.maxWorldCol && worldRow < gp.maxWorldRow) {

            int tileNum = mapTileNum[worldCol][worldRow];

            int worldX = worldCol * gp.tileSize;
            int wolrdY = worldRow * gp.tileSize;
            int screenX = worldX - gp.player.worldX + gp.player.screenX;
            int screenY = wolrdY - gp.player.worldY + gp.player.screenY;

            if (worldX + gp.tileSize > gp.player.worldX - gp.player.screenX &&
                    worldX - gp.tileSize < gp.player.worldX + gp.player.screenX &&
                    wolrdY + gp.tileSize > gp.player.worldY - gp.player.screenY &&
                    wolrdY - gp.tileSize < gp.player.worldY + gp.player.screenY) {

                g2.drawImage(tile[tileNum].image, screenX, screenY, null);
            }

            worldCol++;

            if (worldCol == gp.maxWorldCol) {
                worldCol = 0;
                worldRow++;
            }

        }

        // g2.drawImage(tile[0].image, 0, 0, gp.tileSize, gp.tileSize, null);
        // g2.drawImage(tile[1].image, 48, 0, gp.tileSize, gp.tileSize, null);
        // g2.drawImage(tile[2].image, 96, 0, gp.tileSize, gp.tileSize, null);

    }

}
