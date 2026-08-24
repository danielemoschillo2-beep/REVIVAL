package VRM.room;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Configurazione immutabile degli ostacoli interni di una stanza. */
public final class RoomLayout {

    public static final RoomLayout EMPTY = new RoomLayout("vuota", List.of());

    private final String name;
    private final List<Rectangle> obstacles;

    public RoomLayout(String name, List<Rectangle> obstacles) {
        if (name == null || obstacles == null) {
            throw new IllegalArgumentException("Nome e ostacoli del layout sono obbligatori");
        }
        this.name = name;
        List<Rectangle> copies = new ArrayList<>();
        for (Rectangle obstacle : obstacles) {
            if (obstacle == null || obstacle.width <= 0 || obstacle.height <= 0) {
                throw new IllegalArgumentException("Ostacolo del layout non valido");
            }
            copies.add(new Rectangle(obstacle));
        }
        this.obstacles = Collections.unmodifiableList(copies);
    }

    public String getName() {
        return name;
    }

    public List<Rectangle> getObstacles() {
        return obstacles;
    }

    public boolean isTileBlocked(int tileX, int tileY) {
        return obstacles.stream().anyMatch(obstacle -> obstacle.contains(tileX, tileY));
    }

    public boolean isPixelPointBlocked(int pixelX, int pixelY, int tileSize) {
        for (Rectangle obstacle : obstacles) {
            Rectangle pixelBounds = new Rectangle(
                    obstacle.x * tileSize,
                    obstacle.y * tileSize,
                    obstacle.width * tileSize,
                    obstacle.height * tileSize);
            if (pixelBounds.contains(pixelX, pixelY)) {
                return true;
            }
        }
        return false;
    }
}
