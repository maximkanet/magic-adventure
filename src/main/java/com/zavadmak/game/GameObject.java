package com.zavadmak.game.domain;

import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

public abstract class GameObject {
    private final String name;
    protected final Vector worldPos;

    public GameObject(String name) {
        this.name = name;
        worldPos = new Vector();
    }

    public Vector getWorldPos() {
        return this.worldPos;
    }

    public String getName() {
        return name;
    }

    /**
     * The update method
     *
     * @param now Now time in nanoseconds
     */
    abstract public void update(long now);

    /**
     * The draw method
     *
     * @param gc        The graphics context
     * @param screenPos The screen position
     */
    abstract public void draw(GraphicsContext gc, Vector screenPos);

    /**
     * Draw axis of the game object
     *
     * @param gc        The graphics context
     * @param screenPos The screen position
     */
    public void drawAxis(GraphicsContext gc, Vector screenPos) {
        gc.beginPath();
        gc.moveTo(screenPos.getX(), screenPos.getY());
        gc.lineTo(screenPos.getX() + 80, screenPos.getY());
        gc.setStroke(Paint.valueOf("red"));
        gc.stroke();
        gc.beginPath();
        gc.moveTo(screenPos.getX(), screenPos.getY());
        gc.lineTo(screenPos.getX(), screenPos.getY() + 80);
        gc.setStroke(Paint.valueOf("green"));
        gc.stroke();
    }
}
