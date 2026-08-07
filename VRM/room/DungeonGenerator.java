package VRM.room;

import java.util.ArrayList;
import java.util.List;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.room.RoomEnums.FloorState;

public final class DungeonGenerator {

    private static final long FLOOR_SEED_MULTIPLIER = 0x9E3779B97F4A7C15L;
    private final MapGenerator mapGenerator = new MapGenerator();

    public Dungeon generate(long runSeed) {
        List<Floor> floors = new ArrayList<>();

        // I tre piani vengono creati prima che il giocatore inizi la partita.
        for (int floorNumber = 1; floorNumber <= Constants.NUM_FLOORS; floorNumber++) {
            long floorSeed = createFloorSeed(runSeed, floorNumber);
            RoomMap roomMap = mapGenerator.generate(
                    Variable.ROOMS_PER_FLOOR, floorSeed, floorNumber);
            FloorState state = floorNumber == 1 ? FloorState.ACTIVE : FloorState.LOCKED;
            floors.add(new Floor(floorNumber, floorSeed, roomMap, state));
        }
        return new Dungeon(runSeed, floors);
    }

    private long createFloorSeed(long runSeed, int floorNumber) {
        // Il mescolamento separa i piani mantenendo riproducibile la partita.
        long value = runSeed ^ (FLOOR_SEED_MULTIPLIER * floorNumber);
        value ^= value >>> 30;
        value *= 0xBF58476D1CE4E5B9L;
        value ^= value >>> 27;
        value *= 0x94D049BB133111EBL;
        return value ^ (value >>> 31);
    }
}
