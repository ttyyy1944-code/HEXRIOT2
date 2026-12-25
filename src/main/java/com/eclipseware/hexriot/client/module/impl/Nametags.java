package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.AnimationUtil;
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
import net.minecraft.class_1799;
import net.minecraft.class_332;
import net.minecraft.class_3532;
import org.joml.Vector3d;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Nametags.class */
@Environment(EnvType.CLIENT)
public class Nametags extends Module {
    public Nametags() {
        super("Nametags", Category.Render);
        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> {
            onHudRender(guiGraphics, tickDelta);
        });
    }

    private void onHudRender(class_332 guiGraphics, Object tickDeltaObj) {
        Color healthColor;
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        float partialTick = getTickDelta(tickDeltaObj);
        Setting playersSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Players");
        boolean showPlayers = playersSetting == null || playersSetting.getValBoolean();
        Setting mobsSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Show Mobs");
        boolean showMobs = mobsSetting != null && mobsSetting.getValBoolean();
        Color themeColor = RenderUtils.getThemeAccentColor();
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1309 living)) continue;
            if (living != mc.field_1724 && living.method_5805()) {
                boolean isPlayer = living instanceof class_1657;
                boolean isMob = living instanceof class_1308;
                if ((isPlayer && showPlayers) || (isMob && showMobs)) {
                    double dist = mc.field_1724.method_5739(living);
                    if (dist <= 64.0d) {
                        double ex = class_3532.method_16436(partialTick, ((class_1297) living).field_6014, living.method_23317());
                        double ey = class_3532.method_16436(partialTick, ((class_1297) living).field_6036, living.method_23318()) + ((double) living.method_17682()) + 0.4d;
                        double ez = class_3532.method_16436(partialTick, ((class_1297) living).field_5969, living.method_23321());
                        Vector3d proj = RenderUtils.project2D(ex, ey, ez, partialTick);
                        if (proj != null && proj.z > 0.0d && proj.z < 1.0d) {
                            float alpha = Math.max(0.3f, 1.0f - ((float) (dist / 64.0d)));
                            int bgAlpha = (int) (alpha * 180.0f);
                            int textAlpha = (int) (alpha * 255.0f);
                            String name = living.method_5477().getString();
                            String hpStr = "";
                            if (living instanceof class_1309) {
                                hpStr = " " + ((int) Math.ceil(living.method_6032())) + "HP";
                            }
                            String distStr = " " + (Math.round(dist * 10.0d) / 10.0d) + "m";
                            int nameWidth = FontUtils.width(name);
                            int hpWidth = FontUtils.width(hpStr);
                            int distWidth = FontUtils.width(distStr);
                            int totalWidth = nameWidth + hpWidth + distWidth;
                            int drawX = ((int) proj.x) - (totalWidth / 2);
                            int drawY = ((int) proj.y) - 10;
                            AnimationUtil.drawRoundedRect(guiGraphics, drawX - 3, drawY - 2, totalWidth + 6, 14, 3, new Color(10, 10, 10, bgAlpha).getRGB());
                            FontUtils.drawString(guiGraphics, name, drawX, drawY, new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), textAlpha).getRGB(), false);
                            if (!hpStr.isEmpty()) {
                                if (living instanceof class_1309) {
                                    class_1309 l = living;
                                    healthColor = RenderUtils.getHealthColor(l.method_6032() / l.method_6063());
                                } else {
                                    healthColor = Color.WHITE;
                                }
                                Color hpColor = healthColor;
                                FontUtils.drawString(guiGraphics, hpStr, drawX + nameWidth, drawY, new Color(hpColor.getRed(), hpColor.getGreen(), hpColor.getBlue(), textAlpha).getRGB(), false);
                            }
                            FontUtils.drawString(guiGraphics, distStr, drawX + nameWidth + hpWidth, drawY, new Color(180, 180, 180, textAlpha).getRGB(), false);
                            if (living instanceof class_1309) {
                                class_1309 living2 = living;
                                class_1799 mainHand = living2.method_6047();
                                class_1799 offHand = living2.method_6079();
                                int itemY = drawY - ((mainHand.method_7960() && offHand.method_7960()) ? 0 : 18);
                                if (!mainHand.method_7960()) {
                                    guiGraphics.method_51427(mainHand, ((int) proj.x) - (offHand.method_7960() ? 8 : 16), itemY - 2);
                                }
                                if (!offHand.method_7960()) {
                                    guiGraphics.method_51427(offHand, ((int) proj.x) + (mainHand.method_7960() ? -8 : 2), itemY - 2);
                                }
                            }
                        }
                    }
                }
            }
        }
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
