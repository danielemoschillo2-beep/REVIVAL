package VRM.room;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import VRM.config.Variable;
import VRM.entity.BasicEnemy;
import VRM.main.GamePanel;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.RoomType;

/** Popola in modo deterministico le stanze già create dal DungeonGenerator. */
public final class RoomContentGenerator {

    private static final long ROOM_SEED_MIXER = 0x9E3779B97F4A7C15L;
    private final GamePanel gp;

    public RoomContentGenerator(GamePanel gp) {
        this.gp = gp;
    }

    public void populate(Dungeon dungeon) {
        if (!Variable.ENABLE_COMBAT_ENEMIES) {
            return;
        }

        for (Floor floor : dungeon.getFloors()) {
            for (Room room : floor.getRoomMap().getRooms()) {
                if (room.getType() == RoomType.COMBAT) {
                    populateCombatRoom(floor, room);
                }
            }
        }
    }

    private void populateCombatRoom(Floor floor, Room room) {
        // Seed del piano e id della stanza rendono ripetibile anche il contenuto.
        long roomSeed = floor.getSeed() ^ (ROOM_SEED_MIXER * (room.getId() + 1L));
        Random random = new Random(roomSeed);
        List<Point> spawnTiles = findValidSpawnTiles(room);
        Collections.shuffle(spawnTiles, random);

        int minimum = Math.max(0, Variable.MIN_ENEMIES_PER_COMBAT_ROOM);
        int maximum = Math.max(minimum, Variable.MAX_ENEMIES_PER_COMBAT_ROOM);
        int requestedEnemies = minimum + random.nextInt(maximum - minimum + 1);
        int enemyCount = Math.min(requestedEnemies, spawnTiles.size());

        for (int index = 0; index < enemyCount; index++) {
            room.getContent().addEnemy(createEnemy(spawnTiles.get(index), room.getGeometry()));
        }
    }

    private List<Point> findValidSpawnTiles(Room room) {
        Rectangle area = room.getGeometry().getWalkableBounds();
        List<Point> validTiles = new ArrayList<>();

        // Un tile di margine evita muri; la distanza dagli ingressi protegge il giocatore.
        for (int y = area.y + 1; y < area.y + area.height - 1; y++) {
            for (int x = area.x + 1; x < area.x + area.width - 1; x++) {
                Point candidate = new Point(x, y);
                if (isFarEnoughFromEntrances(candidate, room)) {
                    validTiles.add(candidate);
                }
            }
        }
        return validTiles;
    }

    private boolean isFarEnoughFromEntrances(Point candidate, Room room) {
        int minimumDistance = Math.max(0, Variable.MIN_ENEMY_DISTANCE_FROM_ENTRANCE);
        int minimumSquaredDistance = minimumDistance * minimumDistance;

        for (DoorDirection direction : room.getDoors()) {
            Point entrance = room.getGeometry().getEntryTile(direction);
            int deltaX = candidate.x - entrance.x;
            int deltaY = candidate.y - entrance.y;
            if (deltaX * deltaX + deltaY * deltaY < minimumSquaredDistance) {
                return false;
            }
        }
        return true;
    }

    private BasicEnemy createEnemy(Point tile, RoomGeometry geometry) {
        // Il calcolo non dipende da RoomManager, che in questa fase è ancora in costruzione.
        int roomOffsetX = (gp.logicalWidth - geometry.getColumns() * gp.tileSize) / 2;
        int roomOffsetY = (gp.logicalHeight - geometry.getRows() * gp.tileSize) / 2;
        int inset = (gp.tileSize - Variable.BASIC_ENEMY_SIZE) / 2;
        int x = roomOffsetX + tile.x * gp.tileSize + inset;
        int y = roomOffsetY + tile.y * gp.tileSize + inset;
        return new BasicEnemy(gp, x, y);
    }
}
