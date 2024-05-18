package com.zavadmak.game.world;

public class WorldMeta {
    public String id;
    public String name;
    public String icon;

    public WorldMeta(String id, String name, String icon) {
        this.id = id;
        this.name = name;
        this.icon = icon;
    }

    public WorldMeta(String id, String name) {
        this(id, name, "");
    }

    public WorldMeta(String id) {
        this(id, "", "");
    }

    public WorldMeta() {
        this("");
    }
}
