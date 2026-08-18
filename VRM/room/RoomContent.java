package VRM.room;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import VRM.entity.Entity;

public final class RoomContent {

    private final List<Entity> objects = new ArrayList<>();
    private final List<Entity> npcs = new ArrayList<>();
    private final List<Entity> enemies = new ArrayList<>();
    private final List<Entity> projectiles = new ArrayList<>();
    private Entity reward;
    private boolean activated;

    public void update() {
        updateEntities(npcs);
        updateEntities(enemies);
        updateEntities(projectiles);
    }

    private void updateEntities(List<Entity> entities) {
        // L'iteratore permette di eliminare in sicurezza le entità non più attive.
        Iterator<Entity> iterator = entities.iterator();
        while (iterator.hasNext()) {
            Entity entity = iterator.next();
            if (entity.alive) {
                entity.update();
            }
            // Un proiettile può esaurirsi durante update e viene rimosso nello stesso frame.
            if (!entity.alive) {
                iterator.remove();
            }
        }
    }

    public boolean hasLivingEnemies() {
        return enemies.stream().anyMatch(enemy -> enemy.alive);
    }

    public long getLivingEnemyCount() {
        return enemies.stream().filter(enemy -> enemy.alive).count();
    }

    public void appendEntitiesTo(List<Entity> destination) {
        destination.addAll(npcs);
        destination.addAll(objects);
        destination.addAll(enemies);
        destination.addAll(projectiles);
        if (reward != null) {
            destination.add(reward);
        }
    }

    public void addObject(Entity object) {
        objects.add(requireEntity(object));
    }

    public void addNpc(Entity npc) {
        npcs.add(requireEntity(npc));
    }

    public void addEnemy(Entity enemy) {
        enemies.add(requireEntity(enemy));
    }

    public void addProjectile(Entity projectile) {
        projectiles.add(requireEntity(projectile));
    }

    public void clearObjects() {
        objects.clear();
    }

    public void clearNpcs() {
        npcs.clear();
    }

    public void clearEnemies() {
        enemies.clear();
    }

    public void clearProjectiles() {
        projectiles.clear();
    }

    public List<Entity> getObjects() {
        return Collections.unmodifiableList(objects);
    }

    public List<Entity> getNpcs() {
        return Collections.unmodifiableList(npcs);
    }

    public List<Entity> getEnemies() {
        return Collections.unmodifiableList(enemies);
    }

    public List<Entity> getProjectiles() {
        return Collections.unmodifiableList(projectiles);
    }

    public Entity getReward() {
        return reward;
    }

    public void setReward(Entity reward) {
        this.reward = reward;
    }

    public boolean isActivated() {
        return activated;
    }

    public void activate() {
        activated = true;
    }

    public void clear() {
        objects.clear();
        npcs.clear();
        enemies.clear();
        projectiles.clear();
        reward = null;
        activated = false;
    }

    private Entity requireEntity(Entity entity) {
        if (entity == null) {
            throw new IllegalArgumentException("L'entità non può essere null");
        }
        return entity;
    }
}
