package com.zavadmak.game.utils;

public class Vector {
    private double x;
    private double y;
    public final double kEpsilon = 0.00001d;
    public static Vector zero = new Vector();

    public Vector() {
        this(0, 0);
    }

    public Vector(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public void set(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void set(Vector v) {
        set(v.getX(), v.getY());
    }

    public void add(Vector other) {
        add(other.x, other.y);
    }

    public void add(double dx, double dy) {
        x += dx;
        y += dy;
    }

    public void multiply(double m) {
        this.x *= m;
        this.y *= m;
    }

    public Vector inverted() {
        return new Vector(-x, -y);
    }

    public void normalize() {
        this.set(this.normalized());
    }

    public Vector minus(Vector v) {
        return minus(v.getX(), v.getY());
    }

    public Vector minus(double x, double y) {
        return new Vector(this.x - x, this.y - y);
    }

    public Vector plus(double x, double y) {
        return new Vector(this.x + x, this.y + y);
    }

    public Vector plus(Vector v) {
        return plus(v.getX(), v.getY());
    }

    public static Vector multiply(Vector v, double m) {
        return new Vector(v.getX() * m, v.getY() * m);
    }

    public static double sqrMagnitude(Vector vector) {
        return Math.sqrt(magnitude(vector));
    }

    public static double magnitude(Vector vector) {
        return vector.x * vector.x + vector.y * vector.y;
    }

    public Vector normalized() {
        double mag = Vector.sqrMagnitude(this);
        if (mag > kEpsilon) {
            // normalized vector
            return new Vector(this.x / mag, this.y / mag);
        } else {
            // zero vector
            return new Vector(0, 0);
        }
    }

    public static double length(Vector v) {
        return Math.sqrt(v.x * v.x + v.y * v.y);
    }

    public static double distance(Vector vA, Vector vB) {
        return length(vA.minus(vB));
    }

    public static double dot(Vector a, Vector b) {
        return a.x * b.x + a.y * b.y;
    }

    public static double cross(Vector a, Vector b) {
        return a.x * b.y - a.y * b.x;
    }

    public static double clamp(double value, double min, double max) {
        if (min == max) {
            return min;
        }

        if (min > max) {
            throw new IllegalArgumentException("min is greater than the max.");
        }

        if (value < min) {
            return min;
        }

        if (value > max) {
            return max;
        }

        return value;
    }

    public static int clamp(int value, int min, int max) {
        if (min == max) {
            return min;
        }

        if (min > max) {
            throw new IllegalArgumentException("min is greater than the max.");
        }

        if (value < min) {
            return min;
        }

        if (value > max) {
            return max;
        }

        return value;
    }

    public static Vector smoothDamp(Vector current, Vector target, Vector currentVelocity, double smoothTime, double maxSpeed, long deltaTime) {
        double output_x = 0D;
        double output_y = 0D;

        // Based on Game Programming Gems 4 Chapter 1.10

        smoothTime = Math.max(0.0001D, smoothTime);
        double omega = 2D / smoothTime;

        double x = omega * deltaTime;
        double exp = 1D / (1D + x + 0.48D * x * x + 0.235D * x * x * x);

        double change_x = current.x - target.x;
        double change_y = current.y - target.y;
        Vector originalTo = target;

        // Clamp maximum speed
        double maxChange = maxSpeed * smoothTime;

        double maxChangeSq = maxChange * maxChange;
        double sqrmag = change_x * change_x + change_y * change_y;
        if (sqrmag > maxChangeSq) {
            double mag = Math.sqrt(sqrmag);
            change_x = change_x / mag * maxChange;
            change_y = change_y / mag * maxChange;
        }

        target.x = current.x - change_x;
        target.y = current.y - change_y;

        double temp_x = (currentVelocity.x + omega * change_x) * deltaTime;
        double temp_y = (currentVelocity.y + omega * change_y) * deltaTime;

        currentVelocity.x = (currentVelocity.x - omega * temp_x) * exp;
        currentVelocity.y = (currentVelocity.y - omega * temp_y) * exp;

        output_x = target.x + (change_x + temp_x) * exp;
        output_y = target.y + (change_y + temp_y) * exp;

        // Prevent overshooting
        double origMinusCurrent_x = originalTo.x - current.x;
        double origMinusCurrent_y = originalTo.y - current.y;
        double outMinusOrig_x = output_x - originalTo.x;
        double outMinusOrig_y = output_y - originalTo.y;

        if (origMinusCurrent_x * outMinusOrig_x + origMinusCurrent_y * outMinusOrig_y > 0) {
            output_x = originalTo.x;
            output_y = originalTo.y;

            currentVelocity.x = (output_x - originalTo.x) / deltaTime;
            currentVelocity.y = (output_y - originalTo.y) / deltaTime;
        }

        return new Vector(output_x, output_y);
    }

    public Vector copy() {
        return new Vector(x, y);
    }

    @Override
    public String toString() {
        return "Vector{" +
                "x=" + x +
                ", y=" + y +
                '}';
    }
}
