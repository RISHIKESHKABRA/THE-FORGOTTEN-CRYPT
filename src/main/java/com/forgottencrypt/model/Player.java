package com.forgottencrypt.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Player implements Serializable {
    private static final long serialVersionUID = 1L;

    private int hp = 100;
    private final int maxHp = 100;
    private final int baseAttack = 5;
    private Item equippedWeapon;
    private final List<Item> inventory = new ArrayList<>();

    public int getAttackPower() {
        return baseAttack + (equippedWeapon != null ? equippedWeapon.getStatValue() : 0);
    }

    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
    }

    public int heal(int amount) {
        int healed = Math.min(maxHp - hp, amount);
        hp += healed;
        return healed;
    }

    public boolean isAlive() {
        return hp > 0;
    }

    public void addItem(Item item) {
        inventory.add(item);
    }

    public void removeItem(Item item) {
        inventory.remove(item);
    }

    public Item findItem(String itemName) {
        for (Item item : inventory) {
            if (item.getName().equalsIgnoreCase(itemName)) {
                return item;
            }
        }
        return null;
    }

    public Item findConsumable() {
        for (Item item : inventory) {
            if (item.getType() == ItemType.CONSUMABLE) {
                return item;
            }
        }
        return null;
    }

    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public Item getEquippedWeapon() { return equippedWeapon; }
    public void setEquippedWeapon(Item equippedWeapon) { this.equippedWeapon = equippedWeapon; }
    public List<Item> getInventory() { return inventory; }
}
