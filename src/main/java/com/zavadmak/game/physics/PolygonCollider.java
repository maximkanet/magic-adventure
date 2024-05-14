package com.zavadmak.game.physics;

import com.zavadmak.game.utils.Vector;

import java.util.ArrayList;

public abstract class PolygonCollider implements Collider {
    abstract ArrayList<Vector> getTransformedVertices();
}
