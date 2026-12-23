package me.vores.gui;

import me.vores.Lang;
import me.vores.module.Modules;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.text.Text;

public class MainMenu extends Screen {
    public static boolean classic;
    private final float[] hover = new float[6];
    private final long opened = System.currentTimeMillis();
    private long last = opened;
    private boolean introDone;

    public MainMenu() { super(Text.literal("VoresClient")); }

    private String[] items() {
        return new String[]{Lang.t("single"), Lang.t("multi"), Lang.t("options"),
            Lang.t("client"), Lang.t("classic"), Lang.t("quit")};
    }

    private int itemY(int i) { return Math.max(72, height / 2 - 58) + i * 28; }

    private boolean over(double mx, double my, int i) {
        return mx >= width / 2 - 90 && mx < width / 2 + 90 && my >= itemY(i) && my < itemY(i) + 24;
    }

    private void drawBg(DrawContext ctx, float time, float alpha) {
        int mode = Modules.MENU_BG.index;
        if (mode == 0) {
            ctx.fillGradient(0, 0, width, height, Draw.alpha(0xFF0A1022, alpha), Draw.alpha(0xFF020308, alpha));
        } else if (mode == 1) {
            ctx.fillGradient(0, 0, width, height, Draw.alpha(Draw.mix(0xFF0B1220, Draw.accent(), 0.12f), alpha), Draw.alpha(0xFF010205, alpha));
        } else if (mode == 2) {
            ctx.fill(0, 0, width, height, Draw.alpha(0xFF060A12, alpha));
            for (int i = 0; i < 18; i++) {
                float x = (i * 73 + time * 8) % (width + 40) - 20;
                Draw.round(ctx, x, 0, 1.2f, height, 0, Draw.alpha(Draw.accent(), 0.04f * alpha));
            }
            for (int i = 0; i < 12; i++) {
                float y = (i * 61 + time * 5) % (height + 30) - 15;
                Draw.round(ctx, 0, y, width, 1.2f, 0, Draw.alpha(Draw.accent2(), 0.03f * alpha));
            }
        } else if (mode == 3) {
            ctx.fill(0, 0, width, height, Draw.alpha(0xFF04060E, alpha));
            for (int i = 0; i < 5; i++) {
                float cx = width * (0.2f + i * 0.15f) + (float) Math.sin(time * 0.3 + i) * 40;
                float cy = height * (0.3f + (i % 3) * 0.2f) + (float) Math.cos(time * 0.25 + i * 1.2) * 30;
                float r = 80 + i * 25;
                for (int ring = 0; ring < 6; ring++) {
                    float rr = r - ring * 12;
                    int c = Draw.alpha(i % 2 == 0 ? Draw.accent() : Draw.accent2(), (0.04f - ring * 0.005f) * alpha);
                    Draw.round(ctx, cx - rr, cy - rr, rr * 2, rr * 2, rr, c);
                }
            }
        } else {
            ctx.fill(0, 0, width, height, Draw.alpha(0xFF080C14, alpha));
        }
        if (Modules.PARTICLES.value && mode != 4) {
            for (int i = 0; i < 55; i++) {
                float x = (float) ((i * 137 + Math.sin(time * 0.4 + i * 0.7) * 30 + width) % width);
                float y = height - (i * 53 + time * (5 + i % 6 * 3)) % (height + 10);
                float sz = 1 + (i % 3) * 0.6f;
                Draw.round(ctx, x, y, sz, sz, sz / 2, Draw.alpha(i % 2 == 0 ? Draw.accent() : Draw.accent2(), 0.35f * alpha));
            }
        }
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        float dt = Math.min((now - last) / 1000f, 0.05f);
        float time = (now - opened) / 1000f;
        last = now;

        boolean intro = Modules.INTRO.value && time < 1.8f;
        float introT = intro ? Math.min(1, time / 1.8f) : 1;
        float easeIn = 1 - (1 - introT) * (1 - introT) * (1 - introT);
        float logoScale = intro ? 0.6f + 0.4f * easeIn : 1;
        float logoAlpha = intro ? Math.min(1, time / 0.5f) : 1;
        float menuAlpha = intro ? Math.max(0, (time - 0.9f) / 0.7f) : 1;
        menuAlpha = 1 - (1 - Math.min(1, menuAlpha)) * (1 - Math.min(1, menuAlpha));

        drawBg(ctx, time, 1);

        // Intro logo burst
        if (intro && time < 1.2f) {
            float burst = Math.min(1, time / 0.6f);
            float ring = burst * 120;
            int rc = Draw.alpha(Draw.accent(), (1 - burst) * 0.35f);
            Draw.round(ctx, width / 2f - ring, height / 2f - ring - 20, ring * 2, ring * 2, ring, rc);
        }

        String title = "VORES CLIENT";
        ctx.getMatrices().push();
        float ty = intro && time < 1.0f ? height / 2f - 20 : itemY(0) - 38;
        if (intro) ty = height / 2f - 20 + (itemY(0) - 38 - (height / 2f - 20)) * Math.max(0, (time - 0.7f) / 0.5f);
        ctx.getMatrices().translate(width / 2f, ty, 0);
        ctx.getMatrices().scale(2.0f * logoScale, 2.0f * logoScale, 1);
        int x = -Draw.width(title) / 2;
        for (int i = 0; i < title.length(); i++) {
            String c = String.valueOf(title.charAt(i));
            float wave = (float) (Math.sin(time * 2.8 - i * 0.4) * 0.5 + 0.5);
            float letterIn = intro ? Math.max(0, Math.min(1, (time - i * 0.04f) / 0.3f)) : 1;
            letterIn = 1 - (1 - letterIn) * (1 - letterIn);
            Draw.text(ctx, c, x, Math.round(-wave * 1.8f * letterIn), Draw.alpha(Draw.mix(Draw.accent(), Draw.accent2(), wave), logoAlpha * letterIn), true);
            x += Draw.width(c);
        }
        ctx.getMatrices().pop();

        if (menuAlpha > 0.01f) {
            String[] items = items();
            for (int i = 0; i < items.length; i++) {
                hover[i] = Draw.approach(hover[i], over(mouseX, mouseY, i) ? 1 : 0, dt);
                float stagger = Math.max(0, Math.min(1, (time - 1.0f - i * 0.05f) / 0.35f));
                if (!intro) stagger = 1;
                stagger = 1 - (1 - stagger) * (1 - stagger) * (1 - stagger);
                float a = menuAlpha * stagger;
                float bx = width / 2f - 88 - hover[i] * 8;
                float by = itemY(i) + (1 - stagger) * 16;
                float bw = 176 + hover[i] * 16;
                Draw.round(ctx, bx, by, bw, 24, 9, Draw.alpha(Draw.mix(0xFF0E1524, 0xFF1A2540, hover[i]), a));
                if (hover[i] > 0.01f) {
                    Draw.gradient(ctx, width / 2f - 40 * hover[i], by + 21.5f, 80 * hover[i], 1.8f, 0.8f,
                        Draw.alpha(Draw.accent(), a), Draw.alpha(Draw.accent2(), a));
                }
                Draw.text(ctx, items[i], (width - Draw.width(items[i])) / 2, (int) by + 8, Draw.alpha(0xFFEAF2FF, a));
            }
        }

        String license = Lang.t("license");
        Draw.text(ctx, license, (width - Draw.width(license)) / 2, height - 14, Draw.alpha(0xFF6B7C99, menuAlpha));
        introDone = !intro || time >= 1.8f;
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (button != 0 || !introDone) return false;
        for (int i = 0; i < 6; i++) {
            if (!over(mx, my, i)) continue;
            switch (i) {
                case 0 -> client.setScreen(new SelectWorldScreen(this));
                case 1 -> client.setScreen(new MultiplayerScreen(this));
                case 2 -> client.setScreen(new OptionsScreen(this, client.options));
                case 3 -> client.setScreen(new ClickGui());
                case 4 -> { classic = true; client.setScreen(new net.minecraft.client.gui.screen.TitleScreen()); }
                default -> client.scheduleStop();
            }
            return true;
        }
        return false;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
}
