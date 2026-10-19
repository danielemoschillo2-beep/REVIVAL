package VRM.room;

import java.awt.Point;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Random;

import VRM.config.Constants;
import VRM.config.Variable;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.RoomType;

public final class MapGenerator {

    private static final DoorDirection[] GENERATION_DIRECTIONS = {
            DoorDirection.UP,
            DoorDirection.RIGHT,
            DoorDirection.DOWN,
            DoorDirection.LEFT
    };

    public RoomMap generate(int roomCount, long seed) {
        return generate(roomCount, seed, 1);
    }

    public RoomMap generate(int roomCount, long seed, int floorNumber) {
        validateConfiguration(roomCount);
        if (floorNumber < 1 || floorNumber > Constants.NUM_FLOORS) {
            throw new IllegalArgumentException("Numero del piano non valido");
        }

        // Anche i tentativi scartati dipendono dal seed e restano riproducibili.
        Random mapRandom = new Random(seed);
        for (int attempt = 0; attempt < Variable.MAX_GENERATION_ATTEMPTS; attempt++) {
            Layout layout = generateCandidate(roomCount, mapRandom);
            if (layout == null || !isValidLayout(layout)) {
                continue;
            }

            Map<Point, RoomType> types = assignRoomTypes(layout, mapRandom);
            if (types == null) {
                continue;
            }

            RoomMap roomMap = createRooms(layout.positions(), types, mapRandom, floorNumber);
            connectRooms(roomMap, layout.edges());
            return roomMap;
        }

        throw new IllegalStateException(
                "Impossibile generare una mappa valida con i vincoli correnti");
    }

    private Layout generateCandidate(int roomCount, Random random) {
        List<Point> positions = new ArrayList<>();
        List<Edge> edges = new ArrayList<>();
        Map<Point, Integer> degrees = new HashMap<>();
        Point start = new Point(0, 0);
        positions.add(start);
        degrees.put(start, 0);

        while (positions.size() < roomCount) {
            List<Expansion> possibleExpansions = new ArrayList<>();

            for (Point origin : positions) {
                int maximumDegree = origin.equals(start)
                        ? Variable.MAX_START_ROOM_DOORS
                        : Variable.MAX_DOORS_PER_ROOM;
                if (degrees.get(origin) >= maximumDegree) {
                    continue;
                }

                for (DoorDirection direction : GENERATION_DIRECTIONS) {
                    Point destination = move(origin, direction);
                    if (positions.contains(destination)
                            || countOccupiedNeighbours(destination, positions) != 1
                            || exceedsMapDimensions(positions, destination)) {
                        continue;
                    }
                    possibleExpansions.add(new Expansion(origin, destination, direction));
                }
            }

            if (possibleExpansions.isEmpty()) {
                return null;
            }

            Expansion selected = possibleExpansions.get(random.nextInt(possibleExpansions.size()));
            positions.add(selected.destination());
            edges.add(new Edge(selected.origin(), selected.destination(), selected.direction()));
            degrees.put(selected.destination(), 1);
            degrees.put(selected.origin(), degrees.get(selected.origin()) + 1);
        }
        return new Layout(positions, edges);
    }

    private boolean isValidLayout(Layout layout) {
        Map<Point, Integer> degrees = calculateDegrees(layout);
        Map<Point, Integer> distances = calculateDistances(layout);
        Point start = layout.positions().get(0);
        int suitableLeaves = 0;
        boolean hasBossCandidate = false;

        for (Point position : layout.positions()) {
            int degree = degrees.getOrDefault(position, 0);
            if (degree > Variable.MAX_DOORS_PER_ROOM) {
                return false;
            }
            if (!position.equals(start) && degree == 1
                    && distances.get(position) >= Variable.MIN_SPECIAL_ROOM_DISTANCE) {
                suitableLeaves++;
                if (isBossCandidate(position, start, distances)) {
                    hasBossCandidate = true;
                }
            }
        }

        return degrees.get(start) <= Variable.MAX_START_ROOM_DOORS
                && suitableLeaves >= 3
                && hasBossCandidate;
    }

