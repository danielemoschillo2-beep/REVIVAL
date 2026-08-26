package VRM.item;

import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import VRM.config.Variable;
import VRM.entity.Enemy;
import VRM.entity.Entity;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.item.StatItem.Effect;
import VRM.main.GamePanel;

/** Applica le tabelle di drop in modo ripetibile rispetto al seed della partita. */
public final class LootSystem {

    private static final long ITEM_POOL_MIXER = 0xC6BC279692B5CC83L;
    private static long activePoolSeed = Long.MIN_VALUE;
    private static List<Effect> runItemPool = List.of();
    private static Effect lastDroppedEffect;

    public static void resetForRun(long seed) {
        activePoolSeed = seed;
        List<Effect> shuffled = new ArrayList<>(List.of(Effect.values()));
        Collections.shuffle(shuffled, new Random(seed ^ ITEM_POOL_MIXER));
        int poolSize = Math.min(shuffled.size(), Math.max(1, Variable.ITEM_TYPES_PER_RUN));
        runItemPool = List.copyOf(shuffled.subList(0, poolSize));
        lastDroppedEffect = null;
    }

    public static List<Effect> getRunItemPool() {
        ensureRunPool();
        return runItemPool;
    }

    public static void generateDrops(GamePanel gp, Enemy enemy) {
        Random random = new Random(createDropSeed(gp, enemy));
        EnemyRarity rarity = enemy.getRarity();
        int centerX = enemy.worldX + enemy.solidArea.x + enemy.solidArea.width / 2;
        int centerY = enemy.worldY + enemy.solidArea.y + enemy.solidArea.height / 2;
        int pickupSize = Math.max(1, Variable.DROPPED_PICKUP_SIZE);
        int itemSize = Math.max(1, Variable.DROPPED_ITEM_SIZE);

        if (roll(random, coinChance(gp, rarity))) {
            animateAndAdd(gp, new CoinPickup(
                    gp, centerX - pickupSize - 8, centerY - pickupSize / 2,
                    Variable.COIN_DROP_VALUE), centerX, centerY);
        }
        if (roll(random, heartChance(rarity))) {
            animateAndAdd(gp, new HealthPickup(
                    gp, centerX + 8, centerY - pickupSize / 2,
                    Variable.ITEM_HEALING_AMOUNT), centerX, centerY);
        }
        if (roll(random, itemChance(rarity))) {
            Effect effect = selectDropEffect(gp, random);
            if (effect != null) {
                animateAndAdd(gp, new StatItem(
                        gp, effect, centerX - itemSize / 2, centerY + 26),
                        centerX, centerY);
                lastDroppedEffect = effect;
            }
        }
    }

    private static void animateAndAdd(
            GamePanel gp, Entity drop, int sourceCenterX, int sourceCenterY) {
        keepInsideWalkableArea(gp, drop);
        drop.startDropAnimation(
                sourceCenterX - drop.solidArea.width / 2,
                sourceCenterY - drop.solidArea.height / 2);
        gp.entityManager.addObject(drop);
    }

    /** Mantiene il punto di arrivo del drop fuori dalle pareti della stanza. */
    private static void keepInsideWalkableArea(GamePanel gp, Entity drop) {
        Rectangle tiles = gp.getCurrentRoom().getGeometry().getWalkableBounds();
        int margin = Math.max(0, Variable.DROP_WALL_MARGIN);
        int areaX = gp.getRoomOffsetX() + tiles.x * gp.tileSize;
        int areaY = gp.getRoomOffsetY() + tiles.y * gp.tileSize;
        int areaWidth = tiles.width * gp.tileSize;
        int areaHeight = tiles.height * gp.tileSize;

        // I limiti considerano l'intera hitbox, non soltanto il punto di spawn.
        int minX = areaX + margin - drop.solidArea.x;
        int minY = areaY + margin - drop.solidArea.y;
        int maxX = areaX + areaWidth - margin
                - drop.solidArea.x - drop.solidArea.width;
        int maxY = areaY + areaHeight - margin
                - drop.solidArea.y - drop.solidArea.height;
        drop.worldX = clamp(drop.worldX, minX, maxX);
        drop.worldY = clamp(drop.worldY, minY, maxY);
    }

