package me.vores.gui;

import me.vores.module.*;
import me.vores.module.Module;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

public final class Alerts {
    private record Alert(Module module, String message, Predicate<MinecraftClient> when) { }

    private static final List<Alert> ALL = new ArrayList<>();
    private static final long START = System.currentTimeMillis();
    private static long hitAt;

    private static void add(String id, String name, String message, Predicate<MinecraftClient> when) {
        Module m = new Module(id, name, message, Category.WARNING, false);
        Modules.ALL.add(m);
        ALL.add(new Alert(m, message, when));
    }

    public static void init() { }

    static {
        add("warnfood", "Açlık Uyarısı", "Açlığın azaldı", mc -> mc.player.getHungerManager().getFoodLevel() <= 6);
        add("warnair", "Nefes Uyarısı", "Nefesin tükeniyor", mc -> mc.player.isSubmergedInWater() && mc.player.getAir() < 80);
        add("warnfull", "Envanter Dolu", "Envanterin dolu", mc -> mc.player.getInventory().getEmptySlot() < 0);
        add("warntotem", "Totem Eli Boş", "Sol elinde totem yok", mc -> !mc.player.getOffHandStack().isOf(Items.TOTEM_OF_UNDYING));
        add("warnarmor", "Zırh Kırılıyor", "Zırhın kırılmak üzere", mc -> {
            for (ItemStack s : mc.player.getArmorItems()) {
                if (s.isDamageable() && s.getMaxDamage() - s.getDamage() < s.getMaxDamage() / 10) return true;
            }
            return false;
        });
        add("warnelytra", "Elytra Uyarısı", "Elytra dayanıklılığı az", mc -> {
            ItemStack s = mc.player.getEquippedStack(EquipmentSlot.CHEST);
            return s.isOf(Items.ELYTRA) && s.getMaxDamage() - s.getDamage() < 40;
        });
        add("warnarrow", "Ok Azaldı", "Okların azaldı", mc -> mc.player.getMainHandStack().isOf(Items.BOW) && mc.player.getInventory().count(Items.ARROW) < 8);
        add("warnfire", "Yanıyorsun", "Yanıyorsun!", mc -> mc.player.isOnFire());
        add("warnnight", "Gece Uyarısı", "Gece oldu, canavarlar çıkabilir", mc -> {
            long t = mc.world.getTimeOfDay() % 24000;
            return t > 13000 && t < 13400;
        });
        add("warnvoid", "Boşluk Uyarısı", "Dünyanın dibine yaklaştın", mc -> mc.player.getY() < mc.world.getBottomY());
        add("warnbreak", "Mola Hatırlatıcı", "Bir saattir oynuyorsun, mola ver", mc -> (System.currentTimeMillis() - START) % 3_600_000 > 3_590_000
            && System.currentTimeMillis() - START > 3_600_000 - 10_000);
    }

    static void render(DrawContext ctx, MinecraftClient mc) {
        int y = ctx.getScaledWindowHeight() / 2 + 38;
        for (Alert a : ALL) {
            if (!a.module().on() || !a.when().test(mc)) continue;
            int w = Draw.width(a.message()) + 16, x = (ctx.getScaledWindowWidth() - w) / 2;
            Draw.round(ctx, x, y, w, 15, 6, 0xD01A1206);
            Draw.text(ctx, a.message(), x + 8, y + 3, 0xFFFFD166);
            y += 18;
        }
    }

    public static void hit() { hitAt = System.currentTimeMillis(); }

    static void hitMarker(DrawContext ctx) {
        long age = System.currentTimeMillis() - hitAt;
        float dur = Extras.HIT_DUR.value;
        if (!Extras.HITMARKER.on() || age > dur) return;
        float t = 1 - age / dur;
        float ease = t * t * (3 - 2 * t);
        int base = switch (Extras.HIT_COLOR.index) {
            case 1 -> Draw.accent();
            case 2 -> 0xFFFF3B4A;
            case 3 -> 0xFF4ADE80;
            case 4 -> 0xFFFFD166;
            default -> 0xFFFFFFFF;
        };
        int color = Draw.alpha(base, ease);
        int cx = ctx.getScaledWindowWidth() / 2, cy = ctx.getScaledWindowHeight() / 2;
        float size = Extras.HIT_SIZE.value * (0.7f + 0.3f * ease);
        int style = Extras.HIT_STYLE.index;
        if (style == 0) {
            for (int i = (int) (size * 0.4f); i < size; i++) {
                for (int sx : new int[]{-1, 1}) for (int sy : new int[]{-1, 1})
                    ctx.fill(cx + sx * i, cy + sy * i, cx + sx * i + 1, cy + sy * i + 1, color);
            }
        } else if (style == 1) {
            float r = size;
            for (int a = 0; a < 32; a++) {
                double rad = a * Math.PI / 16;
                float px = cx + (float) Math.cos(rad) * r - 0.5f;
                float py = cy + (float) Math.sin(rad) * r - 0.5f;
                Draw.round(ctx, px, py, 1.5f, 1.5f, 0.7f, color);
            }
        } else if (style == 2) {
            float s = size * 0.7f;
            Draw.round(ctx, cx - s, cy - s, s * 0.35f, 1.5f, 0.5f, color);
            Draw.round(ctx, cx + s * 0.65f, cy - s, s * 0.35f, 1.5f, 0.5f, color);
            Draw.round(ctx, cx - s, cy + s - 1.5f, s * 0.35f, 1.5f, 0.5f, color);
            Draw.round(ctx, cx + s * 0.65f, cy + s - 1.5f, s * 0.35f, 1.5f, 0.5f, color);
            Draw.round(ctx, cx - 0.75f, cy - s, 1.5f, s * 0.35f, 0.5f, color);
            Draw.round(ctx, cx - 0.75f, cy + s * 0.65f, 1.5f, s * 0.35f, 0.5f, color);
            Draw.round(ctx, cx + s - 1.5f, cy - s, 1.5f, s * 0.35f, 0.5f, color);
            Draw.round(ctx, cx + s - 1.5f, cy + s * 0.65f, 1.5f, s * 0.35f, 0.5f, color);
        } else if (style == 3) {
            float s = size * (1.2f - ease * 0.4f);
            Draw.round(ctx, cx - s, cy - 1, s * 2, 2, 1, color);
            Draw.round(ctx, cx - 1, cy - s, 2, s * 2, 1, color);
        } else {
            float r = size * (1.4f - ease);
            int ring = Draw.alpha(base, ease * 0.6f);
            for (int a = 0; a < 48; a++) {
                double rad = a * Math.PI / 24;
                float px = cx + (float) Math.cos(rad) * r - 1f;
                float py = cy + (float) Math.sin(rad) * r - 1f;
                Draw.round(ctx, px, py, 2f, 2f, 1f, ring);
            }
            Draw.round(ctx, cx - 2, cy - 2, 4, 4, 2, color);
        }
    }
}
