package com.zavadmak.game.domain.inventory;

import com.zavadmak.game.domain.items.Item;

import java.util.HashMap;

public class Inventory {
    private final HashMap<String, Item> armourSet = new HashMap<>();
    private Item weapon = null;

    public Inventory() {
        armourSet.put("head", null);
        armourSet.put("cloak", null);
    }

    /**
     * Set armor on the specific part
     *
     * @param part The part name
     * @param i    The item
     */
    public void setArmour(String part, Item i) {
        if (armourSet.containsKey(part)) {
            armourSet.put(part, i);
        }
    }

    public void setHeadArmour(Item i) {
        armourSet.put("head", i);
    }

    public void setCloakArmour(Item i) {
        armourSet.put("cloak", i);
    }

    public void setWeapon(Item i) {
        weapon = i;
    }

    public Item get(String itemName) {
        Item weapon = getWeapon();
        Item armour = getArmour(itemName);
        if (weapon != null) return weapon;
        else return armour;
    }

    public Item getWeapon() {
        return weapon;
    }

    public Item getArmour(String name) {
        for (Item i : armourSet.values()) {
            if(i == null)
                continue;
            if (i.getName().equals(name))
                return i;
        }
        return null;
    }

    /**
     * Checks the specified item in the inventory
     *
     * @param itemName The name of the item
     * @return TRUE if item was found, FALSE otherwise
     */
    public boolean has(String itemName) {
        return hasArmour(itemName) || hasWeapon(itemName);
    }

    /**
     * Checks specified weapon in the inventory
     *
     * @param name The name of the weapon
     * @return TRUE if the current weapon has the specified name, FALSE otherwise
     */
    public boolean hasWeapon(String name) {
        return weapon != null && weapon.getName().equals(name);
    }

    /**
     * Checks specified armour name in the inventory
     *
     * @param name The specified name of the armour
     * @return TRUE if the inventory has the specified armour, FALSE otherwise
     */
    public boolean hasArmour(String name) {
        for (Item armour : armourSet.values()) {
            if(armour == null)
                continue;
            if (armour.getName().equals(name))
                return true;
        }
        return false;
    }
}
