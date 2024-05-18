package com.zavadmak.game.utils;

import java.util.ArrayList;
import java.util.logging.Logger;

public class BezierCurve {
    private static final Logger LOGGER = Logger.getLogger(BezierCurve.class.getName());
    private final ArrayList<Vector> points = new ArrayList<>();

    public BezierCurve(ArrayList<Vector> points) {
        this.points.addAll(points);
    }

    public Vector getPoint(double t) {
        if (this.points.isEmpty()) {
            LOGGER.severe("Cannot get point since the Bezier curve has no control point.");
            return new Vector();
        }

        t = Math.max(0, Math.min(t, 1));

        final int n = this.points.size() - 1;
        Vector res = new Vector();
        for (int i = 0; i <= n; i++) {
            int binomial = binomialCoefficient(n, i);
            double term = Math.pow(1 - t, n - i) * Math.pow(t, i);
            res.add(binomial * term * this.points.get(i).getX(),
                    binomial * term * this.points.get(i).getY());
        }

        return res;
    }

    /**
     * Get binomial coefficient
     *
     * @return Returns -1 if n < k, number otherwise
     */
    private int binomialCoefficient(int n, int k) {
        if (k > n) {
            LOGGER.severe("n must be greater or equal to k.");
            return -1;
        }

        if (k == 0 || k == n) {
            return 1;
        }

        return binomialCoefficient(n - 1, k - 1) + binomialCoefficient(n - 1, k);
    }
}
