package VRM.main;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import VRM.config.Constants;
import VRM.entity.EntityEnums.Direction;

public class KeyHandler implements KeyListener {

    GamePanel gp;
    public boolean moveUp, moveDown, moveRight, moveLeft;
    public boolean shootUp, shootDown, shootRight, shootLeft;
    public boolean enterPressed;
    private boolean enterKeyHeld;
    private boolean fullscreenKeyPressed;
    // Debug
    public boolean checkDrawTime = false;

    public KeyHandler(GamePanel gamePanel) {
        this.gp = gamePanel;
    }

    public void keyTyped(KeyEvent e) {

    }

    public void keyPressed(KeyEvent e) {

        int code = e.getKeyCode();

        // Una pressione fisica produce una sola interazione, anche tenendo premuto Invio.
        if (code == KeyEvent.VK_ENTER) {
            if (enterKeyHeld) {
                return;
            }
            enterKeyHeld = true;
        }

        if (code == KeyEvent.VK_F11) {
            if (!fullscreenKeyPressed) {
                gp.toggleFullscreen();
                fullscreenKeyPressed = true;
            }
            return;
        }

        // Menu principale
        if (gp.gameState == gp.titleState) {
            titleState(code, e.getKeyChar());
        }

        // palyState
        else if (gp.gameState == gp.playState) {
            playState(code);
        }
        // PAUSA
        else if (gp.gameState == gp.pauseState) {
            pauseState(code);
        }
        // DIALOGO
        else if (gp.gameState == gp.dialogueState) {
            dialogueState(code);
        }
        // STAZ
        else if (gp.gameState == gp.characterState) {
            characterState(code);
        }
        else if (gp.gameState == gp.victoryState) {
            victoryState(code);
        }
        else if (gp.gameState == gp.deathState) {
            if (code == KeyEvent.VK_R) {
                gp.debugContinueAfterDeath();
            } else if (code == KeyEvent.VK_ENTER) {
                gp.startNewRun();
            }
        }

    }

    public void titleState(int code, char keyChar) {

        if (gp.ui.isSeedEditing()) {
            if (code == KeyEvent.VK_ESCAPE) {
                gp.ui.cancelSeedEditing();
            } else if (code == KeyEvent.VK_BACK_SPACE) {
                gp.ui.removeSeedCharacter();
            } else if (code == KeyEvent.VK_ENTER) {
                gp.ui.confirmSeed();
            } else if (Character.isDigit(keyChar)
                    || (keyChar == '-' && gp.ui.canInsertSeedMinus())) {
                gp.ui.appendSeedCharacter(keyChar);
            }
            return;
        }

        if (code == KeyEvent.VK_W) {
            gp.ui.commandNum--;
            if (gp.ui.commandNum < 0) {
                gp.ui.commandNum = 2;
            }
        }
        if (code == KeyEvent.VK_S) {
            gp.ui.commandNum++;
            if (gp.ui.commandNum > 2) {
                gp.ui.commandNum = 0;
            }
        }
        if (code == KeyEvent.VK_ENTER) {
            gp.ui.activateTitleCommand();
        }

    }

    public void playState(int code) {

        if (code == KeyEvent.VK_W) {

            moveUp = true;
        }
        if (code == KeyEvent.VK_S) {

            moveDown = true;
        }
        if (code == KeyEvent.VK_A) {

            moveLeft = true;
        }
        if (code == KeyEvent.VK_D) {

            moveRight = true;
        }
        if (code == KeyEvent.VK_UP) {
            shootUp = true;
        }
        if (code == KeyEvent.VK_DOWN) {
            shootDown = true;
        }
        if (code == KeyEvent.VK_LEFT) {
            shootLeft = true;
        }
        if (code == KeyEvent.VK_RIGHT) {
            shootRight = true;
        }
        if (code == KeyEvent.VK_C) {

            gp.gameState = gp.characterState;

        }
        if (code == KeyEvent.VK_ENTER) {
            enterPressed = true;
        }
        if (code == KeyEvent.VK_P) {

            if (gp.gameState == gp.playState) {
                gp.gameState = gp.pauseState;
            }
        }

        // Debug
        if (code == KeyEvent.VK_T) {
            if (checkDrawTime == false) {
                checkDrawTime = true;
            } else if (checkDrawTime == true) {
                checkDrawTime = false;
            }
        }
        if (code == KeyEvent.VK_Q) {
            // Passaggio provvisorio usato per verificare i tre piani e le texture.
            gp.debugAdvanceFloor();
        }
        if (code == KeyEvent.VK_K) {
            // Completamento immediato della stanza usato durante i test.
            gp.debugClearCurrentRoom();
        }

    }

    public void pauseState(int code) {

        if (code == KeyEvent.VK_P) {

            if (gp.gameState == gp.pauseState) {
                gp.gameState = gp.playState;
            }
        }

    }

    public void dialogueState(int code) {

        if (code == KeyEvent.VK_ENTER) {
            gp.gameState = gp.playState;
        }

    }

    public void characterState(int code) {

        if (code == KeyEvent.VK_C) {
            gp.gameState = gp.playState;
        }
        if (code == KeyEvent.VK_W) {
            if (gp.ui.slotRow != 0) {
                gp.ui.slotRow--;
                gp.playSE(9);
            }

        }
        if (code == KeyEvent.VK_A) {

            if (gp.ui.slotCol != 0) {
                gp.ui.slotCol--;
                gp.playSE(9);
            }
        }
        if (code == KeyEvent.VK_S) {
            if (gp.ui.slotRow != Constants.INVENTORY_ROWS - 1) {
                gp.ui.slotRow++;
                gp.playSE(9);
            }
        }
        if (code == KeyEvent.VK_D) {
            if (gp.ui.slotCol != Constants.INVENTORY_COLUMNS - 1) {
                gp.ui.slotCol++;
                gp.playSE(9);
            }
        }

    }

    private void victoryState(int code) {
        if (code == KeyEvent.VK_ENTER && gp.isVictoryRestartAvailable()) {
            gp.startNewRun();
        }
    }

    public void resetGameplayInput() {
        moveUp = false;
        moveDown = false;
        moveLeft = false;
        moveRight = false;
        shootUp = false;
        shootDown = false;
        shootLeft = false;
        shootRight = false;
        enterPressed = false;
    }

    public void keyReleased(KeyEvent e) {

        int code = e.getKeyCode();

        if (code == KeyEvent.VK_F11) {
            fullscreenKeyPressed = false;
            return;
        }

        if (code == KeyEvent.VK_W) {

            moveUp = false;
        }
        if (code == KeyEvent.VK_S) {

            moveDown = false;
        }
        if (code == KeyEvent.VK_A) {

            moveLeft = false;
        }
        if (code == KeyEvent.VK_D) {

            moveRight = false;
        }
        if (code == KeyEvent.VK_UP) {
            shootUp = false;
        }
        if (code == KeyEvent.VK_DOWN) {
            shootDown = false;
        }
        if (code == KeyEvent.VK_LEFT) {
            shootLeft = false;
        }
        if (code == KeyEvent.VK_RIGHT) {
            shootRight = false;
        }
        if (code == KeyEvent.VK_ENTER) {

            enterPressed = false;
            enterKeyHeld = false;
        }

    }

    public Direction getShootDirection() {
        if (shootUp) {
            return Direction.UP;
        }
        if (shootDown) {
            return Direction.DOWN;
        }
        if (shootLeft) {
            return Direction.LEFT;
        }
        if (shootRight) {
            return Direction.RIGHT;
        }
        return null;
    }

}
