package VRM.room;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Iterator;
import java.util.Random;

import VRM.config.Variable;
import VRM.entity.BasicEnemy;
import VRM.entity.ArmoredEnemy;
import VRM.entity.BossEnemy;
import VRM.entity.Enemy;
import VRM.entity.HeavyEnemy;
import VRM.entity.RangedEnemy;
import VRM.entity.TricksterEnemy;
import VRM.item.StatItem;
import VRM.item.StatItem.Effect;
import VRM.item.HealingItem;
import VRM.item.Item;
import VRM.item.LootSystem;
import VRM.item.ShopOffer;
import VRM.main.GamePanel;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.RoomType;

/** Popola in modo deterministico le stanze già create dal DungeonGenerator. */
public final class RoomContentGenerator {

    private static final long ROOM_SEED_MIXER = 0x9E3779B97F4A7C15L;
    private static final long SHOP_SEED_MIXER = 0xD1B54A32D192ED03L;
    private final GamePanel gp;

    public RoomContentGenerator(GamePanel gp) {
        this.gp = gp;
    }

    public void populate(Dungeon dungeon) {
        RoomLayoutGenerator layoutGenerator = new RoomLayoutGenerator();
        for (Floor floor : dungeon.getFloors()) {
            for (Room room : floor.getRoomMap().getRooms()) {
                // Il layout viene assegnato prima degli spawn e resta legato al seed.
                room.setLayout(layoutGenerator.generate(floor, room));
                if (room.getType() == RoomType.COMBAT && Variable.ENABLE_COMBAT_ENEMIES) {
                    populateCombatRoom(floor, room);
                } else if (room.getType() == RoomType.REWARD) {
                    populateRewardRoom(floor, room);
                } else if (room.getType() == RoomType.SHOP) {
                    populateShopRoom(floor, room);
                } else if (room.getType() == RoomType.BOSS) {
                    populateBossRoom(floor, room);
                }
            }
        }
    }

    private void populateBossRoom(Floor floor, Room room) {
        Rectangle area = room.getGeometry().getWalkableBounds();
        Point tile = new Point(
                area.x + area.width / 2,
                area.y + area.height / 2);
        Point position = centerEntityInTile(
                tile, room.getGeometry(), Variable.BOSS_SIZE);
        room.getContent().addEnemy(new BossEnemy(
                gp, position.x, position.y, floor.getFloorNumber()));
    }

    private void populateShopRoom(Floor floor, Room room) {
        long roomSeed = floor.getSeed()
                ^ SHOP_SEED_MIXER
                ^ (ROOM_SEED_MIXER * (room.getId() + 1L));
        Random random = new Random(roomSeed);
        List<Effect> effects = new ArrayList<>(LootSystem.getRunItemPool());
        Collections.shuffle(effects, random);

        int offerCount = Math.min(
                Math.max(0, Variable.SHOP_ITEMS_PER_ROOM), effects.size() + 1);
        int minimumPrice = Math.max(0, Variable.SHOP_MIN_PRICE);
        int maximumPrice = Math.max(minimumPrice, Variable.SHOP_MAX_PRICE);
        Rectangle area = room.getGeometry().getWalkableBounds();
        int centerTileX = area.x + area.width / 2;
        int centerTileY = area.y + area.height / 2;

        for (int index = 0; index < offerCount; index++) {
            double relativeIndex = index - (offerCount - 1) / 2.0;
            int tileX = centerTileX + (int) Math.round(relativeIndex * 3);
            Point position = centerEntityInTile(
                    new Point(tileX, centerTileY), room.getGeometry(),
                    Variable.DROPPED_ITEM_SIZE);
            boolean healingOffer = index == offerCount - 1;
            Item item = healingOffer
                    ? new HealingItem(gp, position.x, position.y)
                    : new StatItem(gp, effects.get(index), position.x, position.y);
            int price = healingOffer
                    ? Math.max(0, Variable.SHOP_HEAL_PRICE)
                    : minimumPrice + random.nextInt(maximumPrice - minimumPrice + 1);
            room.getContent().addShopOffer(new ShopOffer(gp, item, price));
        }
    }

