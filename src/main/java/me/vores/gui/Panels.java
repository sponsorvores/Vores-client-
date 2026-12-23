package me.vores.gui;

import me.vores.Waypoints;
import me.vores.module.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class Panels {

    /** Signed angle in degrees from where the player looks to the point. */
    private static float angle(MinecraftClient mc, Waypoints.Point p) {
        float yaw = (float) Math.toDegrees(Math.atan2(-(p.x() + 0.5 - mc.player.getX()), p.z() + 0.5 - mc.player.getZ()));
        return MathHelper.wrapDegrees(yaw - mc.player.getYaw());
    }

    public static int[] compass(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        Widgets.panel(ctx, 180, 26);
        String[] names = {"G", "GB", "B", "KB", "K", "KD", "D", "GD"};
        for (int i = 0; i < 8; i++) {
            float diff = MathHelper.wrapDegrees(i * 45 - mc.player.getYaw());
            if (Math.abs(diff) > 80) continue;
            int x = Math.round(90 + diff);
            Draw.text(ctx, names[i], x - Draw.width(names[i]) / 2, 4, Draw.alpha(Widgets.textColor(), 1 - Math.abs(diff) / 100));
        }
        for (Waypoints.Point p : Waypoints.here(mc)) {
            float diff = angle(mc, p);
            if (Math.abs(diff) <= 85) Draw.round(ctx, 87 + diff, 17, 6, 6, 3, Draw.accent2());
        }
        ctx.fill(90, 14, 91, 17, Draw.accent());
        return new int[]{180, 26};
    }

    public static int[] waypoints(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        List<Waypoints.Point> list = new ArrayList<>(Waypoints.here(mc));
        list.sort(Comparator.comparingDouble((Waypoints.Point p) -> Math.hypot(p.x() - mc.player.getX(), p.z() - mc.player.getZ())));
        List<String> lines = new ArrayList<>();
        for (Waypoints.Point p : list.subList(0, Math.min(6, list.size()))) {
            float a = angle(mc, p);
            String arrow = Math.abs(a) < 30 ? "↑" : Math.abs(a) > 150 ? "↓" : a > 0 ? "→" : "←";
            lines.add(arrow + " " + p.name() + "  " + (int) Math.hypot(p.x() - mc.player.getX(), p.z() - mc.player.getZ()) + "m");
        }
        if (lines.isEmpty()) {
            if (!preview) return new int[]{0, 0};
            lines.add("↑ Ev  120m");
        }
        int w = 0;
        for (String l : lines) w = Math.max(w, Draw.width(l) + 14);
        int h = lines.size() * 11 + 5;
        Widgets.panel(ctx, w, h);
        for (int i = 0; i < lines.size(); i++) Widgets.line(ctx, lines.get(i), 7, 3 + i * 11);
        return new int[]{w, h};
    }
}
