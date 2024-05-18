package com.zavadmak.game.graphics;

import javafx.scene.image.Image;

public class Texture extends Image implements Material {
    public Texture(String path) {
        super(path);
    }
    public Texture(String path, double width, double height) {
        super(path, width, height, true, true);
    }
    public String getPath() {
        return super.getUrl();
    }
    @Override
    public boolean isImage() {
        return true;
    }

    @Override
    public boolean isFigure() {
        return false;
    }
}
