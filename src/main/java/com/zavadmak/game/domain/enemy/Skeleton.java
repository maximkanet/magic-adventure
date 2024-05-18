package com.zavadmak.game.domain.enemy;

import com.zavadmak.game.Debug;
import com.zavadmak.game.GameObject;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.domain.environment.Wall;
import com.zavadmak.game.domain.spawners.Spawner;
import com.zavadmak.game.domain.weapon.projectiles.Arrow;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.physics.Collisions;
import com.zavadmak.game.utils.Matrix;
import com.zavadmak.game.utils.Vector;
import com.zavadmak.game.world.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Paint;
import javafx.scene.transform.Affine;

import java.util.Random;

public class Skeleton extends Enemy {
    private static final Random random = new Random();
    private final Texture texture;
    private final long fireCoolDown = (long) (1.5 * 1_000_000_000L);

    public Skeleton() {
        this(null);
    }

    public Skeleton(Spawner spawnerRef) {
        super("skeleton", spawnerRef);
        String pathToTexture = "assets/enemy/skeleton/skeleton" + (random.nextInt(3) + 1) + ".png";
        texture = new Texture(pathToTexture, 64, 64);
        collider.setWidth(texture.getWidth());
        collider.setHeight(texture.getHeight());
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
        double[] v = Matrix.coordinates(new double[][]{
                new double[]{collider.getNormal().getX(), -collider.getNormal().getY()},
                new double[]{collider.getNormal().getY(), collider.getNormal().getX()}
        }, new double[]{direction.getX(), direction.getY()});
        worldPos.add(Vector.multiply(new Vector(v[0], v[1]), speed));
        collider.getWorldPos().set(worldPos);
    }

    private long lastMoveAt = 0;
    private long nextDirectionDelay = 1;

    private long lastFireAt = 0;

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
            collider.setNormal(new Vector(x, y));
            lastMoveAt = now;
            nextDirectionDelay = random.nextInt();
        }

        handlePlayer(now);
        handleWallCollision(now);
        move();
    }

    private void handlePlayer(long now) {
        Player player = World.getInstance().getPlayer();
        if (!player.isDead() && Vector.distance(player.getWorldPos(), this.worldPos) < 300) {
            Vector playerDirection = player.getWorldPos().minus(worldPos).normalized();
            collider.setNormal(playerDirection);

            if (now - lastFireAt > fireCoolDown) {
                lastFireAt = now;

                double damage = random.nextInt(7) + 3;
                double lifetime = random.nextDouble() * 3 + 1;

                Arrow arrow = new Arrow("enemy", damage, lifetime, now);
                arrow.getWorldPos().set(this.worldPos);
                arrow.setDirection(playerDirection);
                arrow.setSpeed(2);

                World.getInstance().addEntity(arrow);
            }
        }
    }

    private void handleWallCollision(long now) {
        for (GameObject obj : World.getInstance().getMiddleLayer()) {
            if (obj instanceof Wall) {
                Wall wall = (Wall) obj;
                Collisions.CollisionInfo collisionInfo = Collisions.intersectPolygons(wall.getCollider(), this.collider);
                if (collisionInfo.isIntersect) {
                    collisionInfo.normal.multiply(collisionInfo.depth);
                    worldPos.add(collisionInfo.normal);
                }
            }
        }
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        Vector materialCenter = new Vector(texture.getWidth() / 2, texture.getHeight() / 2);
        Vector colliderNormalI = collider.getNormal();
        Vector colliderNormalJ = new Vector(colliderNormalI.getY(), -colliderNormalI.getX()).inverted();
        Affine affine = new Affine(colliderNormalI.getX(), colliderNormalJ.getX(), screenPos.getX(),
                colliderNormalI.getY(), colliderNormalJ.getY(), screenPos.getY());
        affine.appendRotation(90);
        gc.save();
        gc.setTransform(affine);
        gc.drawImage(texture, -materialCenter.getX(), -materialCenter.getY(), texture.getWidth(), texture.getHeight());
        gc.restore();

        gc.save();
        gc.setFill(Paint.valueOf("red"));
        Vector hpPos = screenPos.minus(materialCenter).minus(0, 10);
        gc.fillRect(hpPos.getX(), hpPos.getY(), healthPoints, 10);
        gc.restore();


        if (Debug.isDebug) {
            drawAxis(gc, screenPos);
            collider.drawCollider(gc, screenPos);
        }
    }
}
