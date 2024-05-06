package cz.cvut.fel.zavadmak.game.graphics;

import com.sun.javafx.scene.transform.TransformUtils;
import cz.cvut.fel.zavadmak.game.GameObject;
import cz.cvut.fel.zavadmak.game.utils.Vector;
import javafx.geometry.Point2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Paint;
import javafx.scene.transform.Affine;
import javafx.scene.transform.Transform;

public class RenderProvider {
    private final GraphicsContext gc;

    public RenderProvider(GraphicsContext gc) {
        this.gc = gc;
    }

    /**
     * Draw GameObject
     *
     * @param object The object that will be drawn
     */
    public void draw(GameObject object) {
        Vector screenPos = object.getTransform().getPosition();
        drawByScreenPosition(object, screenPos);
    }

    /**
     * Draw {@code GameObject} relative another {@code GameObject}
     *
     * @param object   The object that will bew drawn
     * @param relative The relative object
     */
    public void draw(GameObject object, GameObject relative) {
        Vector screenPos = object.getTransform().getPosition().minus(relative.getTransform().getPosition());
        drawByScreenPosition(object, screenPos);
    }

    /**
     * Draw {@code GameObject} on the screen at the specified coordinates
     *
     * @param object    The object that will be drawn
     * @param screenPos The screen position for the {@code GameObject}
     */
    private void drawByScreenPosition(GameObject object, Vector screenPos) {
        Material objectMaterial = object.getMaterial();
        // Prepare rotation for game object
        double rotationCenterX = object.getTransform().getRotation().getOrigin().getX();
        double rotationCenterY = object.getTransform().getRotation().getOrigin().getY();
        Affine transform = new Affine();
        transform.appendRotation(object.getTransform().getRotation().getAngle(), rotationCenterX, rotationCenterY);
        gc.save();
        gc.setTransform(transform);
        if (objectMaterial.isImage()) {
            gc.drawImage((Image) objectMaterial,
                    screenPos.getX(), screenPos.getY(),
                    objectMaterial.getWidth(), objectMaterial.getHeight());
        } else if (objectMaterial.isFigure()) {
            Figure figure = (Figure) objectMaterial;
            // Set fill if not null
            if (figure.getFillHex() != null) {
                gc.setFill(Paint.valueOf(figure.getFillHex()));
            }
            switch (figure.getType()) {
                case RECTANGLE:
                    gc.fillRect(screenPos.getX(), screenPos.getY(), figure.getWidth(), figure.getHeight());
                    break;
            }
        }
        gc.restore();
    }

    public void clear() {
        gc.clearRect(0,0, gc.getCanvas().getWidth(), gc.getCanvas().getHeight());
    }
}
