package com.zavadmak.game;

import com.zavadmak.game.physics.BoxCollider;
import com.zavadmak.game.utils.Vector;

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
}
