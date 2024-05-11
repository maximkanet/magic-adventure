package com.zavadmak.game.world;

import com.zavadmak.game.Event;
import com.zavadmak.game.domain.Bullet;
import com.zavadmak.game.domain.Camera;
import com.zavadmak.game.domain.GameObject;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.input.Input;
import com.zavadmak.game.physics.Collisions;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

import java.util.ArrayList;

public class World {
    // camera
    private final Camera camera;
    // player
    private final Player player;
    // events
    private final ArrayList<GameObject> events = new ArrayList<>();
    // entities
    private final ArrayList<GameObject> entities = new ArrayList<>();
    // ground layer
    private final ArrayList<GameObject> groundLayer = new ArrayList<>();
    // Middle layer
    private final ArrayList<GameObject> middleLayer = new ArrayList<>();

    public World(Camera camera, Player player) {
        this.camera = camera;
        this.player = player;
    }

    public Camera getCamera() {
        return camera;
    }

    public ArrayList<GameObject> getGroundLayer() {
        return groundLayer;
    }

    public ArrayList<GameObject> getMiddleLayer() {
        return middleLayer;
    }

    public void update(long now) {
        player.update(now);
        camera.update(now);

//        if(Collisions.isCollisionDetected(player.getCollider(), player2.getCollider())){
//            System.out.println("Collision");
//        }

        // Calculate mouse normal
        Vector worldMousePosition = camera.getWorldPos()
                .plus(Input.mousePosition())
                .minus(new Vector(camera.getWidth() / 2, camera.getHeight() / 2));
        player.getCollider().setNormal(worldMousePosition.minus(player.getWorldPos()));

        for (GameObject obj : entities) {
            if(Collisions.isCollisionDetected(player.getCollider(), ((Bullet) obj).getCollider())){
                System.out.println("Entity collided with player");
            }
            obj.update(now);
        }

        handleEntities(now);
        handleEvents(now);
    }

    private long lastPress = System.nanoTime();

    private void handleEntities(long now) {
        if (Input.keyPressed("B") && now - lastPress > 1_000_000_000L * 0.5) {
            Bullet bullet = new Bullet(10, 2, now);
            bullet.getCollider().setHeight(50);
            bullet.getCollider().setWidth(150);
            bullet.getVelocity().set(1, 1);
            entities.add(bullet);
            System.out.println("Spawned");
            lastPress = now;
        }
        int current = 0;
        while (entities.size() != 0) {
            if (current > entities.size() - 1)
                break;
            if (((Bullet) entities.get(current)).isDead()) {
                entities.remove(entities.get(current));
                System.out.println("Removed");
            }
            current++;
        }

        for (GameObject e: entities) {
            e.update(now);
        }
    }

    private long lastEventAt = System.nanoTime();

    private void handleEvents(long now) {
        if (Input.keyPressed("F") && now - lastEventAt > 1_000_000_000L) {
            lastEventAt = now;
            System.out.println("Spawn event");
            Event event = new Event(10, "red");
            event.getWorldPos().set(player.getWorldPos());
            events.add(event);
        }
        // Remove completed events
        int current = 0;
        while (events.size() != 0) {
            if (current > events.size() - 1)
                break;
            if (((Event) events.get(current)).isCompleted()) {
                events.remove(events.get(current));
            }
            current++;
        }

        for (GameObject obj : events) {
            obj.update(now);
        }
    }

    private void clearGC(GraphicsContext gc) {
        gc.clearRect(0, 0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
    }

    public void render(GraphicsContext gc) {
        clearGC(gc);
        // Render ground layer
        renderGameObjects(gc, groundLayer);
        // Render middle layer
        renderGameObjects(gc, middleLayer);
        // Render entities
        renderGameObjects(gc, entities);
        // effect
        // player
        // Calculate projection from camera
        Vector screenPos = camera.getProjection(player);
        player.draw(gc, screenPos);

    }

    private void renderGameObjects(GraphicsContext gc, ArrayList<GameObject> objects) {
        for (GameObject o: objects){
            Vector screenPos = camera.getProjection(o);
            o.draw(gc, screenPos);
        }
    }
}
