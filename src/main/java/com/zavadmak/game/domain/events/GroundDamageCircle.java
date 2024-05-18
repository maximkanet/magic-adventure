package com.zavadmak.game.domain.events;

import com.zavadmak.game.physics.CircleCollider;
import com.zavadmak.game.utils.BezierCurve;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

import java.util.ArrayList;
import java.util.Random;

public class GroundDamageCircle extends GroundEvent {
    private final double maxRadius;
    private final double speed;
    private final BezierCurve curve;
    private double radius = 0;
    private double timelinePos = 0.0;
    private CircleCollider collider;
    private final double damage = new Random().nextInt(25) + 15;

    public GroundDamageCircle(Vector spawnPosition, double maxRadius, double speed) {
        super("ground_damage_circle", System.nanoTime());
        this.worldPos.set(spawnPosition);
        this.maxRadius = maxRadius;
        this.speed = speed;
        curve = new BezierCurve(getCurvePoints());
        collider = new CircleCollider(radius);
    }

    public double getDamage() {
        return damage;
    }

    private ArrayList<Vector> getCurvePoints() {
        // Create hard ease-in curve
        ArrayList<Vector> points = new ArrayList<>();
        // root point
        points.add(new Vector(0, 0));
        // 1. control point
        points.add(new Vector(1, 0));
        // 2. control point
        points.add(new Vector(1, 0));
        // root point
        points.add(new Vector(1, 1));
        return points;
    }

    public double getRadius() {
        return radius;
    }

    public CircleCollider getCollider() {
        return collider;
    }

    @Override
    public void update(long now) {
        collider.getWorldPos().set(worldPos);
        if (isCompleted()) {
            return;
        }
        if (radius >= maxRadius) {
            complete();
            return;
        }
        timelinePos += speed;
        Vector timelinePoint = curve.getPoint(timelinePos);
        radius = scaleValueByIntervals(timelinePoint.getY(), 0, 1, 0, maxRadius);
        collider.setRadius(radius);
    }

    private double scaleValueByIntervals(double x, double min, double max, double newMin, double newMax) {
        return (x - min) / (max - min) * (newMax - newMin) + newMin;
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        collider.drawCollider(gc, screenPos);
//        gc.beginPath();
//        gc.strokeOval(screenPos.getX() - radius / 2, screenPos.getY() - radius / 2, radius, radius);
//        gc.setStroke(Paint.valueOf("red"));
//        gc.stroke();
    }
}