    private void populateRewardRoom(Floor floor, Room room) {
        long roomSeed = floor.getSeed() ^ (ROOM_SEED_MIXER * (room.getId() + 1L));
        Random random = new Random(roomSeed);
        List<Effect> effects = LootSystem.getRunItemPool();
        Rectangle area = room.getGeometry().getWalkableBounds();
        int tileX = area.x + area.width / 2;
        int tileY = area.y + area.height / 2;
        int size = Variable.DROPPED_ITEM_SIZE;
        int x = (gp.logicalWidth - room.getGeometry().getColumns() * gp.tileSize) / 2
                + tileX * gp.tileSize + (gp.tileSize - size) / 2;
        int y = (gp.logicalHeight - room.getGeometry().getRows() * gp.tileSize) / 2
                + tileY * gp.tileSize + (gp.tileSize - size) / 2;
        room.getContent().setReward(
                new StatItem(gp, effects.get(random.nextInt(effects.size())), x, y));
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

        int rangedEnemies = 0;
        int heavyEnemies = 0;
        int eliteEnemies = 0;
        int rangedChance = rangedChanceForFloor(floor.getFloorNumber());
        int heavyChance = heavyChanceForFloor(floor.getFloorNumber());
        int armoredChance = armoredChanceForFloor(floor.getFloorNumber());
        int tricksterChance = tricksterChanceForFloor(floor.getFloorNumber());
        for (int index = 0; index < enemyCount; index++) {
            EnemyKind kind = EnemyKind.BASIC;
            if (eliteEnemies < Math.max(0, Variable.MAX_ELITE_ENEMIES_PER_ROOM)
                    && random.nextInt(100) < armoredChance) {
                kind = EnemyKind.ARMORED;
                eliteEnemies++;
            } else if (eliteEnemies < Math.max(0, Variable.MAX_ELITE_ENEMIES_PER_ROOM)
                    && random.nextInt(100) < tricksterChance) {
                kind = EnemyKind.TRICKSTER;
                eliteEnemies++;
            } else if (heavyEnemies < Math.max(0, Variable.MAX_HEAVY_ENEMIES_PER_ROOM)
                    && random.nextInt(100) < heavyChance) {
                kind = EnemyKind.HEAVY;
                heavyEnemies++;
            } else if (rangedEnemies < Math.max(0, Variable.MAX_RANGED_ENEMIES_PER_ROOM)
                    && random.nextInt(100) < rangedChance) {
                kind = EnemyKind.RANGED;
                rangedEnemies++;
            }
            long behaviorSeed = random.nextLong();
            for (Iterator<Point> candidates = spawnTiles.iterator(); candidates.hasNext();) {
                Point tile = candidates.next();
                int size = enemySize(kind);
                Point position = centerEntityInTile(tile, room.getGeometry(), size);
                Rectangle bounds = new Rectangle(position.x, position.y, size, size);
                boolean crowded = room.getContent().getEnemies().stream().anyMatch(existing -> {
                    Rectangle occupied = new Rectangle(existing.worldX + existing.solidArea.x,
                            existing.worldY + existing.solidArea.y,
                            existing.solidArea.width, existing.solidArea.height);
                    int clearance = Math.max(0, Variable.ENEMY_MIN_SEPARATION) + gp.tileSize / 4;
                    occupied.grow(clearance, clearance);
                    return bounds.intersects(occupied);
                });
                if (crowded) continue;
                room.getContent().addEnemy(createEnemy(tile, room.getGeometry(), kind,
                        behaviorSeed, floor.getFloorNumber()));
                candidates.remove();
                break;
            }
        }
    }

    private int rangedChanceForFloor(int floorNumber) {
        int chance = switch (floorNumber) {
            case 1 -> Variable.RANGED_ENEMY_FLOOR_1_CHANCE;
            case 2 -> Variable.RANGED_ENEMY_FLOOR_2_CHANCE;
            default -> Variable.RANGED_ENEMY_FLOOR_3_CHANCE;
        };
        return Math.max(0, Math.min(100, chance));
    }

    private int heavyChanceForFloor(int floorNumber) {
        int chance = switch (floorNumber) {
            case 1 -> Variable.HEAVY_ENEMY_FLOOR_1_CHANCE;
            case 2 -> Variable.HEAVY_ENEMY_FLOOR_2_CHANCE;
            default -> Variable.HEAVY_ENEMY_FLOOR_3_CHANCE;
        };
        return Math.max(0, Math.min(100, chance));
    }

