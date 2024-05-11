package cz.cvut.fel.zavadmak.game.domain;

import cz.cvut.fel.zavadmak.game.physics.BoxCollider;
import cz.cvut.fel.zavadmak.game.utils.Vector;

public abstract class Entity extends GameObject {
    protected Vector velocity;
    protected final BoxCollider collider = new BoxCollider();

    public Entity() {
        velocity = new Vector();
    }

    public Vector getVelocity() {
        return velocity;
    }

    public void setVelocity(Vector velocity) {
        this.velocity.set(velocity);
    }

    public BoxCollider getCollider() {
        return collider;
    }
    abstract public void move();
}
