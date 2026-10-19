package VRM.room;

import java.awt.Rectangle;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.Player;
import VRM.entity.FloorExit;
import VRM.main.GamePanel;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.DoorState;
import VRM.room.RoomEnums.FloorState;
import VRM.room.RoomEnums.RoomState;
import VRM.room.RoomEnums.RoomType;
import VRM.room.RoomEnums.RoomVisibility;

public class RoomManager {

    private final GamePanel gp;
    private final Dungeon dungeon;
    private int currentFloorIndex;
    private Room currentRoom;
    private Room previousRoom;
    private DoorDirection transitionDirection;
    private int transitionFrame;
    private int transitionPlayerStartX;
    private int transitionPlayerStartY;

    public RoomManager(GamePanel gp) {
        this.gp = gp;
        // Tutti i piani vengono creati prima che inizi la navigazione.
        long generationSeed = Variable.RANDOM_MAP_GENERATION
                ? Variable.SEED
                : Variable.MAP_TEST_SEED;
        dungeon = new DungeonGenerator().generate(generationSeed);
        new RoomContentGenerator(gp).populate(dungeon);
        currentFloorIndex = 0;
        currentRoom = getCurrentFloor().getRoomMap().getStartRoom();
        gp.entityManager.useRoomContent(currentRoom.getContent());
        currentRoom.setState(RoomState.ACTIVE);
        revealCurrentRoomAndNeighbours();
        updateRuntimeCoordinates();
    }

    public void update(Player player) {
        completeCombatIfCleared();

        // La transizione è possibile solo attraverso una porta aperta e collegata.
        for (DoorDirection direction : currentRoom.getDoors()) {
            if (currentRoom.getDoorState(direction) != DoorState.OPEN) {
                continue;
            }

            Room destination = currentRoom.getConnectedRoom(direction);
            if (destination != null && isPlayerInsideDoor(player, direction)) {
                enterRoom(player, destination, direction.opposite());
                return;
            }
        }
    }

    private boolean isPlayerInsideDoor(Player player, DoorDirection direction) {
        Rectangle door = currentRoom.getGeometry().getDoorPixelBounds(direction, gp.tileSize);
        // Il centro della collisione è più affidabile della posizione dello sprite.
        int playerCenterX = player.worldX + player.solidArea.x
                + player.solidArea.width / 2 - gp.getRoomOffsetX();
        int playerCenterY = player.worldY + player.solidArea.y
                + player.solidArea.height / 2 - gp.getRoomOffsetY();

        return door.contains(playerCenterX, playerCenterY);
    }

    private void enterRoom(Player player, Room destination, DoorDirection entrance) {
        transitionPlayerStartX = player.worldX;
        transitionPlayerStartY = player.worldY;
        Rectangle exit = currentRoom.getGeometry().getDoorPixelBounds(entrance.opposite(), gp.tileSize);
        int lateralOffset = switch (entrance) {
            case UP, DOWN -> player.worldX + player.solidArea.x + player.solidArea.width / 2
                    - gp.getRoomOffsetX() - exit.x - exit.width / 2;
            case LEFT, RIGHT -> player.worldY + player.solidArea.y + player.solidArea.height / 2
                    - gp.getRoomOffsetY() - exit.y - exit.height / 2;
        };
        currentRoom.getContent().clearProjectiles();
        previousRoom = currentRoom;
        transitionDirection = entrance.opposite();
        transitionFrame = 0;
        currentRoom = destination;
        gp.entityManager.useRoomContent(currentRoom.getContent());
        revealCurrentRoomAndNeighbours();
        updateRuntimeCoordinates();
        placePlayerInsideRoom(player, entrance, lateralOffset);
        player.direction = switch (transitionDirection) {
            case UP -> VRM.entity.EntityEnums.Direction.UP;
            case DOWN -> VRM.entity.EntityEnums.Direction.DOWN;
            case LEFT -> VRM.entity.EntityEnums.Direction.LEFT;
            case RIGHT -> VRM.entity.EntityEnums.Direction.RIGHT;
        };
    }

    public boolean isTransitioning() {
        return previousRoom != null;
    }

