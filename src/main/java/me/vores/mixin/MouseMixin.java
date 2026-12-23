package me.vores.mixin;

import me.vores.Stats;
import me.vores.VoresClient;
import me.vores.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public class MouseMixin {
    @Inject(method = "onMouseButton", at = @At("HEAD"))
    private void vores$count(long window, int button, int action, int mods, CallbackInfo ci) {
        if (action != 1 || MinecraftClient.getInstance().currentScreen != null) return;
        if (button == 0) Stats.LEFT.addLast(System.currentTimeMillis());
        if (button == 1) Stats.RIGHT.addLast(System.currentTimeMillis());
    }

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void vores$zoomScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (MinecraftClient.getInstance().currentScreen == null && Modules.ZOOM.on()
                && Modules.ZOOM_SCROLL.value && VoresClient.zoomKey.isPressed()) {
            Modules.ZOOM_FACTOR.set(Modules.ZOOM_FACTOR.value + (float) Math.signum(vertical) * 0.5f);
            ci.cancel();
        }
    }
}
