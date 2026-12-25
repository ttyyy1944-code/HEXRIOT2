package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.FontUtils;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import java.awt.Color;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1309;
import net.minecraft.class_1657;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import org.joml.Vector3d;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/ESP.class */
@Environment(EnvType.CLIENT)
public class ESP extends Module {
    public ESP() {
        super("ESP", Category.Render);
        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> {
            onHudRender(guiGraphics, tickDelta);
        });
    }

    private void onHudRender(class_332 guiGraphics, Object tickDeltaObj) {
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        Module bypassMod = HexRiotClient.INSTANCE.moduleManager.getModule("Bypass");
        if (bypassMod == null || !bypassMod.isToggled()) {
            float partialTick = getTickDelta(tickDeltaObj);
            Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
            String mode = modeSetting != null ? modeSetting.getValString() : "Outline";
            if (mode.equals("Glow")) {
                return;
            }
            Setting mobsSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Show Mobs");
            boolean showMobs = mobsSetting != null && mobsSetting.getValBoolean();
            Setting fillSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Fill");
            boolean doFill = fillSetting == null || fillSetting.getValBoolean();
            Setting healthSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Health");
            boolean showHealth = healthSetting == null || healthSetting.getValBoolean();
            Setting namesSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Names");
            boolean showNames = namesSetting == null || namesSetting.getValBoolean();
            Setting outlineSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Outline Thickness");
            int outlineThickness = outlineSetting != null ? (int) outlineSetting.getValDouble() : 1;
            Setting borderSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Border");
            boolean doBorder = borderSetting == null || borderSetting.getValBoolean();
            boolean useCorner = mode.equals("Outline") || mode.equals("Hybrid");
            boolean useFull = mode.equals("2D") || mode.equals("3D") || mode.equals("Hybrid");
            Setting cornerGapSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Corner Gap");
            float cornerGap = cornerGapSetting != null ? (float) cornerGapSetting.getValDouble() : 50.0f;
            Color themeColor = RenderUtils.getThemeAccentColor();
            for (class_1297 entity : mc.field_1687.method_18112()) {
                if (!(entity instanceof class_1309 class_1309Var)) continue;
                if (class_1309Var != mc.field_1724 && (class_1309Var instanceof class_1309)) {
                    class_1309 le = class_1309Var;
                    if (le.method_5805()) {
                        double dist = mc.field_1724.method_5739(class_1309Var);
                        if (dist <= 64.0d) {
                            boolean isPlayer = class_1309Var instanceof class_1657;
                            boolean isMob = class_1309Var instanceof class_1308;
                            if (isPlayer || (isMob && showMobs)) {
                                Color color = isPlayer ? themeColor : new Color(255, 85, 85);
                                double x = class_3532.method_16436(partialTick, ((class_1297) class_1309Var).field_6014, class_1309Var.method_23317());
                                double y = class_3532.method_16436(partialTick, ((class_1297) class_1309Var).field_6036, class_1309Var.method_23318());
                                double z = class_3532.method_16436(partialTick, ((class_1297) class_1309Var).field_5969, class_1309Var.method_23321());
                                float hw = class_1309Var.method_17681() / 2.0f;
                                float h = class_1309Var.method_17682();
                                double[][] corners = {new double[]{x - ((double) hw), y, z - ((double) hw)}, new double[]{x + ((double) hw), y, z - ((double) hw)}, new double[]{x - ((double) hw), y + ((double) h), z - ((double) hw)}, new double[]{x + ((double) hw), y + ((double) h), z - ((double) hw)}, new double[]{x - ((double) hw), y, z + ((double) hw)}, new double[]{x + ((double) hw), y, z + ((double) hw)}, new double[]{x - ((double) hw), y + ((double) h), z + ((double) hw)}, new double[]{x + ((double) hw), y + ((double) h), z + ((double) hw)}};
                                double minX = Double.MAX_VALUE;
                                double minY = Double.MAX_VALUE;
                                double maxX = -1.7976931348623157E308d;
                                double maxY = -1.7976931348623157E308d;
                                boolean valid = false;
                                for (double[] c : corners) {
                                    Vector3d proj = RenderUtils.project2D(c[0], c[1], c[2], partialTick);
                                    if (proj != null) {
                                        valid = true;
                                        if (proj.x < minX) {
                                            minX = proj.x;
                                        }
                                        if (proj.x > maxX) {
                                            maxX = proj.x;
                                        }
                                        if (proj.y < minY) {
                                            minY = proj.y;
                                        }
                                        if (proj.y > maxY) {
                                            maxY = proj.y;
                                        }
                                    }
                                }
                                if (valid) {
                                    float rectW = (float) (maxX - minX);
                                    float rectH = (float) (maxY - minY);
                                    float alpha = Math.max(0.3f, 1.0f - ((float) (dist / 64.0d)));
                                    int oa = (int) (alpha * 255.0f);
                                    int fa = (int) (alpha * 35.0f);
                                    Color outlineColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), oa);
                                    Color fillColor = new Color(color.getRed(), color.getGreen(), color.getBlue(), fa);
                                    int black = new Color(0, 0, 0, oa).getRGB();
                                    int oc = outlineColor.getRGB();
                                    int fc = fillColor.getRGB();
                                    int ix = (int) minX;
                                    int iy = (int) minY;
                                    int ix2 = (int) maxX;
                                    int iy2 = (int) maxY;
                                    if (doFill) {
                                        guiGraphics.method_25294(ix + outlineThickness, iy + outlineThickness, ix2 - outlineThickness, iy2 - outlineThickness, fc);
                                    }
                                    if (useCorner && !useFull) {
                                        float gapPct = Math.min(1.0f, Math.max(0.0f, cornerGap / 100.0f));
                                        int cw = (int) ((rectW * (1.0f - gapPct)) / 2.0f);
                                        int ch = (int) ((rectH * (1.0f - gapPct)) / 2.0f);
                                        int cw2 = Math.max(cw, 3);
                                        int ch2 = Math.max(ch, 3);
                                        if (doBorder) {
                                            drawHLine(guiGraphics, ix - 1, ix + cw2 + 1, iy - 1, outlineThickness + 2, black);
                                            drawVLine(guiGraphics, ix - 1, iy - 1, iy + ch2 + 1, outlineThickness + 2, black);
                                            drawHLine(guiGraphics, (ix2 - cw2) - 1, ix2 + 1, iy - 1, outlineThickness + 2, black);
                                            drawVLine(guiGraphics, (ix2 - outlineThickness) - 1, iy - 1, iy + ch2 + 1, outlineThickness + 2, black);
                                            drawHLine(guiGraphics, ix - 1, ix + cw2 + 1, (iy2 - outlineThickness) - 1, outlineThickness + 2, black);
                                            drawVLine(guiGraphics, ix - 1, (iy2 - ch2) - 1, iy2 + 1, outlineThickness + 2, black);
                                            drawHLine(guiGraphics, (ix2 - cw2) - 1, ix2 + 1, (iy2 - outlineThickness) - 1, outlineThickness + 2, black);
                                            drawVLine(guiGraphics, (ix2 - outlineThickness) - 1, (iy2 - ch2) - 1, iy2 + 1, outlineThickness + 2, black);
                                        }
                                        drawHLine(guiGraphics, ix, ix + cw2, iy, outlineThickness, oc);
                                        drawVLine(guiGraphics, ix, iy, iy + ch2, outlineThickness, oc);
                                        drawHLine(guiGraphics, ix2 - cw2, ix2, iy, outlineThickness, oc);
                                        drawVLine(guiGraphics, ix2 - outlineThickness, iy, iy + ch2, outlineThickness, oc);
                                        drawHLine(guiGraphics, ix, ix + cw2, iy2 - outlineThickness, outlineThickness, oc);
                                        drawVLine(guiGraphics, ix, iy2 - ch2, iy2, outlineThickness, oc);
                                        drawHLine(guiGraphics, ix2 - cw2, ix2, iy2 - outlineThickness, outlineThickness, oc);
                                        drawVLine(guiGraphics, ix2 - outlineThickness, iy2 - ch2, iy2, outlineThickness, oc);
                                    } else {
                                        if (doBorder) {
                                            drawHLine(guiGraphics, ix - 1, ix2 + 1, iy - 1, outlineThickness + 2, black);
                                            drawHLine(guiGraphics, ix - 1, ix2 + 1, (iy2 - outlineThickness) - 1, outlineThickness + 2, black);
                                            drawVLine(guiGraphics, ix - 1, iy - 1, iy2 + 1, outlineThickness + 2, black);
                                            drawVLine(guiGraphics, (ix2 - outlineThickness) - 1, iy - 1, iy2 + 1, outlineThickness + 2, black);
                                        }
                                        drawHLine(guiGraphics, ix, ix2, iy, outlineThickness, oc);
                                        drawHLine(guiGraphics, ix, ix2, iy2 - outlineThickness, outlineThickness, oc);
                                        drawVLine(guiGraphics, ix, iy, iy2, outlineThickness, oc);
                                        drawVLine(guiGraphics, ix2 - outlineThickness, iy, iy2, outlineThickness, oc);
                                    }
                                    if (showHealth) {
                                        float maxHp = le.method_6063();
                                        float pct = Math.min(1.0f, Math.max(0.0f, le.method_6032() / Math.max(1.0f, maxHp)));
                                        Color hpColor = RenderUtils.getHealthColor(pct);
                                        int barH = (int) (rectH * pct);
                                        int barX = (ix - 5) - (doBorder ? 2 : 0);
                                        guiGraphics.method_25294(barX, iy, barX + 3, iy2, new Color(0, 0, 0, (int) (alpha * 140.0f)).getRGB());
                                        guiGraphics.method_25294(barX, iy2 - barH, barX + 3, iy2, new Color(hpColor.getRed(), hpColor.getGreen(), hpColor.getBlue(), oa).getRGB());
                                    }
                                    if (showNames) {
                                        String name = class_1309Var.method_5477().getString();
                                        double d = Math.round(dist * 10.0d) / 10.0d;
                                        String distStr = " " + d + "m";
                                        int textWidth = FontUtils.width(name + distStr);
                                        int textX = (int) ((minX + ((double) (rectW / 2.0f))) - ((double) (textWidth / 2)));
                                        int textY = (iy - 12) - (doBorder ? 2 : 0);
                                        guiGraphics.method_25294(textX - 2, textY - 1, textX + textWidth + 2, textY + 10, new Color(0, 0, 0, (int) (alpha * 150.0f)).getRGB());
                                        FontUtils.drawString(guiGraphics, name, textX, textY, outlineColor.getRGB(), false);
                                        FontUtils.drawString(guiGraphics, distStr, textX + FontUtils.width(name), textY, new Color(200, 200, 200, oa).getRGB(), false);
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private void drawHLine(class_332 g, int x1, int x2, int y, int thickness, int color) {
        g.method_25294(x1, y, x2, y + thickness, color);
    }

    private void drawVLine(class_332 g, int x, int y1, int y2, int thickness, int color) {
        g.method_25294(x, y1, x + thickness, y2, color);
    }

    public boolean shouldGlow() {
        if (!isToggled()) {
            return false;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "2D";
        return mode.equals("Glow") || mode.equals("Both");
    }

    private float getTickDelta(Object tickDeltaObj) {
        if (tickDeltaObj instanceof Float) {
            return ((Float) tickDeltaObj).floatValue();
        }
        for (Method m : tickDeltaObj.getClass().getMethods()) {
            if (m.getReturnType() == Float.TYPE) {
                if (m.getParameterCount() == 1 && m.getParameterTypes()[0] == Boolean.TYPE) {
                    try {
                        return ((Float) m.invoke(tickDeltaObj, true)).floatValue();
                    } catch (Exception e) {
                    }
                } else if (m.getParameterCount() == 0) {
                    String name = m.getName().toLowerCase();
                    if (name.contains("tick") || name.contains("delta") || name.contains("frame")) {
                        try {
                            return ((Float) m.invoke(tickDeltaObj, new Object[0])).floatValue();
                        } catch (Exception e2) {
                        }
                    }
                } else {
                    continue;
                }
            }
        }
        return 1.0f;
    }
}
