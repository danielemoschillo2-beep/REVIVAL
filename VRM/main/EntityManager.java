package VRM.main;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import VRM.entity.Entity;

/**
 * Conserva e aggiorna le entità dinamiche presenti nel mondo di gioco.
 * Il rendering resta responsabilità di GamePanel.
 */
public class EntityManager {

    private final List<Entity> objects = new ArrayList<>();
    private final List<Entity> npcs = new ArrayList<>();
    private final List<Entity> monsters = new ArrayList<>();

    private final List<Entity> objectsView = Collections.unmodifiableList(objects);
    private final List<Entity> npcsView = Collections.unmodifiableList(npcs);
    private final List<Entity> monstersView = Collections.unmodifiableList(monsters);

    public List<Entity> getObjects() {
        return objectsView;
    }

    public List<Entity> getNpcs() {
        return npcsView;
    }

    public List<Entity> getMonsters() {
        return monstersView;
    }

    public void addObject(Entity object) {
        objects.add(object);
    }

    public void addNpc(Entity npc) {
        npcs.add(npc);
    }

    public void addMonster(Entity monster) {
        monsters.add(monster);
    }

    public void clearObjects() {
        objects.clear();
    }

    public void clearNpcs() {
        npcs.clear();
    }

    public void clearMonsters() {
        monsters.clear();
    }

    public void update() {
        for (Entity npc : npcs) {
            npc.update();
        }

        Iterator<Entity> monsterIterator = monsters.iterator();
        while (monsterIterator.hasNext()) {
            Entity monster = monsterIterator.next();

            if (monster.alive) {
                monster.update();
            } else {
                monsterIterator.remove();
            }
        }
    }

    public void appendEntitiesTo(List<Entity> destination) {
        destination.addAll(npcs);
        destination.addAll(objects);
        destination.addAll(monsters);
    }
}
