package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import java.awt.Color;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.lang.runtime.ObjectMethods;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.class_1923;
import net.minecraft.class_2338;
import net.minecraft.class_2586;
import net.minecraft.class_2595;
import net.minecraft.class_2601;
import net.minecraft.class_2608;
import net.minecraft.class_2611;
import net.minecraft.class_2614;
import net.minecraft.class_2627;
import net.minecraft.class_2680;
import net.minecraft.class_2741;
import net.minecraft.class_2745;
import net.minecraft.class_2818;
import net.minecraft.class_332;
import net.minecraft.class_3719;
import net.minecraft.class_3720;
import net.minecraft.class_3723;
import net.minecraft.class_3866;
import org.joml.Vector3d;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/StorageESP.class */
@Environment(EnvType.CLIENT)
public class StorageESP extends Module {
    private final List<CachedBlock> cache;
    private int lastUpdateTick;

    /* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/StorageESP$CachedBlock.class */
    @Environment(EnvType.CLIENT)
    private static final class CachedBlock extends Record {
        private final class_2338 pos;
        private final Color color;

        private CachedBlock(class_2338 pos, Color color) {
            this.pos = pos;
            this.color = color;
        }

        @Override // java.lang.Record
        public final String toString() {
            return (String) ObjectMethods.bootstrap(MethodHandles.lookup(), "toString", MethodType.methodType(String.class, CachedBlock.class), CachedBlock.class, "pos;color", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/StorageESP$CachedBlock;->pos:Lnet/minecraft/class_2338;", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/StorageESP$CachedBlock;->color:Ljava/awt/Color;").dynamicInvoker().invoke(this) /* invoke-custom */;
        }

        @Override // java.lang.Record
        public final int hashCode() {
            return (int) ObjectMethods.bootstrap(MethodHandles.lookup(), "hashCode", MethodType.methodType(Integer.TYPE, CachedBlock.class), CachedBlock.class, "pos;color", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/StorageESP$CachedBlock;->pos:Lnet/minecraft/class_2338;", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/StorageESP$CachedBlock;->color:Ljava/awt/Color;").dynamicInvoker().invoke(this) /* invoke-custom */;
        }

        @Override // java.lang.Record
        public final boolean equals(Object o) {
            return (boolean) ObjectMethods.bootstrap(MethodHandles.lookup(), "equals", MethodType.methodType(Boolean.TYPE, CachedBlock.class, Object.class), CachedBlock.class, "pos;color", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/StorageESP$CachedBlock;->pos:Lnet/minecraft/class_2338;", "FIELD:Lcom/eclipseware/hexriot/client/module/impl/StorageESP$CachedBlock;->color:Ljava/awt/Color;").dynamicInvoker().invoke(this, o) /* invoke-custom */;
        }

        public class_2338 pos() {
            return this.pos;
        }

        public Color color() {
            return this.color;
        }
    }

    public StorageESP() {
        super("StorageESP", Category.Render, "Highlights storage blocks like chests, barrels, and shulker boxes.");
        this.cache = new ArrayList();
        this.lastUpdateTick = -999;
        HudRenderCallback.EVENT.register((guiGraphics, tickCounter) -> {
            onRenderHUD(guiGraphics, tickCounter);
        });
    }

