package me.vores.mixin;

import me.vores.module.Modules;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(World.class)
public class WorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void vores$time(CallbackInfoReturnable<Long> cir) {
        if (((World) (Object) this).isClient && Modules.TIME.on()) {
            cir.setReturnValue(new long[]{23200L, 6000L, 12500L, 18000L}[Modules.TIME_MODE.index]);
        }
    }

    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void vores$rain(float delta, CallbackInfoReturnable<Float> cir) {
        if (((World) (Object) this).isClient && Modules.WEATHER.on()) cir.setReturnValue(Modules.WEATHER_MODE.index == 0 ? 0f : 1f);
    }
}
