package com.zavadmak.game;

import com.zavadmak.game.utils.Vector;

public abstract class Camera extends GameObject {
    protected double width, height;

    public Camera(String name) {
        this(name,0, 0);
    }

    public Camera(double width, double height) {
        this("camera", width, height);
    }

    public Camera(String name, double width, double height) {
        super(name);
        this.width = width;
        this.height = height;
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

    public Vector getMouseWorldPos(Vector mouseScenePos) {
        Vector cameraCenterScenePos = new Vector(width / 2, height / 2);
        return worldPos.plus(mouseScenePos).minus(cameraCenterScenePos);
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
