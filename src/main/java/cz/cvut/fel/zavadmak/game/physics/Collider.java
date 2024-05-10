package cz.cvut.fel.zavadmak.game.physics;

import cz.cvut.fel.zavadmak.game.utils.Vector;

import java.util.ArrayList;

public interface Collider {
    ArrayList<Vector> getTransformedVertices();
    Vector getWorldPos();
}
