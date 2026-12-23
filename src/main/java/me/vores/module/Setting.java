package me.vores.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public abstract class Setting {
    public final String name;
    protected Setting(String name) { this.name = name; }
    public abstract JsonElement save();
    public abstract void load(JsonElement e);

    public static final class Bool extends Setting {
        public boolean value;
        public Bool(String name, boolean value) { super(name); this.value = value; }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { value = e.getAsBoolean(); }
    }

    public static final class Slider extends Setting {
        public final float min, max, step;
        public float value;
        public Slider(String name, float value, float min, float max, float step) {
            super(name); this.value = value; this.min = min; this.max = max; this.step = step;
        }
        public void set(float v) { value = Math.max(min, Math.min(max, Math.round(v / step) * step)); }
        public String text() { return step >= 1 ? String.valueOf(Math.round(value)) : String.format("%.2f", value); }
        public JsonElement save() { return new JsonPrimitive(value); }
        public void load(JsonElement e) { set(e.getAsFloat()); }
    }

    public static final class Mode extends Setting {
        public final String[] options;
        public int index;
        public Mode(String name, int index, String... options) { super(name); this.index = index; this.options = options; }
        public String get() { return options[index]; }
        public void cycle(int dir) { index = Math.floorMod(index + dir, options.length); }
        public JsonElement save() { return new JsonPrimitive(index); }
        public void load(JsonElement e) { index = Math.floorMod(e.getAsInt(), options.length); }
    }
}
