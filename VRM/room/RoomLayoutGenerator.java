package VRM.room;

import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Random;
import java.util.Set;

import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.RoomType;

/**
 * Seleziona layout riproducibili e scarta quelli che interrompono i percorsi.
 */
public final class RoomLayoutGenerator {

    private static final long LAYOUT_SEED_MIXER = 0xA24BAED4963EE407L;

    public RoomLayout generate(Floor floor, Room room) {
        if (room.getType() == RoomType.START
                || room.getType() == RoomType.SHOP
                || room.getType() == RoomType.REWARD
                || room.getType() == RoomType.BOSS) {
            return RoomLayout.EMPTY;
        }

        List<RoomLayout> candidates = createCombatLayouts(room.getGeometry());
        Random random = new Random(
                floor.getSeed() ^ LAYOUT_SEED_MIXER * (room.getId() + 1L));
        Collections.shuffle(candidates, random);

        for (RoomLayout candidate : candidates) {
            if (isValid(candidate, room)) {
                return candidate;
            }
        }
        return RoomLayout.EMPTY;
    }

    private List<RoomLayout> createCombatLayouts(RoomGeometry geometry) {
        Rectangle area = geometry.getWalkableBounds();
        int centerX = area.x + area.width / 2;
        int centerY = area.y + area.height / 2;
        List<RoomLayout> layouts = new ArrayList<>();
        layouts.add(RoomLayout.EMPTY);
        layouts.add(new RoomLayout("corridoio spezzato", List.of(
                new Rectangle(area.x + 3, area.y + 1, 1, 2),
                new Rectangle(area.x + area.width - 4,
                        area.y + area.height - 3, 1, 2))));
        layouts.add(new RoomLayout("quattro isole", List.of(
                new Rectangle(centerX - 3, centerY - 2, 1, 1),
                new Rectangle(centerX + 3, centerY - 2, 1, 1),
                new Rectangle(centerX - 3, centerY + 2, 1, 1),
                new Rectangle(centerX + 3, centerY + 2, 1, 1))));
        layouts.add(new RoomLayout("coperture sfalsate", List.of(
                new Rectangle(area.x + 2, centerY - 1, 2, 1),
                new Rectangle(centerX - 1, centerY + 1, 2, 1),
                new Rectangle(area.x + area.width - 4, centerY - 1, 2, 1))));
        layouts.add(new RoomLayout("croce aperta", List.of(
                new Rectangle(centerX - 4, centerY, 2, 1),
                new Rectangle(centerX + 3, centerY, 2, 1),
                new Rectangle(centerX, centerY - 1, 1, 1),
                new Rectangle(centerX, centerY + 1, 1, 1))));
        return layouts;
    }

    private boolean isValid(RoomLayout layout, Room room) {
        Rectangle walkable = room.getGeometry().getWalkableBounds();
        for (Rectangle obstacle : layout.getObstacles()) {
            if (!walkable.contains(obstacle)
                    || isNearAnEntrance(obstacle, room)) {
                return false;
            }
        }
        return allEntrancesConnected(layout, room);
    }

    private boolean isNearAnEntrance(Rectangle obstacle, Room room) {
        for (DoorDirection direction : room.getDoors()) {
            Point entrance = room.getGeometry().getEntryTile(direction);
            Rectangle clearance = new Rectangle(entrance.x - 1, entrance.y - 1, 3, 3);
            if (obstacle.intersects(clearance)) {
                return true;
            }
        }
        return false;
    }

    private boolean allEntrancesConnected(RoomLayout layout, Room room) {
        List<Point> entrances = room.getDoors().stream()
                .map(room.getGeometry()::getEntryTile)
                .toList();
        if (entrances.isEmpty()) {
            return true;
        }

        Rectangle walkable = room.getGeometry().getWalkableBounds();
        Queue<Point> pending = new ArrayDeque<>();
        Set<Point> visited = new HashSet<>();
        pending.add(entrances.get(0));
        visited.add(entrances.get(0));

        int[][] offsets = { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } };
        while (!pending.isEmpty()) {
            Point current = pending.remove();
            for (int[] offset : offsets) {
                Point next = new Point(current.x + offset[0], current.y + offset[1]);
                if (walkable.contains(next)
                        && !layout.isTileBlocked(next.x, next.y)
                        && visited.add(next)) {
                    pending.add(next);
                }
            }
        }
        return entrances.stream().allMatch(visited::contains);
    }
}
