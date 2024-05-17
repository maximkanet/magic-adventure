package com.zavadmak.game.domain.enemy;

import com.zavadmak.game.Entity;

public abstract class Enemy extends Entity {
    protected long lastDamageAt = 0;

    public Enemy(String name) {
        super(name);
    }

    /**
     * Damage enemy by points
     *
     * @param now    The now time
     * @param points The damage points
     */
    public abstract void damage(long now, double points);
}
