package com.zavadmak.game.domain;

import com.zavadmak.game.Debug;
import com.zavadmak.game.Entity;
import com.zavadmak.game.GameObject;
import com.zavadmak.game.domain.environment.Wall;
import com.zavadmak.game.domain.events.GroundDamageCircle;
import com.zavadmak.game.domain.inventory.PlayerInventory;
import com.zavadmak.game.domain.weapon.MagicStuff;
import com.zavadmak.game.domain.weapon.projectiles.MagicRay;
import com.zavadmak.game.graphics.ItemIcon;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.input.Input;
import com.zavadmak.game.physics.Collisions;
import com.zavadmak.game.utils.Vector;
import com.zavadmak.game.world.World;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.transform.Affine;

import java.util.logging.Logger;

public final class Player extends Entity {
    private static final Logger LOGGER = Logger.getLogger(Player.class.getName());
    private final PlayerInventory inventory = new PlayerInventory();
    private Texture texture;
    private Texture coffin;
    private final Vector spawnPoint = new Vector();

    public Player() {
        super("player");
        texture = new Texture("assets/actor/Hero.png", 64, 64);
        collider.setWidth(texture.getWidth() - texture.getWidth() / 2);
        collider.setHeight(texture.getHeight() - texture.getWidth() / 6);
        coffin = new Texture("assets/enemy/ghost/ghost.png", 64, 64);
    }

    public PlayerInventory getInventory() {
        return inventory;
    }

    public Vector getSpawnPoint() {
        return spawnPoint;
    }

    @Override
    public void move() {
        moveWithTransformBasis();
//        moveWithBasicBasis();

    }

    private void moveWithTransformBasis() {
        // The basis vectors
        Vector normal = collider.getNormal();
        Vector directionI = new Vector(-normal.getY(), normal.getX());
        Vector directionJ = Vector.multiply(normal, -1);
        Vector newDirection = new Vector(
                directionI.getX() * direction.getX() + directionJ.getX() * direction.getY(),
                directionI.getY() * direction.getX() + directionJ.getY() * direction.getY()
        );
        this.worldPos.add(Vector.multiply(newDirection.normalized(), speed));
    }

    private void moveWithBasicBasis() {
        Vector velocity = direction.normalized();
        velocity.multiply(speed);
        this.worldPos.add(velocity);
    }

    private final long respawnCoolDown = 1_000_000_000L * 5;

    /**
     * Get respawn cool down in nanoseconds
     *
     * @return The respawn cool down in nanoseconds
     */
    public long getRespawnCoolDown() {
        return respawnCoolDown;
    }

    @Override
    public void update(long now) {

        if (dead && now - deadAt > respawnCoolDown && Input.keyPressed("SPACE")) {
            // Respawn ...
            healthPoints = 100;
            worldPos.set(spawnPoint);
            collider.getWorldPos().set(worldPos);
            dead = false;
            LOGGER.info("Player respawned with " + healthPoints + " hp");
            return;
        }

        if (dead)
            return;

        collider.getWorldPos().set(worldPos);
        direction.set(0, 0);

        if (Input.keyPressed("W")) {
            direction.add(0, -1);
        }
        if (Input.keyPressed("S")) {
            direction.add(0, 1);
        }
        if (Input.keyPressed("A")) {
            direction.add(-1, 0);
        }
        if (Input.keyPressed("D")) {
            direction.add(1, 0);
        }

        if (Input.keyPressed("SHIFT")) {
            setSpeed(3);
        } else {
            setSpeed(2);
        }

        move();

        if (Input.keyPressed("SPACE") && inventory.has("magic_stuff")) {
            MagicStuff stuff = (MagicStuff) inventory.get("magic_stuff");
            if (stuff != null && stuff.hit(now)) {
                // TODO: random values dependency on the weapon
                double maxCircleRadius = 200;
                double damageCircleSpeed = 0.01;
                GroundDamageCircle damageCircle = new GroundDamageCircle(worldPos, maxCircleRadius, damageCircleSpeed);
                World.getInstance().addGroundEvent(damageCircle);
            }
        }

        if (Input.mouseButtonPressed("PRIMARY")) {
            MagicStuff stuff = (MagicStuff) inventory.get("magic_stuff");
            if (stuff != null && stuff.fire(now)) {
                Vector mouseWorldPos = World.getInstance().getCamera().getMouseWorldPos(Input.sceneMousePosition());
                MagicRay ray = new MagicRay("player", 10, 1, now);
                ray.setSpawnPoint(worldPos);
                ray.setSpeed(2);
                ray.setDirection(mouseWorldPos.minus(worldPos).normalized());
                World.getInstance().addEntity(ray);
            }
        }

        // Calculate mouse normal
        this.setColliderNormal(World.getInstance().getCamera().getMouseWorldPos(Input.sceneMousePosition()));

        handleCollision(now);
    }

    private void handleCollision(long now) {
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

    /**
     * Calculate the collider normal relative mouse scene position
     *
     * @param mouseWorldPos The mouse scene position
     */
    public void setColliderNormal(Vector mouseWorldPos) {
        collider.setNormal(mouseWorldPos.minus(worldPos));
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
        // draw logic
        if (dead) {
            gc.drawImage(coffin, -materialCenter.getX(), -materialCenter.getY(), coffin.getWidth(), coffin.getHeight());
        } else {
            if (inventory.getWeapon() != null) {
                ItemIcon itemIcon = inventory.getWeapon().getIcon();
                gc.drawImage(itemIcon, -materialCenter.getX(), -materialCenter.getY(), texture.getWidth(), texture.getHeight());
            }
            gc.drawImage(texture, -materialCenter.getX(), -materialCenter.getY(), texture.getWidth(), texture.getHeight());
        }
        // Draw axis
        gc.restore();
        if (Debug.isDebug) {
            collider.drawCollider(gc, screenPos);
            drawAxis(gc, screenPos);
        }
    }

    private long lastDamageAt = 0;

    /**
     * The damage method
     *
     * @param now    The now time
     * @param points The damage points
     */
    public void damage(long now, double points) {
        if (dead)
            return;
        if (now - lastDamageAt > 1_000_000_000L * 0.2) {
            lastDamageAt = now;
            healthPoints -= points;
            if (healthPoints <= 0) {
                healthPoints = 0;
                deadAt = now;
                dead = true;
                LOGGER.info("Player dead in { x: " + worldPos.getX() + ", y: " + worldPos.getY() + " }");
            }
        }
    }
}
