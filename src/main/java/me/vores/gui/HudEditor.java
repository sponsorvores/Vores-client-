package me.vores.gui;

import me.vores.Config;
import me.vores.module.*;
import me.vores.module.Module;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

public class HudEditor extends Screen {
    private final Screen parent;
    private HudModule drag;
    private float grabX, grabY;
    private boolean guideX, guideY;

    public HudEditor(Screen parent) {
        super(Text.literal("Ekran Düzenleyici"));
        this.parent = parent;
    }

    private HudModule at(double mx, double my) {
        for (int i = Modules.ALL.size() - 1; i >= 0; i--) {
            if (Modules.ALL.get(i) instanceof HudModule h && h.on()
                    && mx >= h.x && my >= h.y && mx < h.x + h.width * h.scale && my < h.y + h.height * h.scale) return h;
        }
        return null;
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        ctx.fill(0, 0, width, height, 0x60000000);
        if (guideX) ctx.fill(width / 2, 0, width / 2 + 1, height, Draw.accent());
        if (guideY) ctx.fill(0, height / 2, width, height / 2 + 1, Draw.accent());
        HudModule over = drag != null ? drag : at(mouseX, mouseY);
        for (Module m : Modules.ALL) {
            if (m instanceof HudModule h && h.on()) {
                ctx.drawBorder((int) h.x - 1, (int) h.y - 1, (int) (h.width * h.scale) + 2, (int) (h.height * h.scale) + 2,
                    h == over ? Draw.accent2() : 0x50FFFFFF);
            }
        }
        String help = over == null ? "Sürükle: taşı  Tekerlek: boyut  Sağ tık: kapat  ESC: geri"
            : over.name + "  •  " + Math.round(over.scale * 100) + "%";
        int w = Draw.width(help) + 20;
        Draw.round(ctx, (width - w) / 2f, height - 30, w, 18, 7, 0xF0070B14);
        Draw.text(ctx, help, (width - w) / 2 + 10, height - 25, 0xFFEAF2FF);
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        HudModule h = at(mx, my);
        if (h == null) return false;
        if (button == 1) h.setEnabled(false);
        else {
            drag = h;
            grabX = (float) mx - h.x;
            grabY = (float) my - h.y;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (drag == null) return false;
        float w = drag.width * drag.scale, h = drag.height * drag.scale;
        float x = (float) mx - grabX, y = (float) my - grabY;
        guideX = Math.abs(x + w / 2 - width / 2f) < 5;
        guideY = Math.abs(y + h / 2 - height / 2f) < 5;
        if (guideX) x = (width - w) / 2;
        if (guideY) y = (height - h) / 2;
        if (x < 5) x = 2;
        if (y < 5) y = 2;
        if (x + w > width - 5) x = width - w - 2;
        if (y + h > height - 5) y = height - h - 2;
        drag.x = x;
        drag.y = y;
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        drag = null;
        guideX = guideY = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        HudModule h = at(mx, my);
        if (h == null) return false;
        h.scale = Math.max(0.5f, Math.min(3, h.scale + (float) Math.signum(vertical) * 0.1f));
        return true;
    }

    @Override
    public void close() { client.setScreen(parent); }

    @Override
    public void removed() { Config.save(); }

    @Override
    public boolean shouldPause() { return false; }
}
