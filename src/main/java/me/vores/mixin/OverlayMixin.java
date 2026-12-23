package me.vores.mixin;

import me.vores.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public class OverlayMixin {
    @Inject(method = "renderFireOverlay", at = @At("HEAD"))
    private static void vores$lower(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.push();
        if (Modules.LOWFIRE.on()) matrices.translate(0, -Modules.FIRE_HEIGHT.value, 0);
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"))
    private static void vores$restore(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        matrices.pop();
    }

    @Inject(method = "renderUnderwaterOverlay", at = @At("HEAD"), cancellable = true)
    private static void vores$water(MinecraftClient client, MatrixStack matrices, CallbackInfo ci) {
        if (Modules.NOWATER.on()) ci.cancel();
    }
}
