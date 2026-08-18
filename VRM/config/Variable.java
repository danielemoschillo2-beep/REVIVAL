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
    public static int BASIC_ENEMY_DETECTION_RANGE = 300;
    public static int BASIC_ENEMY_MOVE_FRAMES = 90;
    public static int BASIC_ENEMY_PAUSE_FRAMES = 30;

    // Proiettili: valori predisposti per la fase dedicata agli spari
    public static float PROJECTILE_SIZE = 16F;
    public static float PROJECTILE_SPEED = 4.5F;
    public static float PROJECTILE_RANGE = 200F;
    public static float PROJECTILE_WAVE_AMPLITUDE = 2.5F;
    public static float PROJECTILE_ARC_HEIGHT = 8F;

    // Statistiche iniziali del giocatore
    public static int PLAYER_START_SPEED = 4;
    public static int PLAYER_MAX_LIFE = 6;
    public static int PLAYER_STRENGTH = 1;
    public static int PLAYER_DEXTERITY = 1;
    public static int PLAYER_START_COINS = 0;
    public static float PLAYER_FIRE_RATE = 3F;
    public static float PLAYER_DAMAGE = 1F;
    public static float PLAYER_RANGE = PROJECTILE_RANGE;
    public static float PLAYER_FIRE_SPEED = PROJECTILE_SPEED;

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
