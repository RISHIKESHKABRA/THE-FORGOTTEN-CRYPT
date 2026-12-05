package com.forgottencrypt.engine;

import com.forgottencrypt.model.*;

public class WorldBuilder {

    public static Room buildDefaultWorld() {
        Room entrance = new Room("Crypt Entrance",
                "Cold air drafts from a stone staircase behind you. Heavy cobwebs line the walls.");
        Room hall = new Room("Hall of Echoes",
                "A vast chamber with crumbling pillars. Shadows dance along the damp stone.");
        Room armory = new Room("Abandoned Armory",
                "Shattered shields and rusted weapons litter the floor. Weapon racks line the walls.");
        Room darkChamber = new Room("Pitch-Black Chamber",
                "It is completely dark. You cannot see a thing without a light source.");
        Room treasureVault = new Room("Sanctum Vault",
                "Golden braziers ignite as you enter! At the center sits the Crown of Aethelgard.");

        treasureVault.setLocked(true);
        treasureVault.setRequiredKey("skeleton key");

        entrance.setExit("north", hall);
        hall.setExit("south", entrance);
        hall.setExit("west", armory);
        hall.setExit("east", darkChamber);
        armory.setExit("east", hall);
        darkChamber.setExit("west", hall);
        darkChamber.setExit("north", treasureVault);
        treasureVault.setExit("south", darkChamber);

        entrance.addItem(new Item("torch", "An unlit wooden torch soaked in pitch."));
        entrance.addItem(new Item("rusty dagger", "A chipped blade (+8 ATK).", ItemType.WEAPON, 8));

        armory.addItem(new Item("flint", "A piece of flint and steel for striking sparks."));
        armory.addItem(new Item("iron broadsword", "A heavy, well-balanced steel blade (+18 ATK).", ItemType.WEAPON, 18));
        armory.addItem(new Item("health potion", "A crimson vial that restores 40 HP.", ItemType.CONSUMABLE, 40));

        treasureVault.addItem(new Item("crown", "The legendary Crown of Aethelgard."));

        hall.setEnemy(new Enemy(
                "Crypt Skeleton",
                "A rattling warrior clad in corroded mail.",
                35,
                10,
                new Item("health potion", "A crimson vial that restores 40 HP.", ItemType.CONSUMABLE, 40)
        ));

        darkChamber.setEnemy(new Enemy(
                "Shadow Wraith",
                "A floating specter clutching a bone key.",
                55,
                16,
                new Item("skeleton key", "An ancient bone-carved key.")
        ));

        return entrance;
    }
}
