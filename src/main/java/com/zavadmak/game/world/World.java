package com.zavadmak.game.world;

import com.zavadmak.game.Camera;
import com.zavadmak.game.Entity;
import com.zavadmak.game.Event;
import com.zavadmak.game.GameObject;
import com.zavadmak.game.domain.*;
import com.zavadmak.game.domain.enemy.Enemy;
import com.zavadmak.game.domain.environment.Wall;
import com.zavadmak.game.domain.events.GroundDamageCircle;
import com.zavadmak.game.domain.spawners.Spawner;
import com.zavadmak.game.domain.weapon.projectiles.Bullet;
import com.zavadmak.game.physics.Collisions;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.logging.Logger;

/**
 * The singleton world
 */
public class World {
    private static final Logger LOGGER = Logger.getLogger(World.class.getName());
    // camera
    private final Camera camera;
    // player
    private final Player player;
    // entities
    private final ArrayList<GameObject> entities = new ArrayList<>();
    // ground layer
    private final ArrayList<GameObject> groundLayer = new ArrayList<>();
    // ground events
    private final ArrayList<GameObject> groundEvents = new ArrayList<>();
    // Middle layer
    private final ArrayList<GameObject> middleLayer = new ArrayList<>();
    // Events after middle layer
    private final ArrayList<GameObject> middleEvents = new ArrayList<>();
    // Top layer
    private final ArrayList<GameObject> topLayer = new ArrayList<>();
    // top events
    private final ArrayList<GameObject> topEvents = new ArrayList<>();

    private int destroyedSpawners = 0;
    private int maxDestroyedSpawners = 0;

    private static World instance = null;

    private World(Camera camera, Player player) {
        this.camera = camera;
        this.player = player;
    }

    public int getDestroyedSpawners() {
        return destroyedSpawners;
    }

    public void setMaxDestroyedSpawners(int maxDestroyedSpawners) {
        this.maxDestroyedSpawners = maxDestroyedSpawners;
    }

    public boolean isWin() {
        return destroyedSpawners >= maxDestroyedSpawners;
    }

    public static void init(Camera camera, Player player) {
        instance = new World(camera, player);
    }

    public static void uninitialize() {
        instance = null;
    }

    public static World getInstance() {
        return instance;
    }

    public Camera getCamera() {
        return camera;
    }

    public Player getPlayer() {
        return player;
    }

    public ArrayList<GameObject> getGroundLayer() {
        return groundLayer;
    }

    public ArrayList<GameObject> getMiddleLayer() {
        return middleLayer;
    }

    public ArrayList<GameObject> getTopLayer() {
        return topLayer;
    }

    public ArrayList<GameObject> getEntities() {
        return new ArrayList<>(List.copyOf(entities));
    }

    public void addGroundEvent(GameObject o) {
        groundEvents.add(o);
    }

    public void addEntity(GameObject o) {
        entities.add(o);
        LOGGER.info("Entity " + o.getName() + " was spawned");
    }

    private long lastUpdate = System.nanoTime();

    /**
     * The main world update method
     *
     * @param now The now time
     */
    public void update(long now) {
        long deltaTime = now - lastUpdate;
        lastUpdate = now;

        int iE = 0;
        while (iE < entities.size()) {
            entities.get(iE).update(now);
            iE++;
        }
        int iGE = 0;
        while (iGE < groundEvents.size()) {
            groundEvents.get(iGE).update(now);
            iGE++;
        }

        int iME = 0;
        while (iME < middleEvents.size()) {
            middleEvents.get(iME).update(now);
            iME++;
        }

        for (GameObject layer : groundLayer) {
            layer.update(now);
        }

        for (GameObject layer : middleLayer) {
            layer.update(now);
        }

        int iTE = 0;
        while (iTE < topEvents.size()) {
            topEvents.get(iTE).update(now);
            iTE++;
        }

        for (GameObject layer : topLayer) {
            layer.update(now);
        }

        handleCollisions(now);

        cleanup();

        player.update(now);
        camera.update(now);
    }

