package VRM.room;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class Dungeon {

    private final long runSeed;
    private final List<Floor> floors;

    public Dungeon(long runSeed, List<Floor> floors) {
        if (floors == null || floors.isEmpty()) {
            throw new IllegalArgumentException("Il dungeon deve contenere almeno un piano");
        }
        this.runSeed = runSeed;
        this.floors = Collections.unmodifiableList(new ArrayList<>(floors));
    }

    public long getRunSeed() {
        return runSeed;
    }

    public List<Floor> getFloors() {
        return floors;
    }

    public Floor getFloor(int floorNumber) {
        if (floorNumber < 1 || floorNumber > floors.size()) {
            throw new IllegalArgumentException("Numero del piano non valido");
        }
        return floors.get(floorNumber - 1);
    }
}
