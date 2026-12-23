package me.vores.module;

import me.vores.Stats;
import me.vores.gui.Panels;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;

/** Extra HUD, visual and warning modules. */
public final class Extras {
    public static void init() { }

    private static HudModule text(String id, String name, String desc, java.util.function.Function<MinecraftClient, String> f) {
        return Modules.text(id, name, desc, false, f);
    }

    private static void counter(String id, String name, Item item) {
        text(id, name + " Sayacı", "Envanterdeki " + name, mc -> name + " " + Modules.count(mc, item));
    }

    private static HudModule panel(String id, String name, String desc, HudModule.Renderer r) {
        HudModule m = new HudModule(id, name, desc, false, 120, 40 + Modules.ALL.size() % 12 * 16, r);
        Modules.ALL.add(m);
        return m;
    }

    static {
        text("chunk", "Chunk", "Bulunduğun chunk", mc -> "Chunk " + (mc.player.getBlockPos().getX() >> 4) + " " + (mc.player.getBlockPos().getZ() >> 4));
        text("inchunk", "Chunk İçi Konum", "Chunk içindeki yerin", mc -> {
            BlockPos p = mc.player.getBlockPos(); return "Chunk içi " + (p.getX() & 15) + " " + (p.getZ() & 15); });
        text("region", "Bölge Dosyası", "Bölge numarası", mc -> "r." + (mc.player.getBlockPos().getX() >> 9) + "." + (mc.player.getBlockPos().getZ() >> 9));
        text("dimension", "Boyut", "Bulunduğun boyut", mc -> "Boyut " + mc.world.getRegistryKey().getValue().getPath());
        text("username", "Kullanıcı Adı", "Oyuncu adın", mc -> mc.getSession().getUsername());
        text("version", "Sürüm", "Minecraft sürümü", mc -> "MC " + mc.getGameVersion());
        text("lookblock", "Bakılan Blok", "Baktığın bloğun adı", mc ->
            mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK
                ? mc.world.getBlockState(b.getBlockPos()).getBlock().getName().getString() : "-");
        text("lookpos", "Bakılan Konum", "Baktığın bloğun konumu", mc ->
            mc.crosshairTarget instanceof BlockHitResult b && b.getType() == HitResult.Type.BLOCK
                ? "Hedef " + b.getBlockPos().getX() + " " + b.getBlockPos().getY() + " " + b.getBlockPos().getZ() : "Hedef -");
        text("underfoot", "Ayak Altı", "Bastığın blok", mc -> mc.world.getBlockState(mc.player.getBlockPos().down()).getBlock().getName().getString());
        text("center", "Merkeze Uzaklık", "0,0 noktasına uzaklık", mc -> "Merkez " + (int) Math.hypot(mc.player.getX(), mc.player.getZ()) + " blok");
        text("height", "Yükseklik", "Y seviyesi ve deniz farkı", mc -> "Y " + mc.player.getBlockY() + " (" + (mc.player.getBlockY() - 63) + ")");
        text("health", "Can", "Sayısal can", mc -> String.format("Can %.1f / %.0f", mc.player.getHealth(), mc.player.getMaxHealth()));
        text("armorpoints", "Zırh Puanı", "Toplam zırh", mc -> "Zırh " + mc.player.getArmor());
        text("xp", "XP Seviyesi", "Seviye ve ilerleme", mc -> "Seviye " + mc.player.experienceLevel + "  %" + (int) (mc.player.experienceProgress * 100));
        text("cooldown", "Saldırı Bekleme", "Vuruş gücü yüzdesi", mc -> "Güç %" + (int) (mc.player.getAttackCooldownProgress(0) * 100));
        text("air", "Hava", "Su altında kalan nefes", mc -> "Nefes " + Math.max(0, mc.player.getAir() / 20) + " sn");
        text("moon", "Ay Evresi", "Gökyüzündeki ay", mc -> "Ay: " + new String[]{"Dolunay", "Küçülen", "Son dördün", "İnce hilal", "Yeni ay",
            "Hilal", "İlk dördün", "Büyüyen"}[(int) (mc.world.getTimeOfDay() / 24000 % 8)]);
        text("weatherinfo", "Hava Durumu", "Yağmur ve fırtına", mc -> mc.world.isThundering() ? "Fırtına" : mc.world.isRaining() ? "Yağmurlu" : "Açık");
        text("entities", "Varlık Sayısı", "Yüklü varlıklar", mc -> {
            int n = 0; for (var e : mc.world.getEntities()) n++; return "Varlık " + n; });
        text("hotbar", "Hızlı Erişim Yuvası", "Seçili yuva", mc -> "Yuva " + (mc.player.getInventory().selectedSlot + 1));
        text("state", "Hareket Durumu", "Koşma, eğilme, uçma", mc -> mc.player.getAbilities().flying ? "Uçuyor"
            : mc.player.isFallFlying() ? "Süzülüyor" : mc.player.isSwimming() ? "Yüzüyor" : mc.player.isSneaking() ? "Eğiliyor"
            : mc.player.isSprinting() ? "Koşuyor" : "Normal");
        text("blocks", "Blok Sayacı", "Envanterdeki tüm bloklar", mc -> "Blok " + mc.player.getInventory().main.stream()
            .filter(s -> s.getItem() instanceof BlockItem).mapToInt(s -> s.getCount()).sum());
        text("fpsavg", "Ortalama FPS", "Son 60 saniye", mc -> "Ort. " + Stats.fpsAverage() + " FPS");
        text("fpsmin", "En Düşük FPS", "Son 60 saniye", mc -> "En az " + Stats.fpsMin() + " FPS");
        text("cpsmax", "CPS Rekoru", "Bu oturumdaki en yüksek", mc -> "Rekor " + Stats.cpsMax + " CPS");
        text("speedmax", "Hız Rekoru", "Bu oturumdaki en yüksek", mc -> String.format("Rekor %.2f b/s", Stats.speedMax));
        text("distance", "Yürünen Mesafe", "Bu oturumda", mc -> String.format("Yol %.0f m", Stats.travelled));
        counter("obsidian", "Obsidyen", Items.OBSIDIAN);
        counter("cobweb", "Örümcek Ağı", Items.COBWEB);
        counter("anchor", "Yeniden Doğma Çapası", Items.RESPAWN_ANCHOR);
        counter("glowstone", "Işık Taşı", Items.GLOWSTONE);
        counter("steak", "Biftek", Items.COOKED_BEEF);
        counter("goldcarrot", "Altın Havuç", Items.GOLDEN_CARROT);
        counter("rockets", "Havai Fişek", Items.FIREWORK_ROCKET);

        panel("fpsgraph", "FPS Grafiği", "Canlı FPS grafiği", (c, mc, s, p) -> { me.vores.gui.Charts.card(c, "FPS", Stats.FPS, true, 0, 0, 130, 50, me.vores.gui.Widgets.background()); return new int[]{130, 50}; });
        panel("pinggraph", "Ping Grafiği", "Canlı ping grafiği", (c, mc, s, p) -> { me.vores.gui.Charts.card(c, "Ping", Stats.PING, false, 0, 0, 130, 50, me.vores.gui.Widgets.background()); return new int[]{130, 50}; });
        panel("speedgraph", "Hız Grafiği", "Canlı hız grafiği", (c, mc, s, p) -> { me.vores.gui.Charts.card(c, "Hız", Stats.SPEED, true, 0, 0, 130, 50, me.vores.gui.Widgets.background()); return new int[]{130, 50}; });
        panel("cpsgraph", "CPS Grafiği", "Canlı CPS grafiği", (c, mc, s, p) -> { me.vores.gui.Charts.card(c, "CPS", Stats.CPS, true, 0, 0, 130, 50, me.vores.gui.Widgets.background()); return new int[]{130, 50}; });
        panel("ramgauge", "RAM Göstergesi", "Canlı bellek çubuğu", (c, mc, h, p) -> {
            me.vores.gui.Charts.ram(c, 0, 0, 130, 28, me.vores.gui.Widgets.background()); return new int[]{130, 28}; });
        panel("compass", "Pusula Barı", "Yönler ve konum işaretleri", Panels::compass);
        panel("waypoints", "İşaret Listesi", "Uzaklık ve yön (B: ekle)", Panels::waypoints);
    }

