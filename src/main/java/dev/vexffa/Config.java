package dev.vexffa;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;

public class Config {
    public static class Module {
        public boolean on = true;
        public int x, y;
        public float scale = 1f;
        Module() {}
        Module(int x, int y) { this.x = x; this.y = y; }
    }

    public int theme = 0;
    public boolean background = true;
    public boolean toggleSprint = false;
    public LinkedHashMap<String, Module> modules = new LinkedHashMap<>();

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("vexffa.json");

    public static Config load() {
        Config c = null;
        try {
            if (Files.exists(FILE)) c = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (Exception e) {
            System.err.println("[VexFFA] Bad config, using defaults: " + e);
        }
        if (c == null) c = new Config();
        c.modules.putIfAbsent("FPS", new Module(5, 5));
        c.modules.putIfAbsent("CPS", new Module(5, 22));
        c.modules.putIfAbsent("Ping", new Module(5, 39));
        c.modules.putIfAbsent("Coords", new Module(5, 56));
        c.modules.putIfAbsent("Keystrokes", new Module(5, 75));
        c.modules.putIfAbsent("Armor", new Module(5, 150));
        c.modules.putIfAbsent("Potions", new Module(120, 5));
        return c;
    }

    public void save() {
        try { Files.writeString(FILE, GSON.toJson(this)); }
        catch (Exception e) { System.err.println("[VexFFA] Save failed: " + e); }
    }
}
