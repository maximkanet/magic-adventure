package com.zavadmak.game.domain.enemy;

import com.zavadmak.game.Entity;
import com.zavadmak.game.domain.spawners.Spawner;

public abstract class Enemy extends Entity {
    protected long lastDamageAt = 0;
    protected Spawner parentSpawner = null;

    public Enemy(String name, Spawner spawnerRef) {
        super(name);
        parentSpawner = spawnerRef;
    }

    public Enemy(String name) {
        this(name, null);
    }

    /**
     * Checks is enemy spawned by spawner
     * @return TRUE if enemy spawned by spawner, FALSE otherwise
     */
    public boolean spawnedBySpawner() {
        return parentSpawner != null;
    }

    public Spawner getParentSpawner() {
        return parentSpawner;
    }

    /**
     * Damage enemy by points
     *
     * @param now    The now time
     * @param points The damage points
     */
    public abstract void damage(long now, double points);
}
