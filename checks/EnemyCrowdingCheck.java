import java.awt.Rectangle;
import java.util.List;
import VRM.config.Variable;
import VRM.entity.Enemy;
import VRM.entity.Entity;
import VRM.entity.EntityEnums.Direction;
import VRM.entity.EntityEnums.EnemyRarity;
import VRM.main.GamePanel;
import VRM.room.*;

/** javac -cp bin:. -d /tmp checks/EnemyCrowdingCheck.java
 *  java -Djava.awt.headless=true -cp bin:/tmp:. EnemyCrowdingCheck
 */
public final class EnemyCrowdingCheck {
    private static final class ProbeEnemy extends Enemy {
        ProbeEnemy(GamePanel gp,int x,int y) {
            super(gp,"probe",1,0,0,EnemyRarity.COMMON);
            worldX=x;worldY=y;speed=2;solidArea=new Rectangle(0,0,32,32);
        }
        boolean move(Direction toward) { direction=toward;return tryMove(); }
    }
    private static void require(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }
    private static Rectangle bounds(Entity entity) {
        return new Rectangle(entity.worldX+entity.solidArea.x,entity.worldY+entity.solidArea.y,
                entity.solidArea.width,entity.solidArea.height);
    }
    public static void main(String[] args) {
        Variable.resetRandom(123456L);
        GamePanel gp=new GamePanel();gp.player.setWorldPosition(670,350);
        ProbeEnemy a=new ProbeEnemy(gp,300,220),b=new ProbeEnemy(gp,332,220);
        gp.entityManager.clearMonsters();gp.entityManager.addMonster(a);gp.entityManager.addMonster(b);
        require(a.move(Direction.LEFT),"Cannot leave pre-existing separation margin");
        a.worldX=300;
        require(!a.move(Direction.RIGHT),"Can move deeper into neighbor");
        require(!gp.cChecker.isEntityMovementBlocked(a,List.of(a,b),12,-2,0),"Vector escape blocked");
        require(gp.cChecker.isEntityMovementBlocked(a,List.of(a,b),12,2,0),"Vector penetration allowed");
        a.worldX=b.worldX=300;a.worldY=b.worldY=220;
        require(a.move(Direction.UP),"Identical spawn cannot separate");
        int originalX=b.worldX,originalY=b.worldY;
        for(int i=0;i<30;i++) { a.move(Direction.UP);b.move(Direction.DOWN); }
        require(!bounds(a).intersects(bounds(b)),"Overlap persists after escaping");
        require(b.worldX!=originalX || b.worldY!=originalY,"Second enemy stays frozen");
        a.worldX=96;a.worldY=220;b.worldX=96;b.worldY=220;
        require(!a.move(Direction.LEFT),"Overlap escape bypasses wall");
        int checkedRooms=0,checkedPairs=0;
        for(int seed=0;seed<20;seed++) {
            Variable.resetRandom(seed);
            Dungeon dungeon=new DungeonGenerator().generate(seed);
            new RoomContentGenerator(gp).populate(dungeon);
            for(Floor floor:dungeon.getFloors())for(Room room:floor.getRoomMap().getRooms()) {
                List<Entity> enemies=room.getContent().getEnemies();
                if(enemies.size()<2)continue;
                checkedRooms++;
                for(int i=0;i<enemies.size();i++)for(int j=i+1;j<enemies.size();j++) {
                    Rectangle occupied=bounds(enemies.get(i));
                    occupied.grow(Math.max(0,Variable.ENEMY_MIN_SEPARATION)+gp.tileSize/4,
                                  Math.max(0,Variable.ENEMY_MIN_SEPARATION)+gp.tileSize/4);
                    require(!occupied.intersects(bounds(enemies.get(j))),"Crowded spawn: seed "+seed+", room "+room.getId());
                    checkedPairs++;
                }
            }
        }
        System.out.println("PASS: uscita da sovrapposizioni e margini, blocco di compenetrazione e pareti; "+checkedPairs+
                " coppie in "+checkedRooms+" stanze generate su 20 seed.");
    }
}
