package me.vores;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import me.vores.module.*;
import me.vores.module.Module;
import net.fabricmc.loader.api.FabricLoader;
import java.nio.file.Files;
import java.nio.file.Path;

public final class Config {
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("voresclient.json");

    public static void load() { load(FILE); }
    public static void save() { save(FILE); }

    public static Path profile(String name) {
        return FILE.resolveSibling("voresclient-profil-" + name.replaceAll("[^A-Za-z0-9_-]", "_") + ".json");
    }

    public static void load(Path file) {
        if (!Files.exists(file)) return;
        try {
            JsonObject root = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            for (Module m : Modules.ALL) {
                if (!(root.get(m.id) instanceof JsonObject o)) continue;
                if (o.has("on")) m.setEnabled(o.get("on").getAsBoolean());
                if (o.has("fav")) m.favorite = o.get("fav").getAsBoolean();
                if (o.has("key")) m.key = o.get("key").getAsInt();
                for (Setting s : m.settings) if (o.has(s.name)) s.load(o.get(s.name));
                if (m instanceof HudModule h && o.has("x")) {
                    h.x = o.get("x").getAsFloat();
                    h.y = o.get("y").getAsFloat();
                    h.scale = o.get("scale").getAsFloat();
                }
            }
        } catch (Exception e) {
            VoresClient.LOG.warn("Config okunamadı", e);
        }
    }

    public static void save(Path file) {
        JsonObject root = new JsonObject();
        for (Module m : Modules.ALL) {
            JsonObject o = new JsonObject();
            o.addProperty("on", m.on());
            o.addProperty("key", m.key);
            o.addProperty("fav", m.favorite);
            for (Setting s : m.settings) o.add(s.name, s.save());
            if (m instanceof HudModule h) {
                o.addProperty("x", h.x);
                o.addProperty("y", h.y);
                o.addProperty("scale", h.scale);
            }
            root.add(m.id, o);
        }
        try {
            Files.writeString(file, new GsonBuilder().setPrettyPrinting().create().toJson(root));
        } catch (Exception e) {
            VoresClient.LOG.warn("Config kaydedilemedi", e);
        }
    }
}
