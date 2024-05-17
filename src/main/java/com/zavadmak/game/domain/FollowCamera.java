package com.zavadmak.game.domain;

import com.zavadmak.game.Camera;
import com.zavadmak.game.GameObject;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

import java.util.logging.Logger;

public class FollowCamera extends Camera {
    private static final Logger LOGGER = Logger.getLogger(FollowCamera.class.getName());

    /**
     * The tracked object
     */
    private GameObject trackedObject;

    /**
     * The speed of the camera
     */
    private double speed = 10;

    /**
     * Max speed of the camera
     */
    private double maxSpeed = 100;

    public FollowCamera() {
        this(null);
    }


    public FollowCamera(GameObject trackedObject) {
        super("follow_camera");
        this.trackedObject = trackedObject;
    }

    /**
     * Set follow gameObject
     *
     * @param gameObject The gameObject to follow
     */
    public void follow(GameObject gameObject) {
        this.trackedObject = gameObject;
    }

    /**
     * Get follow gameObject
     *
     * @return GameObject
     */
    public GameObject getFollowObject() {
        return trackedObject;
    }

    @Override
    public void move(long deltaTime) {
        if (trackedObject == null) {
            LOGGER.info("No object to follow");
            return;
        }
        // Prepare data for smooth damp
        Vector source = this.worldPos;
        Vector target = trackedObject.getWorldPos();
        double smoothTime = speed * deltaTime;
        Vector velocity = new Vector(0, 0);

        // change camera position
        Vector newCameraPos = Vector.smoothDamp(source, target, velocity, smoothTime, maxSpeed * 1000, deltaTime);
        worldPos.set(newCameraPos);
    }

    @Override
    public Vector getProjection(GameObject obj) {
        Vector screenOriginInWorld = worldPos.minus(new Vector(width / 2, height / 2));
        return obj.getWorldPos().minus(screenOriginInWorld);
    }

    private long lastTime = System.nanoTime();

    @Override
    public void update(long now) {
        long deltaTime = now - lastTime;
        lastTime = now;
        move(deltaTime);
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {

    }

}
