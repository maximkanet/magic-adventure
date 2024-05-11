package com.zavadmak.game.physics;

import com.zavadmak.game.utils.Vector;

import java.util.ArrayList;

public interface Collider {
    ArrayList<Vector> getTransformedVertices();
    Vector getWorldPos();
}
