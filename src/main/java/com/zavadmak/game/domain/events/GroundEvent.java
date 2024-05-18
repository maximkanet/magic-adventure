package com.zavadmak.game.domain.events;

import com.zavadmak.game.Event;
import com.zavadmak.game.utils.Vector;
import javafx.scene.canvas.GraphicsContext;

public abstract class GroundEvent extends Event {
    public GroundEvent(String name, long createdAt) {
        super(name, createdAt);
    }
    public GroundEvent(long createdAt) {
        super("ground_event", createdAt);
    }
}
