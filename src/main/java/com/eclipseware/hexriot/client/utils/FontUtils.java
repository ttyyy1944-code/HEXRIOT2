package com.eclipseware.hexriot.client.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/FontUtils.class */
@Environment(EnvType.CLIENT)
public class FontUtils {
    public static final class_2960 VERDANA = class_2960.method_60654("hexriot:verdana");

    public static class_2561 get(String text) {
        return class_2561.method_43470(text);
    }

    public static void drawString(class_332 graphics, String text, int x, int y, int color, boolean dropShadow) {
        graphics.method_51439(class_310.method_1551().field_1772, get(text), x, y, color, dropShadow);
    }

    public static void drawCenteredString(class_332 graphics, String text, int x, int y, int color) {
        graphics.method_27534(class_310.method_1551().field_1772, get(text), x, y, color);
    }

    public static void drawRightAlignedString(class_332 graphics, String text, int rightX, int y, int color) {
        int width = width(text);
        graphics.method_51439(class_310.method_1551().field_1772, get(text), rightX - width, y, color, false);
    }

    public static int width(String text) {
        return class_310.method_1551().field_1772.method_27525(get(text));
    }
}
