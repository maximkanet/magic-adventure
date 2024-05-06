package cz.cvut.fel.zavadmak.game.utils;

public class Rotation {
    private final Vector origin;
    private double angle;

    public Rotation() {
        this(new Vector(0, 0), 0);
    }

    public Rotation(double angle) {
        this(new Vector(0, 0), angle);
    }

    public Rotation(Vector origin, double angle) {
        this.origin = new Vector(origin.getX(), origin.getY());
        this.angle = angle;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }

    public void setOrigin(Vector origin) {
        this.origin.set(origin.getX(), origin.getY());
    }

    public double getAngle() {
        return angle;
    }

    public Vector getOrigin() {
        return origin;
    }
}
