package me.vores.mixin;

import me.vores.module.Extras;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleManager;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleType;
import net.minecraft.particle.ParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ParticleManager.class)
public class ParticleMixin {
    @Inject(method = "addParticle(Lnet/minecraft/particle/ParticleEffect;DDDDDD)Lnet/minecraft/client/particle/Particle;",
        at = @At("HEAD"), cancellable = true)
    private void vores$filter(ParticleEffect effect, double x, double y, double z, double vx, double vy, double vz,
            CallbackInfoReturnable<Particle> cir) {
        if (!Extras.PARTICLES.on()) return;
        ParticleType<?> t = effect.getType();
        boolean hide = Extras.P_EXPLOSION.value && (t == ParticleTypes.EXPLOSION || t == ParticleTypes.EXPLOSION_EMITTER)
            || Extras.P_SMOKE.value && (t == ParticleTypes.SMOKE || t == ParticleTypes.LARGE_SMOKE || t == ParticleTypes.CAMPFIRE_COSY_SMOKE)
            || Extras.P_CRIT.value && (t == ParticleTypes.CRIT || t == ParticleTypes.ENCHANTED_HIT)
            || Extras.P_TOTEM.value && t == ParticleTypes.TOTEM_OF_UNDYING
            || Extras.P_RAIN.value && t == ParticleTypes.RAIN
            || Extras.P_PORTAL.value && (t == ParticleTypes.PORTAL || t == ParticleTypes.REVERSE_PORTAL)
            || Extras.P_FLAME.value && (t == ParticleTypes.FLAME || t == ParticleTypes.SOUL_FIRE_FLAME)
            || Extras.P_POTION.value && t == ParticleTypes.ENTITY_EFFECT;
        if (hide) cir.setReturnValue(null);
    }
}
