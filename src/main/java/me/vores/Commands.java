package me.vores;

import com.mojang.brigadier.arguments.StringArgumentType;
import me.vores.module.HudModule;
import me.vores.module.Module;
import me.vores.module.Modules;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import java.nio.file.Files;
import java.util.function.BiConsumer;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

public final class Commands {
    private static void say(FabricClientCommandSource s, String message) {
        s.sendFeedback(Text.literal("§b[Vores] §f" + message));
    }

    private static com.mojang.brigadier.builder.LiteralArgumentBuilder<FabricClientCommandSource> named(
            String word, BiConsumer<FabricClientCommandSource, String> action) {
        return literal(word).then(argument("ad", StringArgumentType.greedyString()).executes(c -> {
            action.accept(c.getSource(), StringArgumentType.getString(c, "ad"));
            return 1;
        }));
    }

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, access) -> {
            dispatcher.register(literal("wp")
                .then(named("ekle", (s, n) -> say(s, Waypoints.addHere(MinecraftClient.getInstance(), n) + " eklendi")))
                .then(named("sil", (s, n) -> say(s, Waypoints.remove(MinecraftClient.getInstance(), n) ? n + " silindi" : "Bulunamadı")))
                .then(literal("liste").executes(c -> {
                    for (Waypoints.Point p : Waypoints.here(MinecraftClient.getInstance())) {
                        say(c.getSource(), p.name() + ": " + p.x() + " " + p.y() + " " + p.z());
                    }
                    return 1;
                })));
            dispatcher.register(literal("vores")
                .then(named("kaydet", (s, n) -> { Config.save(Config.profile(n)); say(s, "Profil kaydedildi: " + n); }))
                .then(named("yukle", (s, n) -> {
                    if (!Files.exists(Config.profile(n))) { say(s, "Profil yok: " + n); return; }
                    Config.load(Config.profile(n));
                    Config.save();
                    say(s, "Profil yüklendi: " + n);
                }))
                .then(literal("hepsinikapat").executes(c -> {
                    for (Module m : Modules.ALL) if (!(m instanceof HudModule)) m.setEnabled(false);
                    Modules.THEME.setEnabled(true);
                    say(c.getSource(), "HUD dışındaki modüller kapatıldı");
                    return 1;
                }))
                .then(literal("koordinat").executes(c -> {
                    var p = c.getSource().getPlayer().getBlockPos();
                    MinecraftClient.getInstance().keyboard.setClipboard(p.getX() + " " + p.getY() + " " + p.getZ());
                    say(c.getSource(), "Koordinat panoya kopyalandı");
                    return 1;
                })));
        });
    }
}
