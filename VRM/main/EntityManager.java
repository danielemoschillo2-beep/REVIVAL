package VRM.main;

import java.util.List;

import VRM.entity.Entity;
import VRM.item.ShopOffer;
import VRM.room.RoomContent;

/** Gestisce esclusivamente il contenuto della stanza attualmente visualizzata. */
public class EntityManager {

    private RoomContent currentContent = new RoomContent();

    public void useRoomContent(RoomContent roomContent) {
        if (roomContent == null) {
            throw new IllegalArgumentException("Il contenuto della stanza non può essere null");
        }
        currentContent = roomContent;
    }

    public List<Entity> getObjects() {
        return currentContent.getObjects();
    }

    public List<Entity> getNpcs() {
        return currentContent.getNpcs();
    }

    public List<Entity> getMonsters() {
        return currentContent.getEnemies();
    }

    public List<Entity> getProjectiles() {
        return currentContent.getProjectiles();
    }

    public Entity getReward() {
        return currentContent.getReward();
    }

    public Entity takeReward() {
        return currentContent.takeReward();
    }

    public List<ShopOffer> getShopOffers() {
        return currentContent.getShopOffers();
    }

    public void removeShopOffer(ShopOffer offer) {
        currentContent.removeShopOffer(offer);
    }

    public void addObject(Entity object) {
        currentContent.addObject(object);
    }

    public void removeObject(Entity object) {
        currentContent.removeObject(object);
    }

    public void addNpc(Entity npc) {
        currentContent.addNpc(npc);
    }

    public void addMonster(Entity monster) {
        currentContent.addEnemy(monster);
    }

    public void addProjectile(Entity projectile) {
        currentContent.addProjectile(projectile);
    }

    public void clearObjects() {
        currentContent.clearObjects();
    }

    public void clearNpcs() {
        currentContent.clearNpcs();
    }

    public void clearMonsters() {
        currentContent.clearEnemies();
    }

    public void clearProjectiles() {
        currentContent.clearProjectiles();
    }

    public void clearCurrentRoomContent() {
        currentContent.clear();
    }

    public void update() {
        currentContent.update();
    }

    public void appendEntitiesTo(List<Entity> destination) {
        currentContent.appendEntitiesTo(destination);
    }
}
