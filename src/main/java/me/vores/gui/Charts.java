package me.vores.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import java.util.ArrayDeque;
import java.util.Arrays;

/** Pixel-precise area charts and the RAM gauge, shared by the HUD and the menu. */
public final class Charts {
    private static float ram;
    private static long last = System.nanoTime();

    public static void card(DrawContext ctx, String title, ArrayDeque<Float> data, boolean highIsGood, float x, float y, float w, float h, int bg) {
        Draw.round(ctx, x, y, w, h, 7, bg);
        float[] v = new float[data.size()];
        int n = 0;
        for (float f : data) v[n++] = f;
        String head = title, tail = "";
        if (n > 0) {
            float[] sorted = v.clone();
            Arrays.sort(sorted);
            float sum = 0;
            for (float f : v) sum += f;
            head = title + "  " + Math.round(v[n - 1]);
            // worst 1%: lowest FPS, or highest ping
            float worst = sorted[highIsGood ? n / 100 : n - 1 - n / 100];
            tail = "ort " + Math.round(sum / n) + "  %1 " + Math.round(worst);
        }
        Draw.text(ctx, head, (int) x + 7, (int) y + 4, 0xFFEAF2FF);
        Draw.text(ctx, tail, (int) (x + w) - 7 - Draw.width(tail), (int) y + 4, 0xFF7F91AD);
        if (n > 1) area(ctx, v, x + 6, y + 16, w - 12, h - 20);
    }

    private static void area(DrawContext ctx, float[] v, float x, float y, float w, float h) {
        float max = 1;
        for (float f : v) max = Math.max(max, f);
        float top = max * 1.15f;
        float s = (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
        int pw = Math.round(w * s), ph = Math.round(h * s);
        int a = Draw.accent(), b = Draw.accent2();
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(1 / s, 1 / s, 1);
        ctx.draw(() -> {
            for (int g = 1; g < 4; g++) ctx.fill(0, ph * g / 4, pw, ph * g / 4 + 1, 0x14FFFFFF);
            int prev = -1;
            for (int i = 0; i < pw; i++) {
                float at = i / (float) Math.max(1, pw - 1) * (v.length - 1);
                int k = Math.min((int) at, v.length - 2);
                float val = v[k] + (v[k + 1] - v[k]) * (at - k);
                int py = Math.round((1 - val / top) * (ph - 2));
                if (prev < 0) prev = py;
                int color = Draw.mix(a, b, i / (float) pw);
                ctx.fillGradient(i, py, i + 1, ph, Draw.alpha(color, 0.32f), Draw.alpha(color, 0));
                ctx.fill(i, Math.min(prev, py), i + 1, Math.max(prev, py) + 2, color);
                prev = py;
            }
        });
        ctx.getMatrices().pop();
    }

    public static void ram(DrawContext ctx, float x, float y, float w, float h, int bg) {
        Runtime r = Runtime.getRuntime();
        long used = (r.totalMemory() - r.freeMemory()) / 1048576, max = r.maxMemory() / 1048576;
        long now = System.nanoTime();
        ram = Draw.approach(ram, (float) used / max, Math.min((now - last) / 1e9f, 0.05f));
        last = now;
        Draw.round(ctx, x, y, w, h, 7, bg);
        Draw.text(ctx, "RAM  %" + Math.round(ram * 100), (int) x + 7, (int) y + 5, 0xFFEAF2FF);
        String t = used + " / " + max + " MB";
        Draw.text(ctx, t, (int) (x + w) - 7 - Draw.width(t), (int) y + 5, 0xFF7F91AD);
        Draw.round(ctx, x + 7, y + h - 9, w - 14, 4, 2, 0xFF28324A);
        boolean high = ram > 0.85f;
        Draw.gradient(ctx, x + 7, y + h - 9, (w - 14) * Math.min(1, ram), 4, 2, high ? 0xFFFF7A45 : Draw.accent(), high ? 0xFFFF3355 : Draw.accent2());
    }
}
