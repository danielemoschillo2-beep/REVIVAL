package VRM.room;

import VRM.room.RoomEnums.FloorState;

public final class Floor {

    private final int floorNumber;
    private final long seed;
    private final RoomMap roomMap;
    private FloorState state;

    public Floor(int floorNumber, long seed, RoomMap roomMap, FloorState state) {
        if (floorNumber <= 0 || roomMap == null || state == null) {
            throw new IllegalArgumentException("I dati del piano non sono validi");
        }
        this.floorNumber = floorNumber;
        this.seed = seed;
        this.roomMap = roomMap;
        this.state = state;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public long getSeed() {
        return seed;
    }

    public RoomMap getRoomMap() {
        return roomMap;
    }

    public FloorState getState() {
        return state;
    }

    public void setState(FloorState state) {
        if (state == null) {
            throw new IllegalArgumentException("Lo stato del piano non può essere null");
        }
        this.state = state;
    }
}
