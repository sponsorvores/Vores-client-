package me.vores.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import me.vores.module.Modules;
import net.minecraft.client.render.LightmapTextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(LightmapTextureManager.class)
public class LightmapMixin {
    @ModifyExpressionValue(method = "update",
        slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/option/GameOptions;getGamma()Lnet/minecraft/client/option/SimpleOption;")),
        at = @At(value = "INVOKE", target = "Ljava/lang/Double;floatValue()F", ordinal = 0))
    private float vores$fullbright(float gamma) {
        return Modules.FULLBRIGHT.on() ? 16f : gamma;
    }
}
