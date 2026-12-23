package me.vores.gui;

import me.vores.Stats;
import me.vores.module.*;
import me.vores.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffectUtil;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** HUD element renderers. Each draws at (0,0) and returns its size. */
public final class Widgets {
    private static final int WHITE = 0xFFEAF2FF, MUTED = 0xFF8DA0BC;
    private static final int[] NONE = {0, 0};
    private static float health = 0;
    private static long last = System.nanoTime();

    private static int[] size(int w, int h) { return new int[]{w, h}; }

    private static HudModule style;

    static void style(HudModule m) { style = m; }

    public static int background() { return bg(); }

    static int bg() { return Draw.alpha(0xFF070B14, style.opacity.value); }

    static int textColor() {
        return switch (style.color.index) {
            case 1 -> Draw.accent2();
            case 2 -> Draw.rainbow(0);
            case 3 -> 0xFF6EE7A0;
            case 4 -> 0xFFFF7A85;
            case 5 -> 0xFFFFD166;
            default -> WHITE;
        };
    }

    static void line(DrawContext ctx, String s, int x, int y) {
        Draw.text(ctx, s, x, y, textColor(), style.shadow.value);
    }

    static void panel(DrawContext ctx, int w, int h) {
        Draw.round(ctx, 0, 0, w, h, style.radius.value, bg());
        if (style.bar.value) Draw.round(ctx, 0, 3, 1.5f, h - 6, 0.7f, Draw.accent());
    }

    public static int[] label(DrawContext ctx, HudModule self, String value) {
        int w = Draw.width(value) + 12;
        panel(ctx, w, 14);
        line(ctx, value, 6, 3);
        return size(w, 14);
    }

    private static void key(DrawContext ctx, String label, int x, int y, int w, KeyBinding binding) {
        boolean down = binding.isPressed();
        Draw.round(ctx, x, y, w, 18, 4, down ? Draw.alpha(Draw.accent(), 0.9f) : bg());
        Draw.text(ctx, label, x + (w - Draw.width(label)) / 2, y + 5, down ? 0xFFFFFFFF : MUTED);
    }

    public static int[] keystrokes(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        var o = mc.options;
        key(ctx, "W", 20, 0, 18, o.forwardKey);
        key(ctx, "A", 0, 20, 18, o.leftKey);
        key(ctx, "S", 20, 20, 18, o.backKey);
        key(ctx, "D", 40, 20, 18, o.rightKey);
        key(ctx, "Sol " + Stats.LEFT.size(), 0, 40, 28, o.attackKey);
        key(ctx, "Sağ " + Stats.RIGHT.size(), 30, 40, 28, o.useKey);
        key(ctx, "───", 0, 60, 58, o.jumpKey);
        return size(58, 78);
    }

    private static int durability(ItemStack s) {
        return s.isDamageable() ? Math.round(100f * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage()) : -1;
    }

    private static int durabilityColor(int percent) {
        return percent > 50 ? 0xFF6EE7A0 : percent > 20 ? 0xFFFFD166 : 0xFFFF6B6B;
    }

