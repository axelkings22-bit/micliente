package com.micliente;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("micliente.json");

    public static int crosshairStyle = 0;
    public static int crosshairColor = 0;

    private static class Entry {
        boolean enabled;
        int x, y;
        float scale;
    }

    private static class Data {
        Map<String, Entry> modules = new HashMap<>();
        int crosshairStyle, crosshairColor;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            Data data = GSON.fromJson(Files.readString(FILE), Data.class);
            if (data == null) return;
            for (Module m : Module.values()) {
                Entry e = data.modules.get(m.name());
                if (e == null) continue;
                m.enabled = e.enabled;
                m.x = e.x;
                m.y = e.y;
                m.scale = Math.max(0.5f, Math.min(3f, e.scale));
            }
            crosshairStyle = Math.floorMod(data.crosshairStyle, 3);
            crosshairColor = Math.floorMod(data.crosshairColor, Hud.COLORS.length);
        } catch (IOException | RuntimeException ex) {
            System.err.println("[Mi Cliente] No se pudo leer la config: " + ex.getMessage());
        }
    }

    public static void save() {
        Data data = new Data();
        for (Module m : Module.values()) {
            Entry e = new Entry();
            e.enabled = m.enabled;
            e.x = m.x;
            e.y = m.y;
            e.scale = m.scale;
            data.modules.put(m.name(), e);
        }
        data.crosshairStyle = crosshairStyle;
        data.crosshairColor = crosshairColor;
        try {
            Files.writeString(FILE, GSON.toJson(data));
        } catch (IOException ex) {
            System.err.println("[Mi Cliente] No se pudo guardar la config: " + ex.getMessage());
        }
    }
}
