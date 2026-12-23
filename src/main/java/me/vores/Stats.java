package me.vores;

import net.minecraft.client.MinecraftClient;
import java.util.ArrayDeque;

public final class Stats {
    public static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();
    public static double speed, reach;
    public static int combo, cpsMax;
    public static double speedMax, travelled;
    public static final ArrayDeque<Float> FPS = new ArrayDeque<>(), PING = new ArrayDeque<>(), SPEED = new ArrayDeque<>(), CPS = new ArrayDeque<>();
    private static int ticks;

    private static void sample(ArrayDeque<Float> data, float value) {
        data.addLast(value);
        if (data.size() > 600) data.pollFirst();
    }

    public static int fpsAverage() { return (int) FPS.stream().mapToDouble(f -> f).average().orElse(0); }
    public static int fpsMin() { return (int) FPS.stream().mapToDouble(f -> f).min().orElse(0); }
    private static long lastHit;
    private static final long START = System.currentTimeMillis();

    public static void trim() {
        long limit = System.currentTimeMillis() - 1000;
        while (!LEFT.isEmpty() && LEFT.peekFirst() < limit) LEFT.pollFirst();
        while (!RIGHT.isEmpty() && RIGHT.peekFirst() < limit) RIGHT.pollFirst();
    }

    public static void hit(double distance) {
        reach = distance;
        combo++;
        lastHit = System.currentTimeMillis();
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) { speed = 0; combo = 0; return; }
        double dx = mc.player.getX() - mc.player.prevX, dz = mc.player.getZ() - mc.player.prevZ;
        speed = Math.sqrt(dx * dx + dz * dz) * 20;
        if (speed < 200) { // ignore teleports
            speedMax = Math.max(speedMax, speed);
            travelled += speed / 20;
        }
        trim();
        cpsMax = Math.max(cpsMax, LEFT.size());
        if (++ticks % 2 == 0) {
            sample(FPS, mc.getCurrentFps());
            sample(PING, ping(mc));
            sample(SPEED, (float) speed);
            sample(CPS, LEFT.size());
        }
        if (mc.player.hurtTime > 0 || System.currentTimeMillis() - lastHit > 3000) combo = 0;
    }

    public static int ping(MinecraftClient mc) {
        if (mc.getNetworkHandler() == null) return 0;
        var entry = mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    public static String session() {
        long s = (System.currentTimeMillis() - START) / 1000;
        return String.format("%d:%02d:%02d", s / 3600, s / 60 % 60, s % 60);
    }
}
