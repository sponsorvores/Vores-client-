package me.vores.gui;

import me.vores.Stats;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.CloudRenderMode;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.GraphicsMode;
import net.minecraft.client.option.ParticlesMode;

/** Performance page: live monitors plus one-click video profiles. */
public final class Perf {
    private static final String[] NAMES = {"Maks FPS", "Dengeli", "Kalite", "Geri Al"};
    private static Runnable restore;

    public static void draw(DrawContext ctx, float x, float y, float w, int mx, int my) {
        Charts.ram(ctx, x, y, w, 28, 0xFF101727);
        Charts.card(ctx, "FPS", Stats.FPS, true, x, y + 32, w, 62, 0xFF101727);
        Charts.card(ctx, "Ping ms", Stats.PING, false, x, y + 98, w, 62, 0xFF101727);
        float bw = (w - 12) / 4;
        for (int i = 0; i < 4; i++) {
            float bx = x + i * (bw + 4);
            boolean over = mx >= bx && mx < bx + bw && my >= y + 166 && my < y + 188;
            boolean usable = i < 3 || restore != null;
            Draw.gradient(ctx, bx, y + (over && usable ? 165 : 166), bw, 22, 6,
                over && usable ? Draw.accent() : 0xFF141D30, over && usable ? Draw.accent2() : 0xFF141D30);
            Draw.text(ctx, NAMES[i], (int) (bx + (bw - Draw.width(NAMES[i])) / 2), (int) y + 173, usable ? 0xFFFFFFFF : 0xFF566583);
        }
    }

    public static boolean click(double mx, double my, float x, float y, float w) {
        float bw = (w - 12) / 4;
        for (int i = 0; i < 4; i++) {
            float bx = x + i * (bw + 4);
            if (mx < bx || mx >= bx + bw || my < y + 166 || my >= y + 188) continue;
            GameOptions o = MinecraftClient.getInstance().options;
            if (i == 3) {
                if (restore == null) return false;
                restore.run();
                restore = null;
            } else {
                if (restore == null) restore = snapshot(o);
                apply(o, new int[]{6, 10, 16}[i], new int[]{5, 8, 12}[i], new double[]{0.5, 1, 1.25}[i],
                    new ParticlesMode[]{ParticlesMode.MINIMAL, ParticlesMode.DECREASED, ParticlesMode.ALL}[i],
                    new CloudRenderMode[]{CloudRenderMode.OFF, CloudRenderMode.FAST, CloudRenderMode.FANCY}[i],
                    i == 2 ? GraphicsMode.FANCY : GraphicsMode.FAST, i > 0, new int[]{0, 2, 5}[i]);
            }
            o.write();
            Hud.toast(i == 3 ? "Eski video ayarların geri yüklendi" : NAMES[i] + " profili uygulandı");
            return true;
        }
        return false;
    }

    private static void apply(GameOptions o, int view, int sim, double entities, ParticlesMode particles,
                              CloudRenderMode clouds, GraphicsMode graphics, boolean shadows, int blend) {
        o.getViewDistance().setValue(view);
        o.getSimulationDistance().setValue(sim);
        o.getEntityDistanceScaling().setValue(entities);
        o.getParticles().setValue(particles);
        o.getCloudRenderMode().setValue(clouds);
        o.getGraphicsMode().setValue(graphics);
        o.getEntityShadows().setValue(shadows);
        o.getBiomeBlendRadius().setValue(blend);
    }

    private static Runnable snapshot(GameOptions o) {
        int view = o.getViewDistance().getValue(), sim = o.getSimulationDistance().getValue(), blend = o.getBiomeBlendRadius().getValue();
        double entities = o.getEntityDistanceScaling().getValue();
        ParticlesMode particles = o.getParticles().getValue();
        CloudRenderMode clouds = o.getCloudRenderMode().getValue();
        GraphicsMode graphics = o.getGraphicsMode().getValue();
        boolean shadows = o.getEntityShadows().getValue();
        return () -> apply(o, view, sim, entities, particles, clouds, graphics, shadows, blend);
    }
}
