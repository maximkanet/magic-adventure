package com.zavadmak.game.domain.environment;

import com.zavadmak.game.Debug;
import com.zavadmak.game.domain.Block;
import com.zavadmak.game.domain.Player;
import com.zavadmak.game.graphics.Texture;
import com.zavadmak.game.physics.BoxCollider;
import com.zavadmak.game.physics.Collisions;
import com.zavadmak.game.utils.Vector;
import com.zavadmak.game.world.World;
import javafx.scene.canvas.GraphicsContext;

public class Shop extends Block {
    private boolean playerUnder = false;
    private final BoxCollider collider;

    public Shop() {
        this(256, 256);
    }

    public Shop(double width, double height) {
        super("shop", width, height);
        texture = new Texture("assets/environment/decor/market.png", width, height);
        collider = new BoxCollider(width - width / 5, height - height / 4);
    }

    @Override
    public void update(long now) {
        collider.getWorldPos().set(worldPos);
        Player player = World.getInstance().getPlayer();
        Collisions.CollisionInfo info = Collisions.intersectPolygons(collider, player.getCollider());
        playerUnder = info.isIntersect;
    }

    @Override
    public void draw(GraphicsContext gc, Vector screenPos) {
        gc.save();
        if (playerUnder) {
            gc.setGlobalAlpha(0.25);
        }
        super.draw(gc, screenPos);
        gc.restore();
        if (Debug.isDebug) {
            collider.drawCollider(gc, screenPos);
            drawAxis(gc, screenPos);
        }
    }
}
