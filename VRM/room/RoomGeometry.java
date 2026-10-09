package VRM.room;

import java.awt.Point;
import java.awt.Rectangle;

import VRM.config.Constants;
import VRM.room.RoomEnums.DoorDirection;

public final class RoomGeometry {

    public static final RoomGeometry STANDARD = new RoomGeometry(
            Constants.ROOM_COLUMNS,
            Constants.ROOM_ROWS,
            Constants.ROOM_WALL_THICKNESS,
            Constants.ROOM_DOOR_SIZE);

    private final int columns;
    private final int rows;
    private final int wallThickness;
    private final int doorSize;

    public RoomGeometry(int columns, int rows, int wallThickness, int doorSize) {
        if (columns <= wallThickness * 2 || rows <= wallThickness * 2) {
            throw new IllegalArgumentException("Le pareti non possono occupare l'intera stanza");
        }
        if (wallThickness <= 0) {
            throw new IllegalArgumentException("Lo spessore delle pareti deve essere positivo");
        }
        if (doorSize <= 0
                || doorSize > columns - wallThickness * 2
                || doorSize > rows - wallThickness * 2) {
            throw new IllegalArgumentException("La dimensione della porta non è valida");
        }

        this.columns = columns;
        this.rows = rows;
        this.wallThickness = wallThickness;
        this.doorSize = doorSize;
    }

    public Rectangle getWalkableBounds() {
        return new Rectangle(
                wallThickness,
                wallThickness,
                columns - wallThickness * 2,
                rows - wallThickness * 2);
    }

    public Rectangle getDoorBounds(DoorDirection direction) {
        if (direction == null) {
            throw new IllegalArgumentException("La direzione della porta non può essere null");
        }

        int horizontalDoorStart = (columns - doorSize) / 2;
        int verticalDoorStart = (rows - doorSize) / 2;

        return switch (direction) {
            case UP -> new Rectangle(horizontalDoorStart, 0, doorSize, wallThickness);
            case DOWN -> new Rectangle(
                    horizontalDoorStart,
                    rows - wallThickness,
                    doorSize,
                    wallThickness);
            case LEFT -> new Rectangle(0, verticalDoorStart, wallThickness, doorSize);
            case RIGHT -> new Rectangle(
                    columns - wallThickness,
                    verticalDoorStart,
                    wallThickness,
                    doorSize);
        };
    }

    public Rectangle getDoorPixelBounds(DoorDirection direction, int tileSize) {
        if (direction == null) {
            throw new IllegalArgumentException("La direzione della porta non può essere null");
        }
        if (tileSize <= 0) {
            throw new IllegalArgumentException("La dimensione del tile deve essere positiva");
        }

        int roomWidth = columns * tileSize;
        int roomHeight = rows * tileSize;
        // Mezzo tile di tolleranza rende il passaggio agevole anche fuori dal centro.
        int doorLength = Math.min(doorSize * tileSize + tileSize / 2,
                Math.min(columns - wallThickness * 2, rows - wallThickness * 2) * tileSize);
        int wallSize = wallThickness * tileSize;
        int horizontalDoorStart = (roomWidth - doorLength) / 2;
        int verticalDoorStart = (roomHeight - doorLength) / 2;

        return switch (direction) {
            case UP -> new Rectangle(horizontalDoorStart, 0, doorLength, wallSize);
            case DOWN -> new Rectangle(
                    horizontalDoorStart,
                    roomHeight - wallSize,
                    doorLength,
                    wallSize);
            case LEFT -> new Rectangle(0, verticalDoorStart, wallSize, doorLength);
            case RIGHT -> new Rectangle(
                    roomWidth - wallSize,
                    verticalDoorStart,
                    wallSize,
                    doorLength);
        };
    }

    public Point getEntryTile(DoorDirection entranceDirection) {
        Rectangle door = getDoorBounds(entranceDirection);
        int centerX = door.x + door.width / 2;
        int centerY = door.y + door.height / 2;

        return switch (entranceDirection) {
            case UP -> new Point(centerX, wallThickness);
            case DOWN -> new Point(centerX, rows - wallThickness - 1);
            case LEFT -> new Point(wallThickness, centerY);
            case RIGHT -> new Point(columns - wallThickness - 1, centerY);
        };
    }

    public int getColumns() {
        return columns;
    }

    public int getRows() {
        return rows;
    }

    public int getWallThickness() {
        return wallThickness;
    }

    public int getDoorSize() {
        return doorSize;
    }
}
