package me.vores.mixin;

import me.vores.module.Extras;
import me.vores.module.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvents;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

@Mixin(ChatHud.class)
public class ChatMixin {
    @ModifyVariable(method = "addMessage(Lnet/minecraft/text/Text;Lnet/minecraft/network/message/MessageSignatureData;Lnet/minecraft/client/gui/hud/MessageIndicator;)V",
        at = @At("HEAD"), argsOnly = true)
    private Text vores$timestamp(Text message) {
        MinecraftClient mc = MinecraftClient.getInstance();
        String raw = message.getString(), me = mc.getSession().getUsername();
        // skip our own "<name> ..." lines
        if (Extras.MENTION.on() && raw.contains(me) && !raw.startsWith("<" + me + ">")) {
            mc.getSoundManager().play(PositionedSoundInstance.master(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 1f));
        }
        if (!Modules.TIMESTAMPS.on()) return message;
        String time = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
        return Text.literal("§8[" + time + "] §r").append(message);
    }
}
