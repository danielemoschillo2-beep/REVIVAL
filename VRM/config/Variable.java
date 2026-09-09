package VRM.config;

import java.util.Random;

public final class Variable {

    // Seed e generazione casuale
    public static long SEED = System.currentTimeMillis();
    public static Random RANDOM = new Random(SEED);

    // Esecuzione
    public static int TARGET_FPS = 60;

    // Piano e stanze
    public static int FLOOR = 1;
    public static int ROOMS_PER_FLOOR = 12;
    public static boolean RANDOM_MAP_GENERATION = true;
    public static long MAP_TEST_SEED = 123456L;
    public static boolean RANDOMIZE_ROOM_TEXTURES = true;
    public static boolean SHOW_MINIMAP = true;
    // Vincoli modificabili usati per sperimentare con la forma della mappa.
    public static int MAP_MAX_WIDTH = 7;
    public static int MAP_MAX_HEIGHT = 7;
    public static int MAX_DOORS_PER_ROOM = 3;
    public static int MAX_START_ROOM_DOORS = 2;
    public static int MIN_BOSS_DISTANCE = 4;
    public static int MIN_SPECIAL_ROOM_DISTANCE = 2;
    public static int MAX_GENERATION_ATTEMPTS = 500;
    public static int ROOM_TEXTURE_TYPE = 1;
    public static int GROUND_TEXTURE_NUMBER = RANDOM.nextInt(Constants.NUM_GROUND_TEXTURES)
            + Constants.FIRST_GROUND_TEXTURE;
    public static int ROOM_GRID_X = 0;
    public static int ROOM_GRID_Y = 0;
    public static int ROOM_TRANSITION_FRAMES = 15;
    // Lascia libero il bordo superiore del muro, mantenendo la soglia sul pavimento.
    public static int FLOOR1_DOOR_OUTER_MARGIN = 32;

    // Bilanciamento provvisorio del primo tipo di nemico
    public static boolean ENABLE_COMBAT_ENEMIES = true;
    public static int MIN_ENEMIES_PER_COMBAT_ROOM = 1;
    public static int MAX_ENEMIES_PER_COMBAT_ROOM = 3;
    public static int MIN_ENEMY_DISTANCE_FROM_ENTRANCE = 3;
    public static int BASIC_ENEMY_SIZE = 32;
    public static int BASIC_ENEMY_LIFE = 1;
    public static int BASIC_ENEMY_ATTACK = 2;
    public static int BASIC_ENEMY_DEFENSE = 0;
    public static int BASIC_ENEMY_SPEED = 2;
    public static int ENEMY_MIN_SEPARATION = 12;
    public static int BASIC_ENEMY_MOVE_FRAMES = 90;
    public static int BASIC_ENEMY_PAUSE_FRAMES = 30;
    public static int BASIC_ENEMY_ANIMATION_INTERVAL = 7;

    // Nemico a distanza: probabilita crescente e statistiche di combattimento.
    public static int RANGED_ENEMY_FLOOR_1_CHANCE = 20;
    public static int RANGED_ENEMY_FLOOR_2_CHANCE = 40;
    public static int RANGED_ENEMY_FLOOR_3_CHANCE = 55;
    public static int MAX_RANGED_ENEMIES_PER_ROOM = 2;
    public static int RANGED_ENEMY_SIZE = 40;
    public static int RANGED_ENEMY_LIFE = 2;
    public static int RANGED_ENEMY_CONTACT_ATTACK = 1;
    public static int RANGED_ENEMY_SPEED = 2;
    public static int RANGED_ENEMY_PREFERRED_DISTANCE = 210;
    public static int RANGED_ENEMY_DISTANCE_TOLERANCE = 35;
    public static int RANGED_ENEMY_SHOT_INTERVAL_FRAMES = 60;
    public static int RANGED_ENEMY_TELEGRAPH_FRAMES = 14;
    public static int RANGED_ENEMY_PROJECTILE_DAMAGE = 1;
    public static int RANGED_ENEMY_PROJECTILE_SIZE = 24;
    public static float RANGED_ENEMY_PROJECTILE_SPEED = 3F;
    public static float RANGED_ENEMY_PROJECTILE_RANGE = 250F;
    public static int RANGED_ENEMY_PROJECTILE_WAVE_AMPLITUDE = 2;
    public static int RANGED_ENEMY_PROJECTILE_PULSE = 1;

    // Nemico resistente: lento tra una carica e l'altra, ma pericoloso da vicino.
    public static int HEAVY_ENEMY_FLOOR_1_CHANCE = 10;
    public static int HEAVY_ENEMY_FLOOR_2_CHANCE = 25;
    public static int HEAVY_ENEMY_FLOOR_3_CHANCE = 40;
    public static int MAX_HEAVY_ENEMIES_PER_ROOM = 1;
    public static int HEAVY_ENEMY_SIZE = 48;
    public static int HEAVY_ENEMY_LIFE = 3;
    public static int HEAVY_ENEMY_ATTACK = 2;
    public static int HEAVY_ENEMY_CHARGE_SPEED = 3;
    public static int HEAVY_ENEMY_CHARGE_FRAMES = 34;
    public static int HEAVY_ENEMY_PAUSE_FRAMES = 42;

