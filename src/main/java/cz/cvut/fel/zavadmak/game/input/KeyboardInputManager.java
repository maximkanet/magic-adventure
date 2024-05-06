package cz.cvut.fel.zavadmak.game.input;

import java.util.ArrayList;
import java.util.Locale;

public class KeyboardInputManager {
    private final ArrayList<String> keysDown;

    public KeyboardInputManager() {
        keysDown = new ArrayList<>();
    }

    public void pressKey(String key) {
        if (!keysDown.contains(key)) {
            keysDown.add(key);
        }
    }

    public void releaseKey(String key) {
        keysDown.remove(key);
    }

    public boolean keyPressed(String keyCode) {
        return keysDown.contains(keyCode);
    }

    public boolean keyReleased(String keyCode) {
        return !keyPressed(keyCode);
    }
}
