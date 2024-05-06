package cz.cvut.fel.zavadmak.game.utils;

public class Transform {
    private final Vector position;
    private final Rotation rotation;

    public Transform() {
        this(0, 0, 0);
    }

    public Transform(Vector position) {
        this(position.getX(), position.getY(), 0);
    }

    public Transform(Vector position, double angle) {
        this(position.getX(), position.getY(), angle);
    }

    public Transform(double posX, double posY, double angle) {
        position = new Vector(posX, posY);
        rotation = new Rotation(angle);
    }

    public Vector getPosition() {
        return position;
    }

    /**
     * Get rotation angle in degrees
     * @return The rotation angle
     */
    public Rotation getRotation() {
        return rotation;
    }
}
