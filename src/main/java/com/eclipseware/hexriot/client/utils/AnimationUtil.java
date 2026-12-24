package com.eclipseware.hexriot.client.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/AnimationUtil.class */
@Environment(EnvType.CLIENT)
public class AnimationUtil {
    public static float easeOutCubic(float t) {
        return 1.0f - ((float) Math.pow(1.0d - ((double) t), 3.0d));
    }

    public static float easeInCubic(float t) {
        return t * t * t;
    }

    public static float easeInOutCubic(float t) {
        return t < 0.5f ? 4.0f * t * t * t : 1.0f - (((float) Math.pow(((-2.0f) * t) + 2.0f, 3.0d)) / 2.0f);
    }

    public static float easeOutQuad(float t) {
        return 1.0f - ((1.0f - t) * (1.0f - t));
    }

    public static float easeOutQuart(float t) {
        return 1.0f - ((float) Math.pow(1.0f - t, 4.0d));
    }

    public static float easeOutExpo(float t) {
        if (t == 1.0f) {
            return 1.0f;
        }
        return 1.0f - ((float) Math.pow(2.0d, (-10.0f) * t));
    }

    public static float easeOutBack(float t) {
        float c3 = 1.70158f + 1.0f;
        return 1.0f + (c3 * ((float) Math.pow(t - 1.0f, 3.0d))) + (1.70158f * ((float) Math.pow(t - 1.0f, 2.0d)));
    }

    public static float animate(float current, float target, float speed) {
        float delta = target - current;
        return Math.abs(delta) < 1.0E-4f ? target : current + (delta * Math.min(speed, 1.0f));
    }

    public static float lerp(float a, float b, float t) {
        return a + ((b - a) * Math.min(Math.max(t, 0.0f), 1.0f));
    }

    public static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }

    public static int interpolateColor(int colorA, int colorB, float t) {
        float t2 = Math.min(Math.max(t, 0.0f), 1.0f);
        int aA = (colorA >> 24) & 255;
        int rA = (colorA >> 16) & 255;
        int gA = (colorA >> 8) & 255;
        int bA = colorA & 255;
        int aB = (colorB >> 24) & 255;
        int rB = (colorB >> 16) & 255;
        int gB = (colorB >> 8) & 255;
        int bB = colorB & 255;
        int a = (int) (aA + ((aB - aA) * t2));
        int r = (int) (rA + ((rB - rA) * t2));
        int g = (int) (gA + ((gB - gA) * t2));
        int b = (int) (bA + ((bB - bA) * t2));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void drawRoundedRect(class_332 guiGraphics, int x, int y, int width, int height, int radius, int color) {
        if (radius <= 0) {
            guiGraphics.method_25294(x, y, x + width, y + height, color);
            return;
        }
        guiGraphics.method_25294(x + 1, y, (x + width) - 1, y + height, color);
        guiGraphics.method_25294(x, y + 1, x + 1, (y + height) - 1, color);
        guiGraphics.method_25294((x + width) - 1, y + 1, x + width, (y + height) - 1, color);
    }

    public static void drawFilledCircle(class_332 guiGraphics, int centerX, int centerY, int radius, int color) {
        for (int y = -radius; y <= radius; y++) {
            int xWidth = (int) Math.sqrt(Math.max(0, (radius * radius) - (y * y)));
            guiGraphics.method_25294(centerX - xWidth, centerY + y, centerX + xWidth + 1, centerY + y + 1, color);
        }
    }

    public static void drawRoundedOutline(class_332 guiGraphics, int x, int y, int width, int height, int radius, int thickness, int color) {
        if (radius <= 0) {
            guiGraphics.method_25294(x, y, x + width, y + thickness, color);
            guiGraphics.method_25294(x, (y + height) - thickness, x + width, y + height, color);
            guiGraphics.method_25294(x, y, x + thickness, y + height, color);
            guiGraphics.method_25294((x + width) - thickness, y, x + width, y + height, color);
            return;
        }
        int radius2 = Math.min(radius, Math.min(width, height) / 2);
        guiGraphics.method_25294(x + radius2, y, (x + width) - radius2, y + thickness, color);
        guiGraphics.method_25294(x + radius2, (y + height) - thickness, (x + width) - radius2, y + height, color);
        guiGraphics.method_25294(x, y + radius2, x + thickness, (y + height) - radius2, color);
        guiGraphics.method_25294((x + width) - thickness, y + radius2, x + width, (y + height) - radius2, color);
        drawCircleOutline(guiGraphics, x + radius2, y + radius2, radius2, thickness, color);
        drawCircleOutline(guiGraphics, (x + width) - radius2, y + radius2, radius2, thickness, color);
        drawCircleOutline(guiGraphics, x + radius2, (y + height) - radius2, radius2, thickness, color);
        drawCircleOutline(guiGraphics, (x + width) - radius2, (y + height) - radius2, radius2, thickness, color);
    }

    private static void drawCircleOutline(class_332 guiGraphics, int centerX, int centerY, int radius, int thickness, int color) {
        drawFilledCircle(guiGraphics, centerX, centerY, radius, color);
    }

    public static void drawGradientRect(class_332 guiGraphics, int x, int y, int width, int height, int topColor, int bottomColor) {
        int segments = Math.min(height, 32);
        float segmentHeight = height / segments;
        for (int i = 0; i < segments; i++) {
            float t = i / segments;
            int color = interpolateColor(topColor, bottomColor, t);
            int segY = y + ((int) (i * segmentHeight));
            int segH = (int) Math.ceil(segmentHeight);
            guiGraphics.method_25294(x, segY, x + width, segY + segH, color);
        }
    }

    public static void drawHorizontalGradient(class_332 guiGraphics, int x, int y, int width, int height, int leftColor, int rightColor) {
        int segments = Math.min(width, 32);
        float segmentWidth = width / segments;
        for (int i = 0; i < segments; i++) {
            float t = i / segments;
            int color = interpolateColor(leftColor, rightColor, t);
            int segX = x + ((int) (i * segmentWidth));
            int segW = (int) Math.ceil(segmentWidth);
            guiGraphics.method_25294(segX, y, segX + segW, y + height, color);
        }
    }
}
