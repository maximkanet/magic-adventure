package com.zavadmak.game.domain.environment;

import com.zavadmak.game.domain.Block;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.physics.BoxCollider;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

public class Wall extends Block {
    private final BoxCollider collider;
    public Wall(Double width, Double height) {
        super(width, height);
        collider = new BoxCollider(width, height);
    }

    public BoxCollider getCollider() {
        return collider;
    }

    @Override
    public void applyTexture(Texture texture) {
        super.applyTexture(texture);
    }

    @Override
    public void update(long now) {
        super.update(now);
        collider.getWorldPos().set(worldPos);
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        drawAxis(gc, screenPos);
        // Draw collider
        collider.drawCollider(gc, screenPos);
        super.draw(gc, screenPos);
    }
}
