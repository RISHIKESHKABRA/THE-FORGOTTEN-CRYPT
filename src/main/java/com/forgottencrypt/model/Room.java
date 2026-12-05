package com.forgottencrypt.model;

import java.io.Serializable;
import java.util.*;

public class Room implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String description;
    private final Map<String, Room> exits = new HashMap<>();
    private final List<Item> items = new ArrayList<>();
    private Enemy enemy;
    private boolean locked = false;
    private String requiredKey;

    public Room(String name, String description) {
        this.name = name;
        this.description = description;
    }

    public void setExit(String direction, Room neighbor) {
        exits.put(direction.toLowerCase(), neighbor);
    }

    public Room getExit(String direction) {
        return exits.get(direction.toLowerCase());
    }

    public Set<String> getExitDirections() {
        return exits.keySet();
    }

    public void addItem(Item item) {
        items.add(item);
    }

    public Item removeItem(String itemName) {
        for (Iterator<Item> it = items.iterator(); it.hasNext(); ) {
            Item item = it.next();
            if (item.getName().equalsIgnoreCase(itemName)) {
                it.remove();
                return item;
            }
        }
        return null;
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public List<Item> getItems() { return items; }
    public Enemy getEnemy() { return enemy; }
    public void setEnemy(Enemy enemy) { this.enemy = enemy; }
    public boolean isLocked() { return locked; }
    public void setLocked(boolean locked) { this.locked = locked; }
    public String getRequiredKey() { return requiredKey; }
    public void setRequiredKey(String requiredKey) { this.requiredKey = requiredKey; }
}
