package com.zavadmak.game.domain;

import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

import java.util.ArrayList;

public class Bullet extends Entity {

    private final double damage;
    private final long healthTime;
    private final long spawnedAt;
    private final long willDeathAt;
    private boolean dead = false;

    /**
     * Create new instance of bullet
     * @param damage The damage
     * @param healthTime The health time in seconds
     * @param spawnedAt The birth time in nanoseconds
     */
    public Bullet(double damage, long healthTime, long spawnedAt) {
        super();
        this.damage = damage;
        this.healthTime = healthTime;
        this.spawnedAt = spawnedAt;
        this.willDeathAt = spawnedAt + (healthTime * 1_000_000_000L);
    }

    public boolean isDead() {
        return dead;
    }

    @Override
    public void move() {
        worldPos.add(velocity);
        collider.setNormal(velocity);
        collider.getWorldPos().set(worldPos);
    }

    @Override
    public void update(long now) {
        if(dead)
            return;
        if (willDeathAt > now){
            move();
        } else
            dead = true;
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        drawAxis(gc, screenPos);
        drawCollider(gc, screenPos);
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
