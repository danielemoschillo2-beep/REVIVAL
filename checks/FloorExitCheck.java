import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import VRM.config.Variable;
import VRM.entity.FloorExit;
import VRM.main.GamePanel;
import VRM.room.*;
import VRM.room.RoomEnums.*;

/** javac -cp bin:. -d /tmp checks/FloorExitCheck.java
 *  java -Djava.awt.headless=true -cp bin:/tmp:. FloorExitCheck
 */
public final class FloorExitCheck {
    private static void require(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }
    public static void main(String[] args)throws Exception {
        Variable.resetRandom(1792084058723L);
        GamePanel gp=new GamePanel();gp.gameState=gp.playState;gp.setSize(816,528);
        BufferedImage texture=ImageIO.read(FloorExitCheck.class.getResourceAsStream("/VRM/res/objects/floor_exit.png"));
        require(texture.getColorModel().hasAlpha(),"Texture lacks transparency");
        require((texture.getRGB(0,0)>>>24)==0,"Opaque background");
        Field rm=GamePanel.class.getDeclaredField("roomManager");rm.setAccessible(true);
        RoomManager manager=(RoomManager)rm.get(gp);
        Field current=RoomManager.class.getDeclaredField("currentRoom");current.setAccessible(true);
        for(int floor=1;floor<=2;floor++) {
            Room boss=manager.getCurrentFloor().getRoomMap().getRooms().stream()
                    .filter(room->room.getType()==RoomType.BOSS).findFirst().orElseThrow();
            current.set(manager,boss);gp.entityManager.useRoomContent(boss.getContent());
            boss.setState(RoomState.ACTIVE);boss.getContent().activate();gp.entityManager.clearMonsters();
            gp.player.setWorldPosition(350,320);gp.update();
            require(gp.entityManager.getReward() instanceof FloorExit,"Missing exit after boss: floor "+floor);
            FloorExit exit=(FloorExit)gp.entityManager.getReward();
            require(exit.worldX+FloorExit.WIDTH/2==408 && exit.worldY+FloorExit.HEIGHT/2==264,"Exit not centered");
            if(args.length>0) {
                Path out=Path.of(args[0]);Files.createDirectories(out);
                BufferedImage image=new BufferedImage(816,528,BufferedImage.TYPE_INT_RGB);
                Graphics2D g=image.createGraphics();gp.paint(g);g.dispose();
                ImageIO.write(image,"png",out.resolve("floor"+floor+"-hatch-game.png").toFile());
            }
            gp.player.setWorldPosition(96,96);gp.keyHandler.enterPressed=true;gp.update();
            require(gp.getCurrentFloor().getFloorNumber()==floor,"Exit activates from afar");
            gp.player.setWorldPosition(exit.worldX,exit.worldY);gp.keyHandler.enterPressed=true;gp.update();
            require(gp.getCurrentFloor().getFloorNumber()==floor+1,"Enter does not descend");
            require(gp.getCurrentRoom().getType()==RoomType.START,"Wrong destination after descent");
        }
        Room finalBoss=manager.getCurrentFloor().getRoomMap().getRooms().stream()
                .filter(room->room.getType()==RoomType.BOSS).findFirst().orElseThrow();
        current.set(manager,finalBoss);gp.entityManager.useRoomContent(finalBoss.getContent());
        finalBoss.setState(RoomState.ACTIVE);finalBoss.getContent().activate();gp.entityManager.clearMonsters();gp.update();
        require(gp.gameState==gp.victoryState,"Final boss does not trigger victory");
        require(!(gp.entityManager.getReward() instanceof FloorExit),"Unexpected exit on final floor");
        System.out.println("PASS: botola centrata dopo i primi due boss, Invio vicino/fuori portata, arrivo allo spawn successivo; vittoria dopo l'ultimo boss.");
    }
}
