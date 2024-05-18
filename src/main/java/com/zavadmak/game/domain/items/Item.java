package com.zavadmak.game.domain.items;

import com.zavadmak.game.GameObject;
import com.zavadmak.game.graphics.ItemIcon;

public class Item {
    private GameObject gameObjectRef;
    private final String name;
    private ItemIcon icon;

    public Item(String name) {
        this(name, null, null);
    }

    public Item(String name, GameObject gameObjectRef) {
        this(name, gameObjectRef, null);
    }

    public Item(String name, GameObject gameObjectRef, ItemIcon icon) {
        this.name = name;
        this.gameObjectRef = gameObjectRef;
        this.icon = icon;
    }

    public void setIcon(ItemIcon icon) {
        this.icon = icon;
    }

    public ItemIcon getIcon() {
        return icon;
    }

    public GameObject getGameObjectRef() {
        return gameObjectRef;
    }

    public void setGameObjectRef(GameObject gameObjectRef) {
        this.gameObjectRef = gameObjectRef;
    }

    public String getName() {
        return name;
    }
}
