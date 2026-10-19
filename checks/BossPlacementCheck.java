import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import VRM.config.Variable;
import VRM.room.*;
import VRM.room.RoomEnums.RoomType;

/** javac -cp bin:. -d /tmp checks/BossPlacementCheck.java
 *  java -cp bin:/tmp:. BossPlacementCheck
 */
public final class BossPlacementCheck {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static Map<Room, Integer> distances(Room start) {
        Map<Room, Integer> result = new HashMap<>();
        ArrayDeque<Room> pending = new ArrayDeque<>();
        result.put(start, 0);
        pending.add(start);
        while (!pending.isEmpty()) {
            Room room = pending.remove();
            for (Room next : room.getConnections().values()) {
                if (!result.containsKey(next)) {
                    result.put(next, result.get(room) + 1);
                    pending.add(next);
                }
            }
        }
        return result;
    }

    private static String signature(RoomMap map) {
        StringBuilder result = new StringBuilder();
        for (Room room : map.getRooms()) {
            result.append(room.getId()).append(':').append(room.getType()).append('@')
                    .append(room.getMapX()).append(',').append(room.getMapY()).append(';');
        }
        return result.toString();
    }

    private static int verify(long seed) {
        Dungeon dungeon = new DungeonGenerator().generate(seed);
        Dungeon repeated = new DungeonGenerator().generate(seed);
        int checked = 0;
        for (Floor floor : dungeon.getFloors()) {
            RoomMap map = floor.getRoomMap();
            Room start = map.getStartRoom();
            Map<Room, Integer> distances = distances(start);
            require(map.getRooms().size() == Variable.ROOMS_PER_FLOOR, "Room count: " + seed);
            require(distances.size() == map.getRooms().size(), "Disconnected map: " + seed);
            for (RoomType type : new RoomType[]{RoomType.START, RoomType.BOSS, RoomType.SHOP, RoomType.REWARD}) {
                require(map.getRooms().stream().filter(room -> room.getType() == type).count() == 1,
                        "Missing or duplicate special room: " + seed + ", " + type);
            }
            Room boss = map.getRooms().stream().filter(room -> room.getType() == RoomType.BOSS).findFirst().orElseThrow();
            int mapDistance = Math.abs(boss.getMapX() - start.getMapX())
                    + Math.abs(boss.getMapY() - start.getMapY());
            require(distances.get(boss) >= Variable.MIN_BOSS_DISTANCE, "Boss path too short: " + seed);
            require(mapDistance >= Variable.MIN_BOSS_DISTANCE, "Boss too close on map: " + seed);
            require(boss.getDoors().size() == 1, "Boss not at branch end: " + seed);
            int farthestEligible = map.getRooms().stream()
                    .filter(room -> room.getDoors().size() == 1)
                    .filter(room -> Math.abs(room.getMapX() - start.getMapX())
                            + Math.abs(room.getMapY() - start.getMapY()) >= Variable.MIN_BOSS_DISTANCE)
                    .mapToInt(distances::get).max().orElseThrow();
            require(distances.get(boss) == farthestEligible, "Farther eligible boss room exists: " + seed);
            require(signature(map).equals(signature(repeated.getFloors().get(floor.getFloorNumber() - 1).getRoomMap())),
                    "Non-deterministic generation: " + seed);
            checked++;
        }
        return checked;
    }

    public static void main(String[] args) {
        int floors = verify(1792084058723L);
        for (int seed = 0; seed < 1000; seed++) floors += verify(seed);
        System.out.println("PASS: seed 1792084058723 e 1000 altri seed; " + floors
                + " piani con boss distante sulla mappa e lungo il percorso, terminale e riproducibile.");
    }
}
