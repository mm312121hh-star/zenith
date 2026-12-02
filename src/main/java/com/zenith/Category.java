package com.zenith;

public enum Category {
    MOVEMENT("Movement"),
    RENDER("Render"),
    PLAYER("Player"),
    COMBAT("Combat"),
    CLIENT("Client");

    public final String title;

    Category(String title) {
        this.title = title;
    }
}
