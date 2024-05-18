package com.zavadmak.game;

import com.zavadmak.game.physics.BoxCollider;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

public abstract class Entity extends GameObject {
    /**
     * The entity collider
     */
    protected final BoxCollider collider = new BoxCollider();

    /**
     * The entity direction
     */
    protected Vector direction;

    /**
     * The entity health points
     */
    protected double healthPoints = 10;
    protected double maxHealthPoints = 100;

    /**
     * The entity status
     */
    protected boolean dead = false;

    /**
     * The entity dead at
     */
    protected long deadAt = 0;

    /**
     * The entity speed
     */
    protected double speed = 1;

    public Entity(String name) {
        super(name);
        direction = new Vector();
    }

    public BoxCollider getCollider() {
        return collider;
    }

    public Vector getDirection() {
        return direction;
    }

    public void setDirection(Vector direction) {
        this.direction.set(direction);
    }

    public boolean isDead() {
        return dead;
    }

    public double getSpeed() {
        return speed;
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getHealthPoints() {
        return healthPoints;
    }

    public void setHealthPoints(double health_points) {
        this.healthPoints = health_points;
    }

    public long getDeadAt() {
        return deadAt;
    }

    abstract public void move();

    public void drawHealthPoints(GraphicsContext gc, Vector screenPos) {
        double maxHpPanelWidth = 60;
        double width = scaleValueByIntervals(healthPoints * 100 / maxHealthPoints,
                0, maxHealthPoints,
                0, maxHpPanelWidth);
        double height = 10;
        gc.save();
        gc.setFill(Paint.valueOf("red"));
        gc.fillRect(
                screenPos.getX(), screenPos.getY(),
                width, height);
        gc.strokeRect(screenPos.getX(), screenPos.getY(), maxHpPanelWidth, height);
        gc.setStroke(Paint.valueOf("black"));
        gc.stroke();
        gc.restore();
    }

    private double scaleValueByIntervals(double x, double min, double max, double newMin, double newMax) {
        return (x - min) / (max - min) * (newMax - newMin) + newMin;
    }
}
