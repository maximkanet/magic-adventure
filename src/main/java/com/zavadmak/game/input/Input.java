package cz.cvut.fel.zavadmak.game.input;

import cz.cvut.fel.zavadmak.game.utils.Vector;

public class Input {
    private static InputController inputController = new InputController();

    public static InputController getInputController() {
        return inputController;
    }

    /**
     * Checks if keyboard key pressed
     * @param key The key code
     * @return True if pressed, False otherwise
     */
    public static boolean keyPressed(String key) {
        return inputController.keyPressed(key.toUpperCase());
    }

    /**
     * Checks if keyboard key released
     * @param key The key code
     * @return True if released, False otherwise
     */
    public static boolean keyReleased(String key) {
        return inputController.keyReleased(key.toUpperCase());
    }

    /**
     * Returns the scene mouse position
     * @return Scene mouse position
     */
    public static Vector mousePosition() {
        return inputController.getMousePosition();
    }

    /**
     * Checks if mouse button is pressed
     * @param name The button name
     * @return True if pressed, False otherwise
     */
    public static boolean mouseButtonPressed(String name) {
        return inputController.mouseButtonPressed(name.toUpperCase());
    }

    /**
     * Checks if mouse button is released
     * @param name The button name
     * @return True if button is released, False otherwise
     */
    public static boolean mouseButtonReleased(String name) {
        return inputController.mouseButtonReleased(name.toUpperCase());
    }
}
