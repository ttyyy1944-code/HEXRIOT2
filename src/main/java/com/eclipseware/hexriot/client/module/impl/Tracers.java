package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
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
import net.minecraft.class_746;
import org.joml.Vector3d;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Tracers.class */
@Environment(EnvType.CLIENT)
public class Tracers extends Module {
    public Tracers() {
        super("Tracers", Category.Render);
        HudRenderCallback.EVENT.register((guiGraphics, tickDelta) -> {
            onHudRender(guiGraphics, tickDelta);
        });
    }

    private void onHudRender(class_332 guiGraphics, Object tickDeltaObj) {
        double startX;
        double startY;
        Color color;
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        float partialTick = getTickDelta(tickDeltaObj);
        Setting crosshairSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Crosshair Attach");
        boolean attachCrosshair = crosshairSetting != null && crosshairSetting.getValBoolean();
        Setting mobsSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Show Mobs");
        boolean showMobs = mobsSetting != null && mobsSetting.getValBoolean();
        if (attachCrosshair) {
            startX = ((double) mc.method_22683().method_4486()) / 2.0d;
            startY = ((double) mc.method_22683().method_4502()) / 2.0d;
        } else {
            double px = class_3532.method_16436(partialTick, mc.field_1724.field_6014, mc.field_1724.method_23317());
            double py = class_3532.method_16436(partialTick, mc.field_1724.field_6036, mc.field_1724.method_23318()) + ((double) mc.field_1724.method_5751());
            double pz = class_3532.method_16436(partialTick, mc.field_1724.field_5969, mc.field_1724.method_23321());
            Vector3d playerPos = RenderUtils.project2D(px, py, pz, partialTick);
            if (playerPos == null) {
                return;
            }
            startX = playerPos.x;
            startY = playerPos.y;
        }
        Color themeColor = RenderUtils.getThemeAccentColor();
        for (class_1297 entity : mc.field_1687.method_18112()) {
            if (!(entity instanceof class_1309 class_746Var)) continue;
            if (class_746Var != mc.field_1724 && class_746Var.method_5805()) {
                boolean isPlayer = class_746Var instanceof class_1657;
                boolean isMob = class_746Var instanceof class_1308;
                if (isPlayer || (isMob && showMobs)) {
                    double dist = mc.field_1724.method_5739(class_746Var);
                    if (dist <= 64.0d) {
                        double ex = class_3532.method_16436(partialTick, ((class_1297) class_746Var).field_6014, class_746Var.method_23317());
                        double ey = class_3532.method_16436(partialTick, ((class_1297) class_746Var).field_6036, class_746Var.method_23318()) + (((double) class_746Var.method_17682()) / 2.0d);
                        double ez = class_3532.method_16436(partialTick, ((class_1297) class_746Var).field_5969, class_746Var.method_23321());
                        Vector3d endProj = RenderUtils.project2D(ex, ey, ez, partialTick);
                        if (endProj != null && endProj.z > 0.0d && endProj.z < 1.0d) {
                            float alpha = Math.max(0.25f, 1.0f - ((float) (dist / 64.0d)));
                            if (isPlayer) {
                                color = new Color(themeColor.getRed(), themeColor.getGreen(), themeColor.getBlue(), (int) (alpha * 180.0f));
                            } else {
                                color = new Color(255, 85, 85, (int) (alpha * 180.0f));
                            }
                            Color color2 = color;
                            RenderUtils.drawLine2D(guiGraphics, startX, startY, endProj.x, endProj.y, color2);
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
