package me.vores.gui;

import me.vores.Config;
import me.vores.VoresClient;
import me.vores.module.*;
import me.vores.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ClickGui extends Screen {
    private static final int SIDE = 92, TOP = 34, CARD = 36, GAP = 6, ROW = 24, TAB = 22, CHIPS = 18;
    private String[] filters() { return new String[]{me.vores.Lang.t("all"), me.vores.Lang.t("on"), me.vores.Lang.t("off")}; }
    private static int filter;
    private static final int TEXT = 0xFFEAF2FF, MUTED = 0xFF7F91AD;
    private static Category category = Category.HUD;

    private final Map<String, Float> anim = new HashMap<>();
    private final Map<String, float[]> pos = new HashMap<>();
    private Category searchIn;
    private Module rippled;
    private long rippleAt, closing;
    private final long opened = System.currentTimeMillis();
    private long last = opened, switched = opened;
    private float dt, scroll, scrollTarget, tabY = -1;
    private String search = "";
    private Module selected;
    private boolean binding;
    private Setting.Slider sliding;
    private int px, py, pw, ph;

    public ClickGui() { super(Text.literal("VoresClient")); }

    private float anim(String key, float target) {
        float v = Draw.approach(anim.getOrDefault(key, 0f), target, dt);
        anim.put(key, v);
        return v;
    }

    private static float ease(float t) {
        t = Math.max(0, Math.min(1, t));
        return 1 - (1 - t) * (1 - t) * (1 - t);
    }

    private static boolean inside(double mx, double my, float x, float y, float w, float h) {
        return mx >= x && my >= y && mx < x + w && my < y + h;
    }

    private void layout() {
        pw = Math.min(440, width - 16);
        ph = Math.min(264, height - 16);
        px = (width - pw) / 2;
        float open = ease((System.currentTimeMillis() - opened) / 1000f * Modules.ANIM_SPEED.value / 0.35f);
        py = (height - ph) / 2;
    }

    private List<Module> visible() {
        List<Module> out = new ArrayList<>();
        Locale tr = Locale.forLanguageTag("tr");
        String q = search.toLowerCase(tr);
        for (Module m : Modules.ALL) {
            boolean inTab = category == Category.FAVORITE ? m.favorite : m.category == category;
            boolean hit = q.isEmpty() ? inTab : (m.name + " " + m.description).toLowerCase(tr).contains(q) && (searchIn == null || m.category == searchIn);
            if (hit && (filter == 0 || m.on() == (filter == 1))) out.add(m);
        }
        out.sort((a, b) -> Boolean.compare(b.favorite, a.favorite));
        return out;
    }

    private boolean perfPage() { return selected == null && category == Category.PERFORMANCE && search.isEmpty(); }

    private int columns() { return pw - SIDE >= 300 ? 2 : 1; }
    private int cardW() { return (pw - SIDE - GAP * (columns() + 1)) / columns(); }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        dt = Math.min((now - last) / 1000f, 0.05f);
        last = now;
        float open = ease((now - opened) / 250f);
        // blur disabled for sharp GUI
        ctx.fill(0, 0, width, height, Draw.alpha(0xE0000308, open));
        if (Modules.PARTICLES.value) particles(ctx, (now - opened) / 1000f, open);
        layout();

        float speed = Modules.ANIM_SPEED.value;
        float t = Math.min(1, (now - opened) * speed / 320f);
        if (closing > 0) t = 1 - Math.min(1, (now - closing) * speed / 160f);
        if (closing > 0 && t <= 0) { super.close(); return; }
        int mode = Modules.TRANSITION.index;
        float u = t - 1;
        float e = mode == 0 && closing == 0 ? 1 + 2.4f * u * u * u + 1.4f * u * u : ease(t);
        // no scale zoom — keeps GUI pixel-sharp on mobile
        float slide = mode == 2 ? (1 - e) * height : 0;
        ctx.getMatrices().push();
        ctx.getMatrices().translate(0, slide, 0);

        Draw.shadow(ctx, px, py, pw, ph, 10, Draw.accent());
        float radius = Modules.MENU_RADIUS.value, alpha = Modules.MENU_OPACITY.value;
        Draw.round(ctx, px, py, pw, ph, radius, Draw.alpha(0xFF080C16, alpha));
        Draw.round(ctx, px, py, SIDE, ph, radius, Draw.alpha(0xFF0B111F, alpha));

        float sweep = (now % 2600) / 2600f;
        Draw.gradient(ctx, px + 10 + (pw - 90) * sweep, py, 70, 1.5f, 0.7f, Draw.alpha(Draw.accent(), 0.1f), Draw.accent2());
        Draw.gradient(ctx, px + 10, py + 11, 10, 10, 3, Draw.accent(), Draw.accent2());
        Draw.text(ctx, "VoresClient", px + 25, py + 12, TEXT);

        float target = py + TOP + category.ordinal() * TAB;
        tabY = tabY < 0 ? target : Draw.approach(tabY, target, dt);
        Draw.gradient(ctx, px + 6, tabY, SIDE - 12, 20, 6, Draw.alpha(Draw.accent(), 0.95f), Draw.alpha(Draw.accent(), 0.35f));
        for (Category c : Category.values()) {
            int y = py + TOP + c.ordinal() * TAB;
            float h = anim("tab" + c.name(), inside(mouseX, mouseY, px + 6, y, SIDE - 12, 20) ? 1 : 0);
            Draw.text(ctx, c.title, px + 14 + Math.round(h * 3), y + 6, c == category || c == searchIn ? 0xFFFFFFFF : Draw.mix(MUTED, TEXT, h));
        }

        float hover = anim("edit", inside(mouseX, mouseY, px + 6, py + ph - 26, SIDE - 12, 20) ? 1 : 0);
        Draw.round(ctx, px + 6, py + ph - 26, SIDE - 12, 20, 6, Draw.mix(0xFF141D30, 0xFF22304C, hover));
        Draw.text(ctx, "Ekranı Düzenle", px + 14, py + ph - 20, TEXT);

        int sx = px + SIDE + GAP, sw = pw - SIDE - GAP * 2;
        Draw.round(ctx, sx, py + 7, sw, 20, 7, 0xFF111829);
        boolean blink = now / 500 % 2 == 0;
        Draw.text(ctx, search.isEmpty() ? me.vores.Lang.t("search") : search + (blink ? "|" : ""), sx + 8, py + 13, search.isEmpty() ? MUTED : TEXT);
        long on = Modules.ALL.stream().filter(Module::on).count();
        String stats = on + " / " + Modules.ALL.size() + " açık";
        Draw.text(ctx, stats, sx + sw - Draw.width(stats) - 8, py + 13, MUTED);

        if (selected == null && !perfPage()) {
            String[] FILTERS = filters();
            for (int i = 0; i < FILTERS.length; i++) {
                int cx = sx + i * 48;
                float a = anim("chip" + i, filter == i ? 1 : 0);
                Draw.round(ctx, cx, py + TOP - 3, 44, 14, 7, Draw.mix(0xFF111829, Draw.accent(), a * 0.8f));
                Draw.text(ctx, FILTERS[i], cx + (44 - Draw.width(FILTERS[i])) / 2, py + TOP, Draw.mix(MUTED, 0xFFFFFFFF, a));
            }
        }
        ctx.enableScissor(px + SIDE, py + TOP - 2 + (selected == null && !perfPage() ? CHIPS : 0), px + pw, py + ph - 4);
        if (perfPage()) Perf.draw(ctx, sx + (1 - ease((now - switched) / 220f)) * 30, py + TOP - 1, sw, mouseX, mouseY);
        else if (selected == null) cards(ctx, mouseX, mouseY, now);
        else settings(ctx, mouseX, mouseY, now);
        ctx.disableScissor();
        ctx.getMatrices().pop();
    }

    private void particles(DrawContext ctx, float time, float open) {
        for (int i = 0; i < 48; i++) {
            float x = (float) ((i * 97 + Math.sin(time * 0.6 + i) * 18 + width) % width);
            float y = height - (i * 53 + time * (8 + i % 5 * 5)) % (height + 8);
            float size = 1 + i % 3 * 0.6f;
            Draw.round(ctx, x, y, size, size, size / 2, Draw.alpha(i % 4 == 0 ? Draw.accent2() : Draw.accent(), 0.45f * open));
        }
    }

    private void cards(DrawContext ctx, int mouseX, int mouseY, long now) {
        List<Module> list = visible();
        int cols = columns(), cw = cardW();
        float max = Math.max(0, ((list.size() + cols - 1) / cols) * (CARD + GAP) - (ph - TOP - CHIPS - 6));
        scrollTarget = Math.max(0, Math.min(max, scrollTarget));
        scroll = Draw.approach(scroll, scrollTarget, dt);
        for (int i = 0; i < list.size(); i++) {
            Module m = list.get(i);
            float in = ease((now - switched - Math.min(i, 12) * 25) / 220f * Modules.ANIM_SPEED.value);
            float x = px + SIDE + GAP + i % cols * (cw + GAP);
            int slot = i;
            // cards glide to their new slot when favorites or filters reorder the list
            float[] p = pos.computeIfAbsent(m.id, k -> new float[]{px + SIDE + GAP + slot % cols * (cw + GAP), slot / cols * (CARD + GAP)});
            p[0] = Draw.approach(p[0], x, dt);
            p[1] = Draw.approach(p[1], i / cols * (CARD + GAP), dt);
            x = p[0];
            float y = py + TOP + CHIPS + p[1] - scroll + (1 - in) * 14;
            if (y > py + ph || y + CARD < py + TOP) continue;
            float h = anim("card" + m.id, inside(mouseX, mouseY, x, y, cw, CARD) ? 1 : 0);
            float t = anim("on" + m.id, m.on() ? 1 : 0);
            if (h > 0.02f) Draw.shadow(ctx, x, y - h, cw, CARD, 7, Draw.alpha(Draw.accent(), h));
            Draw.round(ctx, x, y - h, cw, CARD, 7, Draw.alpha(Draw.mix(0xFF101727, 0xFF18223A, h), in));
            if (t > 0.01f) Draw.gradient(ctx, x + 8, y + CARD - 2.5f - h, (cw - 16) * t, 1.5f, 0.7f, Draw.accent(), Draw.accent2());
            Draw.text(ctx, Draw.trim(m.name, cw - 52), (int) x + 8, (int) (y - h) + 7, Draw.alpha(Draw.mix(0xFFB6C2D6, 0xFFFFFFFF, t), in));
            Draw.text(ctx, Draw.trim(m.description, cw - 16), (int) x + 8, (int) (y - h) + 20, Draw.alpha(MUTED, in));
            toggle(ctx, x + cw - 28, y + 6 - h, t);
            float fav = anim("fav" + m.id, m.favorite ? 1 : 0);
            Draw.text(ctx, "★", (int) (x + cw - 41), (int) (y - h) + 7, Draw.alpha(Draw.mix(0xFF3A4662, 0xFFFFC94D, fav), in));
            float age = (now - rippleAt) / 420f;
            if (m == rippled && age < 1) {
                float grow = ease(age);
                Draw.round(ctx, x + cw / 2f * (1 - grow), y - h + CARD / 2f * (1 - grow), cw * grow, CARD * grow, 7, Draw.alpha(Draw.accent2(), 0.3f * (1 - age)));
            }
        }
        if (list.isEmpty()) Draw.text(ctx, category == Category.FAVORITE && search.isEmpty() ? "Orta tık ile favori ekle" : "Sonuç yok", px + SIDE + 14, py + TOP + 8, MUTED);
    }

    private void toggle(DrawContext ctx, float x, float y, float t) {
        Draw.round(ctx, x, y, 20, 11, 5.5f, Draw.mix(0xFF28324A, Draw.accent(), t));
        Draw.round(ctx, x + 1.5f + t * 9, y + 1.5f, 8, 8, 4, 0xFFFFFFFF);
    }

    /** Settings rows: every setting, then the key bind row. */
    private float rowY(int i) { return py + TOP + 30 + i * ROW - scroll; }

    private void settings(DrawContext ctx, int mouseX, int mouseY, long now) {
        int x = px + SIDE + GAP, w = pw - SIDE - GAP * 2;
        float max = Math.max(0, 30 + (selected.settings.size() + 1) * ROW - (ph - TOP - 6));
        scrollTarget = Math.max(0, Math.min(max, scrollTarget));
        scroll = Draw.approach(scroll, scrollTarget, dt);
        x += Math.round((1 - ease((now - switched) / 220f)) * 30);
        Draw.text(ctx, "< " + selected.name, x + 4, (int) (py + TOP + 8 - scroll), TEXT);
        if (selected.category != Category.CLIENT) {
            toggle(ctx, x + w - 28, py + TOP + 6 - scroll, anim("on" + selected.id, selected.on() ? 1 : 0));
        }
        for (int i = 0; i <= selected.settings.size(); i++) {
            float y = rowY(i);
            boolean bindRow = i == selected.settings.size();
            if (bindRow && selected.category == Category.CLIENT) break;
            Draw.round(ctx, x, y, w, ROW - 3, 6, 0xFF101727);
            int ty = (int) y + 6;
            if (bindRow) {
                Draw.text(ctx, "Aç/kapa tuşu", x + 8, ty, TEXT);
                String key = binding ? "Bir tuşa bas..." : selected.key < 0 ? "Yok"
                    : InputUtil.Type.KEYSYM.createFromCode(selected.key).getLocalizedText().getString();
                Draw.text(ctx, key, x + w - 8 - Draw.width(key), ty, binding ? Draw.accent2() : MUTED);
                continue;
            }
            Setting s = selected.settings.get(i);
            Draw.text(ctx, s.name, x + 8, ty, TEXT);
            if (s instanceof Setting.Bool b) {
                toggle(ctx, x + w - 28, y + 5, anim(selected.id + s.name, b.value ? 1 : 0));
            } else if (s instanceof Setting.Mode mode) {
                String v = "< " + mode.get() + " >";
                Draw.text(ctx, v, x + w - 8 - Draw.width(v), ty, Draw.accent2());
            } else if (s instanceof Setting.Slider sl) {
                int bx = x + w - 116;
                if (sliding == sl) sl.set(sl.min + (sl.max - sl.min) * Math.max(0, Math.min(1, (mouseX - bx) / 80f)));
                float t = anim(selected.id + s.name, (sl.value - sl.min) / (sl.max - sl.min));
                Draw.round(ctx, bx, y + 9, 80, 3, 1.5f, 0xFF28324A);
                Draw.gradient(ctx, bx, y + 9, 80 * t, 3, 1.5f, Draw.accent(), Draw.accent2());
                Draw.round(ctx, bx + 80 * t - 4, y + 6.5f, 8, 8, 4, 0xFFFFFFFF);
                Draw.text(ctx, sl.text(), x + w - 8 - Draw.width(sl.text()), ty, MUTED);
            }
        }
    }

    private void open(Module m) {
        selected = m;
        binding = false;
        scroll = scrollTarget = 0;
        switched = System.currentTimeMillis();
        pos.clear();
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (Category c : Category.values()) {
            if (inside(mx, my, px + 6, py + TOP + c.ordinal() * TAB, SIDE - 12, 20)) {
                click();
                if (!search.isEmpty() && c != Category.PERFORMANCE) searchIn = searchIn == c || c == Category.FAVORITE ? null : c;
                else { category = c; search = ""; searchIn = null; }
                open(null);
                return true;
            }
        }
        if (inside(mx, my, px + 6, py + ph - 26, SIDE - 12, 20)) {
            client.setScreen(new HudEditor(this));
            return true;
        }
        if (!inside(mx, my, px + SIDE, py + TOP - 2, pw - SIDE, ph - TOP - 2)) return false;
        if (perfPage()) {
            if (!Perf.click(mx, my, px + SIDE + GAP, py + TOP - 1, pw - SIDE - GAP * 2)) return false;
            click();
            return true;
        }
        if (selected == null) {
            if (my < py + TOP - 2 + CHIPS) {
                for (int i = 0; i < 3; i++) {
                    if (inside(mx, my, px + SIDE + GAP + i * 48, py + TOP - 3, 44, 14)) {
                        filter = i;
                        click();
                        open(null);
                    }
                }
                return true;
            }
            List<Module> list = visible();
            int cols = columns(), cw = cardW();
            for (int i = 0; i < list.size(); i++) {
                float x = px + SIDE + GAP + i % cols * (cw + GAP);
                float y = py + TOP + CHIPS + i / cols * (CARD + GAP) - scroll;
                if (!inside(mx, my, x, y, cw, CARD)) continue;
                Module m = list.get(i);
                click();
                if (button == 2 || inside(mx, my, x + cw - 44, y + 3, 14, 15)) m.favorite = !m.favorite;
                else if (button == 1 || m.category == Category.CLIENT) open(m);
                else { flip(m); rippled = m; rippleAt = System.currentTimeMillis(); }
                return true;
            }
            return false;
        }
        int x = px + SIDE + GAP, w = pw - SIDE - GAP * 2;
        if (inside(mx, my, x, py + TOP - scroll, w, 26)) {
            if (inside(mx, my, x + w - 32, py + TOP - scroll, 32, 26) && selected.category != Category.CLIENT) flip(selected);
            else open(null);
            return true;
        }
        for (int i = 0; i <= selected.settings.size(); i++) {
            if (!inside(mx, my, x, rowY(i), w, ROW - 3)) continue;
            if (i == selected.settings.size()) {
                binding = selected.category != Category.CLIENT;
                return true;
            }
            Setting s = selected.settings.get(i);
            if (s instanceof Setting.Bool b) b.value = !b.value;
            else if (s instanceof Setting.Mode m) m.cycle(button == 1 ? -1 : 1);
            else if (s instanceof Setting.Slider sl) sliding = sl;
            return true;
        }
        return false;
    }

    private void click() {
        if (Modules.SOUNDS.value) client.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.UI_BUTTON_CLICK, 1.4f));
    }

    private void flip(Module m) {
        m.toggle();
        Hud.toast(m.name + (m.on() ? " açıldı" : " kapatıldı"));
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        sliding = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        scrollTarget -= (float) vertical * 28;
        return true;
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        boolean menuLetter = search.isEmpty() && VoresClient.menuKey.getBoundKeyLocalizedText().getString().equalsIgnoreCase(String.valueOf(chr));
        if (!binding && !menuLetter && search.length() < 24 && chr >= ' ') {
            search += chr;
            open(null);
        }
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (binding) {
            selected.key = keyCode == GLFW.GLFW_KEY_ESCAPE || keyCode == GLFW.GLFW_KEY_DELETE ? -1 : keyCode;
            selected.keyDown = true;
            binding = false;
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) {
            search = search.substring(0, search.length() - 1);
            open(null);
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE && selected != null) {
            open(null);
            return true;
        }
        if (search.isEmpty() && VoresClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void close() { if (closing == 0) closing = System.currentTimeMillis(); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
