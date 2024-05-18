package com.zavadmak.game.domain.environment;

import com.zavadmak.game.domain.Block;
import com.zavadmak.game.graphics.Texture;

public class Cat extends Block {

    private static final double width = 64, height = 64;

    public Cat() {
        super("cat", width, height);
        texture = new Texture("assets/environment/decor/cat.png", width, height);
    }
}
