package cz.cvut.fel.zavadmak.game.physics;

import cz.cvut.fel.zavadmak.game.utils.Range;
import cz.cvut.fel.zavadmak.game.utils.Vector;

import java.util.ArrayList;

public class Collisions {
    public static boolean isCollisionDetected(Collider a, Collider b) {
        return intersectPolygons(a, b) && intersectPolygons(b, a);
    }

    public static boolean intersectPolygons(Collider a, Collider b) {
        ArrayList<Vector> verticesA = getVerticesWorldPosition(a.getWorldPos(), a.getTransformedVertices());
        ArrayList<Vector> verticesB = getVerticesWorldPosition(b.getWorldPos(), b.getTransformedVertices());

        for (int i = 0; i < verticesA.size(); i++) {
            // Get normal of the edge
            Vector vA = verticesA.get(i);
            Vector vANext = verticesA.get(i == verticesA.size() - 1 ? 0 : i + 1);

            Vector edge = vANext.minus(vA);
            Vector axis = new Vector(-edge.getY(), edge.getX());

            Range rangeA = projectVertices(verticesA, axis);
            Range rangeB = projectVertices(verticesB, axis);

            if (rangeA.getMin() >= rangeB.getMax() || rangeB.getMin() >= rangeA.getMax()) {
                return false;
            }
        }
        return true;
    }

    public static ArrayList<Vector> getVerticesWorldPosition(Vector colliderWorldPos, ArrayList<Vector> vertices) {
        ArrayList<Vector> out = new ArrayList<>();
        for (Vector v: vertices) {
            out.add(v.plus(colliderWorldPos));
        }
        return out;
    }

    private static Range projectVertices(ArrayList<Vector> vertices, Vector axis) {
        double min = Double.POSITIVE_INFINITY;
        double max = Double.NEGATIVE_INFINITY;

        for (Vector v : vertices) {
            double proj = Vector.dot(v, axis);
            if (proj < min) min = proj;
            if (proj > max) max = proj;
        }
        return new Range(min, max);
    }
}
