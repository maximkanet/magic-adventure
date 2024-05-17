package com.zavadmak.game.domain.enemy;

import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;

import java.util.Random;

public class Skeleton extends Enemy {
    private static final Random random = new Random();
    public Skeleton() {
        super("skeleton");
        collider.setWidth(30);
        collider.setHeight(30);
        worldPos.set(100, 0);
        healthPoints = 100;
    }

    @Override
    public void damage(long now, double points) {
        if (dead)
            return;
        if (now - lastDamageAt > 1_000_000_000L * 0.5) {
            healthPoints -= points;
            if (healthPoints <= 0) {
                dead = true;
            }
            lastDamageAt = now;
        }
    }

    @Override
    public void move() {
        worldPos.add(Vector.multiply(direction, speed));
        collider.getWorldPos().set(worldPos);
    }

    private long lastMoveAt = 0;
    private long nextDirectionDelay = 1;

    @Override
    public void update(long now) {
        if (dead) {
            return;
        }

        if (now - lastMoveAt > nextDirectionDelay) {
            double x = random.nextDouble() * (random.nextBoolean() ? -1 : 1);
            double y = random.nextDouble() * (random.nextBoolean() ? -1 : 1);
            setDirection(new Vector(x, y).normalized());
            setSpeed(random.nextDouble());
            lastMoveAt = now;
            nextDirectionDelay = random.nextInt();
        }

        move();
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        drawAxis(gc, screenPos);
        collider.drawCollider(gc, screenPos);
        gc.save();
        gc.setFill(Paint.valueOf("red"));
        gc.fillRect(screenPos.getX() - collider.getWidth() / 2, screenPos.getY() - collider.getHeight() / 2, healthPoints, 10);
        gc.restore();
    }
}