    private int armoredChanceForFloor(int floorNumber) {
        int chance = switch (floorNumber) {
            case 1 -> 0;
            case 2 -> Variable.ARMORED_ENEMY_FLOOR_2_CHANCE;
            default -> Variable.ARMORED_ENEMY_FLOOR_3_CHANCE;
        };
        return Math.max(0, Math.min(100, chance));
    }

    private int tricksterChanceForFloor(int floorNumber) {
        int chance = switch (floorNumber) {
            case 1 -> 0;
            case 2 -> Variable.TRICKSTER_ENEMY_FLOOR_2_CHANCE;
            default -> Variable.TRICKSTER_ENEMY_FLOOR_3_CHANCE;
        };
        return Math.max(0, Math.min(100, chance));
    }

    private List<Point> findValidSpawnTiles(Room room) {
        Rectangle area = room.getGeometry().getWalkableBounds();
        List<Point> validTiles = new ArrayList<>();

        // Un tile di margine evita muri; la distanza dagli ingressi protegge il giocatore.
        for (int y = area.y + 1; y < area.y + area.height - 1; y++) {
            for (int x = area.x + 1; x < area.x + area.width - 1; x++) {
                Point candidate = new Point(x, y);
                if (!hasNearbyObstacle(room, x, y)
                        && isFarEnoughFromEntrances(candidate, room)) {
                    validTiles.add(candidate);
                }
            }
        }
        return validTiles;
    }

    private boolean hasNearbyObstacle(Room room, int tileX, int tileY) {
        // Il margine protegge anche le entità più grandi di un singolo tile.
        for (int offsetY = -1; offsetY <= 1; offsetY++) {
            for (int offsetX = -1; offsetX <= 1; offsetX++) {
                if (room.getLayout().isTileBlocked(
                        tileX + offsetX, tileY + offsetY)) {
                    return true;
                }
            }
        }
        return false;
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

    private Enemy createEnemy(Point tile, RoomGeometry geometry,
            EnemyKind kind, long behaviorSeed, int floorNumber) {
        // Il calcolo non dipende da RoomManager, che in questa fase è ancora in costruzione.
        int roomOffsetX = (gp.logicalWidth - geometry.getColumns() * gp.tileSize) / 2;
        int roomOffsetY = (gp.logicalHeight - geometry.getRows() * gp.tileSize) / 2;
        int size = enemySize(kind);
        int inset = (gp.tileSize - size) / 2;
        int x = roomOffsetX + tile.x * gp.tileSize + inset;
        int y = roomOffsetY + tile.y * gp.tileSize + inset;
        return switch (kind) {
            case BASIC -> new BasicEnemy(gp, x, y, floorNumber);
            case RANGED -> new RangedEnemy(gp, x, y, floorNumber);
            case HEAVY -> new HeavyEnemy(gp, x, y, floorNumber);
            case ARMORED -> new ArmoredEnemy(gp, x, y, behaviorSeed, floorNumber);
            case TRICKSTER -> new TricksterEnemy(gp, x, y, behaviorSeed, floorNumber);
        };
    }

    private int enemySize(EnemyKind kind) {
        return switch (kind) {
            case BASIC -> Variable.BASIC_ENEMY_SIZE;
            case RANGED -> Variable.RANGED_ENEMY_SIZE;
            case HEAVY -> Variable.HEAVY_ENEMY_SIZE;
            case ARMORED -> Variable.ARMORED_ENEMY_SIZE;
            case TRICKSTER -> Variable.TRICKSTER_ENEMY_SIZE;
        };
    }

    private enum EnemyKind {
        BASIC, RANGED, HEAVY, ARMORED, TRICKSTER
    }

    private Point centerEntityInTile(Point tile, RoomGeometry geometry, int size) {
        int roomOffsetX = (gp.logicalWidth - geometry.getColumns() * gp.tileSize) / 2;
        int roomOffsetY = (gp.logicalHeight - geometry.getRows() * gp.tileSize) / 2;
        int inset = (gp.tileSize - size) / 2;
        return new Point(
                roomOffsetX + tile.x * gp.tileSize + inset,
                roomOffsetY + tile.y * gp.tileSize + inset);
    }
}