    // Elite corazzato: resistente e dotato di sequenze meno prevedibili.
    public static int ARMORED_ENEMY_FLOOR_2_CHANCE = 12;
    public static int ARMORED_ENEMY_FLOOR_3_CHANCE = 22;
    public static int ARMORED_ENEMY_SIZE = 64;
    public static int ARMORED_ENEMY_LIFE = 6;
    public static int ARMORED_ENEMY_ATTACK = 2;
    public static int ARMORED_ENEMY_SPEED = 1;
    public static int ARMORED_ENEMY_CHARGE_SPEED = 3;
    public static int ARMORED_ENEMY_PREPARE_FRAMES = 32;
    public static int ARMORED_ENEMY_ACTION_FRAMES = 55;
    public static int ARMORED_ENEMY_CHARGE_FRAMES = 26;
    public static int ARMORED_ENEMY_FEINT_FRAMES = 14;
    public static int ARMORED_ENEMY_RADIAL_DISTANCE = 155;
    public static int ARMORED_RADIAL_PROJECTILE_DAMAGE = 1;
    public static int ARMORED_RADIAL_PROJECTILE_SIZE = 12;
    public static float ARMORED_RADIAL_PROJECTILE_SPEED = 3F;
    public static float ARMORED_RADIAL_PROJECTILE_RANGE = 150F;

    // Elite insidioso: fragile, mobile e capace di dividere i propri colpi.
    public static int TRICKSTER_ENEMY_FLOOR_2_CHANCE = 10;
    public static int TRICKSTER_ENEMY_FLOOR_3_CHANCE = 20;
    public static int MAX_ELITE_ENEMIES_PER_ROOM = 1;
    public static int TRICKSTER_ENEMY_SIZE = 20;
    public static int TRICKSTER_ENEMY_LIFE = 2;
    public static int TRICKSTER_ENEMY_ATTACK = 1;
    public static int TRICKSTER_ENEMY_SPEED = 2;
    public static int TRICKSTER_PREFERRED_DISTANCE = 190;
    public static int TRICKSTER_SHOT_INTERVAL_FRAMES = 90;
    public static int TRICKSTER_TELEGRAPH_FRAMES = 16;
    public static int TRICKSTER_REPOSITION_FRAMES = 32;
    public static int SPLITTING_PROJECTILE_SIZE = 18;
    public static float SPLITTING_PROJECTILE_SPEED = 2F;
    public static float SPLITTING_PROJECTILE_RANGE = 220F;
    public static int SPLITTING_PROJECTILE_SPLIT_FRAMES = 48;
    public static int SPLIT_PROJECTILE_DAMAGE = 1;
    public static int SPLIT_PROJECTILE_SIZE = 10;
    public static float SPLIT_PROJECTILE_SPEED = 3.4F;
    public static float SPLIT_PROJECTILE_RANGE = 170F;

    // Boss e proiettili ostili: valori separati per facilitare il bilanciamento.
    public static int BOSS_SIZE = 72;
    public static int BOSS_FLOOR_1_LIFE = 20;
    public static int BOSS_FLOOR_2_LIFE = 35;
    public static int BOSS_FLOOR_3_LIFE = 45;
    public static int BOSS_ATTACK = 2;
    public static int BOSS_FLOOR_1_SPEED = 2;
    public static int BOSS_MASK_FLOAT_AMPLITUDE = 3;
    public static int BOSS_MASK_PULSE = 2;
    public static float BOSS_MASK_TILT_DEGREES = 2.5F;
    public static int BOSS_FLOOR_2_SPEED = 2;
    public static int BOSS_FLOOR_3_SPEED = 1;
    public static int BOSS_SHOT_INTERVAL_FRAMES = 85;
    public static int BOSS_FLOOR_2_SHOT_INTERVAL_FRAMES = 90;
    public static int BOSS_FLOOR_3_SHOT_INTERVAL_FRAMES = 80;
    public static int BOSS_FINAL_PHASE_SHOT_INTERVAL_FRAMES = 55;
    public static int BOSS_FINAL_PHASE_SPEED = 2;
    public static int BOSS_PATROL_DIRECTION_FRAMES = 95;
    public static int BOSS_PATROL_PAUSE_FRAMES = 16;
    public static int BOSS_AIMED_TELEGRAPH_FRAMES = 18;
    public static float BOSS_AIMED_SPREAD_DEGREES = 18F;
    public static int BOSS_FINAL_PREFERRED_DISTANCE = 190;
    public static int BOSS_FINAL_DISTANCE_TOLERANCE = 40;
    public static int BOSS_FINAL_STRAFE_CHANGE_FRAMES = 75;
    public static int BOSS_FINAL_DASH_INTERVAL_FRAMES = 180;
    public static int BOSS_FINAL_PHASE_DASH_INTERVAL_FRAMES = 110;
    public static int BOSS_FINAL_DASH_DURATION_FRAMES = 18;
    public static int BOSS_FINAL_DASH_SPEED = 3;
    public static int BOSS_PROJECTILE_SIZE = 14;
    public static int BOSS_FLOOR_1_PROJECTILE_SIZE = 24;
    public static int BOSS_FLOOR_1_PROJECTILE_PULSE = 2;
    public static float BOSS_PROJECTILE_SPEED = 3.25F;
    public static float BOSS_PROJECTILE_RANGE = 230F;
    public static int BOSS_PROJECTILE_DAMAGE = 2;

