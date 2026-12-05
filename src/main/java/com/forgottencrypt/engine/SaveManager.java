package com.forgottencrypt.engine;

import com.forgottencrypt.model.Player;
import com.forgottencrypt.model.Room;

import java.io.*;

public class SaveManager {
    public static final String DEFAULT_SAVE_FILE = "savegame.dat";

    public static class GameState implements Serializable {
        private static final long serialVersionUID = 1L;
        public final Player player;
        public final Room currentRoom;
        public final Room previousRoom;
        public final boolean torchLit;

        public GameState(Player player, Room currentRoom, Room previousRoom, boolean torchLit) {
            this.player = player;
            this.currentRoom = currentRoom;
            this.previousRoom = previousRoom;
            this.torchLit = torchLit;
        }
    }

    public static void save(GameState state, String filePath) throws IOException {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(filePath))) {
            out.writeObject(state);
        }
    }

    public static GameState load(String filePath) throws IOException, ClassNotFoundException {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(filePath))) {
            return (GameState) in.readObject();
        }
    }

    public static boolean saveExists(String filePath) {
        return new File(filePath).exists();
    }
}
