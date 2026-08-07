package VRM.room;

import java.awt.Point;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import VRM.room.RoomEnums.RoomType;

public final class RoomMap {

    private final List<Room> rooms;
    private final Map<Point, Room> roomsByPosition;
    private final Room startRoom;

    public RoomMap(List<Room> rooms) {
        if (rooms == null || rooms.isEmpty()) {
            throw new IllegalArgumentException("La mappa deve contenere almeno una stanza");
        }

        this.rooms = Collections.unmodifiableList(new ArrayList<>(rooms));
        roomsByPosition = new LinkedHashMap<>();
        Room foundStart = null;

        for (Room room : rooms) {
            Point position = new Point(room.getMapX(), room.getMapY());
            if (roomsByPosition.put(position, room) != null) {
                throw new IllegalArgumentException("Due stanze occupano la stessa posizione");
            }
            if (room.getType() == RoomType.START) {
                foundStart = room;
            }
        }

        if (foundStart == null) {
            throw new IllegalArgumentException("La mappa non contiene una stanza iniziale");
        }
        startRoom = foundStart;
    }

    public List<Room> getRooms() {
        return rooms;
    }

    public Room getRoomAt(int mapX, int mapY) {
        return roomsByPosition.get(new Point(mapX, mapY));
    }

    public Room getStartRoom() {
        return startRoom;
    }
}
