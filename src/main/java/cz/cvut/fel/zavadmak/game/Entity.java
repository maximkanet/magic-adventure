package cz.cvut.fel.zavadmak.game;

import cz.cvut.fel.zavadmak.game.utils.Vector;

public abstract class Entity extends GameObject {
    /**
     * The direction vector
     */
    protected final Vector direction;
    protected double healthPoints;
    protected Vector velocity;

    public Entity(double healthPoints) {
        direction = new Vector(1, 0);
        velocity = new Vector();
        this.healthPoints = healthPoints;
    }

    public void damage(double points) {
        healthPoints -= points;
        if (healthPoints < 0) {
            healthPoints = 0;
        }
    }

    abstract public void move();

    public Vector getVelocity() {
        return velocity;
    }

    public void setDirection(Vector direction) {
        this.direction.set(direction.getX(), direction.getY());
    }

    public Vector getDirection() {
        return direction;
    }
}
