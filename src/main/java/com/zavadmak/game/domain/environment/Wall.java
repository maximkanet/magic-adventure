package com.zavadmak.game.domain.environment;

import com.zavadmak.game.Debug;
import com.zavadmak.game.domain.Block;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.physics.BoxCollider;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.transform.Affine;

public class Wall extends Block {
    private final BoxCollider collider;
    private double rotationAngle = 0;

    public enum WallType {
        VOID("assets/environment/wall/wall_void.png"),
        TOP("assets/environment/wall/wall_top.png"),
        BOTTOM("assets/environment/wall/wall_top.png", 180),
        LEFT("assets/environment/wall/wall_top.png", -90),
        RIGHT("assets/environment/wall/wall_top.png", 90),
        LEFT_TOP("assets/environment/wall/wall_left_top_corner.png"),
        LEFT_BOTTOM("assets/environment/wall/wall_left_top_corner.png", -90),
        RIGHT_TOP("assets/environment/wall/wall_left_top_corner.png", 90),
        RIGHT_BOTTOM("assets/environment/wall/wall_left_top_corner.png", 180),
        FULL("assets/environment/wall/wall_full.png"),
        PARALLEL("assets/environment/wall/wall_parallel.png"),
        PARALLEL_PERPENDICULAR("assets/environment/wall/wall_parallel.png", 90);

        Texture texture;
        double rotation = 0;

        WallType(String path, double rotation, double width, double height) {
            texture = new Texture(path, width, height);
            this.rotation = rotation;
        }
        WallType(String path, double width, double height) {
            this(path, 0, width, height);
        }
        WallType(String path, double rotation) {
            this(path, rotation, 64, 64);
        }
        WallType(String path) {
            this(path, 0, 64, 64);
        }
    }

    public Wall(double width, double height) {
        super("wall", width, height);
        collider = new BoxCollider(width, height);
        setType(WallType.FULL);
    }
    public Wall() {
        this(64, 64);
    }

    public void setType(WallType type) {
        texture = type.texture;
        if (type == WallType.VOID) {
            collider.setWidth(0);
            collider.setHeight(0);
        } else {
            collider.setWidth(getWidth());
            collider.setHeight(getHeight());
        }
        rotationAngle = type.rotation;
    }

    public BoxCollider getCollider() {
        return collider;
    }

    @Override
    public void update(long now) {
        super.update(now);
        collider.getWorldPos().set(worldPos);
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        Affine affine = new Affine(1, 0, screenPos.getX(), 0, 1, screenPos.getY());
        affine.appendRotation(this.rotationAngle);
        Vector textureCenter = new Vector(texture.getWidth() / 2, texture.getHeight() / 2);
        gc.save();
        gc.setTransform(affine);
        gc.drawImage(texture, -textureCenter.getX(), -textureCenter.getY());
        gc.restore();
        if (Debug.isDebug) {
            drawAxis(gc, screenPos);
            // Draw collider
            collider.drawCollider(gc, screenPos);
        }
    }
}
