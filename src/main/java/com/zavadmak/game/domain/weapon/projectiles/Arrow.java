package com.zavadmak.game.domain.weapon.projectiles;

import com.zavadmak.game.Debug;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.transform.Affine;

public class Arrow extends Bullet {
    private final Texture texture;

    /**
     * @param lifetime The lifetime in seconds
     */
    public Arrow(String source, double damage, double lifetime, long spawnedAt) {
        super("arrow", source, damage, lifetime, spawnedAt);
        texture = new Texture("assets/enemy/skeleton/skeleton_arrow.png", 64, 64);
        collider.setWidth(texture.getWidth() - texture.getWidth()/ 6);
        collider.setHeight(texture.getHeight() / 6);
    }

    public void setSpawnPoint(Vector worldPos) {
        this.worldPos.set(worldPos);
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
        gc.drawImage(texture, -materialCenter.getX(), -materialCenter.getY(), texture.getWidth(), texture.getHeight());
        // Draw axis
        gc.restore();
        if (Debug.isDebug) {
            collider.drawCollider(gc, screenPos);
            drawAxis(gc, screenPos);
        }
    }
}