    public static int[] armor(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        ItemStack[] demo = {new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE),
            new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS)};
        int shown = 0;
        for (int i = 0; i < 4; i++) {
            ItemStack s = mc.player.getInventory().getArmorStack(3 - i);
            if (s.isEmpty()) {
                if (!preview) continue;
                s = demo[i];
            }
            int x = shown++ * 22;
            Draw.round(ctx, x, 0, 20, 30, style.radius.value, bg());
            ctx.drawItem(s, x + 2, 2);
            int p = durability(s);
            if (p >= 0) {
                Draw.round(ctx, x + 3, 20, 14, 3, 1.2f, 0xFF1A2233);
                Draw.round(ctx, x + 3, 20, 14 * (p / 100f), 3, 1.2f, durabilityColor(p));
                Draw.text(ctx, String.valueOf(p), x + 10 - Draw.width(String.valueOf(p)) / 2, 24, durabilityColor(p));
            }
        }
        return shown == 0 ? NONE : size(shown * 22 - 2, 30);
    }

    public static int[] held(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        ItemStack s = mc.player.getMainHandStack();
        if (s.isEmpty()) {
            if (!preview) return NONE;
            s = new ItemStack(Items.DIAMOND_SWORD);
        }
        int p = durability(s);
        String text = p >= 0 ? "%" + p : "x" + mc.player.getInventory().count(s.getItem());
        int w = 28 + Draw.width(text);
        panel(ctx, w, 20);
        ctx.drawItem(s, 4, 2);
        Draw.text(ctx, text, 23, 6, p >= 0 ? durabilityColor(p) : WHITE);
        return size(w, 20);
    }

    public static int[] potions(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        List<String> lines = new ArrayList<>();
        for (StatusEffectInstance e : mc.player.getStatusEffects()) {
            String level = e.getAmplifier() > 0 ? " " + (e.getAmplifier() + 1) : "";
            lines.add(e.getEffectType().value().getName().getString() + level + "  "
                + StatusEffectUtil.getDurationText(e, 1, mc.world.getTickManager().getTickRate()).getString());
        }
        if (lines.isEmpty()) {
            if (!preview) return NONE;
            lines.add("Hız 2  1:30");
        }
        int w = 0;
        for (String l : lines) w = Math.max(w, Draw.width(l) + 12);
        int h = lines.size() * 11 + 5;
        panel(ctx, w, h);
        for (int i = 0; i < lines.size(); i++) line(ctx, lines.get(i), 6, 3 + i * 11);
        return size(w, h);
    }

    public static int[] inventory(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        Draw.round(ctx, 0, 0, 166, 58, style.radius.value, bg());
        for (int i = 0; i < 27; i++) {
            ItemStack s = mc.player.getInventory().main.get(i + 9);
            int x = 3 + i % 9 * 18, y = 3 + i / 9 * 18;
            ctx.drawItem(s, x, y);
            ctx.drawItemInSlot(mc.textRenderer, s, x, y);
        }
        return size(166, 58);
    }

    public static int[] target(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        LivingEntity t = mc.targetedEntity instanceof LivingEntity l ? l : null;
        if (t == null) {
            if (!preview) return NONE;
            t = mc.player;
        }
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1e9f, 0.05f);
        last = now;
        float ratio = Math.max(0, Math.min(1, t.getHealth() / t.getMaxHealth()));
        health = Draw.approach(health, ratio, dt);
        panel(ctx, 120, 30);
        Draw.text(ctx, Draw.trim(t.getName().getString(), 70), 7, 5, WHITE);
        String hp = String.format("%.1f ❤", t.getHealth());
        Draw.text(ctx, hp, 113 - Draw.width(hp), 5, MUTED);
        Draw.round(ctx, 7, 20, 106, 4, 2, 0xFF1C2435);
        Draw.gradient(ctx, 7, 20, 106 * health, 4, 2, Draw.accent(), Draw.accent2());
        return size(120, 30);
    }

    public static int[] watermark(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        String title = "VoresClient";
        int w = 24;
        for (char c : title.toCharArray()) w += Draw.width(String.valueOf(c));
        Draw.shadow(ctx, 0, 0, w, 18, 6, Draw.accent());
        Draw.round(ctx, 0, 0, w, 18, 6, 0xE0070B14);
        Draw.gradient(ctx, 6, 6, 6, 6, 3, Draw.accent(), Draw.accent2());
        float time = System.currentTimeMillis() % 100000 / 1000f;
        int x = 16;
        for (int i = 0; i < title.length(); i++) {
            String c = String.valueOf(title.charAt(i));
            float wave = (float) (Math.sin(time * 3 - i * 0.45) * 0.5 + 0.5);
            Draw.text(ctx, c, x, 5, Draw.mix(Draw.accent(), Draw.accent2(), wave));
            x += Draw.width(c);
        }
        return size(w, 18);
    }

    public static int[] moduleList(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview) {
        List<String> names = new ArrayList<>();
        for (Module m : Modules.ALL) {
            if (m.on() && !(m instanceof HudModule) && m.category != Category.CLIENT) names.add(m.name);
        }
        if (names.isEmpty()) {
            if (!preview) return NONE;
            names.add("Modül yok");
        }
        names.sort(Comparator.comparingInt((String n) -> Draw.width(n)).reversed());
        int w = Draw.width(names.get(0)) + 12;
        for (int i = 0; i < names.size(); i++) {
            Draw.round(ctx, 0, i * 12, Draw.width(names.get(i)) + 12, 12, 0, bg());
            Draw.round(ctx, 0, i * 12, 1.5f, 12, 0, Draw.mix(Draw.accent(), Draw.accent2(), (float) i / names.size()));
            line(ctx, names.get(i), 6, i * 12 + 2);
        }
        return size(w, names.size() * 12);
    }
}
