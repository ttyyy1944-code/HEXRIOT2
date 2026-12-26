package com.eclipseware.hexriot.client.ui;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import java.awt.Color;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.lang.reflect.Field;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Properties;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_332;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public final class HudOverlay {
    private static final File FILE = new File(class_310.method_1551().field_1697, "config/hexriot/hud.properties");
    private static final Deque<Long> LEFT_CLICKS = new ArrayDeque<>();
    private static final Deque<Long> RIGHT_CLICKS = new ArrayDeque<>();
    private static long windowHandle;
    private static boolean leftWasDown, rightWasDown;
    public static int keysX = 12, keysY = 12, cpsX = 12, cpsY = 100, mascotX = 12, mascotY = 160;
    public static int crosshairSize = 7, crosshairGap = 3, crosshairThickness = 2;
    public static int crosshairColor = 0xFF55A5FF;
    private static boolean dynamicCrosshair = true;

    private HudOverlay() {}

    public static void load() {
        if (!FILE.exists()) return;
        Properties p = new Properties();
        try (FileInputStream in = new FileInputStream(FILE)) {
            p.load(in);
            keysX = Integer.parseInt(p.getProperty("keysX", "12"));
            keysY = Integer.parseInt(p.getProperty("keysY", "12"));
            cpsX = Integer.parseInt(p.getProperty("cpsX", "12"));
            cpsY = Integer.parseInt(p.getProperty("cpsY", "100"));
            mascotX = Integer.parseInt(p.getProperty("mascotX", "12"));
            mascotY = Integer.parseInt(p.getProperty("mascotY", "160"));
            crosshairSize = clamp(Integer.parseInt(p.getProperty("crosshairSize", "7")), 2, 20);
            crosshairGap = clamp(Integer.parseInt(p.getProperty("crosshairGap", "3")), 0, 15);
            crosshairThickness = clamp(Integer.parseInt(p.getProperty("crosshairThickness", "2")), 1, 6);
            crosshairColor = (int) Long.parseLong(p.getProperty("crosshairColor", "4283817471"));
            dynamicCrosshair = Boolean.parseBoolean(p.getProperty("dynamicCrosshair", "true"));
        } catch (Exception e) {
            System.err.println("[HEXRIOT2] HUD settings load failed: " + e.getMessage());
        }
    }

    public static void save() {
        try {
            FILE.getParentFile().mkdirs();
            Properties p = new Properties();
            p.setProperty("keysX", Integer.toString(keysX));
            p.setProperty("keysY", Integer.toString(keysY));
            p.setProperty("cpsX", Integer.toString(cpsX));
            p.setProperty("cpsY", Integer.toString(cpsY));
            p.setProperty("mascotX", Integer.toString(mascotX));
            p.setProperty("mascotY", Integer.toString(mascotY));
            p.setProperty("crosshairSize", Integer.toString(crosshairSize));
            p.setProperty("crosshairGap", Integer.toString(crosshairGap));
            p.setProperty("crosshairThickness", Integer.toString(crosshairThickness));
            p.setProperty("crosshairColor", Long.toString(Integer.toUnsignedLong(crosshairColor)));
            p.setProperty("dynamicCrosshair", Boolean.toString(dynamicCrosshair));
            try (FileOutputStream out = new FileOutputStream(FILE)) { p.store(out, "HEXRIOT2 HUD"); }
        } catch (Exception e) {
            System.err.println("[HEXRIOT2] HUD settings save failed: " + e.getMessage());
        }
    }

    public static void move(String element, int x, int y) {
        switch (element) {
            case "keys": keysX = x; keysY = y; break;
            case "cps": cpsX = x; cpsY = y; break;
            case "mascot": mascotX = x; mascotY = y; break;
        }
    }

    public static void adjustCrosshair(int size, int gap, int thickness) {
        crosshairSize = clamp(size, 2, 20);
        crosshairGap = clamp(gap, 0, 15);
        crosshairThickness = clamp(thickness, 1, 6);
        save();
    }

    public static void cycleCrosshairColor() {
        int[] colors = {0xFF55A5FF, 0xFFFFFFFF, 0xFFFF5577, 0xFF66FF99, 0xFFFFFF55};
        int next = 0;
        for (int i = 0; i < colors.length; i++) if (colors[i] == crosshairColor) next = (i + 1) % colors.length;
        crosshairColor = colors[next];
        save();
    }

    public static void toggleDynamicColor() { dynamicCrosshair = !dynamicCrosshair; save(); }
    public static boolean isDynamicCrosshair() { return dynamicCrosshair; }

    public static void render(class_332 ctx, float tickDelta) {
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null || mc.field_1687 == null) return;
        Module hud = HexRiotClient.INSTANCE == null ? null : HexRiotClient.INSTANCE.moduleManager.getModule("HUD");
        if (hud == null || !hud.isToggled()) return;
        pollClicks();
        drawKeystrokes(ctx, mc);
        drawCps(ctx);
        drawCrosshair(ctx, mc);
        drawMascotSlot(ctx);
    }

    private static void drawKeystrokes(class_332 ctx, class_310 mc) {
        int w = 24, h = 22, gap = 3;
        drawKey(ctx, "W", keysX + w + gap, keysY, keyDown(87));
        drawKey(ctx, "A", keysX, keysY + h + gap, keyDown(65));
        drawKey(ctx, "S", keysX + w + gap, keysY + h + gap, keyDown(83));
        drawKey(ctx, "D", keysX + (w + gap) * 2, keysY + h + gap, keyDown(68));
        drawKey(ctx, "LMB", keysX, keysY + (h + gap) * 2, mouseDown(0));
        drawKey(ctx, "RMB", keysX + w + gap, keysY + (h + gap) * 2, mouseDown(1));
    }

    private static void drawKey(class_332 ctx, String label, int x, int y, boolean down) {
        int bg = down ? new Color(35, 125, 220, 230).getRGB() : new Color(9, 20, 36, 190).getRGB();
        ctx.method_25294(x, y, x + 24, y + 22, bg);
        ctx.method_27534(class_310.method_1551().field_1772, net.minecraft.class_2561.method_43470(label), x + 12, y + 7, Color.WHITE.getRGB());
    }

    private static void drawCps(class_332 ctx) {
        int left = LEFT_CLICKS.size(), right = RIGHT_CLICKS.size();
        ctx.method_25294(cpsX, cpsY, cpsX + 112, cpsY + 24, new Color(9, 20, 36, 190).getRGB());
        ctx.method_51439(class_310.method_1551().field_1772, net.minecraft.class_2561.method_43470("CPS  " + left + " | " + right), cpsX + 7, cpsY + 7, Color.WHITE.getRGB(), true);
    }

    private static void drawCrosshair(class_332 ctx, class_310 mc) {
        int color = crosshairColor;
        if (dynamicCrosshair) color = mc.field_1724.method_7261(0.0f) >= 0.9f ? 0xFF55FF99 : 0xFFFFC45C;
        int cx = ctx.method_51421() / 2, cy = ctx.method_51443() / 2;
        int t = crosshairThickness, s = crosshairSize, g = crosshairGap;
        ctx.method_25294(cx - s - g, cy - t / 2, cx - g, cy - t / 2 + t, color);
        ctx.method_25294(cx + g, cy - t / 2, cx + s + g, cy - t / 2 + t, color);
        ctx.method_25294(cx - t / 2, cy - s - g, cx - t / 2 + t, cy - g, color);
        ctx.method_25294(cx - t / 2, cy + g, cx - t / 2 + t, cy + s + g, color);
    }

    private static void drawMascotSlot(class_332 ctx) {
        ctx.method_25294(mascotX, mascotY, mascotX + 54, mascotY + 64, new Color(18, 42, 68, 130).getRGB());
        ctx.method_25294(mascotX + 2, mascotY + 2, mascotX + 52, mascotY + 62, new Color(80, 165, 255, 80).getRGB());
        ctx.method_27534(class_310.method_1551().field_1772, net.minecraft.class_2561.method_43470("Nox"), mascotX + 27, mascotY + 27, Color.WHITE.getRGB());
    }

    private static void pollClicks() {
        long now = System.currentTimeMillis();
        boolean left = mouseDown(0), right = mouseDown(1);
        if (left && !leftWasDown) LEFT_CLICKS.addLast(now);
        if (right && !rightWasDown) RIGHT_CLICKS.addLast(now);
        leftWasDown = left; rightWasDown = right;
        while (!LEFT_CLICKS.isEmpty() && now - LEFT_CLICKS.peekFirst() > 1000) LEFT_CLICKS.removeFirst();
        while (!RIGHT_CLICKS.isEmpty() && now - RIGHT_CLICKS.peekFirst() > 1000) RIGHT_CLICKS.removeFirst();
    }

    private static boolean keyDown(int key) {
        long handle = getWindowHandle();
        return handle != 0 && GLFW.glfwGetKey(handle, key) == GLFW.GLFW_PRESS;
    }

    private static boolean mouseDown(int button) {
        long handle = getWindowHandle();
        return handle != 0 && GLFW.glfwGetMouseButton(handle, button) == GLFW.GLFW_PRESS;
    }

    private static long getWindowHandle() {
        if (windowHandle != 0) return windowHandle;
        try {
            Object window = class_310.method_1551().method_22683();
            for (Field f : window.getClass().getDeclaredFields()) {
                if (f.getType() == Long.TYPE) { f.setAccessible(true); windowHandle = f.getLong(window); break; }
            }
        } catch (Exception ignored) {}
        return windowHandle;
    }

    private static int clamp(int value, int min, int max) { return Math.max(min, Math.min(max, value)); }
}
