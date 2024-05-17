package com.zavadmak.game.domain.inventory;

import com.zavadmak.game.domain.items.Item;

import java.util.HashMap;

public class PlayerInventory extends Inventory {
    private final HashMap<String, Item> keyParts = new HashMap<>();

    public PlayerInventory() {
        keyParts.put("left", null);
        keyParts.put("right", null);
    }

    public Item getKeyPart(String side) {
        if (keyParts.containsKey(side)){
            return keyParts.get(side);
        }
        return null;
    }

    /**
     * Set key part by side
     * @param side The key side
     * @param i The key part
     */
    public void setKeyPart(String side, Item i) {
        if (keyParts.containsKey(side)){
            keyParts.put(side, i);
        }
    }

    public void setLeftSide(Item i) {
        keyParts.put("left", i);
    }

    public void setRightSide(Item i) {
        keyParts.put("right", i);
    }

    /**
     * Checks the specified item in the inventory
     *
     * @param itemName The name of the item
     * @return TRUE if item was found, FALSE otherwise
     */
    public boolean has(String itemName) {
        return super.has(itemName) || hasKeyPart(itemName);
    }

    /**
     * Checks the specified key part in the inventory
     *
     * @param side The name of the key part
     * @return TRUE if the inventory has the specified key part, FALSE otherwise
     */
    public boolean hasKeyPart(String side) {
        if (keyParts.containsKey(side)) {
            return keyParts.get(side) != null;
        }
        return false;
    }
}
