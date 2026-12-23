package me.vores;

import me.vores.module.Modules;
import java.util.HashMap;
import java.util.Map;

public final class Lang {
    private static final Map<String, String[]> T = new HashMap<>();
    static {
        put("menu", "Menü", "Menu");
        put("search", "Modül ara...", "Search modules...");
        put("all", "Hepsi", "All");
        put("on", "Açık", "On");
        put("off", "Kapalı", "Off");
        put("fav", "Favoriler", "Favorites");
        put("settings", "Ayarlar", "Settings");
        put("bind", "Tuş ata...", "Bind key...");
        put("reset", "Sıfırla", "Reset");
        put("enabled", "açıldı", "enabled");
        put("disabled", "kapatıldı", "disabled");
        put("saved", "kaydedildi", "saved");
        put("single", "Tek Oyunculu", "Singleplayer");
        put("multi", "Çok Oyunculu", "Multiplayer");
        put("options", "Ayarlar", "Options");
        put("client", "VoresClient", "VoresClient");
        put("classic", "Klasik Menü", "Classic Menu");
        put("quit", "Çıkış", "Quit");
        put("edit_hud", "Ekranı Düzenle", "Edit HUD");
        put("hit", "İsabet!", "Hit!");
        put("armor_warn", "Zırh kırılmak üzere!", "Armor breaking!");
        put("low_hp", "Can az!", "Low health!");
        put("license", "© 2026 Vores · Ultra Lisans · İzinsiz satış ve dağıtım yasaktır",
            "© 2026 Vores · Ultra License · Unauthorized sale & distribution prohibited");
    }

    private static void put(String k, String tr, String en) { T.put(k, new String[]{tr, en}); }

    public static String t(String key) {
        String[] v = T.get(key);
        if (v == null) return key;
        return Modules.LANG.index == 0 ? v[0] : v[1];
    }

    public static boolean tr() { return Modules.LANG.index == 0; }
}
