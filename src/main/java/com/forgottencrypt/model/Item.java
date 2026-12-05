package com.forgottencrypt.model;

import java.io.Serializable;

public class Item implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String description;
    private final ItemType type;
    private final int statValue;

    public Item(String name, String description) {
        this(name, description, ItemType.GENERAL, 0);
    }

    public Item(String name, String description, ItemType type, int statValue) {
        this.name = name;
        this.description = description;
        this.type = type;
        this.statValue = statValue;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public ItemType getType() { return type; }
    public int getStatValue() { return statValue; }
}