    public void updateTransition() {
        if (!isTransitioning()) {
            return;
        }
        if (++transitionFrame >= Math.max(1, Variable.ROOM_TRANSITION_FRAMES)) {
            previousRoom = null;
            transitionDirection = null;
            transitionFrame = 0;
            // La porta si chiude alle spalle del giocatore, dopo l'attraversamento.
            activateCurrentRoom();
        }
    }

    public float getTransitionProgress() {
        if (!isTransitioning()) {
            return 1F;
        }
        float linear = Math.min(1F,
                (float) transitionFrame / Math.max(1, Variable.ROOM_TRANSITION_FRAMES));
        // Curva smoothstep: partenza e arrivo meno bruschi dello scorrimento lineare.
        return linear * linear * (3F - 2F * linear);
    }

    public Room getPreviousRoom() {
        return previousRoom;
    }

    public DoorDirection getTransitionDirection() {
        return transitionDirection;
    }

    public int getTransitionPlayerX() {
        return Math.round(transitionPlayerStartX
                + (gp.player.worldX - transitionPlayerStartX) * getTransitionProgress());
    }

    public int getTransitionPlayerY() {
        return Math.round(transitionPlayerStartY
                + (gp.player.worldY - transitionPlayerStartY) * getTransitionProgress());
    }

    private void activateCurrentRoom() {
        if (currentRoom.getState() == RoomState.COMPLETED) {
            currentRoom.setAllDoorsState(DoorState.OPEN);
            return;
        }

        currentRoom.setState(RoomState.ACTIVE);
        if (!isCombatRoom(currentRoom)) {
            return;
        }

        currentRoom.getContent().activate();
        if (currentRoom.getContent().hasLivingEnemies()) {
            currentRoom.setAllDoorsState(DoorState.CLOSED);
        } else {
            completeCurrentRoom();
        }
    }

    private void completeCombatIfCleared() {
        if (isCombatRoom(currentRoom)
                && currentRoom.getState() == RoomState.ACTIVE
                && currentRoom.getContent().isActivated()
                && !currentRoom.getContent().hasLivingEnemies()) {
            completeCurrentRoom();
        }
    }

    private void completeCurrentRoom() {
        currentRoom.setState(RoomState.COMPLETED);
        currentRoom.setAllDoorsState(DoorState.OPEN);
        if (currentRoom.getType() == RoomType.BOSS
                && currentFloorIndex < dungeon.getFloors().size() - 1
                && currentRoom.getContent().getReward() == null) {
            spawnFloorExit();
        } else if (currentRoom.getType() == RoomType.BOSS
                && currentFloorIndex == dungeon.getFloors().size() - 1) {
            // L'ultimo boss conclude la partita invece di creare una nuova uscita.
            getCurrentFloor().setState(FloorState.COMPLETED);
            gp.startVictorySequence();
        }
    }

    private void spawnFloorExit() {
        Rectangle walkableTiles = currentRoom.getGeometry().getWalkableBounds();
        int width = FloorExit.WIDTH;
        int height = FloorExit.HEIGHT;
        int centerX = gp.getRoomOffsetX()
                + walkableTiles.x * gp.tileSize
                + walkableTiles.width * gp.tileSize / 2;
        int centerY = gp.getRoomOffsetY()
                + walkableTiles.y * gp.tileSize
                + walkableTiles.height * gp.tileSize / 2;
        currentRoom.getContent().setReward(new FloorExit(
                gp, centerX - width / 2, centerY - height / 2));
    }

    private boolean isCombatRoom(Room room) {
        return room.getType() == RoomType.COMBAT || room.getType() == RoomType.BOSS;
    }

    private void revealCurrentRoomAndNeighbours() {
        // La stanza visitata rivela soltanto i collegamenti immediatamente adiacenti.
        currentRoom.setVisibility(RoomVisibility.VISITED);
        for (Room connectedRoom : currentRoom.getConnections().values()) {
            if (connectedRoom.getVisibility() == RoomVisibility.HIDDEN) {
                connectedRoom.setVisibility(RoomVisibility.DISCOVERED);
            }
        }
    }

