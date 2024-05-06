package cz.cvut.fel.zavadmak.game;

import cz.cvut.fel.zavadmak.game.utils.Vector;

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
    private double maxSpeed = 1;

    public FollowCamera(double width, double height) {
        this(width, height, null);
    }

    public FollowCamera(double width, double height, GameObject trackedObject) {
        super(width, height);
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
        // Calculate center coordinates of camera
        Vector offset = new Vector(width / 2, height / 2);

        // Prepare data for smooth damp
        Vector source = this.transform.getPosition().plus(offset);
        Vector target = trackedObject.getTransform().getPosition();
        double smoothTime = speed * deltaTime;
        double maxSpeed = 100000;
        Vector velocity = new Vector(0, 0);

        // change camera position
        transform.getPosition().set(
                Vector.smoothDamp(source, target, velocity, smoothTime, maxSpeed * 1000, deltaTime).minus(offset));
    }


}
