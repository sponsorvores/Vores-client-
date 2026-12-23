package me.vores.mixin;

import me.vores.VoresClient;
import me.vores.module.Extras;
import me.vores.module.Modules;
import net.minecraft.item.ItemStack;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Unique private double vores$zoom = 1;
    @Unique private long vores$last = System.nanoTime();

    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void vores$fov(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> cir) {
        if (!changingFov) return;
        long now = System.nanoTime();
        double dt = Math.min((now - vores$last) / 1e9, 0.05);
        vores$last = now;
        double target = Modules.ZOOM.on() && VoresClient.zoomKey.isPressed() ? 1 / Modules.ZOOM_FACTOR.value : 1;
        if (Modules.ZOOM_SMOOTH.value) vores$zoom += (target - vores$zoom) * (1 - Math.exp(-14 * dt));
        else vores$zoom = target;
        cir.setReturnValue(cir.getReturnValue() * vores$zoom);
    }

    @Inject(method = "showFloatingItem", at = @At("HEAD"), cancellable = true)
    private void vores$totem(ItemStack stack, CallbackInfo ci) {
        if (Extras.NOTOTEM.on()) ci.cancel();
    }

    @Inject(method = "tiltViewWhenHurt", at = @At("HEAD"), cancellable = true)
    private void vores$hurt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (Modules.NOHURTCAM.on()) ci.cancel();
    }
}
