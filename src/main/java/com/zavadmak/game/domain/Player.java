package cz.cvut.fel.zavadmak.game.domain;

import cz.cvut.fel.zavadmak.game.input.Input;
import cz.cvut.fel.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

import java.util.ArrayList;

public class Player extends Entity {
    private final double healthPoints = 10;

    public Player() {
        super();
    }

    @Override
    public void move() {
        moveWithTransformBasis();
//        moveWithBasicBasis();
        collider.getWorldPos().set(worldPos);
    }

    public void moveWithTransformBasis() {
        // The basis vectors
        Vector normal = collider.getNormal();
        Vector directionI = new Vector(-normal.getY(), normal.getX());
        Vector directionJ = Vector.multiply(normal, -1);

        this.worldPos.add(new Vector(
                directionI.getX() * velocity.getX() + directionJ.getX() * velocity.getY(),
                directionI.getY() * velocity.getX() + directionJ.getY() * velocity.getY()
        ));
    }

    public void moveWithBasicBasis() {
        this.worldPos.add(velocity);
    }

    @Override
    public void update(long now) {
        velocity.set(0, 0);
        double speed = 2;

        if (Input.keyPressed("W")) {
            velocity.add(0, -speed);
        }
        if (Input.keyPressed("S")) {
            velocity.add(0, speed);
        }
        if (Input.keyPressed("A")) {
            velocity.add(-speed, 0);
        }
        if (Input.keyPressed("D")) {
            velocity.add(speed, 0);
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
        drawAxis(gc, screenPos);
    }

    public void drawAxis(GraphicsContext gc, Vector originScreenPos){
        gc.beginPath();
        gc.moveTo(originScreenPos.getX(), originScreenPos.getY());
        gc.lineTo(originScreenPos.getX() + 80, originScreenPos.getY());
        gc.setStroke(Paint.valueOf("red"));
        gc.stroke();
        gc.beginPath();
        gc.moveTo(originScreenPos.getX(), originScreenPos.getY());
        gc.lineTo(originScreenPos.getX(), originScreenPos.getY() + 80);
        gc.setStroke(Paint.valueOf("green"));
        gc.stroke();
    }

    public void drawCollider(GraphicsContext gc, Vector originScreenPos) {
        ArrayList<Vector> vertices = collider.getTransformedVertices();
        // Render
        gc.beginPath();
        gc.moveTo(originScreenPos.getX() + vertices.get(0).getX(), originScreenPos.getY() + vertices.get(0).getY());
        for (int i = 1; i < 4; i++) {
            gc.lineTo(originScreenPos.getX() + vertices.get(i).getX(), originScreenPos.getY() + vertices.get(i).getY());
            gc.moveTo(originScreenPos.getX() + vertices.get(i).getX(), originScreenPos.getY() + vertices.get(i).getY());
        }
        gc.lineTo(originScreenPos.getX() + vertices.get(0).getX(), originScreenPos.getY() + vertices.get(0).getY());
        gc.setStroke(Paint.valueOf("green"));
        gc.stroke();
    }
}
