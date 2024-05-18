package com.zavadmak.game.utils;

public class Matrix {
    public static double[] coordinates(double[][] basisVectors, double[] v) {
        if (basisVectors[0].length != v.length)
            throw new IndexOutOfBoundsException();
        double[] out = new double[basisVectors.length];
        int currentIndex = 0;
        for (double[] basisVector : basisVectors) {
            for (int j = 0; j < basisVector.length; j++) {
                out[currentIndex] += v[j] * basisVector[j];
            }
            currentIndex++;
        }
        return out;
    }
}