    // Durata minima della sequenza finale prima di poter iniziare una nuova
    // partita.
    public static int VICTORY_RESTART_DELAY_FRAMES = 210;

    // Proiettili: valori predisposti per la fase dedicata agli spari
    public static float PROJECTILE_SIZE = 23F;
    public static float PROJECTILE_SPEED = 4.5F;
    public static float PROJECTILE_RANGE = 200F;
    public static float PROJECTILE_WAVE_AMPLITUDE = 2.5F;
    public static float PROJECTILE_FLAME_PULSE = 1.8F;

    // Statistiche iniziali del giocatore
    public static int PLAYER_START_SPEED = 4;
    public static int PLAYER_MAX_LIFE = 8; // Otto mezzi cuori equivalgono a quattro cuori.
    public static int PLAYER_START_COINS = 0;
    public static float PLAYER_FIRE_RATE = 3F;
    public static float PLAYER_DAMAGE = 1F;
    public static float PLAYER_RANGE = PROJECTILE_RANGE;
    public static float PLAYER_FIRE_SPEED = PROJECTILE_SPEED;
    public static int PLAYER_WALK_FRAME_DELAY = 8; // Durata di ogni fase della camminata.

    // Incrementi provvisori applicati dagli oggetti passivi
    public static float ITEM_DAMAGE_BONUS = 1F;
    public static float ITEM_FIRE_RATE_BONUS = 0.75F;
    public static float ITEM_RANGE_BONUS = 50F;
    public static int ITEM_MOVEMENT_SPEED_BONUS = 1;
    public static int ITEM_MOVEMENT_SPEED_PENALTY = 1;
    public static int ITEM_PROJECTILE_SIZE_BONUS = 4;
    public static int ITEM_MAX_LIFE_BONUS = 2;
    public static int ITEM_HEALING_AMOUNT = 2;

    // Drop: ogni valore rappresenta una probabilità percentuale indipendente.
    public static int COMMON_COIN_DROP_CHANCE = 38;
    public static int UNCOMMON_COIN_DROP_CHANCE = 48;
    public static int RARE_COIN_DROP_CHANCE = 62;
    public static int BOSS_COIN_DROP_CHANCE = 100;
    public static int COMMON_HEART_DROP_CHANCE = 12;
    public static int UNCOMMON_HEART_DROP_CHANCE = 16;
    public static int RARE_HEART_DROP_CHANCE = 22;
    public static int BOSS_HEART_DROP_CHANCE = 35;
    public static int COMMON_ITEM_DROP_CHANCE = 1;
    public static int UNCOMMON_ITEM_DROP_CHANCE = 2;
    public static int RARE_ITEM_DROP_CHANCE = 4;
    public static int BOSS_ITEM_DROP_CHANCE = 100;
    public static int COIN_DROP_VALUE = 1;
    public static int DROPPED_ITEM_SIZE = 44;
    public static int DROPPED_PICKUP_SIZE = 36;
    public static int DROP_WALL_MARGIN = 6;
    public static int DROP_INTERACTION_DISTANCE = 12; // Margine in pixel per raccogliere con Invio.
    public static int DROP_ANIMATION_FRAMES = 30;
    public static int DROP_ANIMATION_HEIGHT = 42;
    public static int DROP_BOUNCE_FRAMES = 12;
    public static int DROP_BOUNCE_HEIGHT = 13;
    public static int ITEM_TYPES_PER_RUN = 8;
    public static int OWNED_ITEM_WEIGHT_PERCENT = 35;
    public static int RESTO_COIN_CHANCE_BONUS = 15;
    public static int COINCIDENZA_SECOND_SHOT_CHANCE = 18;
    public static int ATTRITO_SLOW_FRAMES = 60;

    // Economia provvisoria dello shop
    public static int SHOP_ITEMS_PER_ROOM = 3;
    public static int SHOP_MIN_PRICE = 4;
    public static int SHOP_MAX_PRICE = 7;
    public static int SHOP_HEAL_PRICE = 2;
    public static int SHOP_INTERACTION_DISTANCE = 18;
    public static int SHOP_TOOLTIP_DISTANCE = 105;
    public static float SHOP_TOOLTIP_ANIMATION_SPEED = 0.12F;

    public static void resetRandom(long seed) {
        SEED = seed;
        RANDOM = new Random(SEED);
        ROOM_TEXTURE_TYPE = RANDOM.nextInt(Constants.NUM_WALL_TYPES) + 1;
        GROUND_TEXTURE_NUMBER = RANDOM.nextInt(Constants.NUM_GROUND_TEXTURES)
                + Constants.FIRST_GROUND_TEXTURE;
    }

    private Variable() {
        throw new UnsupportedOperationException("Variable non può essere istanziata");
    }
}
