# THE-FORGOTTEN-CRYPT

A modular, command-line text-based RPG and dungeon crawler written in Java. Explore interconnected chambers, solve environmental puzzles, battle guardians in turn-based combat, and persist your run to disk.

## Features
- **Turn-Based Combat:** Fight enemies with randomized damage variance, equippable weapons, consumable healing potions, and a flee mechanic.
- **Environmental Puzzles:** Combine items (`torch` + `flint`) to illuminate dark chambers and unlock sealed vaults with recovered keys.
- **Persistent Save System:** Full object-graph serialization (`save` / `load`) preserving player stats, inventory, unlocked doors, and defeated enemies.
- **Modular OOP Architecture:** Clean separation between domain models (`Player`, `Room`, `Enemy`, `Item`), world initialization (`WorldBuilder`), persistence (`SaveManager`), and the command loop (`GameEngine`).

## Quick Start

### Option 1: Compile & Run with `javac` (No Maven required)
```bash
mkdir -p out
javac -d out $(find src/main/java -name "*.java")
java -cp out com.forgottencrypt.Main
