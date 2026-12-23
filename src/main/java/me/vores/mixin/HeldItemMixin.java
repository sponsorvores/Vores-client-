package me.vores.mixin;

import me.vores.module.Extras;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HeldItemMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void vores$before(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
            ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        if (!Extras.VIEWMODEL.on()) return;
        float side = hand == Hand.MAIN_HAND ? 1 : -1;
        matrices.translate(Extras.HAND_X.value * side, Extras.HAND_Y.value, Extras.HAND_Z.value);
        float s = Extras.HAND_SCALE.value;
        matrices.scale(s, s, s);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void vores$after(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
            ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