    private static int clamp(int value, int minimum, int maximum) {
        return Math.max(minimum, Math.min(value, Math.max(minimum, maximum)));
    }

    private static long createDropSeed(GamePanel gp, Enemy enemy) {
        long seed = Variable.SEED;
        seed ^= (long) gp.getCurrentFloor().getFloorNumber() << 48;
        seed ^= (long) gp.getCurrentRoom().getId() << 32;
        seed ^= (long) enemy.worldX * 0x9E3779B9L;
        seed ^= (long) enemy.worldY * 0x85EBCA6BL;
        return seed ^ enemy.name.hashCode();
    }

    private static boolean roll(Random random, int percentage) {
        return random.nextInt(100) < Math.max(0, Math.min(100, percentage));
    }

    private static int coinChance(GamePanel gp, EnemyRarity rarity) {
        int baseChance = switch (rarity) {
            case COMMON -> Variable.COMMON_COIN_DROP_CHANCE;
            case UNCOMMON -> Variable.UNCOMMON_COIN_DROP_CHANCE;
            case RARE -> Variable.RARE_COIN_DROP_CHANCE;
            case BOSS -> Variable.BOSS_COIN_DROP_CHANCE;
        };
        return baseChance + gp.player.getCoinDropChanceBonus();
    }

    private static int heartChance(EnemyRarity rarity) {
        return switch (rarity) {
            case COMMON -> Variable.COMMON_HEART_DROP_CHANCE;
            case UNCOMMON -> Variable.UNCOMMON_HEART_DROP_CHANCE;
            case RARE -> Variable.RARE_HEART_DROP_CHANCE;
            case BOSS -> Variable.BOSS_HEART_DROP_CHANCE;
        };
    }

    private static int itemChance(EnemyRarity rarity) {
        return switch (rarity) {
            case COMMON -> Variable.COMMON_ITEM_DROP_CHANCE;
            case UNCOMMON -> Variable.UNCOMMON_ITEM_DROP_CHANCE;
            case RARE -> Variable.RARE_ITEM_DROP_CHANCE;
            case BOSS -> Variable.BOSS_ITEM_DROP_CHANCE;
        };
    }

    private static Effect selectDropEffect(GamePanel gp, Random random) {
        ensureRunPool();
        List<Effect> candidates = runItemPool.stream()
                .filter(effect -> gp.player.getItemStackCount(effect.name())
                        < StatItem.getMaxStacks(effect))
                .toList();
        if (candidates.isEmpty()) {
            return null;
        }

        List<Effect> selectable = candidates.size() > 1 && lastDroppedEffect != null
                ? candidates.stream().filter(effect -> effect != lastDroppedEffect).toList()
                : candidates;
        int totalWeight = selectable.stream()
                .mapToInt(effect -> itemWeight(gp, effect)).sum();
        int roll = random.nextInt(Math.max(1, totalWeight));
        for (Effect effect : selectable) {
            roll -= itemWeight(gp, effect);
            if (roll < 0) {
                return effect;
            }
        }
        return selectable.get(selectable.size() - 1);
    }

    private static int itemWeight(GamePanel gp, Effect effect) {
        int baseWeight = switch (effect) {
            case MAX_LIFE -> 40;
            case DISSONANCE, COINCIDENCE, FRICTION, RESERVE -> 55;
            case REST -> 70;
            default -> 100;
        };
        int stacks = gp.player.getItemStackCount(effect.name());
        for (int index = 0; index < stacks; index++) {
            baseWeight = Math.max(1,
                    baseWeight * Variable.OWNED_ITEM_WEIGHT_PERCENT / 100);
        }
        return baseWeight;
    }

    private static void ensureRunPool() {
        if (activePoolSeed != Variable.SEED || runItemPool.isEmpty()) {
            resetForRun(Variable.SEED);
        }
    }

    private LootSystem() {
        throw new UnsupportedOperationException("LootSystem non può essere istanziato");
    }
}