    private void onRenderHUD(class_332 guiGraphics, Object tickDeltaObj) {
        Color color;
        if (!isToggled() || mc.field_1724 == null || mc.field_1687 == null) {
            this.cache.clear();
            return;
        }
        float partialTick = getTickDelta(tickDeltaObj);
        Setting tracersSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Tracers");
        Setting fillSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Fill");
        Setting outlineSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Outline");
        boolean showTracers = tracersSetting != null && tracersSetting.getValBoolean();
        boolean doFill = fillSetting != null && fillSetting.getValBoolean();
        boolean doOutline = outlineSetting != null && outlineSetting.getValBoolean();
        if (showTracers || doFill || doOutline) {
            Setting fpsSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "FPS");
            double targetFPS = fpsSetting != null ? fpsSetting.getValDouble() : 30.0d;
            int interval = Math.max(1, (int) (60.0d / targetFPS));
            if (mc.field_1724.field_6012 - this.lastUpdateTick >= interval) {
                this.lastUpdateTick = mc.field_1724.field_6012;
                this.cache.clear();
                Setting chestSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Chest");
                Setting barrelSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Barrel");
                Setting shulkerSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Shulker Box");
                Setting enderChestSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Ender Chest");
                Setting trappedChestSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Trapped Chest");
                Setting hopperSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Hopper");
                Setting dispenserSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Dispenser");
                Setting dropperSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Dropper");
                Setting furnacesSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Furnaces");
                Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
                int range = rangeSetting != null ? (int) rangeSetting.getValDouble() : 32;
                class_2338 playerPos = mc.field_1724.method_24515();
                class_1923 playerChunk = new class_1923(playerPos);
                int chunkRange = (range >> 4) + 1;
                if (mc.field_1687.method_2935() != null) {
                    for (int cx = playerChunk.field_9181 - chunkRange; cx <= playerChunk.field_9181 + chunkRange; cx++) {
                        for (int cz = playerChunk.field_9180 - chunkRange; cz <= playerChunk.field_9180 + chunkRange; cz++) {
                            class_2818 chunk = mc.field_1687.method_2935().method_12126(cx, cz, false);
                            if (chunk != null && !chunk.method_12223()) {
                                for (class_2586 be : chunk.method_12214().values()) {
                                    class_2338 pos = be.method_11016();
                                    if (mc.field_1724.method_5649(((double) pos.method_10263()) + 0.5d, ((double) pos.method_10264()) + 0.5d, ((double) pos.method_10260()) + 0.5d) <= range * range && (color = getColorForEntity(be, chestSetting, barrelSetting, shulkerSetting, enderChestSetting, trappedChestSetting, hopperSetting, dispenserSetting, dropperSetting, furnacesSetting)) != null) {
                                        this.cache.add(new CachedBlock(pos, color));
                                    }
                                }
                            }
                        }
                    }
                }
            }
            double screenCenterX = ((double) mc.method_22683().method_4486()) / 2.0d;
            double screenCenterY = ((double) mc.method_22683().method_4502()) / 2.0d;
            for (CachedBlock cb : this.cache) {
                Vector3d screenPos = RenderUtils.project2D(((double) cb.pos.method_10263()) + 0.5d, ((double) cb.pos.method_10264()) + 0.5d, ((double) cb.pos.method_10260()) + 0.5d, partialTick);
                if (screenPos != null && screenPos.z > 0.0d && screenPos.z < 1.0d) {
                    if (showTracers) {
                        RenderUtils.drawLine2D(guiGraphics, screenCenterX, screenCenterY, screenPos.x, screenPos.y, cb.color);
                    }
                    if (doFill || doOutline) {
                        drawStorageBox(guiGraphics, cb.pos, cb.color, doFill, doOutline, partialTick);
                    }
                }
            }
        }
    }

    private Color getColorForEntity(class_2586 entity, Setting chestSetting, Setting barrelSetting, Setting shulkerSetting, Setting enderChestSetting, Setting trappedChestSetting, Setting hopperSetting, Setting dispenserSetting, Setting dropperSetting, Setting furnacesSetting) {
        if (entity instanceof class_2595) {
            class_2680 state = mc.field_1687.method_8320(entity.method_11016());
            if (trappedChestSetting != null && trappedChestSetting.getValBoolean() && state.method_28498(class_2741.field_12506) && state.method_11654(class_2741.field_12506) != class_2745.field_12569) {
                return getColorFromSetting("Trapped Chest Color");
            }
            if (chestSetting != null && chestSetting.getValBoolean()) {
                return getColorFromSetting("Chest Color");
            }
            return null;
        }
        if ((entity instanceof class_3719) && barrelSetting != null && barrelSetting.getValBoolean()) {
            return getColorFromSetting("Barrel Color");
        }
        if ((entity instanceof class_2627) && shulkerSetting != null && shulkerSetting.getValBoolean()) {
            return getColorFromSetting("Shulker Color");
        }
        if ((entity instanceof class_2611) && enderChestSetting != null && enderChestSetting.getValBoolean()) {
            return getColorFromSetting("Ender Chest Color");
        }
        if ((entity instanceof class_2614) && hopperSetting != null && hopperSetting.getValBoolean()) {
            return getColorFromSetting("Hopper Color");
        }
        if ((entity instanceof class_2601) && dispenserSetting != null && dispenserSetting.getValBoolean()) {
            return getColorFromSetting("Dispenser Color");
        }
        if ((entity instanceof class_2608) && dropperSetting != null && dropperSetting.getValBoolean()) {
            return getColorFromSetting("Dropper Color");
        }
        if (((entity instanceof class_3866) || (entity instanceof class_3720) || (entity instanceof class_3723)) && furnacesSetting != null && furnacesSetting.getValBoolean()) {
            return getColorFromSetting("Furnace Color");
        }
        return null;
    }

    private void drawStorageBox(class_332 guiGraphics, class_2338 pos, Color color, boolean fill, boolean outline, float partialTick) {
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
            guiGraphics.method_25294((int) minX, (int) minY, (int) maxX, (int) maxY, new Color(color.getRed(), color.getGreen(), color.getBlue(), 35).getRGB());
        }
        if (outline) {
            RenderUtils.drawCornerMarks(guiGraphics, minX, minY, maxX, maxY, color);
        }
    }

    private Color getColorFromSetting(String settingName) {
        Setting rSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, settingName + " R");
        Setting gSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, settingName + " G");
        Setting bSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, settingName + " B");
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
