package com.forgottencrypt.engine;

import com.forgottencrypt.model.*;

import java.io.IOException;
import java.util.Random;
import java.util.Scanner;

public class GameEngine {
    private Player player;
    private Room currentRoom;
    private Room previousRoom;
    private boolean torchLit;
    private boolean running;
    private final Random random;
    private final String saveFilePath;

    public GameEngine() {
        this(SaveManager.DEFAULT_SAVE_FILE, new Random());
    }

    public GameEngine(String saveFilePath, Random random) {
        this.saveFilePath = saveFilePath;
        this.random = random;
        this.player = new Player();
        this.currentRoom = WorldBuilder.buildDefaultWorld();
        this.torchLit = false;
        this.running = true;
    }

    public void start() {
        Scanner scanner = new Scanner(System.in);
        printWelcome();

        if (SaveManager.saveExists(saveFilePath)) {
            System.out.print("A saved game was found. Load it now? (yes/no): ");
            String choice = scanner.nextLine().trim().toLowerCase();
            if (choice.equals("yes") || choice.equals("y")) {
                loadGame();
            }
        }

        describeCurrentRoom();

        while (running) {
            printStatusBar();
            System.out.print("> ");
            String input = scanner.nextLine().trim().toLowerCase();
            if (!input.isEmpty()) {
                processCommand(input);
            }
        }
        scanner.close();
    }

    public void processCommand(String input) {
        String[] parts = input.trim().toLowerCase().split(" ", 2);
        String verb = parts[0];
        String noun = parts.length > 1 ? parts[1] : "";

        switch (verb) {
            case "go", "move" -> move(noun);
            case "look" -> describeCurrentRoom();
            case "take", "get" -> takeItem(noun);
            case "use" -> useItem(noun);
            case "equip" -> equipWeapon(noun);
            case "attack", "hit", "fight" -> attackEnemy();
            case "heal" -> useHealingPotion();
            case "flee", "run" -> fleeCombat();
            case "inventory", "inv" -> showInventory();
            case "save" -> saveGame();
            case "load" -> {
                if (loadGame()) describeCurrentRoom();
            }
            case "help" -> printHelp();
            case "quit", "exit" -> {
                System.out.println("Thanks for playing!");
                running = false;
            }
            default -> System.out.println("I don't understand '" + verb + "'. Type 'help' for commands.");
        }
    }

    public boolean isInCombat() {
        Enemy enemy = currentRoom.getEnemy();
        if (enemy == null || !enemy.isAlive()) return false;
        return !(currentRoom.getName().equals("Pitch-Black Chamber") && !torchLit);
    }

    private void move(String direction) {
        if (isInCombat()) {
            System.out.println("You are locked in combat with " + currentRoom.getEnemy().getName() + "! Defeat it or type 'flee'.");
            return;
        }
        if (direction.isEmpty()) {
            System.out.println("Go where? (north, south, east, west)");
            return;
        }
        Room nextRoom = currentRoom.getExit(direction);
        if (nextRoom == null) {
            System.out.println("You cannot go that way.");
            return;
        }
        if (currentRoom.getName().equals("Pitch-Black Chamber") && direction.equals("north") && !torchLit) {
            System.out.println("It's too dark to see where you're stepping!");
            return;
        }
        if (nextRoom.isLocked()) {
            System.out.println("The way to " + nextRoom.getName() + " is locked. You need a " + nextRoom.getRequiredKey() + ".");
            return;
        }

        previousRoom = currentRoom;
        currentRoom = nextRoom;
        describeCurrentRoom();
    }

    private void attackEnemy() {
        if (!isInCombat()) {
            System.out.println("There is nothing here to attack.");
            return;
        }
        Enemy enemy = currentRoom.getEnemy();
        int variance = random.nextInt(5) - 2;
        int totalDamage = Math.max(1, player.getAttackPower() + variance);

        enemy.takeDamage(totalDamage);
        String weaponName = player.getEquippedWeapon() != null ? player.getEquippedWeapon().getName() : "bare fists";
        System.out.println("You strike the " + enemy.getName() + " with your " + weaponName + " for " + totalDamage + " damage!");

        if (!enemy.isAlive()) {
            System.out.println("*** You defeated the " + enemy.getName() + "! ***");
            if (enemy.getLoot() != null) {
                currentRoom.addItem(enemy.getLoot());
                System.out.println("The " + enemy.getName() + " dropped: " + enemy.getLoot().getName() + ".");
            }
            return;
        }
        enemyTurn();
    }

