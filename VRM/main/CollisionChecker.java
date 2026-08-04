package VRM.main;

import java.util.List;

import VRM.entity.Entity;

public class CollisionChecker {

    GamePanel gp;

    public CollisionChecker(GamePanel gp) {

        this.gp = gp;

    }

    public void checkTile(Entity entity) {

        int entityLeftWorldX = entity.worldX + entity.solidArea.x;
        int entityRightWorldX = entity.worldX + entity.solidArea.x + entity.solidArea.width;
        int entityTopWorldY = entity.worldY + entity.solidArea.y;
        int entityBottomWorldY = entity.worldY + entity.solidArea.y + entity.solidArea.height;

        int entityLeftCol = entityLeftWorldX / gp.tileSize;
        int entityRightCol = entityRightWorldX / gp.tileSize;
        int entityTopRow = entityTopWorldY / gp.tileSize;
        int entityBottomRow = entityBottomWorldY / gp.tileSize;

        switch (entity.direction) {

            case UP:
                entityTopRow = (entityTopWorldY - entity.speed) / gp.tileSize;
                if (gp.tileM.isCollisionTile(entityLeftCol, entityTopRow)
                        || gp.tileM.isCollisionTile(entityRightCol, entityTopRow)) {
                    entity.collisionOn = true;
                }
                break;
            case DOWN:
                entityBottomRow = (entityBottomWorldY + entity.speed) / gp.tileSize;
                if (gp.tileM.isCollisionTile(entityLeftCol, entityBottomRow)
                        || gp.tileM.isCollisionTile(entityRightCol, entityBottomRow)) {
                    entity.collisionOn = true;
                }
                break;
            case RIGHT:
                entityRightCol = (entityRightWorldX + entity.speed) / gp.tileSize;
                if (gp.tileM.isCollisionTile(entityRightCol, entityTopRow)
                        || gp.tileM.isCollisionTile(entityRightCol, entityBottomRow)) {
                    entity.collisionOn = true;
                }
                break;
            case LEFT:
                entityLeftCol = (entityLeftWorldX - entity.speed) / gp.tileSize;
                if (gp.tileM.isCollisionTile(entityLeftCol, entityTopRow)
                        || gp.tileM.isCollisionTile(entityLeftCol, entityBottomRow)) {
                    entity.collisionOn = true;
                }
                break;

        }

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

        Entity collidedEntity = null;

        for (Entity target : targets) {
            if (target == null) {
                continue;
            }

            entity.solidArea.x = entity.worldX + entity.solidArea.x;
            entity.solidArea.y = entity.worldY + entity.solidArea.y;

            target.solidArea.x = target.worldX + target.solidArea.x;
            target.solidArea.y = target.worldY + target.solidArea.y;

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

            if (target != entity && entity.solidArea.intersects(target.solidArea)) {
                entity.collisionOn = true;
                collidedEntity = target;
            }

            entity.solidArea.x = entity.solidAreaDefaultX;
            entity.solidArea.y = entity.solidAreaDefaultY;
            target.solidArea.x = target.solidAreaDefaultX;
            target.solidArea.y = target.solidAreaDefaultY;
        }

        return collidedEntity;
    }

    public boolean checkPlayer(Entity entity) {

        boolean contactPlayer = false;
        // prensiamo l'entità che c'è nell'area solid
        entity.solidArea.x = entity.worldX + entity.solidArea.x;
        entity.solidArea.y = entity.worldY + entity.solidArea.y;

        // prendimao la posizione dell'obj
        gp.player.solidArea.x = gp.player.worldX + gp.player.solidArea.x;
        gp.player.solidArea.y = gp.player.worldY + gp.player.solidArea.y;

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
