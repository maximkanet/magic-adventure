package com.zavadmak.game.physics;

import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

import java.util.ArrayList;

public interface Collider {
    Vector getWorldPos();

    void drawCollider(GraphicsContext gc, Vector screenPos);
}
