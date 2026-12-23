package me.vores.gui;

import me.vores.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Sharp drawing helpers — integer pixels, no soft edges. */
public final class Draw {
    private static final Style FONT = Style.EMPTY.withFont(Identifier.of("voresclient", "ui"));
    private static final int[][] ACCENTS = {
        {0xFF2E8BFF, 0xFF6FE3FF}, {0xFF8B5CF6, 0xFFE879F9}, {0xFF10B981, 0xFFA7F3D0},
        {0xFFFF5A36, 0xFFFFC04D}, {0xFFEC4899, 0xFFFBCFE8}, {0xFFF59E0B, 0xFFFDE68A}
    };

    public static int accent() { return Modules.ACCENT.index < ACCENTS.length ? ACCENTS[Modules.ACCENT.index][0] : Modules.ACCENT.index == ACCENTS.length ? rainbow(0) : custom(Modules.HUE.value); }
    public static int accent2() { return Modules.ACCENT.index < ACCENTS.length ? ACCENTS[Modules.ACCENT.index][1] : Modules.ACCENT.index == ACCENTS.length ? rainbow(0.18f) : custom(Modules.HUE2.value); }

    private static int custom(float hue) {
        return 0xFF000000 | MathHelper.hsvToRgb(hue % 360 / 360f, Modules.SATURATION.value, 1f);
    }

    public static int rainbow(float offset) {
        return 0xFF000000 | MathHelper.hsvToRgb((System.currentTimeMillis() % 6000 / 6000f + offset) % 1f, 0.65f, 1f);
    }

    public static int alpha(int color, float a) {
        int v = Math.round(((color >>> 24) & 255) * Math.max(0, Math.min(1, a)));
        return (color & 0x00FFFFFF) | (v << 24);
    }

    public static int mix(int a, int b, float t) {
        int out = 0;
        for (int s = 0; s < 32; s += 8) {
            int x = (a >>> s) & 255, y = (b >>> s) & 255;
            out |= (int) (x + (y - x) * t) << s;
        }
        return out;
    }

    public static float approach(float from, float to, float dt) {
        float out = from + (to - from) * (1 - (float) Math.exp(-14 * Modules.ANIM_SPEED.value * dt));
        return Math.abs(out - to) < 0.001f ? to : out;
    }

    public static void round(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        gradient(ctx, x, y, w, h, r, color, color);
    }

    /** Hard-edged rounded rect — no soft AA fringe. */
    public static void gradient(DrawContext ctx, float x, float y, float w, float h, float r, int left, int right) {
        if (w <= 0 || h <= 0 || ((left | right) >>> 24) == 0) return;
        int ix = Math.round(x), iy = Math.round(y), iw = Math.round(w), ih = Math.round(h);
        int ir = Math.min(Math.round(r), Math.min(iw, ih) / 2);
        if (ir <= 0) {
            if (left == right) ctx.fill(ix, iy, ix + iw, iy + ih, left);
            else {
                for (int i = 0; i < iw; i++)
                    ctx.fill(ix + i, iy, ix + i + 1, iy + ih, mix(left, right, i / (float) Math.max(1, iw - 1)));
            }
            return;
        }
        // body
        int slices = left == right ? 1 : Math.max(1, Math.min(24, iw / 4));
        for (int i = 0; i < slices; i++) {
            int x0 = ir + (iw - 2 * ir) * i / slices;
            int x1 = ir + (iw - 2 * ir) * (i + 1) / slices;
            if (x1 > x0) ctx.fill(ix + x0, iy, ix + x1, iy + ih, mix(left, right, (x0 + x1) / 2f / iw));
        }
        // sides
        ctx.fill(ix, iy + ir, ix + ir, iy + ih - ir, left);
        ctx.fill(ix + iw - ir, iy + ir, ix + iw, iy + ih - ir, right);
        // hard corners (no alpha fringe)
        for (int row = 0; row < ir; row++) {
            float dy = ir - row - 0.5f;
            int inset = (int) Math.ceil(ir - Math.sqrt(ir * ir - dy * dy));
            ctx.fill(ix + inset, iy + row, ix + ir, iy + row + 1, left);
            ctx.fill(ix + iw - ir, iy + row, ix + iw - inset, iy + row + 1, right);
            ctx.fill(ix + inset, iy + ih - row - 1, ix + ir, iy + ih - row, left);
            ctx.fill(ix + iw - ir, iy + ih - row - 1, ix + iw - inset, iy + ih - row, right);
        }
    }

    /** No soft multi-layer glow — single hard outline only. */
    public static void shadow(DrawContext ctx, float x, float y, float w, float h, float r, int color) {
        round(ctx, x - 1, y - 1, w + 2, h + 2, r + 1, alpha(color, 0.25f));
    }

    public static Text styled(String s) { return Text.literal(s).setStyle(FONT); }
    public static int width(String s) { return MinecraftClient.getInstance().textRenderer.getWidth(styled(s)); }

    public static void text(DrawContext ctx, String s, int x, int y, int color) {
        text(ctx, s, x, y, color, false);
    }

    public static void text(DrawContext ctx, String s, int x, int y, int color, boolean shadow) {
        if ((color >>> 24) < 8) return;
        ctx.drawText(MinecraftClient.getInstance().textRenderer, styled(s), x, y, color, shadow);
    }

    public static String trim(String s, int max) {
        if (width(s) <= max) return s;
        while (!s.isEmpty() && width(s + "…") > max) s = s.substring(0, s.length() - 1);
        return s + "…";
    }
}
