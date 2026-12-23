package me.vores;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.math.BlockPos;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class Waypoints {
    public record Point(String name, String world, int x, int y, int z) { }

    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("voresclient-waypoints.json");
    private static final List<Point> ALL = new ArrayList<>();

    private static String world(MinecraftClient mc) {
        String server = mc.getCurrentServerEntry() != null ? mc.getCurrentServerEntry().address
            : mc.getServer() != null ? mc.getServer().getSaveProperties().getLevelName() : "?";
        return server + "|" + mc.world.getRegistryKey().getValue();
    }

    public static List<Point> here(MinecraftClient mc) {
        String w = world(mc);
        return ALL.stream().filter(p -> p.world().equals(w)).toList();
    }

    public static void add(MinecraftClient mc, String name, BlockPos pos) {
        remove(mc, name);
        ALL.add(new Point(name, world(mc), pos.getX(), pos.getY(), pos.getZ()));
        save();
    }

    public static String addHere(MinecraftClient mc, String name) {
        if (name == null) {
            int i = 1;
            while (exists(mc, "Nokta " + i)) i++;
            name = "Nokta " + i;
        }
        add(mc, name, mc.player.getBlockPos());
        return name;
    }

    private static boolean exists(MinecraftClient mc, String name) {
        return here(mc).stream().anyMatch(p -> p.name().equals(name));
    }

    public static boolean remove(MinecraftClient mc, String name) {
        String w = world(mc);
        boolean removed = ALL.removeIf(p -> p.world().equals(w) && p.name().equals(name));
        if (removed) save();
        return removed;
    }

    public static void load() {
        if (!Files.exists(FILE)) return;
        try {
            List<Point> list = new Gson().fromJson(Files.readString(FILE), new TypeToken<List<Point>>() { }.getType());
            if (list != null) ALL.addAll(list);
        } catch (Exception e) {
            VoresClient.LOG.warn("Waypoint okunamadı", e);
        }
    }

    private static void save() {
        try {
            Files.writeString(FILE, new Gson().toJson(ALL));
        } catch (Exception e) {
            VoresClient.LOG.warn("Waypoint kaydedilemedi", e);
        }
    }
}
