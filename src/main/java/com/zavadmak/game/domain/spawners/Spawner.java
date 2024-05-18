package com.zavadmak.game.domain.spawners;

import com.zavadmak.game.Debug;
import com.zavadmak.game.domain.enemy.Enemy;
import com.zavadmak.game.domain.enemy.Skeleton;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.utils.Vector;
import com.zavadmak.game.world.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

import java.util.Random;

public class Spawner extends Enemy {
    private int spawnedObjects = 0;
    private long coolDown = 1_000_000_000L;
    private long lastSpawnAt = 0;
    private final Texture texture;
    private final double damage = 10;

    public Spawner() {
        super("spawner");
        collider.setWidth(32);
        collider.setHeight(32);
        texture = new Texture("assets/enemy/spawner/spawner.png", 32, 32);
        healthPoints = 100;
    }

    public double getDamage() {
        return damage;
    }

    /**
     * Cool down in seconds
     *
     * @param coolDown The cool down in seconds
     */
    public void setCoolDown(double coolDown) {
        this.coolDown = (long) ((double) 1_000_000_000L * coolDown);
    }

    /**
     * Get cool down in seconds
     */
    public double getCoolDown() {
        return (double) (coolDown / 1_000_000_000L);
    }

    public int getNumberOfSpawnedObjects() {
        return spawnedObjects;
    }

    @Override
    public void update(long now) {
        collider.getWorldPos().set(worldPos);
        if (dead)
            return;
        if (now - lastSpawnAt > coolDown) {
            lastSpawnAt = now;
            // spawn
            Skeleton enemy = new Skeleton(this);
            Random r = new Random();
            enemy.getWorldPos().set(worldPos.plus(
                    new Vector(
                            r.nextDouble() * 100 - 5,
                            r.nextDouble() * 100 - 5))
            );
            World.getInstance().addEntity(enemy);
            spawnedObjects++;
        }
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        Vector textureCenter = screenPos.minus(new Vector(texture.getWidth() / 2, texture.getHeight() / 2));
        gc.drawImage(texture, textureCenter.getX(), textureCenter.getY());
        gc.save();
        gc.setFill(Paint.valueOf("red"));
        gc.fillRect(screenPos.getX() - collider.getWidth() / 2, screenPos.getY() - collider.getHeight() / 2,
                healthPoints, 10);
        gc.restore();
        if (Debug.isDebug) {
            collider.drawCollider(gc, screenPos);
            drawAxis(gc, screenPos);
        }
    }

    @Override
    public void move() {

    }

    @Override
    public void damage(long now, double points) {
        if (now - lastDamageAt > 1_000_000_000L * 0.2) {
            lastDamageAt = now;
            healthPoints -= points;
            if (healthPoints <= 0) {
                dead = true;
                healthPoints = 0;
            }
        }
    }
}
