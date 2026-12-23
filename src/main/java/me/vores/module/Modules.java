package me.vores.module;

import me.vores.Stats;
import me.vores.gui.Widgets;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.DeathScreen;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

public final class Modules {
    public static final List<Module> ALL = new ArrayList<>();
    private static int column, row;

    private static <T extends Module> T add(T m) { ALL.add(m); return m; }

    private static HudModule hud(String id, String name, String desc, boolean on, HudModule.Renderer r) {
        HudModule m = add(new HudModule(id, name, desc, on, 4 + column * 112, 4 + row * 16, r));
        if (++row == 14) { row = 0; column++; }
        return m;
    }

    static HudModule text(String id, String name, String desc, boolean on, Function<MinecraftClient, String> value) {
        HudModule m = hud(id, name, desc, on, (ctx, mc, self, preview) -> Widgets.label(ctx, self, value.apply(mc)));
        return m;
    }

    static Module visual(String id, String name, String desc, boolean on) {
        return add(new Module(id, name, desc, Category.VISUAL, on));
    }

    static Module util(String id, String name, String desc, boolean on) {
        return add(new Module(id, name, desc, Category.UTILITY, on));
    }

    static int count(MinecraftClient mc, Item item) { return mc.player.getInventory().count(item); }

    // HUD
    public static final Module FPS = text("fps", "FPS", "Saniyedeki kare sayısı", true, mc -> mc.getCurrentFps() + " FPS");
    public static final Module PING = text("ping", "Ping", "Sunucu gecikmesi", true, mc -> Stats.ping(mc) + " ms");
    public static final Module CPS = text("cps", "CPS", "Sol | sağ tık hızı", true, mc -> Stats.LEFT.size() + " | " + Stats.RIGHT.size() + " CPS");
    public static final Module COORDS = text("coords", "Koordinat", "XYZ konumun", true, mc -> {
        BlockPos p = mc.player.getBlockPos(); return "XYZ " + p.getX() + " " + p.getY() + " " + p.getZ(); });
    public static final Module NETHER = text("nether", "Nether Koordinat", "Diğer boyuttaki karşılığı", false, mc -> {
        boolean nether = mc.world.getRegistryKey().getValue().getPath().equals("the_nether");
        double f = nether ? 8 : 0.125;
        return (nether ? "Overworld " : "Nether ") + (int) Math.floor(mc.player.getX() * f) + " " + (int) Math.floor(mc.player.getZ() * f); });
    public static final Module DIRECTION = text("direction", "Yön", "Baktığın yön", false, mc -> "Yön " + switch (mc.player.getHorizontalFacing()) {
        case NORTH -> "Kuzey (-Z)"; case SOUTH -> "Güney (+Z)"; case EAST -> "Doğu (+X)"; case WEST -> "Batı (-X)"; default -> "-"; });
    public static final Module ANGLE = text("angle", "Açı", "Yaw ve pitch", false, mc ->
        String.format("Yatay %.1f  Dikey %.1f", MathHelper.wrapDegrees(mc.player.getYaw()), mc.player.getPitch()));
    public static final Module BIOME = text("biome", "Biyom", "Bulunduğun biyom", false, mc ->
        mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k -> k.getValue().getPath().replace('_', ' ')).orElse("?"));
    public static final Module LIGHT = text("light", "Işık Seviyesi", "Blok ve gök ışığı", false, mc ->
        "Işık " + mc.world.getLightLevel(LightType.BLOCK, mc.player.getBlockPos()) + " / " + mc.world.getLightLevel(LightType.SKY, mc.player.getBlockPos()));
    public static final Module SPEED = text("speed", "Hız", "Blok/saniye", false, mc -> String.format("%.2f b/s", Stats.speed));
    public static final Module CLOCK = text("clock", "Saat", "Gerçek saat", true, mc -> LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")));
    public static final Module DATE = text("date", "Tarih", "Bugünün tarihi", false, mc -> LocalDate.now().format(DateTimeFormatter.ofPattern("dd.MM.yyyy")));
    public static final Module DAY = text("day", "Oyun Günü", "Dünyadaki gün sayısı", false, mc -> "Gün " + mc.world.getTimeOfDay() / 24000);
    public static final Module GAMETIME = text("gametime", "Oyun Saati", "Minecraft saati", false, mc -> {
        long t = (mc.world.getTimeOfDay() + 6000) % 24000; return String.format("MC %02d:%02d", t / 1000, t % 1000 * 60 / 1000); });
    public static final Module SESSION = text("session", "Oturum Süresi", "Ne kadardır oynuyorsun", false, mc -> Stats.session());
    public static final Module SERVER = text("server", "Sunucu IP", "Bağlı sunucu", false, mc ->
        mc.getCurrentServerEntry() == null ? "Tek oyunculu" : mc.getCurrentServerEntry().address);
    public static final Module PLAYERS = text("players", "Oyuncu Sayısı", "Tab listesindeki oyuncular", false, mc ->
        mc.getNetworkHandler().getPlayerList().size() + " oyuncu");
    public static final Module MEMORY = text("memory", "RAM", "Java bellek kullanımı", false, mc -> {
        Runtime r = Runtime.getRuntime(); return "RAM " + (r.totalMemory() - r.freeMemory()) / 1048576 + " / " + r.maxMemory() / 1048576 + " MB"; });
    public static final Module TOTEM = text("totem", "Totem Sayacı", "Envanterdeki totemler", true, mc -> "Totem " + count(mc, Items.TOTEM_OF_UNDYING));
    public static final Module GAPPLE = text("gapple", "Altın Elma", "Normal | büyülü", false, mc -> "Elma " + count(mc, Items.GOLDEN_APPLE) + " | " + count(mc, Items.ENCHANTED_GOLDEN_APPLE));
    public static final Module ARROWS = text("arrows", "Ok Sayacı", "Envanterdeki oklar", false, mc -> "Ok " + (count(mc, Items.ARROW) + count(mc, Items.SPECTRAL_ARROW) + count(mc, Items.TIPPED_ARROW)));
    public static final Module PEARLS = text("pearls", "İnci Sayacı", "Ender incileri", false, mc -> "İnci " + count(mc, Items.ENDER_PEARL));
    public static final Module CRYSTALS = text("crystals", "Kristal Sayacı", "End kristalleri", false, mc -> "Kristal " + count(mc, Items.END_CRYSTAL));
    public static final Module XPBOTTLES = text("xpbottles", "XP Şişesi", "XP şişeleri", false, mc -> "XP Şişe " + count(mc, Items.EXPERIENCE_BOTTLE));
    public static final Module SLOTS = text("slots", "Boş Yuva", "Envanterdeki boş yer", false, mc ->
        "Boş " + mc.player.getInventory().main.stream().filter(s -> s.isEmpty()).count() + "/36");
    public static final Module FOOD = text("food", "Doygunluk", "Açlık ve doygunluk", false, mc ->
        String.format("Açlık %d  +%.1f", mc.player.getHungerManager().getFoodLevel(), mc.player.getHungerManager().getSaturationLevel()));
    public static final Module REACH = text("reach", "Vuruş Mesafesi", "Son vuruşunun mesafesi", false, mc -> String.format("%.2f blok", Stats.reach));
    public static final Module COMBO = text("combo", "Seri", "Art arda vuruş", false, mc -> "Seri " + Stats.combo);

    public static final Module KEYSTROKES = hud("keystrokes", "Tuş Göstergesi", "WASD, boşluk ve fare", false, Widgets::keystrokes);
    public static final Module ARMOR = hud("armor", "Zırh Göstergesi", "Zırh ve dayanıklılık", true, Widgets::armor);
    public static final Module HELD = hud("held", "Eldeki Eşya", "Sayı ve dayanıklılık", false, Widgets::held);
    public static final Module POTIONS = hud("potions", "İksir Etkileri", "Aktif efektler ve süreleri", false, Widgets::potions);
    public static final Module INVENTORY = hud("inventory", "Envanter Önizleme", "Envanterini ekranda gör", false, Widgets::inventory);
    public static final Module TARGET = hud("target", "Hedef Göstergesi", "Baktığın canlının canı", false, Widgets::target);
    public static final Module WATERMARK = hud("watermark", "Filigran", "VoresClient logosu", true, Widgets::watermark);
    public static final Module ARRAYLIST = hud("arraylist", "Açık Modüller", "Açık modül listesi", false, Widgets::moduleList);

    // Visual
    public static final Module ZOOM = visual("zoom", "Yakınlaştırma", "C basılıyken yakınlaştır", true);
    public static final Setting.Slider ZOOM_FACTOR = ZOOM.slider("Yakınlaştırma", 4, 2, 12, 0.5f);
    public static final Setting.Bool ZOOM_SCROLL = ZOOM.bool("Tekerlekle ayarla", true);
    public static final Setting.Bool ZOOM_SMOOTH = ZOOM.bool("Yumuşak geçiş", true);
    public static final Setting.Bool ZOOM_CINEMATIC = ZOOM.bool("Sinematik kamera", false);
    public static final Module FULLBRIGHT = visual("fullbright", "Tam Aydınlık", "Karanlığı kaldırır", false);
    public static final Module LOWFIRE = visual("lowfire", "Alçak Ateş", "Ateş efektini indirir", true);
    public static final Setting.Slider FIRE_HEIGHT = LOWFIRE.slider("İndirme", 0.3f, 0.1f, 0.6f, 0.05f);
    public static final Module NOHURTCAM = visual("nohurtcam", "Hasar Sarsıntısı Kapalı", "Hasarda ekran sallanmaz", false);
    public static final Module STATICFOV = visual("staticfov", "Sabit FOV", "Koşarken FOV değişmez", false);
    public static final Module NOPUMPKIN = visual("nopumpkin", "Balkabağı Kapalı", "Balkabağı görüntüsünü gizler", false);
    public static final Module NOPORTAL = visual("noportal", "Portal Efekti Kapalı", "Mor portal ekranını gizler", false);
    public static final Module NOVIGNETTE = visual("novignette", "Köşe Gölgesi Kapalı", "Köşe karartmasını gizler", false);
    public static final Module NOWATER = visual("nowater", "Su Efekti Kapalı", "Su altı dokusunu gizler", false);
    public static final Module NOSCOREBOARD = visual("noscoreboard", "Skor Tablosu Kapalı", "Yan skor tablosunu gizler", false);
    public static final Module NOBOSSBAR = visual("nobossbar", "Patron Çubuğu Kapalı", "Üstteki patron çubuğunu gizler", false);
    public static final Module TIME = visual("time", "Zaman Değiştirici", "Sadece sende saat", false);
    public static final Setting.Mode TIME_MODE = TIME.mode("Zaman", 1, "Gündoğumu", "Öğlen", "Günbatımı", "Gece");
    public static final Module WEATHER = visual("weather", "Hava Değiştirici", "Sadece sende hava", false);
    public static final Setting.Mode WEATHER_MODE = WEATHER.mode("Hava", 0, "Açık", "Yağmur");
    public static final Module CROSSHAIR = visual("crosshair", "Özel Nişangah", "Kendi nişangahın", false);
    public static final Setting.Mode CROSS_STYLE = CROSSHAIR.mode("Şekil", 0, "Artı", "Nokta", "Çember", "T");
    public static final Setting.Mode CROSS_COLOR = CROSSHAIR.mode("Renk", 0, "Beyaz", "Tema", "Yeşil", "Kırmızı", "Sarı");
    public static final Setting.Slider CROSS_SIZE = CROSSHAIR.slider("Boyut", 4, 1, 12, 1);
    public static final Setting.Slider CROSS_GAP = CROSSHAIR.slider("Boşluk", 2, 0, 8, 1);
    public static final Setting.Slider CROSS_THICK = CROSSHAIR.slider("Kalınlık", 1, 1, 4, 1);

    // Utility
    public static final Module SPRINT = util("sprint", "Sürekli Koşma", "Sürekli koş", false)
        .onTick(mc -> { if (!mc.options.getSprintToggled().getValue() && mc.currentScreen == null && mc.options.forwardKey.isPressed()) mc.options.sprintKey.setPressed(true); })
        .onDisable(mc -> { if (!mc.options.getSprintToggled().getValue()) mc.options.sprintKey.setPressed(false); });
    public static final Module SNEAK = util("sneak", "Sürekli Eğilme", "Sürekli eğil", false)
        .onTick(mc -> { if (!mc.options.getSneakToggled().getValue() && mc.currentScreen == null) mc.options.sneakKey.setPressed(true); })
        .onDisable(mc -> { if (!mc.options.getSneakToggled().getValue()) mc.options.sneakKey.setPressed(false); });
    public static final Module RESPAWN = util("respawn", "Otomatik Doğma", "Ölünce anında doğ", false)
        .onTick(mc -> { if (mc.currentScreen instanceof DeathScreen && mc.player != null) { mc.player.requestRespawn(); mc.setScreen(null); } });
    public static final Module DEATHPOS = util("deathpos", "Ölüm Koordinatı", "Öldüğün yeri sohbete yazar", true);
    public static final Module TIMESTAMPS = util("timestamps", "Sohbet Saati", "Mesajların başına saat ekler", false);
    public static final Module LOWHEALTH = util("lowhealth", "Düşük Can Uyarısı", "Can azalınca ekran parlar", true);
    public static final Setting.Slider HEALTH_LIMIT = LOWHEALTH.slider("Kalp sınırı", 4, 1, 9, 1);
    public static final Module DURABILITY = util("durability", "Kırılma Uyarısı", "Eşya kırılmak üzereyken uyarır", true);
    public static final Setting.Slider DURABILITY_LIMIT = DURABILITY.slider("Yüzde", 10, 1, 30, 1);

    // Client
    public static final Module THEME = add(new Module("theme", "Tema", "Renk ve animasyon ayarları", Category.CLIENT, true));
    public static final Setting.Mode ACCENT = THEME.mode("Ana renk", 0, "Okyanus", "Ametist", "Zümrüt", "Lav", "Sakura", "Altın", "Gökkuşağı", "Özel");
    public static final Setting.Slider HUE = THEME.slider("Özel renk tonu", 200, 0, 360, 5);
    public static final Setting.Slider HUE2 = THEME.slider("Özel ikinci ton", 280, 0, 360, 5);
    public static final Setting.Slider SATURATION = THEME.slider("Özel doygunluk", 0.75f, 0.2f, 1, 0.05f);
    public static final Setting.Slider MENU_OPACITY = THEME.slider("Menü opaklığı", 1.0f, 0.6f, 1, 0.02f);
    public static final Setting.Slider MENU_RADIUS = THEME.slider("Menü köşeleri", 10, 2, 16, 1);
    public static final Setting.Mode TRANSITION = THEME.mode("Geçiş efekti", 2, "Yay", "Yakınlaşma", "Kayma");
    public static final Setting.Bool MAIN_MENU = THEME.bool("Özel ana menü", true);
    public static final Setting.Bool SOUNDS = THEME.bool("Menü sesleri", true);
    public static final Setting.Slider ANIM_SPEED = THEME.slider("Animasyon hızı", 1, 0.5f, 2, 0.1f);
    public static final Setting.Bool BLUR = THEME.bool("Menü bulanıklığı", false);
    public static final Setting.Bool PARTICLES = THEME.bool("Menü parçacıkları", true);
    public static final Setting.Bool TOASTS = THEME.bool("Bildirimler", true);
    public static final Setting.Mode LANG = THEME.mode("Dil / Language", 0, "Türkçe", "English");
    public static final Setting.Mode MENU_BG = THEME.mode("Menü arka planı", 0, "Karanlık", "Gradient", "Mesh", "Aurora", "Minimal");
    public static final Setting.Bool INTRO = THEME.bool("Açılış animasyonu", true);

    /** Calling this loads the class, which registers every module. */
    public static void init() {
        Extras.init();
        me.vores.gui.Alerts.init();
        Module[] left = {FPS, PING, CPS, COORDS, CLOCK, TOTEM};
        for (int i = 0; i < left.length; i++) place(left[i], 4, 4 + i * 16, 60, 14);
        place(WATERMARK, 10000, 4, 90, 18);     // top right
        place(ARMOR, 10000, 10000, 86, 28);     // bottom right
    }

    private static void place(Module m, float x, float y, int width, int height) {
        HudModule h = (HudModule) m;
        h.x = x; h.y = y; h.width = width; h.height = height;
    }
}
