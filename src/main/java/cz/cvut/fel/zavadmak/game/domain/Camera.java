package cz.cvut.fel.zavadmak.game;

import cz.cvut.fel.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

public abstract class Camera extends GameObject {
    protected double width, height;

    public Camera(double width, double height) {
        this.width = width;
        this.height = height;
    }

    public Camera() {
        this(0, 0);
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    abstract public void move(long deltaTime);

    /**
     * Get the position on screen for game object
     *
     * @param obj The game object
     * @return The position on screen
     */
    abstract public Vector getProjection(GameObject obj);
}
