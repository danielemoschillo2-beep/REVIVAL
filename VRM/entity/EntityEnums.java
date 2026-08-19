package VRM.entity;

public final class EntityEnums {

    public enum Direction {
        UP, DOWN, LEFT, RIGHT
    }

    public enum EntityType {
        PLAYER, NPC, MONSTER, OBJECT, PROJECTILE, ITEM
    }

    public enum EnemyState {
        IDLE, CHASING, PAUSED
    }

    private EntityEnums() {
        throw new UnsupportedOperationException("EntityEnums non può essere istanziata");
    }
}
