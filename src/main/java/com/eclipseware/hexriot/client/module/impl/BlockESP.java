package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.setting.SettingsManager;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import java.awt.Color;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_2248;
import net.minecraft.class_2338;
import net.minecraft.class_2680;
import net.minecraft.class_332;
import net.minecraft.class_7923;
import org.joml.Vector3d;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/BlockESP.class */
@Environment(EnvType.CLIENT)
public class BlockESP extends Module {
    private final Set<String> defaultBlocks;
    private final List<class_2338> cachedBlocks;
    private long lastCacheTick;

    public BlockESP() {
        super("BlockESP", Category.Render, "Highlights target blocks.");
        this.defaultBlocks = new HashSet();
        this.cachedBlocks = new CopyOnWriteArrayList();
        this.lastCacheTick = 0L;
        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            onRenderHUD(guiGraphics, tickCounter);
        });
        addDefault("obsidian");
        addDefault("bedrock");
        addDefault("diamond_ore");
        addDefault("ancient_debris");
        addDefault("spawner");
        addDefault("end_portal_frame");
    }

    private void addDefault(String id) {
        this.defaultBlocks.add(id);
        SettingsManager sm = HexRiotClient.INSTANCE.settingsManager;
        if (sm.getSettingByName(this, "Find " + id) == null) {
            sm.rSetting(new Setting("Find " + id, this, false));
            sm.rSetting(new Setting(id + " R", this, 255.0d, 0.0d, 255.0d, true));
            sm.rSetting(new Setting(id + " G", this, 255.0d, 0.0d, 255.0d, true));
            sm.rSetting(new Setting(id + " B", this, 255.0d, 0.0d, 255.0d, true));
        }
    }

    private boolean isBlockEnabled(String id) {
        Setting s = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Find " + id);
        return s != null && s.getValBoolean();
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        Setting fpsSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "FPS");
        double targetFPS = fpsSetting != null ? fpsSetting.getValDouble() : 30.0d;
        Math.max(1, (int) (20.0d / targetFPS));
        if (((long) mc.field_1724.field_6012) - this.lastCacheTick < 10) {
            return;
        }
        this.lastCacheTick = mc.field_1724.field_6012;
        Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        int range = rangeSetting != null ? (int) rangeSetting.getValDouble() : 32;
        class_2338 playerPos = mc.field_1724.method_24515();
        List<class_2338> newCache = new ArrayList<>();
        for (int x = -range; x <= range; x++) {
            for (int y = -range; y <= range; y++) {
                for (int z = -range; z <= range; z++) {
                    class_2338 pos = playerPos.method_10069(x, y, z);
                    class_2680 state = mc.field_1687.method_8320(pos);
                    class_2248 block = state.method_26204();
                    String blockName = class_7923.field_41175.method_10221(block).method_12832();
                    if (this.defaultBlocks.contains(blockName) && isBlockEnabled(blockName)) {
                        newCache.add(pos);
                    }
                }
            }
        }
        this.cachedBlocks.clear();
        this.cachedBlocks.addAll(newCache);
    }

    private void onRenderHUD(class_332 guiGraphics, Object tickCounterObj) {
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        float partialTick = getTickDelta(tickCounterObj);
        Setting tracersSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Tracers");
        Setting fillSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Fill");
        Setting outlineSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Outline");
        boolean showTracers = tracersSetting != null && tracersSetting.getValBoolean();
        boolean doFill = fillSetting != null && fillSetting.getValBoolean();
        boolean doOutline = outlineSetting != null && outlineSetting.getValBoolean();
        if (showTracers || doFill || doOutline) {
            for (class_2338 pos : this.cachedBlocks) {
                class_2680 state = mc.field_1687.method_8320(pos);
                String blockName = class_7923.field_41175.method_10221(state.method_26204()).method_12832();
                if (this.defaultBlocks.contains(blockName) && isBlockEnabled(blockName)) {
                    Color color = getColorForBlock(blockName);
                    Vector3d screenPos = RenderUtils.project2D(((double) pos.method_10263()) + 0.5d, ((double) pos.method_10264()) + 0.5d, ((double) pos.method_10260()) + 0.5d, partialTick);
                    if (screenPos != null && screenPos.z > 0.0d && screenPos.z < 1.0d) {
                        if (showTracers) {
                            RenderUtils.drawLine2D(guiGraphics, ((double) mc.method_22683().method_4486()) / 2.0d, ((double) mc.method_22683().method_4502()) / 2.0d, screenPos.x, screenPos.y, color);
                        }
                        if (doFill || doOutline) {
                            drawBlockBox(guiGraphics, pos, color, doFill, doOutline, partialTick);
                        }
                    }
                }
            }
        }
    }

    private void drawBlockBox(class_332 guiGraphics, class_2338 pos, Color color, boolean fill, boolean outline, float partialTick) {
        Vector3d[] corners = {RenderUtils.project2D(pos.method_10263(), pos.method_10264(), pos.method_10260(), partialTick), RenderUtils.project2D(pos.method_10263() + 1, pos.method_10264(), pos.method_10260(), partialTick), RenderUtils.project2D(pos.method_10263(), pos.method_10264() + 1, pos.method_10260(), partialTick), RenderUtils.project2D(pos.method_10263() + 1, pos.method_10264() + 1, pos.method_10260(), partialTick), RenderUtils.project2D(pos.method_10263(), pos.method_10264(), pos.method_10260() + 1, partialTick), RenderUtils.project2D(pos.method_10263() + 1, pos.method_10264(), pos.method_10260() + 1, partialTick), RenderUtils.project2D(pos.method_10263(), pos.method_10264() + 1, pos.method_10260() + 1, partialTick), RenderUtils.project2D(pos.method_10263() + 1, pos.method_10264() + 1, pos.method_10260() + 1, partialTick)};
        double minX = Double.MAX_VALUE;
        double minY = Double.MAX_VALUE;
        double maxX = Double.MIN_VALUE;
        double maxY = Double.MIN_VALUE;
        boolean behind = true;
        for (Vector3d v : corners) {
            if (v != null && v.z > 0.0d && v.z < 1.0d) {
                behind = false;
                minX = Math.min(minX, v.x);
                minY = Math.min(minY, v.y);
                maxX = Math.max(maxX, v.x);
                maxY = Math.max(maxY, v.y);
            }
        }
        if (behind) {
            return;
        }
        if (fill) {
            guiGraphics.method_25294((int) minX, (int) minY, (int) maxX, (int) maxY, new Color(color.getRed(), color.getGreen(), color.getBlue(), 40).getRGB());
        }
        if (outline) {
            int c = color.getRGB();
            guiGraphics.method_25294((int) minX, (int) minY, (int) maxX, ((int) minY) + 1, c);
            guiGraphics.method_25294((int) minX, (int) maxY, (int) maxX, ((int) maxY) + 1, c);
            guiGraphics.method_25294((int) minX, (int) minY, ((int) minX) + 1, (int) maxY, c);
            guiGraphics.method_25294((int) maxX, (int) minY, ((int) maxX) + 1, ((int) maxY) + 1, c);
        }
    }

    private Color getColorForBlock(String blockName) {
        Setting rSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, blockName + " R");
        Setting gSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, blockName + " G");
        Setting bSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, blockName + " B");
        int r = rSetting != null ? (int) rSetting.getValDouble() : 255;
        int g = gSetting != null ? (int) gSetting.getValDouble() : 255;
        int b = bSetting != null ? (int) bSetting.getValDouble() : 255;
        return new Color(r, g, b);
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
