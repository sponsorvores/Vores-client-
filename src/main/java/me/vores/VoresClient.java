package me.vores;

import me.vores.gui.ClickGui;
import me.vores.gui.Alerts;
import me.vores.gui.Hud;
import me.vores.gui.MainMenu;
import net.minecraft.client.gui.screen.TitleScreen;
import me.vores.module.Module;
import me.vores.module.Modules;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class VoresClient implements ClientModInitializer {
    public static final Logger LOG = LoggerFactory.getLogger("VoresClient");
    public static KeyBinding menuKey, zoomKey, waypointKey;
    private boolean cinematic;
    private boolean dead;

    @Override
    public void onInitializeClient() {
        Modules.init();
        Config.load();
        Waypoints.load();
        Commands.register();
        waypointKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("VORES Konum İşareti", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_B, "VORESclient"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("VORES Menü", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_X, "VORESclient"));
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding("VORES Zoom", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_C, "VORESclient"));
        HudRenderCallback.EVENT.register((ctx, tick) -> Hud.render(ctx));
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        AttackEntityCallback.EVENT.register((player, world, hand, entity, hit) -> {
            MinecraftClient mc = MinecraftClient.getInstance();
            if (world.isClient && entity instanceof LivingEntity living && living.hurtTime == 0 && mc.crosshairTarget != null) {
                Stats.hit(player.getEyePos().distanceTo(mc.crosshairTarget.getPos()));
                Alerts.hit();
            }
            return ActionResult.PASS;
        });
    }

    private void tick(MinecraftClient mc) {
        while (menuKey.wasPressed()) {
            if (mc.currentScreen == null) mc.setScreen(new ClickGui());
        }
        while (waypointKey.wasPressed()) {
            if (mc.player != null) Hud.toast(Waypoints.addHere(mc, null) + " kaydedildi");
        }
        if (Modules.MAIN_MENU.value && !MainMenu.classic && mc.currentScreen instanceof TitleScreen) mc.setScreen(new MainMenu());
        boolean wantCinematic = Modules.ZOOM.on() && Modules.ZOOM_CINEMATIC.value && zoomKey.isPressed();
        if (wantCinematic != cinematic) mc.options.smoothCameraEnabled = cinematic = wantCinematic;
        Stats.tick(mc);
        for (Module m : Modules.ALL) {
            if (m.key >= 0) {
                boolean down = InputUtil.isKeyPressed(mc.getWindow().getHandle(), m.key);
                if (down && !m.keyDown && mc.currentScreen == null) {
                    m.toggle();
                    Hud.toast(m.name + (m.on() ? " açıldı" : " kapatıldı"));
                    Config.save();
                }
                m.keyDown = down;
            }
            if (mc.player != null) m.tick(mc);
        }
        boolean nowDead = mc.player != null && mc.player.isDead();
        if (nowDead && !dead && Modules.DEATHPOS.on()) {
            BlockPos p = mc.player.getBlockPos();
            Waypoints.add(mc, "Ölüm", p);
            mc.inGameHud.getChatHud().addMessage(Text.literal("§b[Vores] §fÖldüğün yer: " + p.getX() + " " + p.getY() + " " + p.getZ()));
        }
        dead = nowDead;
    }
}