    private void handleCollisions(long now) {
        handleCollisionsEntityEntity(now);
        handleCollisionsGroundEventEntity(now);
    }

    private void handleCollisionsEntityEntity(long now) {
        for (GameObject obj : entities) {
            if (obj instanceof Bullet) {
                Bullet b = (Bullet) obj;
                if (b.getSourceName().equals("player")) {
                    for (GameObject candidate : entities) {
                        if (candidate instanceof Enemy) {
                            Collisions.CollisionInfo info = Collisions.intersectPolygons(b.getCollider(), ((Enemy) candidate).getCollider());
                            if (!info.isIntersect) {
                                continue;
                            }
                            Enemy enemy = (Enemy) candidate;
                            enemy.damage(now, b.getDamage());
                        }
                    }
                } else if (b.getSourceName().equals("enemy")) {
                    Collisions.CollisionInfo info = Collisions.intersectPolygons(b.getCollider(), player.getCollider());
                    if (info.isIntersect) {
                        player.damage(now, b.getDamage());
                    }
                }
            } else if (obj instanceof Spawner) {
                Spawner s = (Spawner) obj;
                Collisions.CollisionInfo info = Collisions.intersectPolygons(player.getCollider(), s.getCollider());
                if (info.isIntersect) {
                    player.damage(now, s.getDamage());
                }
            }
        }
    }

    private void handleCollisionsGroundEventEntity(long now) {
        for (GameObject e : groundEvents) {
            for (GameObject ent : entities) {
                if (ent instanceof Enemy) {
                    Collisions.CollisionInfo infoPolyCircle = Collisions.intersectPolygonCircle(((Entity) ent).getCollider(), ((GroundDamageCircle) e).getCollider());
                    if (infoPolyCircle.isIntersect) {
                        ((Enemy) ent).damage(now, ((GroundDamageCircle) e).getDamage());
                    }
                }
            }
        }
    }

    private void cleanup() {
        cleanupEntities();
        cleanupEvents();
    }

    private void cleanupEntities() {
        int current = 0;
        while (!entities.isEmpty()) {
            if (current > entities.size() - 1)
                break;
            if (((Entity) entities.get(current)).isDead()) {
                if (entities.get(current) instanceof Spawner) {
                    destroyedSpawners += 1;
                }
                LOGGER.info("World: entity " + entities.get(current).getName() + " was removed");
                entities.remove(entities.get(current));
            }
            current++;
        }
    }

    private void cleanupEvents() {
        cleanupEvents(groundEvents);
        cleanupEvents(middleEvents);
    }

    private void cleanupEvents(ArrayList<GameObject> events) {
        int current = 0;
        while (!events.isEmpty()) {
            if (current > events.size() - 1)
                break;
            if (((Event) events.get(current)).isCompleted()) {
                LOGGER.info("Event " + events.get(current).getName() + " was removed");
                events.remove(events.get(current));
            }
            current++;
        }
    }

    private void clearGC(GraphicsContext gc) {
        gc.clearRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
    }

    /**
     * The world render method
     *
     * @param gc The graphics context
     */
    public void render(GraphicsContext gc) {
        clearGC(gc);
        // Render ground layer
        renderGameObjects(gc, groundLayer);
        // Render ground events
        renderGameObjects(gc, groundEvents);
        // Render middle layer
        renderGameObjects(gc, middleLayer);
        // Render entities
        renderGameObjects(gc, entities);
        Vector screenPos = camera.getProjection(player);
        player.draw(gc, screenPos);
        renderGameObjects(gc, topEvents);
        renderGameObjects(gc, topLayer);

    }

    private void renderGameObjects(GraphicsContext gc, ArrayList<GameObject> objects) {
        for (GameObject o : objects) {
            // Calculate projection from camera
            Vector screenPos = camera.getProjection(o);
            o.draw(gc, screenPos);
        }
    }
}
