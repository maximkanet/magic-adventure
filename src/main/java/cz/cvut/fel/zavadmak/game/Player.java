package cz.cvut.fel.zavadmak.game;

import cz.cvut.fel.zavadmak.game.utils.Vector;

public class Player extends Entity {
    private double speed = 2;
    public Player() {
        super(10);
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getSpeed() {
        return speed;
    }

    @Override
    public void move() {
        Vector normalizedVel = velocity.normalized().multiply(speed);
        this.transform.getPosition().add(normalizedVel);
    }
}
