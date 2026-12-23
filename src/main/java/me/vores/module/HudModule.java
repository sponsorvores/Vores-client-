package me.vores.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class HudModule extends Module {
    /** Draws at (0,0) and returns {width, height}; {0,0} means nothing to show. */
    public interface Renderer { int[] draw(DrawContext ctx, MinecraftClient mc, HudModule self, boolean preview); }

    public float x, y, scale = 1;
    public int width = 60, height = 14;
    public final Renderer renderer;
    public final Setting.Slider opacity = slider("Arka plan opaklığı", 0.65f, 0, 1, 0.05f);
    public final Setting.Slider radius = slider("Köşe yuvarlaklığı", 4, 0, 8, 1);
    public final Setting.Mode color = mode("Yazı rengi", 0, "Beyaz", "Tema", "Gökkuşağı", "Yeşil", "Kırmızı", "Altın");
    public final Setting.Bool bar = bool("Renk çizgisi", true);
    public final Setting.Bool shadow = bool("Yazı gölgesi", false);

    public HudModule(String id, String name, String description, boolean enabled, float x, float y, Renderer renderer) {
        super(id, name, description, Category.HUD, enabled);
        this.x = x; this.y = y; this.renderer = renderer;
    }
}
