package VRM.room;

public final class RoomEnums {

    public enum RoomType {
        START, COMBAT, REWARD, SHOP, BOSS
    }

    public enum RoomState {
        UNEXPLORED, ACTIVE, COMPLETED
    }

    public enum RoomVisibility {
        HIDDEN, DISCOVERED, VISITED
    }

    public enum DoorState {
        OPEN, CLOSED, LOCKED
    }

    public enum FloorState {
        LOCKED, ACTIVE, COMPLETED
    }

    public enum DoorDirection {
        UP, DOWN, LEFT, RIGHT;

        public DoorDirection opposite() {
            return switch (this) {
                case UP -> DOWN;
                case DOWN -> UP;
                case LEFT -> RIGHT;
                case RIGHT -> LEFT;
            };
        }
    }

    private RoomEnums() {
        throw new UnsupportedOperationException("RoomEnums non può essere istanziata");
    }
}
