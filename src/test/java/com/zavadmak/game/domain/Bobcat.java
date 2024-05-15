package com.zavadmak.game.domain;

public class Bobcat {
    private final String name;

    public Bobcat(String name) {
        this.name = name;
    }

    public Bobcat() {
        this("bobcat");
    }

    public void move() {
        accelerate();
    }

    private void accelerate() {

    }

    public String getName() {
        return name;
    }
}
