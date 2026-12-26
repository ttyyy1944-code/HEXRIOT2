package com.eclipseware.hexriot.client.utils;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_10799;
import net.minecraft.class_2960;
import net.minecraft.class_332;

/** Shared texture drawing helpers for HEXRIOT2's bundled GUI artwork. */
@Environment(EnvType.CLIENT)
public final class GuiTextures {
    private static final class_2960 BLUE_BACKGROUND =
            class_2960.method_60655("hexriot", "textures/gui/blue_background.png");
    private static final class_2960 NOX_MASCOT =
            class_2960.method_60655("hexriot", "textures/gui/nox_mascot.png");

    private GuiTextures() {}

    public static void drawBackground(class_332 context, int width, int height) {
        context.method_25290(class_10799.field_56883, BLUE_BACKGROUND,
                0, 0, 0.0f, 0.0f, width, height, 746, 420);
    }

    public static void drawMascot(class_332 context, int x, int y, int width, int height) {
        context.method_25290(class_10799.field_56883, NOX_MASCOT,
                x, y, 0.0f, 0.0f, width, height, 900, 1195);
    }
}
