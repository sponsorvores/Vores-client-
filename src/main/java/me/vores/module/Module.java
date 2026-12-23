package me.vores.module;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class Module {
    public final String id, name, description;
    public final Category category;
    public final List<Setting> settings = new ArrayList<>();
    public int key = -1;
    public boolean favorite;
    public boolean keyDown;
    private boolean enabled;
    private Consumer<MinecraftClient> tick, disable;

    public Module(String id, String name, String description, Category category, boolean enabled) {
        this.id = id; this.name = name; this.description = description;
        this.category = category; this.enabled = enabled;
    }

    public boolean on() { return enabled; }

    public void setEnabled(boolean value) {
        if (enabled == value) return;
        enabled = value;
        if (!value && disable != null) disable.accept(MinecraftClient.getInstance());
    }

    public void toggle() { setEnabled(!enabled); }
    public Module onTick(Consumer<MinecraftClient> c) { tick = c; return this; }
    public Module onDisable(Consumer<MinecraftClient> c) { disable = c; return this; }
    public void tick(MinecraftClient mc) { if (enabled && tick != null) tick.accept(mc); }

    public Setting.Bool bool(String n, boolean v) { Setting.Bool s = new Setting.Bool(n, v); settings.add(s); return s; }
    public Setting.Slider slider(String n, float v, float min, float max, float step) {
        Setting.Slider s = new Setting.Slider(n, v, min, max, step); settings.add(s); return s;
    }
    public Setting.Mode mode(String n, int v, String... o) { Setting.Mode s = new Setting.Mode(n, v, o); settings.add(s); return s; }
}
