package com.zavadmak.game;

import com.zavadmak.game.domain.GameObject;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

public class Event extends GameObject {
    private double radius;
    private String color;
    private double maxRadius = 300;

    private double speed = 4;

    private boolean completed = false;

    public Event(double radius, String color) {
        this.radius = radius;
        this.color = color;
    }

    public boolean isCompleted() {
        return completed;
    }

    @Override
    public void update(long now) {
        if(radius < maxRadius) {
            radius += speed;
        } else
            completed = true;
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        gc.setStroke(Paint.valueOf(color));
        gc.strokeOval(screenPos.getX() - radius, screenPos.getY() - radius, radius * 2, radius * 2);
        gc.stroke();
    }
}
