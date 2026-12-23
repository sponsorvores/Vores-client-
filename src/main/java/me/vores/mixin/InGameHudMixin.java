package me.vores.mixin;

import me.vores.gui.Hud;
import me.vores.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void vores$crosshair(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!Modules.CROSSHAIR.on() || !mc.options.getPerspective().isFirstPerson() || mc.player.isSpectator()) return;
        Hud.crosshair(context);
        ci.cancel();
    }

    @Inject(method = "renderOverlay", at = @At("HEAD"), cancellable = true)
    private void vores$pumpkin(DrawContext context, Identifier texture, float opacity, CallbackInfo ci) {
        if (Modules.NOPUMPKIN.on() && texture.getPath().contains("pumpkin")) ci.cancel();
    }

    @Inject(method = "renderPortalOverlay", at = @At("HEAD"), cancellable = true)
    private void vores$portal(DrawContext context, float strength, CallbackInfo ci) {
        if (Modules.NOPORTAL.on()) ci.cancel();
    }

    @Inject(method = "renderVignetteOverlay", at = @At("HEAD"), cancellable = true)
    private void vores$vignette(DrawContext context, Entity entity, CallbackInfo ci) {
        if (Modules.NOVIGNETTE.on()) ci.cancel();
    }

    @Inject(method = "renderScoreboardSidebar(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/client/render/RenderTickCounter;)V",
            at = @At("HEAD"), cancellable = true)
    private void vores$scoreboard(DrawContext context, RenderTickCounter counter, CallbackInfo ci) {
        if (Modules.NOSCOREBOARD.on()) ci.cancel();
    }
}