    private void placePlayerInsideRoom(Player player, DoorDirection entrance, int lateralOffset) {
        Rectangle walkableTiles = currentRoom.getGeometry().getWalkableBounds();
        Rectangle walkablePixels = new Rectangle(
                gp.getRoomOffsetX() + walkableTiles.x * gp.tileSize,
                gp.getRoomOffsetY() + walkableTiles.y * gp.tileSize,
                walkableTiles.width * gp.tileSize,
                walkableTiles.height * gp.tileSize);
        Rectangle door = currentRoom.getGeometry().getDoorPixelBounds(entrance, gp.tileSize);

        int doorCenterX = gp.getRoomOffsetX() + door.x + door.width / 2;
        int doorCenterY = gp.getRoomOffsetY() + door.y + door.height / 2;
        // Conserva la corsia attraversata: nessuno scatto laterale verso il centro.
        if (entrance == DoorDirection.UP || entrance == DoorDirection.DOWN) {
            int clearance = Math.max(0, (door.width - player.solidArea.width) / 2);
            doorCenterX += Math.max(-clearance, Math.min(clearance, lateralOffset));
        } else {
            int clearance = Math.max(0, (door.height - player.solidArea.height) / 2);
            doorCenterY += Math.max(-clearance, Math.min(clearance, lateralOffset));
        }
        int solidX;
        int solidY;

        // Il margine interno evita il ritorno immediato nella stanza precedente.
        switch (entrance) {
            case LEFT -> {
                solidX = walkablePixels.x + Constants.ROOM_ENTRY_INSET;
                solidY = doorCenterY - player.solidArea.height / 2;
            }
            case RIGHT -> {
                solidX = walkablePixels.x + walkablePixels.width
                        - player.solidArea.width - Constants.ROOM_ENTRY_INSET;
                solidY = doorCenterY - player.solidArea.height / 2;
            }
            case UP -> {
                solidX = doorCenterX - player.solidArea.width / 2;
                solidY = walkablePixels.y + Constants.ROOM_ENTRY_INSET;
            }
            case DOWN -> {
                solidX = doorCenterX - player.solidArea.width / 2;
                solidY = walkablePixels.y + walkablePixels.height
                        - player.solidArea.height - Constants.ROOM_ENTRY_INSET;
            }
            default -> throw new IllegalStateException("Direzione di ingresso non valida");
        }

        player.setWorldPosition(
                solidX - player.solidArea.x,
                solidY - player.solidArea.y);
    }

    private void updateRuntimeCoordinates() {
        // Espone piano e posizione correnti per rendering, debug e test.
        Variable.FLOOR = getCurrentFloor().getFloorNumber();
        Variable.ROOM_GRID_X = currentRoom.getMapX();
        Variable.ROOM_GRID_Y = currentRoom.getMapY();
    }

    public boolean advanceToNextFloor(Player player) {
        if (currentFloorIndex >= dungeon.getFloors().size() - 1) {
            return false;
        }

        getCurrentFloor().setState(FloorState.COMPLETED);
        currentRoom.getContent().clearProjectiles();
        previousRoom = null;
        transitionDirection = null;
        transitionFrame = 0;
        currentFloorIndex++;
        getCurrentFloor().setState(FloorState.ACTIVE);
        currentRoom = getCurrentFloor().getRoomMap().getStartRoom();
        gp.entityManager.useRoomContent(currentRoom.getContent());
        currentRoom.setState(RoomState.ACTIVE);
        revealCurrentRoomAndNeighbours();
        updateRuntimeCoordinates();
        placePlayerAtRoomCenter(player);
        return true;
    }

    private void placePlayerAtRoomCenter(Player player) {
        Rectangle walkableTiles = currentRoom.getGeometry().getWalkableBounds();
        int centerX = gp.getRoomOffsetX()
                + (walkableTiles.x * gp.tileSize)
                + (walkableTiles.width * gp.tileSize) / 2;
        int centerY = gp.getRoomOffsetY()
                + (walkableTiles.y * gp.tileSize)
                + (walkableTiles.height * gp.tileSize) / 2;

        player.setWorldPosition(
                centerX - player.solidArea.x - player.solidArea.width / 2,
                centerY - player.solidArea.y - player.solidArea.height / 2);
    }

    public Room getCurrentRoom() {
        return currentRoom;
    }

    public RoomMap getRoomMap() {
        return getCurrentFloor().getRoomMap();
    }

    public Floor getCurrentFloor() {
        return dungeon.getFloors().get(currentFloorIndex);
    }

    public Dungeon getDungeon() {
        return dungeon;
    }
}
