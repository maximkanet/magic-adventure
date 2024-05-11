package cz.cvut.fel.zavadmak.game.input;

import cz.cvut.fel.zavadmak.game.utils.Vector;

import java.util.ArrayList;

public class InputController {
    private final ArrayList<String> keysDown;
    private final Vector mousePosition = new Vector();
    private final ArrayList<String> mouseButtonsDown;
    public InputController() {
        keysDown = new ArrayList<>();
        mouseButtonsDown = new ArrayList<>();
    }

    public boolean keyPressed(String keyCode) {
        return keysDown.contains(keyCode);
    }

    public boolean keyReleased(String keyCode) {
        return !keyPressed(keyCode);
    }

    public void pressKey(String key) {
        if (!keysDown.contains(key)) {
            keysDown.add(key);
        }
    }

    public void releaseKey(String key) {
        keysDown.remove(key);
    }

    public Vector getMousePosition() {
        return mousePosition;
    }

    public void setMousePosition(double sceneX, double sceneY) {
        mousePosition.set(sceneX, sceneY);
    }

    public void pressMouseButton(String buttonName) {
        if(!mouseButtonsDown.contains(buttonName)) {
            mouseButtonsDown.add(buttonName);
        }
    }

    public void releaseMouseButton(String buttonName) {
        mouseButtonsDown.remove(buttonName);
    }

    public boolean mouseButtonPressed(String buttonName) {
        return mouseButtonsDown.contains(buttonName);
    }

    public boolean mouseButtonReleased(String buttonName) {
        return !mouseButtonPressed(buttonName);
    }
}
