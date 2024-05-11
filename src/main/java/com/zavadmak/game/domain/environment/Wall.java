package com.zavadmak.game.domain.environment;

import com.zavadmak.game.domain.Block;
import com.zavadmak.game.physics.BoxCollider;

public class Wall extends Block {
    private final BoxCollider collider;
    public Wall(double width, double height) {
        super(width, height);
        collider = new BoxCollider(width, height);
    }

    public BoxCollider getCollider() {
        return collider;
    }
}
