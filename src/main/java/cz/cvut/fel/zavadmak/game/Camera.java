package cz.cvut.fel.zavadmak.game;

public abstract class Camera extends GameObject {
    protected double width, height;
    public Camera(double width, double height) {
        this.width = width;
        this.height = height;
    }

    abstract public void move(long deltaTime);
}
