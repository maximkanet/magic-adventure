package com.zavadmak.game.domain.weapon.projectiles;

import com.zavadmak.game.Entity;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

public abstract class Bullet extends Entity {
    protected String sourceName;
    protected double damage;
    protected long willDeadAt;

    protected Bullet(String name) {
        super(name);
    }

    protected Bullet(String name, String source, double damage, double lifeTime, long spawnedAt) {
        super(name);
        this.sourceName = source;
        this.damage = damage;
        this.willDeadAt = spawnedAt + (long) (lifeTime * 1_000_000_000D);
    }

    public static Bullet createBullet(String sourceName, double damage, double lifeTime, long spawnedAt) {
        return new Bullet("bullet", sourceName, damage, lifeTime, spawnedAt){};
    }

    public String getSourceName() {
        return sourceName;
    }

    public double getDamage() {
        return damage;
    }

    @Override
    public void move() {
        worldPos.add(Vector.multiply(direction, speed));
        collider.setNormal(direction);
        collider.getWorldPos().set(worldPos);
    }

    @Override
    public void update(long now) {
        if (dead)
            return;
        if (willDeadAt > now)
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
