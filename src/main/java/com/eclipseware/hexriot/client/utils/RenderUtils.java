package com.eclipseware.hexriot.client.utils;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import java.awt.Color;
import java.lang.reflect.Method;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_243;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_4184;
import org.joml.Matrix4f;
import org.joml.Vector3d;
import org.joml.Vector4f;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/utils/RenderUtils.class */
@Environment(EnvType.CLIENT)
public class RenderUtils {
    private static final class_310 mc = class_310.method_1551();
    private static Method getFovMethod;

    public static Vector3d project2D(double x, double y, double z, float partialTicks) {
        class_4184 camera = mc.field_1773.method_19418();
        class_243 camPos = getCameraPos(camera);
        Vector4f vec = new Vector4f((float) (x - camPos.field_1352), (float) (y - camPos.field_1351), (float) (z - camPos.field_1350), 1.0f);
        Matrix4f viewMatrix = new Matrix4f().rotation(camera.method_23767()).invert();
        viewMatrix.transform(vec);
        float fov = getActualFov(camera, partialTicks);
        Matrix4f projMatrix = mc.field_1773.method_22973(fov);
        projMatrix.transform(vec);
        if (vec.w <= 0.001f) {
            return null;
        }
        vec.div(vec.w);
        double screenWidth = mc.method_22683().method_4486();
        double screenHeight = mc.method_22683().method_4502();
        double screenX = (screenWidth / 2.0d) * (((double) vec.x()) + 1.0d);
        double screenY = (screenHeight / 2.0d) * (1.0d - ((double) vec.y()));
        return new Vector3d(screenX, screenY, vec.z());
    }

    private static float getActualFov(class_4184 camera, float partialTicks) {
        try {
            if (getFovMethod == null) {
                getFovMethod = mc.field_1773.getClass().getDeclaredMethod("getFov", class_4184.class, Float.TYPE, Boolean.TYPE);
                getFovMethod.setAccessible(true);
            }
            return ((Float) getFovMethod.invoke(mc.field_1773, camera, Float.valueOf(partialTicks), true)).floatValue();
        } catch (Exception e) {
            return ((Integer) mc.field_1690.method_41808().method_41753()).floatValue();
        }
    }

    private static class_243 getCameraPos(class_4184 camera) {
        return camera.method_71156();
    }

    public static void drawLine2D(class_332 graphics, double x1, double y1, double x2, double y2, Color color) {
        double length = Math.sqrt(((x2 - x1) * (x2 - x1)) + ((y2 - y1) * (y2 - y1)));
        if (length < 0.01d) {
            return;
        }
        float angle = (float) Math.atan2(y2 - y1, x2 - x1);
        graphics.method_51448().pushMatrix();
        graphics.method_51448().translate((float) x1, (float) y1);
        graphics.method_51448().rotate(angle);
        graphics.method_25294(0, 0, (int) Math.ceil(length), 1, color.getRGB());
        graphics.method_51448().popMatrix();
    }

    public static void drawCornerMarks(class_332 graphics, double minX, double minY, double maxX, double maxY, Color color) {
        int c = color.getRGB();
        double boxW = maxX - minX;
        double boxH = maxY - minY;
        double cornerLen = Math.min(Math.min(boxW, boxH) * 0.3d, 15.0d);
        int cl = (int) Math.max(cornerLen, 3.0d);
        graphics.method_25294((int) minX, (int) minY, ((int) minX) + cl, ((int) minY) + 1, c);
        graphics.method_25294((int) minX, (int) minY, ((int) minX) + 1, ((int) minY) + cl, c);
        graphics.method_25294(((int) maxX) - cl, (int) minY, (int) maxX, ((int) minY) + 1, c);
        graphics.method_25294(((int) maxX) - 1, (int) minY, (int) maxX, ((int) minY) + cl, c);
        graphics.method_25294((int) minX, ((int) maxY) - 1, ((int) minX) + cl, (int) maxY, c);
        graphics.method_25294((int) minX, ((int) maxY) - cl, ((int) minX) + 1, (int) maxY, c);
        graphics.method_25294(((int) maxX) - cl, ((int) maxY) - 1, (int) maxX, (int) maxY, c);
        graphics.method_25294(((int) maxX) - 1, ((int) maxY) - cl, (int) maxX, (int) maxY, c);
    }

    public static Color getHealthColor(float pct) {
        if (pct > 0.6f) {
            return new Color(85, 255, 85);
        }
        return pct > 0.3f ? new Color(255, 255, 85) : new Color(255, 85, 85);
    }

    public static Color getThemeAccentColor() {
        Module menu = HexRiotClient.INSTANCE.moduleManager.getModule("Menu");
        if (menu != null) {
            Setting rM = HexRiotClient.INSTANCE.settingsManager.getSettingByName(menu, "Primary R");
            Setting gM = HexRiotClient.INSTANCE.settingsManager.getSettingByName(menu, "Primary G");
            Setting bM = HexRiotClient.INSTANCE.settingsManager.getSettingByName(menu, "Primary B");
            if (rM != null && gM != null && bM != null) {
                return new Color((int) rM.getValDouble(), (int) gM.getValDouble(), (int) bM.getValDouble());
            }
        }
        Module theme = HexRiotClient.INSTANCE.moduleManager.getModule("Theme");
        if (theme != null) {
            Setting rS = HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent R");
            Setting gS = HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent G");
            Setting bS = HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent B");
            if (rS != null && gS != null && bS != null) {
                return new Color((int) rS.getValDouble(), (int) gS.getValDouble(), (int) bS.getValDouble());
            }
        }
        return new Color(55, 145, 255);
    }

    public static Color getThemeSecondaryColor() {
        Module menu = HexRiotClient.INSTANCE.moduleManager.getModule("Menu");
        if (menu != null) {
            Setting rS = HexRiotClient.INSTANCE.settingsManager.getSettingByName(menu, "Secondary R");
            Setting gS = HexRiotClient.INSTANCE.settingsManager.getSettingByName(menu, "Secondary G");
            Setting bS = HexRiotClient.INSTANCE.settingsManager.getSettingByName(menu, "Secondary B");
            if (rS != null && gS != null && bS != null) {
                return new Color((int) rS.getValDouble(), (int) gS.getValDouble(), (int) bS.getValDouble());
            }
        }
        return new Color(8, 16, 30);
    }
}
