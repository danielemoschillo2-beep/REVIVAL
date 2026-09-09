package VRM.config;

public final class Constants {

    // Struttura complessiva della partita
    public static final int NUM_FLOORS = 3;

    // Tile e risoluzione logica
    public static final int ORIGINAL_TILE_SIZE = 16;
    public static final int TILE_SCALE = 3;
    public static final int TILE_SIZE = ORIGINAL_TILE_SIZE * TILE_SCALE;
    public static final int MAX_SCREEN_COL = 17;
    public static final int MAX_SCREEN_ROW = 11;
    public static final int ORIGINAL_WIDTH = MAX_SCREEN_COL * TILE_SIZE;
    public static final int ORIGINAL_HEIGHT = MAX_SCREEN_ROW * TILE_SIZE;

    // Intervallo temporale del ciclo di gioco
    public static final long NANOSECONDS_PER_SECOND = 1_000_000_000L;

    // Geometria della stanza
    public static final int ROOM_COLUMNS = MAX_SCREEN_COL;
    public static final int ROOM_ROWS = MAX_SCREEN_ROW;
    public static final int ROOM_WALL_THICKNESS = 2;
    public static final int ROOM_DOOR_SIZE = 1;
    public static final int ROOM_WIDTH = ROOM_COLUMNS - ROOM_WALL_THICKNESS * 2;
    public static final int ROOM_HEIGHT = ROOM_ROWS - ROOM_WALL_THICKNESS * 2;
    public static final int ROOM_ENTRY_INSET = 4;

    // Dimensioni della minimappa provvisoria
    public static final int MINIMAP_ROOM_WIDTH = 18;
    public static final int MINIMAP_ROOM_HEIGHT = 12;
    public static final int MINIMAP_ROOM_GAP = 4;
    public static final int MINIMAP_MARGIN = 16;

    // Risorse grafiche delle stanze
    public static final int NUM_WALL_TILES = 26;
    public static final int NUM_WALL_TYPES = 4;
    public static final int NUM_GROUND_TEXTURES = 6;
    public static final int FIRST_GROUND_TEXTURE = 11;
    public static final int GROUND_BLOCK_COLUMNS = 7;
    public static final int GROUND_BLOCK_ROWS = 4;
    public static final String ROOM_TEXTURE_BASE_PATH = "/VRM/res/room/";
    public static final String SHOOTER_PROJECTILE_TEXTURE =
            "/VRM/res/projectile/enemy_shooter_projectile.png";
    public static final String FLOOR1_BOSS_MASK_TEXTURE =
            "/VRM/res/monster/boss_floor1_mask.png";
    public static final String FLOOR1_BOSS_PROJECTILE_TEXTURE =
            "/VRM/res/projectile/boss_floor1_projectile.png";
    public static final String RUNNER_TEXTURE_PATH =
            "/VRM/res/monster/runner/";
    // Attiva il fondale sperimentale del primo piano senza eliminare i tile originali.
    public static final boolean USE_FLOOR1_EXPERIMENTAL_BACKGROUND = true;
    public static final int FLOOR1_EXPERIMENTAL_VARIANTS = 3;
    // Limiti del parquet nei PNG: sinistra, alto, destra, basso (ultimi esclusi).
    public static final int[][] FLOOR1_FLOOR_SOURCE_BOUNDS = {
            { 68, 72, 748, 458 },
            { 82, 90, 732, 455 },
            { 78, 64, 738, 466 }
    };
    // Campioni di intonaco senza giunte: x alto/basso, y sinistra/destra.
    public static final int[][] FLOOR1_DOOR_WALL_SAMPLES = {
            { 405, 405, 280, 280 },
            { 420, 420, 262, 262 },
            { 445, 445, 262, 262 }
    };
    public static final String FLOOR1_EXPERIMENTAL_BACKGROUND_PATH =
            ROOM_TEXTURE_BASE_PATH + "floor1_experimental/backgrounds/normalized/";
    public static final String FLOOR1_EXPERIMENTAL_DOOR_PATH =
            ROOM_TEXTURE_BASE_PATH + "floor1_experimental/doors/integrated/normalized/";

    public static int getWallTypesForFloor(int floorNumber) {
        return switch (floorNumber) {
            case 1 -> FLOOR1_EXPERIMENTAL_VARIANTS;
            case 2 -> 4;
            case 3 -> 6;
            default -> throw new IllegalArgumentException("Numero del piano non valido");
        };
    }

    public static int getFirstGroundTextureForFloor(int floorNumber) {
        if (floorNumber < 1 || floorNumber > NUM_FLOORS) {
            throw new IllegalArgumentException("Numero del piano non valido");
        }
        return floorNumber * 10 + 1;
    }

    // Indice della texture per ogni tile della cornice 17 x 11.
    // Il valore -1 identifica l'area interna, disegnata con il pavimento.
    public static final int[][] WALL_TILE_INDEX = {
            { 0, 1, 2, 3, 4, 5, 6, 7, 8, 7, 6, 5, 4, 3, 2, 1, 0 },
            { 9, 10, 11, 12, 13, 14, 15, 16, 17, 16, 15, 14, 13, 12, 11, 10, 9 },
            { 18, 19, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 19, 18 },
            { 20, 21, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 21, 20 },
            { 22, 23, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 23, 22 },
            { 24, 25, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 25, 24 },
            { 22, 23, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 23, 22 },
            { 20, 21, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 21, 20 },
            { 18, 19, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, -1, 19, 18 },
            { 9, 10, 11, 12, 13, 14, 15, 16, 17, 16, 15, 14, 13, 12, 11, 10, 9 },
            { 0, 1, 2, 3, 4, 5, 6, 7, 8, 7, 6, 5, 4, 3, 2, 1, 0 }
    };

    // Collisione del giocatore
    public static final int PLAYER_COLLISION_X = 5;
    public static final int PLAYER_COLLISION_Y = 12;
    public static final int PLAYER_COLLISION_WIDTH = 32;
    public static final int PLAYER_COLLISION_HEIGHT = 32;
    public static final int PLAYER_ATTACK_AREA_SIZE = 36;

    // Inventario
    public static final int INVENTORY_COLUMNS = 4;
    public static final int INVENTORY_ROWS = 3;
    public static final int INVENTORY_CAPACITY = INVENTORY_COLUMNS * INVENTORY_ROWS;

    private Constants() {
        throw new UnsupportedOperationException("Constants non può essere istanziata");
    }
}