    private Map<Point, RoomType> assignRoomTypes(Layout layout, Random random) {
        Point start = layout.positions().get(0);
        Map<Point, Integer> degrees = calculateDegrees(layout);
        Map<Point, Integer> distances = calculateDistances(layout);
        List<Point> specialCandidates = new ArrayList<>();

        for (Point position : layout.positions()) {
            if (!position.equals(start)
                    && degrees.get(position) == 1
                    && distances.get(position) >= Variable.MIN_SPECIAL_ROOM_DISTANCE) {
                specialCandidates.add(position);
            }
        }

        List<Point> bossCandidates = specialCandidates.stream()
                .filter(position -> isBossCandidate(position, start, distances))
                .toList();
        Point boss = selectFarthestPosition(bossCandidates, distances, random);
        specialCandidates.remove(boss);
        if (boss == null || distances.get(boss) < Variable.MIN_BOSS_DISTANCE
                || specialCandidates.size() < 2) {
            return null;
        }

        Point shop = specialCandidates.remove(random.nextInt(specialCandidates.size()));
        Point reward = specialCandidates.remove(random.nextInt(specialCandidates.size()));
        Map<Point, RoomType> types = new HashMap<>();

        for (Point position : layout.positions()) {
            types.put(position, RoomType.COMBAT);
        }
        types.put(start, RoomType.START);
        types.put(boss, RoomType.BOSS);
        types.put(shop, RoomType.SHOP);
        types.put(reward, RoomType.REWARD);
        return types;
    }

    private boolean isBossCandidate(Point position, Point start, Map<Point, Integer> distances) {
        int mapDistance = Math.abs(position.x - start.x) + Math.abs(position.y - start.y);
        // Un percorso lungo può ripiegarsi vicino allo spawn: serve anche distanza sulla mappa.
        return distances.get(position) >= Variable.MIN_BOSS_DISTANCE
                && mapDistance >= Variable.MIN_BOSS_DISTANCE;
    }

    private Point selectFarthestPosition(List<Point> candidates,
            Map<Point, Integer> distances, Random random) {
        int maximumDistance = -1;
        List<Point> farthestPositions = new ArrayList<>();

        for (Point position : candidates) {
            int distance = distances.get(position);
            if (distance > maximumDistance) {
                maximumDistance = distance;
                farthestPositions.clear();
                farthestPositions.add(position);
            } else if (distance == maximumDistance) {
                farthestPositions.add(position);
            }
        }

        return farthestPositions.isEmpty()
                ? null
                : farthestPositions.get(random.nextInt(farthestPositions.size()));
    }

    private Map<Point, Integer> calculateDegrees(Layout layout) {
        Map<Point, Integer> degrees = new HashMap<>();
        for (Point position : layout.positions()) {
            degrees.put(position, 0);
        }
        for (Edge edge : layout.edges()) {
            degrees.put(edge.origin(), degrees.get(edge.origin()) + 1);
            degrees.put(edge.destination(), degrees.get(edge.destination()) + 1);
        }
        return degrees;
    }

    private Map<Point, Integer> calculateDistances(Layout layout) {
        Map<Point, List<Point>> neighbours = new HashMap<>();
        for (Point position : layout.positions()) {
            neighbours.put(position, new ArrayList<>());
        }
        for (Edge edge : layout.edges()) {
            neighbours.get(edge.origin()).add(edge.destination());
            neighbours.get(edge.destination()).add(edge.origin());
        }

        // La distanza indica quante porte separano una stanza dalla START.
        Map<Point, Integer> distances = new HashMap<>();
        Queue<Point> pending = new ArrayDeque<>();
        Point start = layout.positions().get(0);
        distances.put(start, 0);
        pending.add(start);

        while (!pending.isEmpty()) {
            Point current = pending.remove();
            for (Point neighbour : neighbours.get(current)) {
                if (!distances.containsKey(neighbour)) {
                    distances.put(neighbour, distances.get(current) + 1);
                    pending.add(neighbour);
                }
            }
        }
        return distances;
    }

