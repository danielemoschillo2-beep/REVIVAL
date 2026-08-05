package VRM.main;

import java.awt.GraphicsDevice;
import java.awt.GraphicsEnvironment;
import java.awt.Rectangle;
import java.awt.Component;

import javax.swing.JFrame;

public class FullscreenManager {

    private final JFrame window;
    private final Component focusTarget;
    private final GraphicsDevice graphicsDevice;
    private Rectangle windowedBounds;
    private boolean fullscreen;

    public FullscreenManager(JFrame window, Component focusTarget) {
        this.window = window;
        this.focusTarget = focusTarget;
        graphicsDevice = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getDefaultScreenDevice();
    }

    public void toggleFullscreen() {
        if (fullscreen) {
            exitFullscreen();
        } else {
            enterFullscreen();
        }
    }

    private void enterFullscreen() {
        windowedBounds = window.getBounds();

        window.dispose();
        window.setUndecorated(true);
        window.setResizable(false);
        graphicsDevice.setFullScreenWindow(window);
        window.setVisible(true);
        focusTarget.requestFocusInWindow();

        fullscreen = true;
    }

    private void exitFullscreen() {
        graphicsDevice.setFullScreenWindow(null);

        window.dispose();
        window.setUndecorated(false);
        window.setResizable(true);
        window.setBounds(windowedBounds);
        window.setVisible(true);
        focusTarget.requestFocusInWindow();

        fullscreen = false;
    }
}
