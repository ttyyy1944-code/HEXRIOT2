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
import net.minecraft.class_1657;
import net.minecraft.class_3532;
import net.minecraft.class_746;
import org.joml.Vector3d;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Hitboxes.class */
@Environment(EnvType.CLIENT)
public class Hitboxes extends Module {
    private Setting size;
    private Setting visual;

    public Hitboxes() {
        super("Hitboxes", Category.Blatant, "Expands entity hitboxes. Visual option draws it on UI layer.");
        setSubCategory("Semi-Blatant");
        this.size = new Setting("Expand Size", this, 0.2d, 0.0d, 3.0d, false);
        this.visual = new Setting("Visual", this, true);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.size);
        HexRiotClient.INSTANCE.settingsManager.rSetting(this.visual);
        HudRenderCallback.EVENT.register((guiGraphics, tickDeltaObj) -> {
            if (!isToggled() || !this.visual.getValBoolean() || mc.field_1687 == null || mc.field_1724 == null) {
                return;
            }
            Color renderCol = new Color(255, 255, 255, 100);
            float partialTick = getTickDelta(tickDeltaObj);
            double expand = this.size.getValDouble();
            if (expand <= 0.0d) {
                return;
            }
            for (class_1297 entity : mc.field_1687.method_18112()) {
                if (!(entity instanceof class_1657 class_746Var)) continue;
                if (class_746Var != mc.field_1724 && (class_746Var instanceof class_1657)) {
                    double x = class_3532.method_16436(partialTick, ((class_1297) class_746Var).field_6014, class_746Var.method_23317());
                    double y = class_3532.method_16436(partialTick, ((class_1297) class_746Var).field_6036, class_746Var.method_23318());
                    double z = class_3532.method_16436(partialTick, ((class_1297) class_746Var).field_5969, class_746Var.method_23321());
                    float hw = (class_746Var.method_17681() / 2.0f) + ((float) expand);
                    float h = class_746Var.method_17682() + (((float) expand) * 2.0f);
                    double y2 = y - expand;
                    double[][] corners = {new double[]{x - ((double) hw), y2, z - ((double) hw)}, new double[]{x + ((double) hw), y2, z - ((double) hw)}, new double[]{x - ((double) hw), y2 + ((double) h), z - ((double) hw)}, new double[]{x + ((double) hw), y2 + ((double) h), z - ((double) hw)}, new double[]{x - ((double) hw), y2, z + ((double) hw)}, new double[]{x + ((double) hw), y2, z + ((double) hw)}, new double[]{x - ((double) hw), y2 + ((double) h), z + ((double) hw)}, new double[]{x + ((double) hw), y2 + ((double) h), z + ((double) hw)}};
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
                        guiGraphics.method_25294((int) minX, (int) minY, (int) maxX, ((int) minY) + 1, renderCol.getRGB());
                        guiGraphics.method_25294((int) minX, (int) maxY, (int) maxX, ((int) maxY) + 1, renderCol.getRGB());
                        guiGraphics.method_25294((int) minX, (int) minY, ((int) minX) + 1, (int) maxY, renderCol.getRGB());
                        guiGraphics.method_25294((int) maxX, (int) minY, ((int) maxX) + 1, (int) maxY, renderCol.getRGB());
                    }
                }
            }
        });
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
