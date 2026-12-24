package com.eclipseware.hexriot.client.utils.cheat;

import java.util.ArrayDeque;
import java.util.Deque;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/cheat/ClickConsistency.class */
@Environment(EnvType.CLIENT)
public class ClickConsistency {
    private static final int WINDOW_MS = 1000;
    private static final Deque<Long> clicks = new ArrayDeque();
    private static final double JITTER_MEAN = 0.0d;
    private static final double JITTER_STDDEV = 18.0d;
    private static final double MISCLICK_PROB = 0.04d;
    private static final int MISCLICK_EXTRA_MS = 120;

    public static boolean shouldClick(long baseDelayMs, int maxCPS) {
        long now = System.currentTimeMillis();
        pruneWindow(now);
        if (clicks.size() >= maxCPS) {
            return false;
        }
        long lastClick = clicks.isEmpty() ? 0L : clicks.peekLast().longValue();
        long elapsed = now - lastClick;
        double jitter = JITTER_MEAN + (JITTER_STDDEV * gaussian());
        long needed = (long) (baseDelayMs + jitter);
        if (Math.random() < MISCLICK_PROB) {
            needed += 120;
        }
        if (elapsed < needed) {
            return false;
        }
        clicks.addLast(Long.valueOf(now));
        return true;
    }

    public static void registerClick() {
        long now = System.currentTimeMillis();
        pruneWindow(now);
        clicks.addLast(Long.valueOf(now));
    }

    public static int currentCPS() {
        pruneWindow(System.currentTimeMillis());
        return clicks.size();
    }

    private static void pruneWindow(long now) {
        while (!clicks.isEmpty() && now - clicks.peekFirst().longValue() > 1000) {
            clicks.pollFirst();
        }
    }

    private static double gaussian() {
        double u = Math.random();
        double v = Math.random();
        return Math.sqrt((-2.0d) * Math.log(u)) * Math.cos(6.283185307179586d * v);
    }
}
