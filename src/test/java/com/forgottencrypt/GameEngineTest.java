package com.forgottencrypt;

import com.forgottencrypt.engine.GameEngine;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameEngineTest {

    @TempDir
    Path tempDir;

    @Test
    void testItemPickupAndAutoEquip() {
        String savePath = tempDir.resolve("test_save.dat").toString();
        GameEngine engine = new GameEngine(savePath, new Random(42));

        engine.processCommand("take rusty dagger");
        assertNotNull(engine.getPlayer().getEquippedWeapon());
        assertEquals("rusty dagger", engine.getPlayer().getEquippedWeapon().getName());
        assertEquals(13, engine.getPlayer().getAttackPower());
    }

    @Test
    void testCombatAndSaveLoadPersistence() {
        String savePath = tempDir.resolve("test_save.dat").toString();
        GameEngine engine = new GameEngine(savePath, new Random(42));

        engine.processCommand("take rusty dagger");
        engine.processCommand("go north"); // Engages Crypt Skeleton (35 HP)

        assertTrue(engine.isInCombat());
        engine.processCommand("attack");
        engine.processCommand("attack");
        engine.processCommand("attack"); // Defeats skeleton

        assertFalse(engine.isInCombat());
        int hpAfterFight = engine.getPlayer().getHp();
        assertTrue(hpAfterFight < 100);

        // Save state and reload into a fresh engine instance
        engine.processCommand("save");
        GameEngine reloadedEngine = new GameEngine(savePath, new Random(42));
        reloadedEngine.processCommand("load");

        assertEquals(hpAfterFight, reloadedEngine.getPlayer().getHp());
        assertEquals("Hall of Echoes", reloadedEngine.getCurrentRoom().getName());
        assertFalse(reloadedEngine.isInCombat());
    }
}