    private void enemyTurn() {
        Enemy enemy = currentRoom.getEnemy();
        if (enemy == null || !enemy.isAlive()) return;

        int variance = random.nextInt(5) - 2;
        int damage = Math.max(1, enemy.getAttackDamage() + variance);
        player.takeDamage(damage);

        System.out.println("The " + enemy.getName() + " attacks you for " + damage + " damage! (" + enemy.getHp() + "/" + enemy.getMaxHp() + " HP left)");

        if (!player.isAlive()) {
            System.out.println("\n=== YOU HAVE DIED ===");
            System.out.println("The crypt claims another adventurer. Game Over.");
            running = false;
        }
    }

    private void fleeCombat() {
        if (!isInCombat()) {
            System.out.println("There is nothing to flee from.");
            return;
        }
        if (previousRoom == null) {
            System.out.println("There is nowhere to retreat to!");
            return;
        }
        if (random.nextInt(100) < 75) {
            System.out.println("You scramble backward and escape to the " + previousRoom.getName() + "!");
            currentRoom = previousRoom;
            describeCurrentRoom();
        } else {
            System.out.println("You stumble while trying to retreat!");
            enemyTurn();
        }
    }

    private void equipWeapon(String weaponName) {
        if (weaponName.isEmpty()) {
            System.out.println("Equip what?");
            return;
        }
        Item item = player.findItem(weaponName);
        if (item == null) {
            System.out.println("You don't have '" + weaponName + "' in your inventory.");
            return;
        }
        if (item.getType() != ItemType.WEAPON) {
            System.out.println("You cannot equip the " + item.getName() + " as a weapon.");
            return;
        }
        player.setEquippedWeapon(item);
        System.out.println("You equipped the " + item.getName() + " (+" + item.getStatValue() + " ATK).");
        if (isInCombat()) enemyTurn();
    }

    private void useHealingPotion() {
        Item potion = player.findConsumable();
        if (potion == null) {
            System.out.println("You don't have any healing items!");
            return;
        }
        if (player.getHp() >= player.getMaxHp()) {
            System.out.println("You are already at full health.");
            return;
        }
        player.removeItem(potion);
        int healed = player.heal(potion.getStatValue());
        System.out.println("You drink the " + potion.getName() + " and recover " + healed + " HP!");
        if (isInCombat()) enemyTurn();
    }

    private void takeItem(String itemName) {
        if (isInCombat()) {
            System.out.println("You can't loot items while " + currentRoom.getEnemy().getName() + " is attacking you!");
            return;
        }
        if (itemName.isEmpty()) {
            System.out.println("Take what?");
            return;
        }
        if (currentRoom.getName().equals("Pitch-Black Chamber") && !torchLit) {
            System.out.println("You grope around in the dark, finding nothing.");
            return;
        }
        Item item = currentRoom.removeItem(itemName);
        if (item != null) {
            player.addItem(item);
            System.out.println("You picked up the " + item.getName() + ".");

            if (item.getType() == ItemType.WEAPON && player.getEquippedWeapon() == null) {
                player.setEquippedWeapon(item);
                System.out.println("You automatically equipped the " + item.getName() + ".");
            }
            if (item.getName().equalsIgnoreCase("crown")) {
                System.out.println("\n*** CONGRATULATIONS! You claimed the Crown of Aethelgard and won the game! ***");
                running = false;
            }
        } else {
            System.out.println("There is no '" + itemName + "' here.");
        }
    }

    private void useItem(String itemName) {
        if (itemName.isEmpty()) {
            System.out.println("Use what?");
            return;
        }
        Item item = player.findItem(itemName);
        if (item == null) {
            System.out.println("You don't have a '" + itemName + "' in your inventory.");
            return;
        }
        if (item.getType() == ItemType.WEAPON) {
            equipWeapon(item.getName());
            return;
        }
        if (item.getType() == ItemType.CONSUMABLE) {
            useHealingPotion();
            return;
        }
        if (itemName.equals("flint") || itemName.equals("torch")) {
            if (player.findItem("torch") != null && player.findItem("flint") != null) {
                if (!torchLit) {
                    torchLit = true;
                    System.out.println("You strike the flint against the steel. The torch roars to life!");
                    if (currentRoom.getName().equals("Pitch-Black Chamber")) describeCurrentRoom();
                } else {
                    System.out.println("Your torch is already lit.");
                }
            } else {
                System.out.println("You need both a torch and flint to make a fire.");
            }
        } else if (itemName.equals("skeleton key")) {
            if (isInCombat()) {
                System.out.println("You can't unlock doors while in combat!");
                return;
            }
            Room vault = currentRoom.getExit("north");
            if (vault != null && vault.isLocked()) {
                vault.setLocked(false);
                System.out.println("You turn the skeleton key in the lock. With a heavy click, the door unlocks!");
            } else {
                System.out.println("There is nothing to unlock here.");
            }
        } else {
            System.out.println("You can't figure out how to use the " + itemName + " right now.");
        }
    }

