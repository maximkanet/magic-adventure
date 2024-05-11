package cz.cvut.fel.zavadmak.game.domain;

import cz.cvut.fel.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

public abstract class GameObject {
    protected final Vector worldPos;

    public GameObject() {
        worldPos = new Vector();
    }

    public Vector getWorldPos() {
        return this.worldPos;
    }

    /**
     * The update method
     *
     * @param now Now time in nanoseconds
     */
    abstract public void update(long now);

    /**
     * The draw method
     *
     * @param gc        The graphics context
     * @param screenPos The screen position
     */
    abstract public void draw(GraphicsContext gc, Vector screenPos);
}
