package com.zavadmak.game.physics;

import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

import java.util.ArrayList;

public class BoxCollider extends PolygonCollider {
    private double width, height;

    private final Vector normal = new Vector(0, 1);

    private final Vector worldPos = new Vector();

    public BoxCollider(double width, double height) {
        this.width = width;
        this.height = height;
    }

    public BoxCollider() {
        this(100, 100);
    }

    public void setWidth(double width) {
        this.width = width;
    }

    public void setHeight(double height) {
        this.height = height;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public Vector getNormal() {
        return new Vector(this.normal.getX(), this.normal.getY());
    }
    public void setNormal(Vector v) {
        normal.set(v.normalized());
    }

    public Vector getWorldPos() {
        return worldPos;
    }

    @Override
    public void drawCollider(GraphicsContext gc, Vector screenPos) {
        ArrayList<Vector> vertices = getTransformedVertices();
        // Render
        gc.save();
        gc.beginPath();
        gc.moveTo(screenPos.getX() + vertices.get(0).getX(), screenPos.getY() + vertices.get(0).getY());
        for (int i = 1; i < 4; i++) {
            gc.lineTo(screenPos.getX() + vertices.get(i).getX(), screenPos.getY() + vertices.get(i).getY());
            gc.moveTo(screenPos.getX() + vertices.get(i).getX(), screenPos.getY() + vertices.get(i).getY());
        }
        gc.lineTo(screenPos.getX() + vertices.get(0).getX(), screenPos.getY() + vertices.get(0).getY());
        gc.setStroke(Paint.valueOf("green"));
        gc.stroke();
        gc.restore();
    }

    /**
     * Get boundaries relative normal. The boundaries are represents as
     * points. The point coordinates are not world coordinates
     *
     * @return ArrayList of boundaries
     */
    public ArrayList<Vector> getVertices() {
        double left = -width / 2;
        double right = left + width;
        double bottom = -height / 2;
        double top = bottom + height;

        ArrayList<Vector> boundaries = new ArrayList<>();
        boundaries.add(new Vector(left, top));
        boundaries.add(new Vector(right, top));
        boundaries.add(new Vector(right, bottom));
        boundaries.add(new Vector(left, bottom));

        return boundaries;
    }

    public ArrayList<Vector> getTransformedVertices() {
        // Define basis vectors
        Vector basisI = normal;
        Vector basisJ = new Vector(-normal.getY(), normal.getX());

        ArrayList<Vector> vertices = getVertices();

        // Calculate vertices
        ArrayList<Vector> out = new ArrayList<>();
        for (Vector v : vertices) {
            Vector worldV = v.copy();
            Vector newVertex = new Vector(basisI.getX() * worldV.getX() + basisJ.getX() * worldV.getY(),
                    basisI.getY() * worldV.getX() + basisJ.getY() * worldV.getY());
            out.add(newVertex);
        }
        return out;
    }
}
