package VRM.room;

public enum DoorDirection {
    UP,
    DOWN,
    LEFT,
    RIGHT;

    public DoorDirection opposite() {
        return switch (this) {
            case UP -> DOWN;
            case DOWN -> UP;
            case LEFT -> RIGHT;
            case RIGHT -> LEFT;
        };
    }
}
