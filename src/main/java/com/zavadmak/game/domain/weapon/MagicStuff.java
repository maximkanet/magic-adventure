package com.zavadmak.game.domain.weapon;

import com.zavadmak.game.domain.items.Item;
import com.zavadmak.game.graphics.ItemIcon;

public class MagicStuff extends Item {
    private long lastFireAt = 0;
    private long lastHitAt = 0;
    private long fireCoolDown = 1_000_000_000L;
    private long hitCoolDown = 1_000_000_000L;

    public MagicStuff() {
        super("magic_stuff");
        setIcon(new ItemIcon("assets/item/weapon/magic_stuff/living_stuff/living_stuff.png"));
    }

    /**
     * Fire
     *
     * @param now The now time in nanoseconds
     * @return TRUE if fire is available, FALSE otherwise
     */
    public boolean fire(long now) {
        if (now - lastFireAt > fireCoolDown) {
            lastFireAt = now;
            return true;
        }
        return false;
    }

    /**
     * Hit ground
     *
     * @param now The now time in nanoseconds
     * @return TRUE if hit is available, FALSE otherwise
     */
    public boolean hit(long now) {
        if (now - lastHitAt > hitCoolDown) {
            lastHitAt = now;
            return true;
        }
        return false;
    }

    public void setFireCoolDown(float seconds) {
        this.fireCoolDown = (long) (seconds * (float) 1_000_000_000);
    }

    public void setHitCoolDown(float seconds) {
        this.hitCoolDown = (long) (seconds * (float) 1_000_000_000);
    }

    public long getLastFireAt() {
        return lastFireAt;
    }

    public long getLastHitAt() {
        return lastHitAt;
    }
}
