package cz.cvut.fel.zavadmak.game;

import cz.cvut.fel.zavadmak.game.input.Input;
import cz.cvut.fel.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

import java.util.ArrayList;

public class Player extends Entity {

    public Player() {
        super(10);
    }

    @Override
    public void move() {
        // The basis vectors
        Vector directionI = new Vector(-collider.getNormal().getY(), collider.getNormal().getX());
        Vector directionJ = collider.getNormal();

        System.out.println(directionJ);

        this.worldPos.add(new Vector(
                directionI.getX() * velocity.getX() + directionJ.getX() * velocity.getY(),
                directionI.getY() * velocity.getX() + directionJ.getY() * velocity.getY()
        ));
    }

    @Override
    public void update(long now) {
        velocity.set(0, 0);
        double speed = 2;

        if (Input.keyPressed("W")) {
            velocity.add(0, speed);
        }
        if (Input.keyPressed("S")) {
            velocity.add(0, -speed);
        }
        if (Input.keyPressed("A")) {
            velocity.add(-speed,0);
        }
        if (Input.keyPressed("D")) {
            velocity.add(speed,0);
        }

        move();
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
//        Vector materialCenter = screenPos.minus(material.getWidth() / 2, material.getHeight() / 2);
//        Affine affine = new Affine();
//        affine.appendRotation(transform.getRotation().getAngle(), screenPos.getX(), screenPos.getY());
//        gc.save();
//        gc.setTransform(affine);
//        // draw logic
//        gc.drawImage((Image) material, materialCenter.getX(), materialCenter.getY(), material.getWidth(), material.getHeight());
//        // Draw axis
//        gc.restore();
        drawCollider(gc, screenPos);
        gc.beginPath();
        gc.moveTo(screenPos.getX(), screenPos.getY());
        gc.lineTo(screenPos.getX() + 80, screenPos.getY());
        gc.setStroke(Paint.valueOf("red"));
        gc.stroke();
        gc.beginPath();
        gc.moveTo(screenPos.getX(), screenPos.getY());
        gc.lineTo(screenPos.getX(), screenPos.getY() + 80);
        gc.setStroke(Paint.valueOf("green"));
        gc.stroke();
    }

    public void drawCollider(GraphicsContext gc, Vector screenPos) {
        ArrayList<Vector> vertices = collider.getBoundaries();
        // Render
        gc.beginPath();
        gc.moveTo( screenPos.getX() + vertices.get(0).getX(), screenPos.getY() + vertices.get(0).getY());
        for (int i = 1; i < 4; i++) {
            gc.lineTo(screenPos.getX() + vertices.get(i).getX(), screenPos.getY() + vertices.get(i).getY());
            gc.moveTo(screenPos.getX() + vertices.get(i).getX(), screenPos.getY() + vertices.get(i).getY());
        }
        gc.lineTo(screenPos.getX() + vertices.get(0).getX(), screenPos.getY() + vertices.get(0).getY());
        gc.setStroke(Paint.valueOf("green"));
        gc.stroke();
    }
}
