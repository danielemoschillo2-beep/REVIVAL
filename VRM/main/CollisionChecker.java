package VRM.main;

import java.util.List;
import java.awt.Rectangle;

import VRM.entity.Entity;
import VRM.room.RoomEnums.DoorDirection;
import VRM.room.RoomEnums.DoorState;
import VRM.room.Room;
import VRM.room.RoomGeometry;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {

        this.gp = gp;

    }

    public void checkTile(Entity entity) {

        checkRoom(entity, gp.getCurrentRoom());
    }

    public void checkRoom(Entity entity, Room room) {

        int deltaX = 0;
        int deltaY = 0;

        switch (entity.direction) {
            case UP -> deltaY = -entity.speed;
            case DOWN -> deltaY = entity.speed;
            case LEFT -> deltaX = -entity.speed;
            case RIGHT -> deltaX = entity.speed;
        }

        if (isRoomMovementBlocked(entity, room, deltaX, deltaY)) {
            entity.collisionOn = true;
        }
    }

    public boolean isRoomMovementBlocked(Entity entity, Room room, int deltaX, int deltaY) {
        int nextWorldX = entity.worldX + deltaX;
        int nextWorldY = entity.worldY + deltaY;

        int roomOffsetX = gp.getRoomOffsetX();
        int roomOffsetY = gp.getRoomOffsetY();

        int left = nextWorldX + entity.solidArea.x - roomOffsetX;
        int right = left + entity.solidArea.width - 1;
        int top = nextWorldY + entity.solidArea.y - roomOffsetY;
        int bottom = top + entity.solidArea.height - 1;

        return !isWalkableRoomPoint(room, left, top)
                || !isWalkableRoomPoint(room, right, top)
                || !isWalkableRoomPoint(room, left, bottom)
                || !isWalkableRoomPoint(room, right, bottom);
    }

    private boolean isWalkableRoomPoint(Room room, int x, int y) {
        RoomGeometry geometry = room.getGeometry();
        int roomWidth = geometry.getColumns() * gp.tileSize;
        int roomHeight = geometry.getRows() * gp.tileSize;

        if (x < 0 || x >= roomWidth || y < 0 || y >= roomHeight) {
            return false;
        }

        Rectangle walkableTiles = geometry.getWalkableBounds();
        Rectangle walkablePixels = new Rectangle(
                walkableTiles.x * gp.tileSize,
                walkableTiles.y * gp.tileSize,
                walkableTiles.width * gp.tileSize,
                walkableTiles.height * gp.tileSize);

        if (walkablePixels.contains(x, y)) {
            // Gli ostacoli del layout condividono il sistema di collisione della stanza.
            return !room.getLayout().isPixelPointBlocked(x, y, gp.tileSize);
        }

        for (DoorDirection direction : room.getDoors()) {
            // Le porte chiuse o bloccate continuano a comportarsi come pareti.
            if (room.getDoorState(direction) == DoorState.OPEN
                    && geometry.getDoorPixelBounds(direction, gp.tileSize).contains(x, y)) {
                return true;
            }
        }
        return false;
    }

    public Entity checkObject(Entity entity, boolean player) {

        Entity collidedObject = null;

        for (Entity object : gp.entityManager.getObjects()) {

            // prendiamo l'entità che c'è nell'area solida
            entity.solidArea.x = entity.worldX + entity.solidArea.x;
            entity.solidArea.y = entity.worldY + entity.solidArea.y;

            // prendiamo la posizione dell'oggetto
            object.solidArea.x = object.worldX + object.solidArea.x;
            object.solidArea.y = object.worldY + object.solidArea.y;

            switch (entity.direction) {
                case UP:
                    entity.solidArea.y -= entity.speed;
                    break;
                case DOWN:
                    entity.solidArea.y += entity.speed;
                    break;
                case LEFT:
                    entity.solidArea.x -= entity.speed;
                    break;
                case RIGHT:
                    entity.solidArea.x += entity.speed;
                    break;
            }

            if (entity.solidArea.intersects(object.solidArea)) {
                if (object.collision) {
                    entity.collisionOn = true;
                }
                if (player) {
                    collidedObject = object;
                }
            }

            entity.solidArea.x = entity.solidAreaDefaultX;
            entity.solidArea.y = entity.solidAreaDefaultY;
            object.solidArea.x = object.solidAreaDefaultX;
            object.solidArea.y = object.solidAreaDefaultY;
        }

        return collidedObject;
    }

    /**
     * Controlla la collisione con una lista dinamica e restituisce direttamente
     * l'entità incontrata. Se non avviene alcuna collisione restituisce null.
     */
    public Entity checkEntity(Entity entity, List<Entity> targets) {

        return checkEntity(entity, targets, 0);
    }

    /** Controlla anche un margine visivo opzionale attorno alle entità bersaglio. */
    public Entity checkEntity(Entity entity, List<Entity> targets, int separation) {

        Entity collidedEntity = null;
        int safeSeparation = Math.max(0, separation);

        for (Entity target : targets) {
            if (target == null || !target.alive || target.dying) {
                continue;
            }

            Rectangle entityBounds = new Rectangle(
                    entity.worldX + entity.solidArea.x,
                    entity.worldY + entity.solidArea.y,
                    entity.solidArea.width,
                    entity.solidArea.height);
            Rectangle currentBounds = new Rectangle(entityBounds);
            Rectangle targetBounds = new Rectangle(
                    target.worldX + target.solidArea.x,
                    target.worldY + target.solidArea.y,
                    target.solidArea.width,
                    target.solidArea.height);

            switch (entity.direction) {
                case UP:
                    entityBounds.y -= entity.speed;
                    break;
                case DOWN:
                    entityBounds.y += entity.speed;
                    break;
                case LEFT:
                    entityBounds.x -= entity.speed;
                    break;
                case RIGHT:
                    entityBounds.x += entity.speed;
                    break;
            }

            targetBounds.grow(safeSeparation, safeSeparation);
            if (target != entity && blocksMovement(entity, currentBounds, entityBounds, targetBounds)) {
                entity.collisionOn = true;
                collidedEntity = target;
            }
        }

        return collidedEntity;
    }

    /** Verifica una traslazione libera senza dipendere dalle quattro direzioni cardinali. */
    public boolean isEntityMovementBlocked(Entity entity, List<Entity> targets,
            int separation, int deltaX, int deltaY) {
        Rectangle currentBounds = new Rectangle(
                entity.worldX + entity.solidArea.x,
                entity.worldY + entity.solidArea.y,
                entity.solidArea.width, entity.solidArea.height);
        Rectangle nextBounds = new Rectangle(
                entity.worldX + entity.solidArea.x + deltaX,
                entity.worldY + entity.solidArea.y + deltaY,
                entity.solidArea.width,
                entity.solidArea.height);
        int safeSeparation = Math.max(0, separation);

        for (Entity target : targets) {
            if (target == null || target == entity || !target.alive || target.dying) {
                continue;
            }
            Rectangle targetBounds = new Rectangle(
                    target.worldX + target.solidArea.x,
                    target.worldY + target.solidArea.y,
                    target.solidArea.width,
                    target.solidArea.height);
            targetBounds.grow(safeSeparation, safeSeparation);
            if (blocksMovement(entity, currentBounds, nextBounds, targetBounds)) {
                return true;
            }
        }
        return false;
    }

    private boolean blocksMovement(Entity entity, Rectangle current, Rectangle next, Rectangle target) {
        if (!next.intersects(target)) return false;
        if (!(entity instanceof VRM.entity.Enemy) || !current.intersects(target)) return true;
        Rectangle currentOverlap = current.intersection(target);
        Rectangle nextOverlap = next.intersection(target);
        long currentArea = (long) currentOverlap.width * currentOverlap.height;
        long nextArea = (long) nextOverlap.width * nextOverlap.height;
        // Una sovrapposizione preesistente deve poter diminuire, non intrappolare entrambi.
        if (nextArea < currentArea) return false;
        if (nextArea > currentArea) return true;
        double currentDistance = java.awt.geom.Point2D.distanceSq(current.getCenterX(),
                current.getCenterY(), target.getCenterX(), target.getCenterY());
        double nextDistance = java.awt.geom.Point2D.distanceSq(next.getCenterX(),
                next.getCenterY(), target.getCenterX(), target.getCenterY());
        return nextDistance <= currentDistance;
    }

    public boolean checkPlayer(Entity entity) {

        return checkPlayer(entity, true);
    }

    public boolean checkPlayer(Entity entity, boolean anticipateMovement) {

        boolean contactPlayer = false;
        // prensiamo l'entità che c'è nell'area solid
        entity.solidArea.x = entity.worldX + entity.solidArea.x;
        entity.solidArea.y = entity.worldY + entity.solidArea.y;

        // prendimao la posizione dell'obj
        gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
        gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;

        if (anticipateMovement) {
            switch (entity.direction) {
                case UP -> entity.solidArea.y -= entity.speed;
                case DOWN -> entity.solidArea.y += entity.speed;
                case LEFT -> entity.solidArea.x -= entity.speed;
                case RIGHT -> entity.solidArea.x += entity.speed;
            }
        }
        if (entity.solidArea.intersects(gp.player.solidArea)) {
            entity.collisionOn = true;
            contactPlayer = true;
        }

        entity.solidArea.x = entity.solidAreaDefaultX;
        entity.solidArea.y = entity.solidAreaDefaultY;
        gp.player.solidArea.x = gp.player.solidAreaDefaultX;
        gp.player.solidArea.y = gp.player.solidAreaDefaultY;

        return contactPlayer;

    }

}