    private RoomMap createRooms(List<Point> positions, Map<Point, RoomType> types,
            Random random, int floorNumber) {
        List<Room> rooms = new ArrayList<>();
        for (int id = 0; id < positions.size(); id++) {
            Point position = positions.get(id);
            int textureType = Variable.ROOM_TEXTURE_TYPE;
            int firstGroundTexture = Constants.getFirstGroundTextureForFloor(floorNumber);
            int groundVariant = Math.floorMod(
                    Variable.GROUND_TEXTURE_NUMBER - Constants.FIRST_GROUND_TEXTURE,
                    Constants.NUM_GROUND_TEXTURES);
            int groundTexture = firstGroundTexture + groundVariant;

            // Ogni stanza riceve una variante grafica stabile per lo stesso seed.
            if (Variable.RANDOMIZE_ROOM_TEXTURES) {
                textureType = random.nextInt(Constants.getWallTypesForFloor(floorNumber)) + 1;
                groundTexture = random.nextInt(Constants.NUM_GROUND_TEXTURES)
                        + firstGroundTexture;
            }

            rooms.add(new Room(id, position.x, position.y, types.get(position),
                    RoomGeometry.STANDARD, textureType, groundTexture));
        }
        return new RoomMap(rooms);
    }

    private void connectRooms(RoomMap roomMap, List<Edge> edges) {
        for (Edge edge : edges) {
            Room origin = roomMap.getRoomAt(edge.origin().x, edge.origin().y);
            Room destination = roomMap.getRoomAt(edge.destination().x, edge.destination().y);
            origin.connect(edge.direction(), destination);
        }
    }

    private int countOccupiedNeighbours(Point position, List<Point> positions) {
        int count = 0;
        for (DoorDirection direction : GENERATION_DIRECTIONS) {
            if (positions.contains(move(position, direction))) {
                count++;
            }
        }
        return count;
    }

    private boolean exceedsMapDimensions(List<Point> positions, Point candidate) {
        int minX = candidate.x;
        int maxX = candidate.x;
        int minY = candidate.y;
        int maxY = candidate.y;

        for (Point position : positions) {
            minX = Math.min(minX, position.x);
            maxX = Math.max(maxX, position.x);
            minY = Math.min(minY, position.y);
            maxY = Math.max(maxY, position.y);
        }
        return maxX - minX + 1 > Variable.MAP_MAX_WIDTH
                || maxY - minY + 1 > Variable.MAP_MAX_HEIGHT;
    }

    private Point move(Point origin, DoorDirection direction) {
        return switch (direction) {
            case UP -> new Point(origin.x, origin.y - 1);
            case DOWN -> new Point(origin.x, origin.y + 1);
            case LEFT -> new Point(origin.x - 1, origin.y);
            case RIGHT -> new Point(origin.x + 1, origin.y);
        };
    }

    private void validateConfiguration(int roomCount) {
        if (roomCount < 4) {
            throw new IllegalArgumentException("Servono almeno quattro stanze per i tipi previsti");
        }
        if (Variable.MAP_MAX_WIDTH <= 0 || Variable.MAP_MAX_HEIGHT <= 0
                || roomCount > Variable.MAP_MAX_WIDTH * Variable.MAP_MAX_HEIGHT) {
            throw new IllegalArgumentException("Le dimensioni massime della mappa non sono valide");
        }
        if (Variable.MAX_DOORS_PER_ROOM < 2 || Variable.MAX_DOORS_PER_ROOM > 4
                || Variable.MAX_START_ROOM_DOORS < 1
                || Variable.MAX_START_ROOM_DOORS > Variable.MAX_DOORS_PER_ROOM
                || Variable.MAX_GENERATION_ATTEMPTS <= 0) {
            throw new IllegalArgumentException("I vincoli di generazione non sono validi");
        }
    }

    private record Expansion(Point origin, Point destination, DoorDirection direction) {
    }

    private record Edge(Point origin, Point destination, DoorDirection direction) {
    }

    private record Layout(List<Point> positions, List<Edge> edges) {
    }
}
