package cz.cvut.fel.zavadmak.game.graphics;

import cz.cvut.fel.zavadmak.game.graphics.Material;

public class Figure implements Material {
    public enum Type {
        RECTANGLE,
        ROUND_RECTANGLE,
        OVAL,
        ARC
    }

    private Type type;
    private String fillHex;

    public String getFillHex() {
        return fillHex;
    }

    public Type getType() {
        return type;
    }

    @Override
    public boolean isImage() {
        return false;
    }

    @Override
    public boolean isFigure() {
        return true;
    }

    @Override
    public double getWidth() {
        return 0;
    }

    @Override
    public double getHeight() {
        return 0;
    }
}
