package VRM.room;

import VRM.config.Variable;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.DoorState;
import VRM.room.RoomEnums.RoomState;
import VRM.room.RoomEnums.RoomType;
import VRM.room.RoomEnums.RoomVisibility;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

public class Room {

    private final int id;
    private final int mapX;
    private final int mapY;
    private final RoomType type;
    private final RoomGeometry geometry;
    private final int textureType;
    private final int groundTextureNumber;
    private final RoomContent content;
    private RoomLayout layout = RoomLayout.EMPTY;
    private RoomState state;
    private RoomVisibility visibility;
    private final EnumSet<DoorDirection> doors = EnumSet.noneOf(DoorDirection.class);
    private final EnumMap<DoorDirection, Room> connections = new EnumMap<>(DoorDirection.class);
    // Mantiene separato lo stato della porta dalla stanza a cui è collegata.
    private final EnumMap<DoorDirection, DoorState> doorStates = new EnumMap<>(DoorDirection.class);

    public Room(int id, int mapX, int mapY, RoomType type) {
        this(id, mapX, mapY, type, RoomGeometry.STANDARD,
                Variable.ROOM_TEXTURE_TYPE, Variable.GROUND_TEXTURE_NUMBER);
    }

    public Room(int id, int mapX, int mapY, RoomType type, RoomGeometry geometry) {
        this(id, mapX, mapY, type, geometry,
                Variable.ROOM_TEXTURE_TYPE, Variable.GROUND_TEXTURE_NUMBER);
    }

    public Room(int id, int mapX, int mapY, RoomType type, RoomGeometry geometry,
            int textureType, int groundTextureNumber) {
        if (type == null) {
            throw new IllegalArgumentException("Il tipo della stanza non può essere null");
        }
        if (geometry == null) {
            throw new IllegalArgumentException("La geometria della stanza non può essere null");
        }
        if (textureType <= 0 || groundTextureNumber <= 0) {
            throw new IllegalArgumentException("Gli identificativi delle texture devono essere positivi");
        }

        this.id = id;
        this.mapX = mapX;
        this.mapY = mapY;
        this.type = type;
        this.geometry = geometry;
        this.textureType = textureType;
        this.groundTextureNumber = groundTextureNumber;
        content = new RoomContent();
        state = RoomState.UNEXPLORED;
        visibility = RoomVisibility.HIDDEN;
    }

    public void addDoor(DoorDirection direction) {
        if (direction == null) {
            throw new IllegalArgumentException("La direzione della porta non può essere null");
        }
        doors.add(direction);
        doorStates.put(direction, DoorState.OPEN);
    }

    public void connect(DoorDirection direction, Room otherRoom) {
        if (direction == null || otherRoom == null) {
            throw new IllegalArgumentException("Direzione e stanza collegata sono obbligatorie");
        }
        if (otherRoom == this) {
            throw new IllegalArgumentException("Una stanza non può essere collegata a se stessa");
        }

        // Una connessione crea automaticamente anche il passaggio di ritorno.
        DoorDirection oppositeDirection = direction.opposite();
        if (connections.containsKey(direction)
                || otherRoom.connections.containsKey(oppositeDirection)) {
            throw new IllegalStateException("Una delle porte è già collegata");
        }

        doors.add(direction);
        connections.put(direction, otherRoom);
        doorStates.put(direction, DoorState.OPEN);

        otherRoom.doors.add(oppositeDirection);
        otherRoom.connections.put(oppositeDirection, this);
        otherRoom.doorStates.put(oppositeDirection, DoorState.OPEN);
    }

    public boolean hasDoor(DoorDirection direction) {
        return doors.contains(direction);
    }

    public Room getConnectedRoom(DoorDirection direction) {
        return connections.get(direction);
    }

    public DoorState getDoorState(DoorDirection direction) {
        return doorStates.get(direction);
    }

    public void setDoorState(DoorDirection direction, DoorState doorState) {
        if (!doors.contains(direction)) {
            throw new IllegalArgumentException("La stanza non possiede una porta in questa direzione");
        }
        if (doorState == null) {
            throw new IllegalArgumentException("Lo stato della porta non può essere null");
        }
        doorStates.put(direction, doorState);
    }

    public int getId() {
        return id;
    }

    public int getMapX() {
        return mapX;
    }

    public int getMapY() {
        return mapY;
    }

    public RoomType getType() {
        return type;
    }

    public RoomGeometry getGeometry() {
        return geometry;
    }

    public int getTextureType() {
        return textureType;
    }

    public int getGroundTextureNumber() {
        return groundTextureNumber;
    }

    public RoomContent getContent() {
        return content;
    }

    public RoomLayout getLayout() {
        return layout;
    }

    public void setLayout(RoomLayout layout) {
        if (layout == null) {
            throw new IllegalArgumentException("Il layout della stanza non può essere null");
        }
        this.layout = layout;
    }

    public RoomState getState() {
        return state;
    }

    public void setState(RoomState state) {
        if (state == null) {
            throw new IllegalArgumentException("Lo stato della stanza non può essere null");
        }
        this.state = state;
    }

    public RoomVisibility getVisibility() {
        return visibility;
    }

    public void setVisibility(RoomVisibility visibility) {
        if (visibility == null) {
            throw new IllegalArgumentException("La visibilità della stanza non può essere null");
        }
        this.visibility = visibility;
    }

    public Set<DoorDirection> getDoors() {
        return Collections.unmodifiableSet(doors);
    }

    public Map<DoorDirection, Room> getConnections() {
        return Collections.unmodifiableMap(connections);
    }

    public Map<DoorDirection, DoorState> getDoorStates() {
        return Collections.unmodifiableMap(doorStates);
    }

    public void setAllDoorsState(DoorState doorState) {
        if (doorState == null) {
            throw new IllegalArgumentException("Lo stato delle porte non può essere null");
        }
        for (DoorDirection direction : doors) {
            doorStates.put(direction, doorState);
        }
    }
}
