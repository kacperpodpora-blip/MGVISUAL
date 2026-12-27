package pl.mg.visuals;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("mgvisual.json");
    private static Config instance = new Config();

    public boolean hudVisible = true;
    public ColorMode mode = ColorMode.GRADIENT;
    public float[] color1 = {0.75f, 0.60f, 1.00f}; // HSB
    public float[] color2 = {0.52f, 0.70f, 1.00f};
    public float speed = 0.3f;
    public float bgAlpha = 0.55f;
    public int radius = 4;
    public boolean textShadow = true;
    public boolean accentBar = true;
    public Map<String, Module> modules = new HashMap<>();

    public static class Module {
        public boolean enabled;
        public float x, y;          // 0..1, ulamek wolnego miejsca na ekranie
        public float scale = 1f;
        public boolean background = true;
        public boolean ownColor = false;
        public float[] color = {0f, 0f, 1f};
    }

    public static Config get() { return instance; }

    public Module module(HudElement e) {
        return modules.computeIfAbsent(e.id, id -> {
            Module m = new Module();
            m.enabled = e.defaultEnabled;
            m.x = e.defaultX;
            m.y = e.defaultY;
            return m;
        });
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                Config c = GSON.fromJson(Files.readString(FILE), Config.class);
                if (c != null) instance = c;
                if (instance.mode == null) instance.mode = ColorMode.GRADIENT;
            }
        } catch (Exception e) {
            System.err.println("[MGVisual] Nie mozna wczytac configu: " + e);
        }
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(instance));
        } catch (Exception e) {
            System.err.println("[MGVisual] Nie mozna zapisac configu: " + e);
        }
    }

    public static void reset() {
        instance = new Config();
        save();
    }
}
