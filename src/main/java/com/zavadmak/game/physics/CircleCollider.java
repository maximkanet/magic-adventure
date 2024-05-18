package com.zavadmak.game.physics;

import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

public class CircleCollider implements Collider {
    private final Vector worldPos = new Vector();
    private double radius;

    public CircleCollider(double radius) {
        this.radius = radius;
    }

    public double getRadius() {
        return radius;
    }

    public void setRadius(double radius) {
        this.radius = radius;
    }

    @Override
    public Vector getWorldPos() {
        return worldPos;
    }

    @Override
    public void drawCollider(GraphicsContext gc, Vector screenPos) {
        gc.beginPath();
        gc.strokeOval(screenPos.getX() - radius, screenPos.getY() - radius, radius * 2, radius * 2);
        gc.setStroke(Paint.valueOf("green"));
        gc.stroke();
    }
}
