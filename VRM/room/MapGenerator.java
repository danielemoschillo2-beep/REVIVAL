package VRM.room;

import java.awt.Point;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

import VRM.config.Constants;
import VRM.config.Variable;

public final class MapGenerator {

    private static final DoorDirection[] GENERATION_DIRECTIONS = {
            DoorDirection.UP,
            DoorDirection.RIGHT,
            DoorDirection.DOWN,
            DoorDirection.LEFT
    };

    public RoomMap generate(int roomCount, long seed) {
        if (roomCount < 4) {
            throw new IllegalArgumentException("Servono almeno quattro stanze per i tipi previsti");
        }

        // Il generatore dedicato rende la mappa indipendente dagli altri eventi casuali.
        Random mapRandom = new Random(seed);
        List<Point> positions = generateConnectedPositions(roomCount, mapRandom);
        Map<Point, RoomType> types = assignRoomTypes(positions, mapRandom);
        RoomMap roomMap = createRooms(positions, types, mapRandom);
        connectAdjacentRooms(roomMap);
        return roomMap;
    }

    private List<Point> generateConnectedPositions(int roomCount, Random random) {
        List<Point> positions = new ArrayList<>();
        positions.add(new Point(0, 0));

        while (positions.size() < roomCount) {
            List<Expansion> possibleExpansions = new ArrayList<>();

            for (Point origin : positions) {
                for (DoorDirection direction : GENERATION_DIRECTIONS) {
                    Point destination = move(origin, direction);
                    if (!positions.contains(destination)) {
                        possibleExpansions.add(new Expansion(destination));
                    }
                }
            }

            Expansion selected = possibleExpansions.get(random.nextInt(possibleExpansions.size()));
            positions.add(selected.destination());
        }
        return positions;
    }

    private Map<Point, RoomType> assignRoomTypes(List<Point> positions, Random random) {
        Map<Point, RoomType> types = new HashMap<>();
        Point start = positions.get(0);
        Point boss = selectFarthestPosition(positions, start, random);
        List<Point> available = new ArrayList<>(positions);
        available.remove(start);
        available.remove(boss);

        Point shop = available.remove(random.nextInt(available.size()));
        Point reward = available.remove(random.nextInt(available.size()));

        for (Point position : positions) {
            types.put(position, RoomType.COMBAT);
        }
        types.put(start, RoomType.START);
        types.put(boss, RoomType.BOSS);
        types.put(shop, RoomType.SHOP);
        types.put(reward, RoomType.REWARD);
        return types;
    }

    private Point selectFarthestPosition(List<Point> positions, Point start, Random random) {
        int maximumDistance = -1;
        List<Point> farthestPositions = new ArrayList<>();

        for (Point position : positions) {
            if (position.equals(start)) {
                continue;
            }
            int distance = Math.abs(position.x - start.x) + Math.abs(position.y - start.y);
            if (distance > maximumDistance) {
                maximumDistance = distance;
                farthestPositions.clear();
                farthestPositions.add(position);
            } else if (distance == maximumDistance) {
                farthestPositions.add(position);
            }
        }
        return farthestPositions.get(random.nextInt(farthestPositions.size()));
    }

    private RoomMap createRooms(List<Point> positions, Map<Point, RoomType> types, Random random) {
        List<Room> rooms = new ArrayList<>();
        for (int id = 0; id < positions.size(); id++) {
            Point position = positions.get(id);
            int textureType = Variable.ROOM_TEXTURE_TYPE;
            int groundTexture = Variable.GROUND_TEXTURE_NUMBER;

            // Ogni stanza riceve una variante grafica stabile per lo stesso seed.
            if (Variable.RANDOMIZE_ROOM_TEXTURES) {
                textureType = random.nextInt(Constants.NUM_WALL_TYPES) + 1;
                groundTexture = random.nextInt(Constants.NUM_GROUND_TEXTURES)
                        + Constants.FIRST_GROUND_TEXTURE;
            }

            rooms.add(new Room(id, position.x, position.y, types.get(position),
                    RoomGeometry.STANDARD, textureType, groundTexture));
        }
        return new RoomMap(rooms);
    }

    private void connectAdjacentRooms(RoomMap roomMap) {
        for (Room room : roomMap.getRooms()) {
            // Destra e basso sono sufficienti: connect() crea anche il ritorno.
            connectIfPresent(roomMap, room, DoorDirection.RIGHT, 1, 0);
            connectIfPresent(roomMap, room, DoorDirection.DOWN, 0, 1);
        }
    }

    private void connectIfPresent(RoomMap roomMap, Room room, DoorDirection direction,
            int deltaX, int deltaY) {
        Room adjacent = roomMap.getRoomAt(room.getMapX() + deltaX, room.getMapY() + deltaY);
        if (adjacent != null) {
            room.connect(direction, adjacent);
        }
    }

    private Point move(Point origin, DoorDirection direction) {
        return switch (direction) {
            case UP -> new Point(origin.x, origin.y - 1);
            case DOWN -> new Point(origin.x, origin.y + 1);
            case LEFT -> new Point(origin.x - 1, origin.y);
            case RIGHT -> new Point(origin.x + 1, origin.y);
        };
    }

    private record Expansion(Point destination) {
    }
}
