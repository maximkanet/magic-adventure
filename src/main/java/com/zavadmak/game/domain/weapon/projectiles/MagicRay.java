package com.zavadmak.game.domain.weapon.projectiles;

import com.zavadmak.game.Debug;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.transform.Affine;

public class MagicRay extends Bullet {
    private final Texture texture;

    /**
     * Create new instance of magic ray
     *
     * @param damage    The damage
     * @param lifeTime  The health time in seconds
     * @param spawnedAt The birth time in nanoseconds
     */
    public MagicRay(String source, double damage, double lifeTime, long spawnedAt) {
        super("magic_ray", source, damage, lifeTime, spawnedAt);
        texture = new Texture("assets/magic/fire_boll.png", 32, 32);
        collider.setWidth(texture.getWidth());
        collider.setHeight(texture.getHeight());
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
