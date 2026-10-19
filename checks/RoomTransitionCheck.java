import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.lang.reflect.Field;
import javax.imageio.ImageIO;
import VRM.config.Variable;
import VRM.main.GamePanel;
import VRM.room.Room;
import VRM.room.RoomManager;
import VRM.room.RoomRenderer;
import VRM.room.RoomEnums.*;

/** Eseguire dopo build.sh: javac -cp bin:. -d /tmp checks/RoomTransitionCheck.java
 *  java -Djava.awt.headless=true -cp bin:/tmp:. RoomTransitionCheck
 */
public final class RoomTransitionCheck {
    private static void require(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    private static RoomManager manager(GamePanel gp) throws Exception {
        Field field = GamePanel.class.getDeclaredField("roomManager");
        field.setAccessible(true);
        return (RoomManager) field.get(gp);
    }
    private static void current(RoomManager manager, Room room) throws Exception {
        Field field = RoomManager.class.getDeclaredField("currentRoom");
        field.setAccessible(true);
        field.set(manager, room);
    }
    public static void main(String[] args) throws Exception {
        Variable.resetRandom(123456L);
        GamePanel gp = new GamePanel();
        gp.gameState = gp.playState;
        RoomManager manager = manager(gp);
        int cases = 0;
        Field floorIndex = RoomManager.class.getDeclaredField("currentFloorIndex");
        floorIndex.setAccessible(true);
        for (int floor = 0; floor < 3; floor++) {
            floorIndex.setInt(manager, floor);
            for (RoomType destinationType : new RoomType[]{RoomType.COMBAT, RoomType.BOSS}) {
                for (DoorDirection direction : DoorDirection.values()) {
                    for (int lane : new int[]{-18,0,18}) {
                        Room source = new Room(100,0,0,RoomType.START);
                        Room destination = new Room(101,1,0,destinationType);
                        destination.getContent().addEnemy(new VRM.entity.BasicEnemy(gp,400,250,floor+1));
                        source.connect(direction,destination);
                        source.setState(RoomState.COMPLETED);
                        current(manager,source);
                        gp.entityManager.useRoomContent(source.getContent());
                        Rectangle door = source.getGeometry().getDoorPixelBounds(direction,gp.tileSize);
                        int cx = door.x + door.width/2, cy = door.y + door.height/2;
                        int halfX = gp.player.solidArea.width/2, halfY = gp.player.solidArea.height/2;
                        switch(direction) {
                            case UP -> { cx += lane; cy=96+halfY; }
                            case DOWN -> { cx += lane; cy=432-halfY; }
                            case LEFT -> { cy += lane; cx=96+halfX; }
                            case RIGHT -> { cy += lane; cx=720-halfX; }
                        }
                        gp.player.setWorldPosition(cx-halfX-gp.player.solidArea.x,cy-halfY-gp.player.solidArea.y);
                        int dx = direction == DoorDirection.LEFT ? -4 : direction == DoorDirection.RIGHT ? 4 : 0;
                        int dy = direction == DoorDirection.UP ? -4 : direction == DoorDirection.DOWN ? 4 : 0;
                        source.setDoorState(direction,DoorState.CLOSED);
                        require(gp.cChecker.isRoomMovementBlocked(gp.player,source,dx,dy),"Closed door passable");
                        source.setDoorState(direction,DoorState.LOCKED);
                        require(gp.cChecker.isRoomMovementBlocked(gp.player,source,dx,dy),"Locked door passable");
                        source.setDoorState(direction,DoorState.OPEN);
                        require(!gp.cChecker.isRoomMovementBlocked(gp.player,source,dx,dy),"Open door blocks lane "+lane);
                        // Subito fuori dalla bocca, lo stipite deve ancora bloccare il corpo.
                        int oldX=gp.player.worldX, oldY=gp.player.worldY;
                        if(dx==0) gp.player.setWorldPosition(oldX+50,oldY);
                        else gp.player.setWorldPosition(oldX,oldY+50);
                        require(gp.cChecker.isRoomMovementBlocked(gp.player,source,dx,dy),"Wall beside door passable");
                        gp.player.setWorldPosition(oldX,oldY);
                        gp.keyHandler.resetGameplayInput();
                        gp.keyHandler.moveLeft=direction==DoorDirection.LEFT;
                        gp.keyHandler.moveRight=direction==DoorDirection.RIGHT;
                        gp.keyHandler.moveUp=direction==DoorDirection.UP;
                        gp.keyHandler.moveDown=direction==DoorDirection.DOWN;
                        int attempts=0;
                        while(!manager.isTransitioning() && attempts++<40) gp.update();
                        require(manager.isTransitioning(),"Door never entered: "+direction);
                        require(gp.getCurrentRoom()==destination,"Wrong destination");
                        require(!destination.getContent().isActivated(),"Combat starts during entry");
                        require(destination.getDoorState(direction.opposite())==DoorState.OPEN,"Door closes during entry");
                        int actualLane = dx==0
                            ? gp.player.worldX+gp.player.solidArea.x+halfX-408
                            : gp.player.worldY+gp.player.solidArea.y+halfY-264;
                        require(actualLane==lane,"Lateral position lost");
                        int startX=manager.getTransitionPlayerX(),startY=manager.getTransitionPlayerY();
                        int targetX=gp.player.worldX,targetY=gp.player.worldY;
                        int lastX=startX,lastY=startY;
                        gp.gameState=gp.pauseState;
                        gp.update();
                        require(manager.getTransitionProgress()==0F,"Pause advances transition");
                        gp.gameState=gp.playState;
                        for(int frame=1;frame<Variable.ROOM_TRANSITION_FRAMES;frame++) {
                            gp.update();
                            int x=manager.getTransitionPlayerX(),y=manager.getTransitionPlayerY();
                            require((long)(x-lastX)*(targetX-startX)>=0,"Player reverses X");
                            require((long)(y-lastY)*(targetY-startY)>=0,"Player reverses Y");
                            require(gp.player.worldX==targetX && gp.player.worldY==targetY,"Gameplay moves during transition");
                            require(destination.getDoorState(direction.opposite())==DoorState.OPEN,"Entry closed before crossing ends");
                            lastX=x;lastY=y;
                        }
                        gp.update();
                        require(!manager.isTransitioning(),"Transition did not end");
                        require(destination.getContent().isActivated(),"Combat never starts");
                        require(destination.getDoorState(direction.opposite())==DoorState.CLOSED,"Combat door never closes");
                        require(manager.getTransitionPlayerX()==targetX && manager.getTransitionPlayerY()==targetY,"End position mismatch");
                        gp.update();
                        require(gp.getCurrentRoom()==destination && !manager.isTransitioning(),"Immediate return through entry");
                        cases++;
                    }
                }
            }
        }
        floorIndex.setInt(manager, 0);
        gp.keyHandler.resetGameplayInput();
        verifyDoorFrames(gp);
        System.out.println("PASS: "+cases+" attraversamenti, porte chiuse/bloccate, stipiti, continuita, pausa, chiusura dopo ingresso e nessun rientro immediato.");
        if(args.length>0) {
            renderPreview(gp,args[0]);
            renderDoorPreview(gp,args[0]);
        }
    }

    private static void verifyDoorFrames(GamePanel gp) throws Exception {
        RoomRenderer renderer = new RoomRenderer(gp);
        Field floorIndex = RoomManager.class.getDeclaredField("currentFloorIndex");
        floorIndex.setAccessible(true);
        for (int floor = 0; floor < 3; floor++) {
            floorIndex.setInt(manager(gp), floor);
            for (int variant = 1; variant <= 3; variant++) {
                for (DoorDirection direction : DoorDirection.values()) {
                    for (RoomType type : new RoomType[]{RoomType.START,RoomType.BOSS}) {
                        Room room = new Room(130,0,0,RoomType.START,
                                VRM.room.RoomGeometry.STANDARD,variant,11);
                        room.connect(direction,new Room(131,1,1,type));
                        BufferedImage opened = renderRoom(renderer,room);
                        room.setDoorState(direction,DoorState.CLOSED);
                        BufferedImage closed = renderRoom(renderer,room);
                        Rectangle bounds = room.getGeometry().getDoorPixelBounds(direction,gp.tileSize);
                        Rectangle changingPanel = new Rectangle(bounds);
                        int differences = 0;
                        for(int y=0;y<opened.getHeight();y++) for(int x=0;x<opened.getWidth();x++) {
                            if(opened.getRGB(x,y)!=closed.getRGB(x,y)) {
                                require(changingPanel.contains(x,y),"Door frame changes size or position: "+direction);
                                differences++;
                            }
                        }
                        require(differences>0,"Open and closed doors look identical");
                        room.setDoorState(direction,DoorState.LOCKED);
                        BufferedImage locked = renderRoom(renderer,room);
                        for(int y=0;y<closed.getHeight();y++) for(int x=0;x<closed.getWidth();x++)
                            require(closed.getRGB(x,y)==locked.getRGB(x,y),"Locked door changes frame");
                        // La porta speciale deve distinguersi anche quando il vano è aperto.
                        if (type == RoomType.BOSS) {
                            Room normal = new Room(130,0,0,RoomType.START,
                                    VRM.room.RoomGeometry.STANDARD,variant,11);
                            normal.connect(direction,new Room(131,1,1,RoomType.START));
                            BufferedImage normalOpen = renderRoom(renderer, normal);
                            normal.setDoorState(direction, DoorState.CLOSED);
                            BufferedImage normalClosed = renderRoom(renderer, normal);
                            int visibleMarker = 0;
                            for (int y=0;y<opened.getHeight();y++) for (int x=0;x<opened.getWidth();x++) {
                                if (opened.getRGB(x,y)!=normalOpen.getRGB(x,y)
                                        && closed.getRGB(x,y)!=normalClosed.getRGB(x,y)
                                        && opened.getRGB(x,y)==closed.getRGB(x,y)) visibleMarker++;
                            }
                            require(visibleMarker>=100,"Boss marker missing when open/closed: floor " + (floor+1)+", "+direction);
                            Room insideBoss = new Room(130,0,0,RoomType.BOSS,
                                    VRM.room.RoomGeometry.STANDARD,variant,11);
                            insideBoss.connect(direction,new Room(131,1,1,RoomType.START));
                            BufferedImage inside = renderRoom(renderer, insideBoss);
                            for(int y=0;y<opened.getHeight();y++) for(int x=0;x<opened.getWidth();x++)
                                require(opened.getRGB(x,y)==inside.getRGB(x,y),"Boss door differs from inside");
                        }
                    }
                }
            }
        }
        floorIndex.setInt(manager(gp), 0);
        System.out.println("PASS: tre piani, telai fissi in 4 direzioni, vano allineato alla collisione; porte boss distinte aperte/chiuse e da entrambi i lati.");
    }

    private static BufferedImage renderRoom(RoomRenderer renderer,Room room) {
        BufferedImage image = new BufferedImage(816,528,BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = image.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        renderer.draw(graphics,room);
        graphics.dispose();
        return image;
    }

    private static void renderDoorPreview(GamePanel gp,String folder) throws Exception {
        RoomRenderer renderer = new RoomRenderer(gp);
        BufferedImage preview = new BufferedImage(640,280,BufferedImage.TYPE_INT_RGB);
        Graphics2D graphics = preview.createGraphics();
        graphics.setColor(new java.awt.Color(0xeeeeeb));graphics.fillRect(0,0,640,280);
        graphics.setColor(new java.awt.Color(0x1c303c));
        graphics.setFont(new java.awt.Font(java.awt.Font.SANS_SERIF,java.awt.Font.BOLD,14));
        graphics.drawString("Stesso telaio e stessa soglia: aperta / chiusa",16,24);
        for(DoorDirection direction:DoorDirection.values()) {
            int column = direction.ordinal();
            Room room = new Room(140,0,0,RoomType.START);
            room.addDoor(direction);
            Rectangle bounds = room.getGeometry().getDoorPixelBounds(direction,gp.tileSize);
            graphics.drawString(direction.name(),column*160+44,49);
            for(int row=0;row<2;row++) {
                room.setDoorState(direction,row==0?DoorState.OPEN:DoorState.CLOSED);
                BufferedImage rendered = renderRoom(renderer,room);
                graphics.drawImage(rendered.getSubimage(bounds.x,bounds.y,bounds.width,bounds.height),
                        column*160+(160-bounds.width)/2,60+row*110,null);
            }
        }
        graphics.dispose();ImageIO.write(preview,"png",new File(folder,"doors-open-closed.png"));
    }
    private static void renderPreview(GamePanel gp,String folder) throws Exception {
        File output=new File(folder);output.mkdirs();
        RoomRenderer renderer=new RoomRenderer(gp);
        for(int variant=1;variant<=3;variant++) {
            Room room=new Room(120,0,0,RoomType.COMBAT,VRM.room.RoomGeometry.STANDARD,variant,11);
            for(DoorDirection dir:DoorDirection.values()) {
                Room other=new Room(121+dir.ordinal(),dir.ordinal()+1,1,
                    dir==DoorDirection.RIGHT ? RoomType.BOSS : RoomType.START);
                room.connect(dir,other);
            }
            room.setDoorState(DoorDirection.DOWN,DoorState.CLOSED);
            room.setLayout(new VRM.room.RoomLayout("banchi",java.util.List.of(new Rectangle(5,4,2,1),new Rectangle(10,6,1,1))));
            BufferedImage image=new BufferedImage(816,528,BufferedImage.TYPE_INT_RGB);
            Graphics2D g=image.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            renderer.draw(g,room);
            gp.player.setWorldPosition(386,245);gp.player.draw(g);
            g.dispose();ImageIO.write(image,"png",new File(output,"room-"+variant+".png"));
        }
    }
}