    private void saveGame() {
        try {
            SaveManager.save(new SaveManager.GameState(player, currentRoom, previousRoom, torchLit), saveFilePath);
            System.out.println("Game saved successfully to '" + saveFilePath + "'.");
        } catch (IOException e) {
            System.out.println("Failed to save game: " + e.getMessage());
        }
    }

    private boolean loadGame() {
        if (!SaveManager.saveExists(saveFilePath)) {
            System.out.println("No save file found ('" + saveFilePath + "').");
            return false;
        }
        try {
            SaveManager.GameState state = SaveManager.load(saveFilePath);
            this.player = state.player;
            this.currentRoom = state.currentRoom;
            this.previousRoom = state.previousRoom;
            this.torchLit = state.torchLit;
            System.out.println("Save file loaded successfully!");
            return true;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Failed to load save file: " + e.getMessage());
            return false;
        }
    }

    private void describeCurrentRoom() {
        System.out.println("\n--- " + currentRoom.getName() + " ---");
        if (currentRoom.getName().equals("Pitch-Black Chamber") && !torchLit) {
            System.out.println(currentRoom.getDescription());
            System.out.println("You hear low, rasping breathing in the darkness...");
            System.out.println("Exits: west");
            return;
        } else if (currentRoom.getName().equals("Pitch-Black Chamber") && torchLit) {
            System.out.println("Your torch illuminates a narrow passage leading north to a heavy oak door.");
        } else {
            System.out.println(currentRoom.getDescription());
        }

        Enemy enemy = currentRoom.getEnemy();
        if (enemy != null && enemy.isAlive()) {
            System.out.println("!! ENEMY PRESENT: " + enemy.getName() + " (" + enemy.getHp() + "/" + enemy.getMaxHp() + " HP) - " + enemy.getDescription());
            System.out.println("   (Combat engaged! Use 'attack', 'equip [weapon]', 'heal', or 'flee')");
        }

        if (!currentRoom.getItems().isEmpty()) {
            System.out.print("You see: ");
            for (int i = 0; i < currentRoom.getItems().size(); i++) {
                System.out.print(currentRoom.getItems().get(i).getName() + (i < currentRoom.getItems().size() - 1 ? ", " : ""));
            }
            System.out.println();
        }
        System.out.println("Exits: " + String.join(", ", currentRoom.getExitDirections()));
    }

    private void showInventory() {
        if (player.getInventory().isEmpty()) {
            System.out.println("Your inventory is empty.");
        } else {
            System.out.println("Inventory:");
            for (Item item : player.getInventory()) {
                String equippedTag = (item == player.getEquippedWeapon()) ? " [EQUIPPED]" : "";
                System.out.println("- " + item.getName() + equippedTag + ": " + item.getDescription());
            }
        }
    }

    private void printStatusBar() {
        Item weapon = player.getEquippedWeapon();
        String weaponName = (weapon != null) ? weapon.getName() + " (+" + weapon.getStatValue() + " ATK)" : "Fists (+0 ATK)";
        System.out.println("\n[HP: " + player.getHp() + "/" + player.getMaxHp() + " | Weapon: " + weaponName + "]");
    }

    private void printWelcome() {
        System.out.println("=========================================");
        System.out.println("      WELCOME TO THE FORGOTTEN CRYPT     ");
        System.out.println("=========================================");
        System.out.println("Defeat the guardians, claim the Crown of Aethelgard, and survive!");
        System.out.println("Type 'help' for a list of commands (including 'save' and 'load').\n");
    }

    private void printHelp() {
        System.out.println("""
                Available commands:
                  go [direction] - Move north, south, east, or west
                  look           - Inspect the current room
                  take [item]    - Pick up an item
                  equip [weapon] - Equip a weapon from your inventory
                  attack         - Strike the enemy in the room
                  heal           - Drink a health potion
                  flee           - Attempt to escape back to the previous room
                  use [item]     - Use a key, torch, flint, or potion
                  inventory      - Check carried items
                  save           - Save your current progress
                  load           - Load saved progress
                  quit           - Exit the game""");
    }

    // Getters for unit testing
    public Player getPlayer() { return player; }
    public Room getCurrentRoom() { return currentRoom; }
    public boolean isRunning() { return running; }
}
