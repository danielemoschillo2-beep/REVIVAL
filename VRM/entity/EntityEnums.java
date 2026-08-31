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

    public enum EnemyRarity {
        COMMON, UNCOMMON, RARE, BOSS
    }

    public enum ProjectileAppearance {
        DEFAULT, SHOOTER, FLOOR_1_BOSS
    }

    private EntityEnums() {
        throw new UnsupportedOperationException("EntityEnums non può essere istanziata");
    }
}
