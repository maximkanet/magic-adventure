package com.zavadmak.game.domain;

import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.transform.Affine;

public class Block extends GameObject {
    private Texture texture;
    private double rotation = 0;
    private final double width, height;

    public Block(double width, double height) {
        // set default texture ...
        this.width = width;
        this.height = height;
    }


    public void applyTexture(Texture texture) {
        this.texture = texture;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public void setRotation(double rotation) {
        this.rotation = rotation;
    }

    @Override
    public void update(long now) {

    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        // If texture is not applied - return
        if(texture == null)
            return;
        // If not on screen
        Affine affine = new Affine();
        affine.appendRotation(rotation, screenPos.getX(), screenPos.getY());
        gc.save();
        gc.setTransform(affine);
        gc.drawImage(texture, screenPos.getX() - texture.getWidth() / 2, screenPos.getY() - texture.getHeight() / 2);
        gc.restore();
    }
}
