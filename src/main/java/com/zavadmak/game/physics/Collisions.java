package com.zavadmak.game.physics;

import com.zavadmak.game.utils.Range;
import com.zavadmak.game.utils.Vector;

import java.util.ArrayList;

public class Collisions {
    public static class CollisionInfo {
        public boolean isIntersect = false;
        public Vector normal = Vector.zero;
        public double depth = Double.MAX_VALUE;
    }

    public static CollisionInfo intersectPolygons(PolygonCollider a, PolygonCollider b) {
        ArrayList<Vector> verticesA = getVerticesWorldPosition(a.getWorldPos(), a.getTransformedVertices());
        ArrayList<Vector> verticesB = getVerticesWorldPosition(b.getWorldPos(), b.getTransformedVertices());

        CollisionInfo collisionInfo = new CollisionInfo();

        for (int i = 0; i < verticesA.size(); i++) {
            // Get normal of the edge
            Vector vA = verticesA.get(i);
            Vector vANext = verticesA.get((i + 1) % verticesA.size());

            Vector edge = vANext.minus(vA);
            Vector axis = new Vector(-edge.getY(), edge.getX()).normalized();

            Range rangeA = projectVertices(verticesA, axis);
            Range rangeB = projectVertices(verticesB, axis);

            if (rangeA.getMin() >= rangeB.getMax() || rangeB.getMin() >= rangeA.getMax()) {
                collisionInfo.isIntersect = false;
                return collisionInfo;
            }

            double axisDepth = Math.min(rangeB.getMax() - rangeA.getMin(), rangeA.getMax() - rangeB.getMin());

            if (axisDepth < collisionInfo.depth) {
                collisionInfo.depth = axisDepth;
                collisionInfo.normal = axis.normalized();
            }
        }

        for (int i = 0; i < verticesB.size(); i++) {
            // Get normal of the edge
            Vector vA = verticesB.get(i);
            Vector vANext = verticesB.get((i + 1) % verticesB.size());

            Vector edge = vANext.minus(vA);
            Vector axis = new Vector(-edge.getY(), edge.getX()).normalized();

            Range rangeA = projectVertices(verticesA, axis);
            Range rangeB = projectVertices(verticesB, axis);

            if (rangeA.getMin() >= rangeB.getMax() || rangeB.getMin() >= rangeA.getMax()) {
                collisionInfo.isIntersect = false;
                return collisionInfo;
            }

            double axisDepth = Math.min(rangeB.getMax() - rangeA.getMin(), rangeA.getMax() - rangeB.getMin());

            if (axisDepth < collisionInfo.depth) {
                collisionInfo.depth = axisDepth;
                collisionInfo.normal = axis.normalized();
            }
        }

        Vector centerA = a.getWorldPos();
        Vector centerB = b.getWorldPos();

        Vector direction = centerB.minus(centerA);

        if (Vector.dot(direction, collisionInfo.normal) < 0d) {
            collisionInfo.normal = new Vector(-collisionInfo.normal.getX(), -collisionInfo.normal.getY());
        }

        collisionInfo.isIntersect = true;

        return collisionInfo;
    }

    public static CollisionInfo intersectPolygonCircle(PolygonCollider polygon, CircleCollider circle) {
        ArrayList<Vector> polygonVertices = getVerticesWorldPosition(polygon.getWorldPos(), polygon.getTransformedVertices());
        CollisionInfo info = new CollisionInfo();
        info.normal = Vector.zero;
        info.depth = Double.MAX_VALUE;

        Vector axis = Vector.zero;
        double axisDepth = 0;

        for (int i = 0; i < polygonVertices.size(); i++) {
            Vector va = polygonVertices.get(i);
            Vector vb = polygonVertices.get((i + 1) % polygonVertices.size());

            Vector edge = vb.minus(va);
            axis = new Vector(-edge.getY(), edge.getX()).normalized();

            Range rangePoly = Collisions.projectVertices(polygonVertices, axis);
            Range rangeCircle = Collisions.projectCircle(circle.getWorldPos(), circle.getRadius(), axis);

            if (rangePoly.getMin() >= rangeCircle.getMax() || rangeCircle.getMin() >= rangePoly.getMax()) {
                info.isIntersect = false;
                return info;
            }

            axisDepth = Math.min(rangeCircle.getMax() - rangePoly.getMin(),
                    rangePoly.getMax() - rangeCircle.getMin());

            if (axisDepth < info.depth) {
                info.depth = axisDepth;
                info.normal = axis;
            }
        }

        Vector cp = findClosestPointOnPolygon(circle.getWorldPos(), polygonVertices);

        axis = cp.minus(circle.getWorldPos()).normalized();

        Range rangePoly = projectVertices(polygonVertices, axis);
        Range rangeCircle = projectCircle(circle.getWorldPos(), circle.getRadius(), axis);

        if (rangePoly.getMin() >= rangeCircle.getMax() || rangeCircle.getMin() >= rangePoly.getMax()) {
            info.isIntersect = false;
            return info;
        }

        axisDepth = Math.min(rangeCircle.getMax() - rangePoly.getMin(), rangePoly.getMax() - rangeCircle.getMin());

        if (axisDepth < info.depth) {
            info.depth = axisDepth;
            info.normal = axis;
        }

        Vector direction = polygon.getWorldPos().minus(circle.getWorldPos());

        if (Vector.dot(direction, info.normal) < 0) {
            info.normal.set(info.normal.inverted());
        }

        info.isIntersect = true;
        return info;
    }

    public static CollisionInfo intersectCircles(CircleCollider a, CircleCollider b) {
        CollisionInfo info = new CollisionInfo();
        info.normal = Vector.zero;
        info.depth = 0;

        double distance = Vector.distance(a.getWorldPos(), b.getWorldPos());
        double radii = a.getRadius() + b.getRadius();

        if (distance >= radii) {
            info.isIntersect = false;
            return info;
        }

        info.normal = b.getWorldPos().minus(a.getWorldPos()).normalized();
        info.depth = radii - distance;

        info.isIntersect = true;
        return info;
    }

    public static ArrayList<Vector> getVerticesWorldPosition(Vector colliderWorldPos, ArrayList<Vector> vertices) {
        ArrayList<Vector> out = new ArrayList<>();
        for (Vector v : vertices) {
            out.add(v.plus(colliderWorldPos));
        }
        return out;
    }

    private static Vector findClosestPointOnPolygon(Vector circleWorldPos, ArrayList<Vector> vertices) {
        Vector result = new Vector();
        double minDistance = Double.POSITIVE_INFINITY;

        for (Vector v : vertices) {
            double distance = Vector.distance(v, circleWorldPos);

            if (distance < minDistance) {
                minDistance = distance;
                result = v;
            }
        }

        return result;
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

    private static Range projectCircle(Vector worldPos, double radius, Vector axis) {
        Vector direction = axis.normalized();
        Vector directionAndRadius = Vector.multiply(direction, radius);

        Vector p1 = worldPos.plus(directionAndRadius);
        Vector p2 = worldPos.minus(directionAndRadius);

        double min = Vector.dot(p1, axis);
        double max = Vector.dot(p2, axis);

        if (min > max) {
            return new Range(max, min);
        }

        return new Range(min, max);
    }
}