    private static Module visual(String id, String name, String desc) { return Modules.visual(id, name, desc, false); }

    public static final Module NOTOTEM = visual("nototem", "Totem Animasyonu Kapalı", "Ekrandaki büyük totemi gizler");
    public static final Module HITMARKER = visual("hitmarker", "Vuruş İşareti", "Vuruşta işaret gösterir");
    public static final Setting.Mode HIT_STYLE = HITMARKER.mode("Stil", 0, "Çapraz", "Halka", "X", "Darbe", "Pulse");
    public static final Setting.Mode HIT_COLOR = HITMARKER.mode("Renk", 0, "Beyaz", "Tema", "Kırmızı", "Yeşil", "Altın");
    public static final Setting.Slider HIT_SIZE = HITMARKER.slider("Boyut", 8, 4, 20, 1);
    public static final Setting.Slider HIT_DUR = HITMARKER.slider("Süre ms", 280, 100, 600, 20);
    public static final Module HITBOXES = visual("hitboxes", "Vuruş Kutularını Göster", "F3+B kısayolu")
        .onTick(mc -> mc.getEntityRenderDispatcher().setRenderHitboxes(true))
        .onDisable(mc -> mc.getEntityRenderDispatcher().setRenderHitboxes(false));

    public static final Module VIEWMODEL = visual("viewmodel", "El Görünümü", "Eldeki eşyanın yeri ve boyutu");
    public static final Setting.Slider HAND_SCALE = VIEWMODEL.slider("Boyut", 1, 0.4f, 1.5f, 0.05f);
    public static final Setting.Slider HAND_X = VIEWMODEL.slider("Yatay", 0, -0.5f, 0.5f, 0.05f);
    public static final Setting.Slider HAND_Y = VIEWMODEL.slider("Dikey", 0, -0.5f, 0.5f, 0.05f);
    public static final Setting.Slider HAND_Z = VIEWMODEL.slider("Derinlik", 0, -0.5f, 0.5f, 0.05f);

    public static final Module PARTICLES = visual("particles", "Parçacık Filtresi", "Seçtiğin parçacıkları gizler");
    public static final Setting.Bool P_EXPLOSION = PARTICLES.bool("Patlama", true);
    public static final Setting.Bool P_SMOKE = PARTICLES.bool("Duman", true);
    public static final Setting.Bool P_CRIT = PARTICLES.bool("Kritik", false);
    public static final Setting.Bool P_TOTEM = PARTICLES.bool("Totem", false);
    public static final Setting.Bool P_RAIN = PARTICLES.bool("Yağmur", false);
    public static final Setting.Bool P_PORTAL = PARTICLES.bool("Portal", false);
    public static final Setting.Bool P_FLAME = PARTICLES.bool("Alev", false);
    public static final Setting.Bool P_POTION = PARTICLES.bool("İksir", false);

    public static final Module MENTION = Modules.util("mention", "İsim Bildirimi", "Sohbette adın geçince ses", false);
}
