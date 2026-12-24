package com.eclipseware.hexriot.client.ui;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.FontUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/ui/ArrayListHud.class */
@Environment(EnvType.CLIENT)
public class ArrayListHud {
    public static final ArrayListHud INSTANCE = new ArrayListHud();
    public double x = 5.0d;
    public double y = 5.0d;
    private final Map<Module, Float> animMap = new HashMap();

    public void render(class_332 guiGraphics, float partialTick) {
        int r;
        int g;
        int b;
        Module arrayListMod = HexRiotClient.INSTANCE.moduleManager.getModule("ArrayList");
        if (arrayListMod == null || !arrayListMod.isToggled()) {
            return;
        }
        Module bypassMod = HexRiotClient.INSTANCE.moduleManager.getModule("Bypass");
        if (bypassMod == null || !bypassMod.isToggled()) {
            boolean syncTheme = HexRiotClient.INSTANCE.settingsManager.getSettingByName(arrayListMod, "Sync Theme").getValBoolean();
            String alignment = HexRiotClient.INSTANCE.settingsManager.getSettingByName(arrayListMod, "Alignment").getValString();
            double startY = HexRiotClient.INSTANCE.settingsManager.getSettingByName(arrayListMod, "Y Offset").getValDouble();
            float animSpeed = 0.15f;
            Module theme = HexRiotClient.INSTANCE.moduleManager.getModule("Theme");
            if (syncTheme && theme != null) {
                r = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent R").getValDouble();
                g = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent G").getValDouble();
                b = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent B").getValDouble();
                animSpeed = ((float) HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Anim Speed").getValDouble()) * 0.03f;
            } else {
                r = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(arrayListMod, "Red").getValDouble();
                g = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(arrayListMod, "Green").getValDouble();
                b = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(arrayListMod, "Blue").getValDouble();
            }
            List<Module> activeMods = new ArrayList<>();
            for (Module m : HexRiotClient.INSTANCE.moduleManager.modules) {
                if (!m.isHidden()) {
                    float currentAnim = this.animMap.getOrDefault(m, Float.valueOf(0.0f)).floatValue();
                    float target = m.isToggled() ? 1.0f : 0.0f;
                    float currentAnim2 = currentAnim + ((target - currentAnim) * animSpeed);
                    this.animMap.put(m, Float.valueOf(currentAnim2));
                    if (currentAnim2 > 0.01f) {
                        activeMods.add(m);
                    }
                }
            }
            activeMods.sort(Comparator.comparingInt(m2 -> {
                return -FontUtils.width(m2.getName());
            }));
            double currentY = startY;
            int screenWidth = class_310.method_1551().method_22683().method_4486();
            int i = 0;
            while (i < activeMods.size()) {
                Module m3 = activeMods.get(i);
                float anim = this.animMap.get(m3).floatValue();
                String name = m3.getName();
                int textWidth = FontUtils.width(name);
                int rectWidth = textWidth + 8;
                boolean isRight = alignment.equals("Right");
                double xOffset = isRight ? (1.0f - anim) * 30.0f : (1.0f - anim) * (-30.0f);
                int drawX = isRight ? (int) (((double) (screenWidth - rectWidth)) + xOffset) : (int) (this.x + xOffset);
                int drawY = (int) currentY;
                int nextY = (int) (currentY + ((double) (14.0f * anim)));
                int rectHeight = nextY - drawY;
                if (rectHeight > 0) {
                    int alpha = Math.max(0, Math.min(255, (int) (255.0f * anim)));
                    int bgAlpha = Math.max(0, Math.min(255, (int) (140.0f * anim)));
                    int currentBg = new Color(15, 15, 15, bgAlpha).getRGB();
                    int currentAccent = new Color(r, g, b, alpha).getRGB();
                    int textColor = new Color(255, 255, 255, alpha).getRGB();
                    int bgTopY = i == 0 ? drawY + 1 : drawY;
                    int bgBottomY = i == activeMods.size() - 1 ? (drawY + rectHeight) - 1 : drawY + rectHeight;
                    if (isRight) {
                        guiGraphics.method_25294(drawX + 1, bgTopY, (drawX + rectWidth) - 2, bgBottomY, currentBg);
                        if (i == 0) {
                            guiGraphics.method_25294(drawX, drawY, drawX + rectWidth, drawY + 1, currentAccent);
                        }
                        guiGraphics.method_25294((drawX + rectWidth) - 2, bgTopY, drawX + rectWidth, bgBottomY, currentAccent);
                        guiGraphics.method_25294(drawX, bgTopY, drawX + 1, (drawY + rectHeight) - 1, currentAccent);
                        if (i < activeMods.size() - 1) {
                            Module nextM = activeMods.get(i + 1);
                            float nextAnim = this.animMap.get(nextM).floatValue();
                            int nextRectWidth = FontUtils.width(nextM.getName()) + 8;
                            int nextDrawX = (int) ((screenWidth - nextRectWidth) + ((1.0f - nextAnim) * 30.0f));
                            if (drawX != nextDrawX) {
                                int minX = Math.min(drawX, nextDrawX);
                                int maxX = Math.max(drawX, nextDrawX);
                                guiGraphics.method_25294(minX, (drawY + rectHeight) - 1, maxX + 1, drawY + rectHeight, currentAccent);
                            }
                        } else {
                            guiGraphics.method_25294(drawX, (drawY + rectHeight) - 1, drawX + rectWidth, drawY + rectHeight, currentAccent);
                        }
                    } else {
                        guiGraphics.method_25294(drawX + 2, bgTopY, (drawX + rectWidth) - 1, bgBottomY, currentBg);
                        if (i == 0) {
                            guiGraphics.method_25294(drawX, drawY, drawX + rectWidth, drawY + 1, currentAccent);
                        }
                        guiGraphics.method_25294(drawX, bgTopY, drawX + 2, bgBottomY, currentAccent);
                        guiGraphics.method_25294((drawX + rectWidth) - 1, bgTopY, drawX + rectWidth, (drawY + rectHeight) - 1, currentAccent);
                        if (i < activeMods.size() - 1) {
                            Module nextM2 = activeMods.get(i + 1);
                            float nextAnim2 = this.animMap.get(nextM2).floatValue();
                            int nextRectWidth2 = FontUtils.width(nextM2.getName()) + 8;
                            int nextDrawX2 = (int) (this.x + ((double) ((1.0f - nextAnim2) * (-30.0f))));
                            int thisRight = drawX + rectWidth;
                            int nextRight = nextDrawX2 + nextRectWidth2;
                            if (thisRight != nextRight) {
                                int minX2 = Math.min(thisRight, nextRight);
                                int maxX2 = Math.max(thisRight, nextRight);
                                guiGraphics.method_25294(minX2 - 1, (drawY + rectHeight) - 1, maxX2, drawY + rectHeight, currentAccent);
                            }
                        } else {
                            guiGraphics.method_25294(drawX, (drawY + rectHeight) - 1, drawX + rectWidth, drawY + rectHeight, currentAccent);
                        }
                    }
                    FontUtils.drawString(guiGraphics, name, drawX + 4, drawY + 3, textColor, true);
                    currentY += (double) (14.0f * anim);
                }
                i++;
            }
        }
    }
}
