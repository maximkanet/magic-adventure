package cz.cvut.fel.zavadmak.game;

import cz.cvut.fel.zavadmak.game.physics.BoxCollider;
import cz.cvut.fel.zavadmak.game.utils.Vector;

public abstract class Entity extends GameObject {
    protected double healthPoints;
    protected Vector velocity;
    protected final BoxCollider collider = new BoxCollider();

    public Entity(double healthPoints) {
        velocity = new Vector();
        this.healthPoints = healthPoints;
    }

    public void damage(double points) {
        healthPoints -= points;
        if (healthPoints < 0) {
            healthPoints = 0;
        }
    }

    public double getHealthPoints() {
        return healthPoints;
    }

    public void setHealthPoints(double healthPoints) {
        this.healthPoints = healthPoints;
    }

    abstract public void move();

    public Vector getVelocity() {
        return velocity;
    }

    public void setVelocity(Vector velocity) {
        this.velocity.set(velocity);
    }

    public BoxCollider getCollider() {
        return collider;
    }
}
