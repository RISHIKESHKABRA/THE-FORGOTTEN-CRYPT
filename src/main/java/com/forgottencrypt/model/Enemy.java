package com.forgottencrypt.model;

import java.io.Serializable;

public class Enemy implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String name;
    private final String description;
    private int hp;
    private final int maxHp;
    private final int attackDamage;
    private final Item loot;

    public Enemy(String name, String description, int hp, int attackDamage, Item loot) {
        this.name = name;
        this.description = description;
        this.hp = hp;
        this.maxHp = hp;
        this.attackDamage = attackDamage;
        this.loot = loot;
    }

    public boolean isAlive() { return hp > 0; }

    public void takeDamage(int amount) {
        this.hp = Math.max(0, this.hp - amount);
    }

    public String getName() { return name; }
    public String getDescription() { return description; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public int getAttackDamage() { return attackDamage; }
    public Item getLoot() { return loot; }
}
