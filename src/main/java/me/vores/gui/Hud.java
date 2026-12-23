package me.vores.gui;

import me.vores.Stats;
import me.vores.module.*;
import me.vores.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.item.ItemStack;

public final class Hud {
    private static String toast = "";
    private static long toastAt;

    public static void toast(String message) {
        toast = message;
        toastAt = System.currentTimeMillis();
    }

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null || mc.options.hudHidden) return;
        Stats.trim();
        boolean editing = mc.currentScreen instanceof HudEditor;
        warnings(ctx, mc);
        for (Module m : Modules.ALL) {
            if (m instanceof HudModule h && h.on()) element(ctx, mc, h, editing);
        }
        Alerts.render(ctx, mc);
        Alerts.hitMarker(ctx);
        toasts(ctx);
    }

    private static void element(DrawContext ctx, MinecraftClient mc, HudModule h, boolean preview) {
        float x = Math.max(0, Math.min(h.x, ctx.getScaledWindowWidth() - h.width * h.scale));
        float y = Math.max(0, Math.min(h.y, ctx.getScaledWindowHeight() - h.height * h.scale));
        // 10000 marks "stick to the far edge" until the first frame resolves it
        if (h.x > 9000) h.x = x;
        if (h.y > 9000) h.y = y;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(x, y, 0);
        ctx.getMatrices().scale(h.scale, h.scale, 1);
        Widgets.style(h);
        int[] size = h.renderer.draw(ctx, mc, h, preview);
        ctx.getMatrices().pop();
        h.width = size[0];
        h.height = size[1];
    }

    private static void warnings(DrawContext ctx, MinecraftClient mc) {
        int w = ctx.getScaledWindowWidth(), h = ctx.getScaledWindowHeight();
        if (Modules.LOWHEALTH.on() && mc.player.isAlive() && !mc.player.isCreative() && !mc.player.isSpectator()
                && mc.player.getHealth() <= Modules.HEALTH_LIMIT.value * 2) {
            float pulse = (float) (Math.sin(System.currentTimeMillis() / 160.0) * 0.5 + 0.5);
            for (int i = 0; i < 12; i++) {
                int c = Draw.alpha(0xFFFF2040, (12 - i) / 12f * (0.15f + 0.25f * pulse));
                ctx.fill(0, i * 2, w, i * 2 + 2, c);
                ctx.fill(0, h - i * 2 - 2, w, h - i * 2, c);
            }
        }
        if (Modules.DURABILITY.on()) {
            ItemStack s = mc.player.getMainHandStack();
            if (s.isDamageable() && (s.getMaxDamage() - s.getDamage()) * 100f / s.getMaxDamage() <= Modules.DURABILITY_LIMIT.value) {
                String msg = "Eşyan kırılmak üzere!";
                int tw = Draw.width(msg) + 16;
                Draw.round(ctx, (w - tw) / 2f, h / 2f + 18, tw, 16, 6, 0xD0400A12);
                Draw.text(ctx, msg, (w - tw) / 2 + 8, h / 2 + 22, 0xFFFF9AA5);
            }
        }
    }

    private static void toasts(DrawContext ctx) {
        long age = System.currentTimeMillis() - toastAt;
        if (!Modules.TOASTS.value || age > 2000) return;
        float in = Math.min(1, age / 250f), out = Math.min(1, (2000 - age) / 250f);
        float t = 1 - (float) Math.pow(1 - Math.min(in, out), 3);
        int tw = Draw.width(toast) + 24;
        float x = ctx.getScaledWindowWidth() - (tw + 8) * t;
        int y = ctx.getScaledWindowHeight() - 40;
        Draw.round(ctx, x, y, tw, 20, 6, 0xF0070B14);
        Draw.gradient(ctx, x + 6, y + 17, (tw - 12) * (1 - age / 2000f), 1.5f, 0.7f, Draw.accent(), Draw.accent2());
        Draw.text(ctx, toast, (int) x + 12, y + 5, 0xFFEAF2FF);
    }

    public static void crosshair(DrawContext ctx) {
        int color = switch (Modules.CROSS_COLOR.index) {
            case 1 -> Draw.accent();
            case 2 -> 0xFF4ADE80;
            case 3 -> 0xFFFF4D5E;
            case 4 -> 0xFFFFE14D;
            default -> 0xFFFFFFFF;
        };
        int size = Math.round(Modules.CROSS_SIZE.value), gap = Math.round(Modules.CROSS_GAP.value), t = Math.round(Modules.CROSS_THICK.value);
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2, o = t / 2;
        switch (Modules.CROSS_STYLE.index) {
            case 1 -> Draw.round(ctx, cx - size / 2f, cy - size / 2f, size, size, size / 2f, color);
            case 2 -> {
                for (int a = 0; a < 48; a++) {
                    double r = a * Math.PI / 24;
                    Draw.round(ctx, cx + (float) Math.cos(r) * (size + gap) - t / 2f, cy + (float) Math.sin(r) * (size + gap) - t / 2f, t, t, t / 2f, color);
                }
            }
            default -> {
                ctx.fill(cx - gap - size, cy - o, cx - gap, cy - o + t, color);
                ctx.fill(cx + gap + 1, cy - o, cx + gap + 1 + size, cy - o + t, color);
                ctx.fill(cx - o, cy + gap + 1, cx - o + t, cy + gap + 1 + size, color);
                if (Modules.CROSS_STYLE.index == 0) ctx.fill(cx - o, cy - gap - size, cx - o + t, cy - gap, color);
            }
        }
    }
}
