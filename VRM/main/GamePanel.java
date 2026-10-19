package VRM.main;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

import javax.swing.JPanel;
import VRM.config.Constants;
import VRM.config.Variable;
import VRM.entity.Entity;

import VRM.entity.Player;
import VRM.item.LootSystem;
import VRM.room.Room;
import VRM.room.Dungeon;
import VRM.room.Floor;
import VRM.room.RoomManager;
import VRM.room.RoomMap;
import VRM.room.RoomRenderer;
import VRM.room.RoomEnums.DoorDirection;

public class GamePanel extends JPanel implements Runnable {

    // Impostazioni della risoluzione logica

    public final int tileSize = Constants.TILE_SIZE;
    public final int logicalColumns = Constants.MAX_SCREEN_COL;
    public final int logicalRows = Constants.MAX_SCREEN_ROW;
    public final int logicalWidth = Constants.ORIGINAL_WIDTH;
    public final int logicalHeight = Constants.ORIGINAL_HEIGHT;
    private final BufferedImage logicalScreen;

    // FPS
    private int currentFps = 0;

    // Sistema
    public final ResourceLoader resourceLoader = new ResourceLoader();
    public KeyHandler keyHandler = new KeyHandler(this);
    Sound music = new Sound();
    Sound se = new Sound();
    public CollisionChecker cChecker = new CollisionChecker(this);
    public UI ui = new UI(this);
    private FullscreenManager fullscreenManager;
    private final RoomRenderer roomRenderer;
    private RoomManager roomManager;
    Thread gameThread;

    // entità e oggetti

    public final EntityManager entityManager = new EntityManager();
    public Player player = new Player(this, keyHandler);
    ArrayList<Entity> entityList = new ArrayList<>();

    // Stato di gioco
    public int gameState;
    public final int titleState = 0;
    public final int playState = 1;
    public final int pauseState = 2;
    public final int dialogueState = 3;
    public final int characterState = 4;
    public final int victoryState = 5;
    public final int deathState = 6;
    private int victoryTimer;

    // giocatore in posizione base (ci seerviva prima per vedere
    // se funzionava (prima della creazione delle mappe di gioco))

    // int playerX = 100;
    // int playerY = 100;
    // double playerSpeed = 4;

