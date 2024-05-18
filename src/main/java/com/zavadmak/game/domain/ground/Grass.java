package com.zavadmak.game.domain.ground;

import com.zavadmak.game.domain.Block;
import com.zavadmak.game.graphics.Texture;

public class Grass extends Block {
    public Grass() {
        this(256, 256);
    }
    public Grass(double width, double height) {
        super("grass", width, height);
        texture = new Texture("assets/environment/floor/grass.png", width, height);
    }
}
