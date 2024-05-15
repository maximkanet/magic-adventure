package com.zavadmak.game.domain;

import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

public class Bullet extends Entity {

    private final double damage;
    private final long willDeathAt;
    private boolean dead = false;
    private double speed = 1;

    /**
     * Create new instance of bullet
     *
     * @param damage    The damage
     * @param lifeTime  The health time in seconds
     * @param spawnedAt The birth time in nanoseconds
     */
    public Bullet(double damage, double lifeTime, long spawnedAt) {
        super();
        this.damage = damage;
        this.willDeathAt = spawnedAt + (long) (lifeTime * 1_000_000_000D);
    }

    public void setSpeed(double speed) {
        this.speed = speed;
    }

    public double getDamage() {
        return damage;
    }

    public boolean isDead() {
        return dead;
    }

    @Override
    public void move() {
        worldPos.add(Vector.multiply(velocity, speed));
        collider.setNormal(velocity);
        collider.getWorldPos().set(worldPos);
    }

    @Override
    public void update(long now) {
        if (dead)
            return;
        if (willDeathAt > now)
            move();
        else
            dead = true;
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        drawAxis(gc, screenPos);
        collider.drawCollider(gc, screenPos);
    }
}