    public GamePanel() {
        logicalScreen = new BufferedImage(logicalWidth, logicalHeight, BufferedImage.TYPE_INT_RGB);

        roomRenderer = new RoomRenderer(this);
        roomManager = new RoomManager(this);
        this.setPreferredSize(new Dimension(logicalWidth, logicalHeight));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addKeyListener(keyHandler);
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent event) {
                requestFocusInWindow();
                Point logicalPoint = toLogicalPoint(event.getX(), event.getY());
                if (gameState == titleState && logicalPoint != null) {
                    ui.clickTitleButtonAt(logicalPoint.x, logicalPoint.y);
                }
            }
        });
        addMouseMotionListener(new MouseAdapter() {
            @Override
            public void mouseMoved(MouseEvent event) {
                Point logicalPoint = toLogicalPoint(event.getX(), event.getY());
                if (gameState == titleState && logicalPoint != null) {
                    ui.selectTitleButtonAt(logicalPoint.x, logicalPoint.y);
                }
            }
        });
        this.setFocusable(true);

    }

    /** Converte il mouse dalla finestra reale alla schermata logica 816x528. */
    private Point toLogicalPoint(int mouseX, int mouseY) {
        double scale = Math.min(
                (double) getWidth() / logicalWidth,
                (double) getHeight() / logicalHeight);
        if (scale <= 0D) {
            return null;
        }
        int displayWidth = (int) Math.round(logicalWidth * scale);
        int displayHeight = (int) Math.round(logicalHeight * scale);
        int displayX = (getWidth() - displayWidth) / 2;
        int displayY = (getHeight() - displayHeight) / 2;
        if (mouseX < displayX || mouseY < displayY
                || mouseX >= displayX + displayWidth
                || mouseY >= displayY + displayHeight) {
            return null;
        }
        return new Point(
                (int) ((mouseX - displayX) / scale),
                (int) ((mouseY - displayY) / scale));
    }

    public void setupGame() { // lo chiamiamo prima che il gameThred cominci

        entityManager.clearCurrentRoomContent();
        gameState = titleState;

    }

    public void setFullscreenManager(FullscreenManager fullscreenManager) {
        this.fullscreenManager = fullscreenManager;
    }

    public void toggleFullscreen() {
        if (fullscreenManager != null) {
            fullscreenManager.toggleFullscreen();
        }
    }

    public Room getCurrentRoom() {
        return roomManager.getCurrentRoom();
    }

    public RoomMap getRoomMap() {
        return roomManager.getRoomMap();
    }

    public Floor getCurrentFloor() {
        return roomManager.getCurrentFloor();
    }

    public Dungeon getDungeon() {
        return roomManager.getDungeon();
    }

    public void debugAdvanceFloor() {
        // Il comando Q resta disponibile per raggiungere rapidamente i piani successivi.
        advanceToNextFloor();
    }

    public void debugClearCurrentRoom() {
        if (gameState != playState || entityManager.getMonsters().isEmpty()) {
            return;
        }
        // K elimina lo scontro corrente e applica subito il completamento della stanza.
        entityManager.clearMonsters();
        entityManager.clearProjectiles();
        ui.addMessage("DEBUG: stanza completata");
        roomManager.update(player);
    }

    public boolean advanceToNextFloor() {
        return roomManager.advanceToNextFloor(player);
    }

    private boolean checkPlayerDeath() {
        if (player.life > 0) {
            return false;
        }
        player.life = 0;
        keyHandler.resetGameplayInput();
        stopMusic();
        gameState = deathState;
        return true;
    }

    public void debugContinueAfterDeath() {
        if (gameState != deathState) {
            return;
        }
        player.life = player.maxLife;
        player.invincible = true;
        player.invincibleCounter = 0;
        entityManager.clearProjectiles();
        keyHandler.resetGameplayInput();
        gameState = playState;
        ui.addMessage("DEBUG: partita ripresa, cuori ripristinati");
        playMusic(0);
    }

    public void startVictorySequence() {
        if (gameState == victoryState) {
            return;
        }
        stopMusic();
        entityManager.clearProjectiles();
        victoryTimer = 0;
        ui.gameFinished = true;
        gameState = victoryState;
    }

    public int getVictoryTimer() {
        return victoryTimer;
    }

    public boolean isVictoryRestartAvailable() {
        return victoryTimer >= Variable.VICTORY_RESTART_DELAY_FRAMES;
    }

    public void startNewRun() {
        startNewRun(System.currentTimeMillis());
    }

    public void startNewRun(long seed) {
        // Una nuova partita ricrea seed, dungeon, contenuti e giocatore.
        stopMusic();
        Variable.RANDOM_MAP_GENERATION = true;
        Variable.resetRandom(seed);
        LootSystem.resetForRun(seed);
        entityManager.clearCurrentRoomContent();
        player = new Player(this, keyHandler);
        roomManager = new RoomManager(this);
        keyHandler.resetGameplayInput();
        ui.resetForNewRun();
        victoryTimer = 0;
        gameState = playState;
        playMusic(0);
    }

    public int getRoomOffsetX() {
        return (logicalWidth - getCurrentRoom().getGeometry().getColumns() * tileSize) / 2;
    }

    public int getRoomOffsetY() {
        return (logicalHeight - getCurrentRoom().getGeometry().getRows() * tileSize) / 2;
    }

    public void startGameThread() {

        gameThread = new Thread(this);
        gameThread.start();

    }

    public void run() {

        double drawInterval = Constants.NANOSECONDS_PER_SECOND / Variable.TARGET_FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;
        long timer = 0;
        int drawCount = 0;

        while (gameThread != null) {

            currentTime = System.nanoTime();

            delta += (currentTime - lastTime) / drawInterval;
            timer += (currentTime - lastTime);
            lastTime = currentTime;

            if (delta >= 1) {

                update();
                repaint();
                delta--;
                drawCount++;

            }

            if (timer >= Constants.NANOSECONDS_PER_SECOND) {

                currentFps = drawCount;
                drawCount = 0;
                timer = 0;

            }

        }

    }

    public void update() {

        if (gameState == playState) {

            if (checkPlayerDeath()) {
                return;
            }

            if (roomManager.isTransitioning()) {
                player.updateDoorWalkAnimation();
                roomManager.updateTransition();
                return;
            }

            // giocatore
            player.update();
            if (checkPlayerDeath()) {
                return;
            }
            entityManager.update();
            if (checkPlayerDeath()) {
                return;
            }
            roomManager.update(player);
        }

        if (gameState == pauseState) {
            // niente
        }


        if (gameState == victoryState) {
            victoryTimer++;
        }

    }

    public void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D logicalGraphics = logicalScreen.createGraphics();
        logicalGraphics.setColor(Color.BLACK);
        logicalGraphics.fillRect(0, 0, logicalWidth, logicalHeight);
        logicalGraphics.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        logicalGraphics.setRenderingHint(
                RenderingHints.KEY_TEXT_ANTIALIASING,
                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        logicalGraphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        logicalGraphics.setRenderingHint(
                RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_SPEED);

        drawLogicalScene(logicalGraphics);
        logicalGraphics.dispose();

        double widthScale = (double) getWidth() / logicalWidth;
        double heightScale = (double) getHeight() / logicalHeight;
        double displayScale = Math.min(widthScale, heightScale);

        int displayWidth = (int) Math.round(logicalWidth * displayScale);
        int displayHeight = (int) Math.round(logicalHeight * displayScale);
        int displayX = (getWidth() - displayWidth) / 2;
        int displayY = (getHeight() - displayHeight) / 2;

        Graphics2D displayGraphics = (Graphics2D) g.create();
        displayGraphics.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
        displayGraphics.drawImage(
                logicalScreen,
                displayX,
                displayY,
                displayWidth,
                displayHeight,
                null);
        displayGraphics.dispose();
    }

    private void drawLogicalScene(Graphics2D g2) {

        // Debug
        long drawStart = 0;
        if (keyHandler.checkDrawTime == true) {
            drawStart = System.nanoTime();
        }

        // Titolo
        if (gameState == titleState) {

            ui.draw(g2);

        } else {

            if (roomManager.isTransitioning()) {
                drawRoomTransition(g2);
            } else {
                drawRoomLayer(g2, getCurrentRoom(), true);
            }

            // UI
            ui.draw(g2);

        }

        // Debug
        if (keyHandler.checkDrawTime == true) {
            long drawEnd = System.nanoTime();
            long passed = drawEnd - drawStart;
            int debugX = 12;
            int debugY = 24;
            int debugLineHeight = 24;

            g2.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 16));
            g2.setColor(Color.white);
            g2.drawString("FPS: " + currentFps, debugX, debugY);
            g2.drawString("Posizione: " + player.worldX + ", " + player.worldY,
                    debugX, debugY + debugLineHeight);
            g2.drawString("Tile: " + player.worldX / tileSize + ", " + player.worldY / tileSize,
                    debugX, debugY + debugLineHeight * 2);
            g2.drawString("Draw: " + passed / 1_000_000.0 + " ms",
                    debugX, debugY + debugLineHeight * 3);

            Room debugRoom = getCurrentRoom();
            // Informazioni utili per verificare tipo e posizione della stanza corrente.
            g2.drawString("Stanza: " + debugRoom.getId() + " - " + debugRoom.getType(),
                    debugX, debugY + debugLineHeight * 4);
            g2.drawString("Griglia: " + debugRoom.getMapX() + ", " + debugRoom.getMapY()
                    + " | Stato: " + debugRoom.getState()
                    + " | Visibilità: " + debugRoom.getVisibility(),
                    debugX, debugY + debugLineHeight * 5);
            g2.drawString("Piano: " + getCurrentFloor().getFloorNumber()
                    + "/" + Constants.NUM_FLOORS
                    + " | Seed piano: " + getCurrentFloor().getSeed(),
                    debugX, debugY + debugLineHeight * 6);
            g2.drawString("Seed partita: " + getDungeon().getRunSeed(),
                    debugX, debugY + debugLineHeight * 7);
            g2.drawString("Nemici vivi: " + debugRoom.getContent().getLivingEnemyCount(),
                    debugX, debugY + debugLineHeight * 8);
        }

    }

    private void drawRoomTransition(Graphics2D g2) {
        float progress = roomManager.getTransitionProgress();
        DoorDirection travelDirection = roomManager.getTransitionDirection();
        int travelX = travelDirection == DoorDirection.RIGHT ? logicalWidth
                : travelDirection == DoorDirection.LEFT ? -logicalWidth : 0;
        int travelY = travelDirection == DoorDirection.DOWN ? logicalHeight
                : travelDirection == DoorDirection.UP ? -logicalHeight : 0;

        Graphics2D previousGraphics = (Graphics2D) g2.create();
        previousGraphics.translate(
                Math.round(-travelX * progress),
                Math.round(-travelY * progress));
        drawRoomLayer(previousGraphics, roomManager.getPreviousRoom(), false);
        previousGraphics.dispose();

        Graphics2D currentGraphics = (Graphics2D) g2.create();
        currentGraphics.translate(
                Math.round(travelX * (1F - progress)),
                Math.round(travelY * (1F - progress)));
        drawRoomLayer(currentGraphics, getCurrentRoom(), false);
        currentGraphics.dispose();

        // Il giocatore attraversa lo schermo in continuità, indipendente dai due fondali.
        Graphics2D playerGraphics = (Graphics2D) g2.create();
        playerGraphics.translate(roomManager.getTransitionPlayerX() - player.worldX,
                roomManager.getTransitionPlayerY() - player.worldY);
        player.draw(playerGraphics);
        playerGraphics.dispose();
    }

    private void drawRoomLayer(Graphics2D g2, Room room, boolean includePlayer) {
        roomRenderer.draw(g2, room);
        if (includePlayer) {
            entityList.add(player);
        }
        room.getContent().appendEntitiesTo(entityList);
        Collections.sort(entityList, Comparator.comparingInt(entity -> entity.worldY));
        for (Entity entity : entityList) {
            entity.draw(g2);
        }
        entityList.clear();
    }

    public void playMusic(int i) {

        music.setFile(i);
        music.play();
        music.loop();

    }

    public void stopMusic() {

        music.stop();

    }

    public void playSE(int i) {

        se.setFile(i);
        se.play();

    }

}
