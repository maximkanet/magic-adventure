package com.zavadmak.game;

public abstract class Event extends GameObject {
    private long createdAt;
    private boolean completed = false;

    public Event(String name, long createdAt) {
        super(name);
        this.createdAt = createdAt;
    }

    public boolean isCompleted() {
        return completed;
    }
    public void complete() {
        completed = true;
    }
}
