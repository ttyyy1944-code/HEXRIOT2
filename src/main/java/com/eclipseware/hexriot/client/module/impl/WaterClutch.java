package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import com.eclipseware.hexriot.client.utils.RotationManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_243;
import net.minecraft.class_3965;
import net.minecraft.class_7923;

/** Places water beneath the player during a fall to reduce fall damage. */
@Environment(EnvType.CLIENT)
public final class WaterClutch extends Module {
    private int waterSlot = -1;
    private int originalSlot = -1;
    private int cooldown;
    private boolean placed;

    public WaterClutch() {
        super("WaterClutch", Category.Movement, "Automatically places water beneath you to stop a fall.");
    }

    @Override
    public void onEnable() {
        waterSlot = -1;
        originalSlot = -1;
        cooldown = 0;
        placed = false;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null || mc.field_1761 == null) return;
        if (RodCombo.isComboRunning()) return;
        if (cooldown > 0) { cooldown--; return; }
        if (mc.field_1724.method_24828()) {
            if (placed) {
                int emptyBucket = findItem("bucket");
                if (emptyBucket >= 0) {
                    ModuleUtils.switchToSlot(emptyBucket);
                    class_2338 waterPos = mc.field_1724.method_24515();
                    class_3965 hit = new class_3965(class_243.method_24953(waterPos), class_2350.field_11036, waterPos, false);
                    mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
                    mc.field_1724.method_6104(class_1268.field_5808);
                }
                restoreSlot();
                placed = false;
            }
            return;
        }
        Setting trigger = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Trigger Fall Speed");
        double triggerSpeed = trigger != null ? trigger.getValDouble() : 0.55d;
        if (mc.field_1724.method_18798().field_1351 > -triggerSpeed) return;
        if (waterSlot < 0) waterSlot = findItem("water_bucket");
        if (waterSlot < 0) return;
        if (originalSlot < 0) originalSlot = ModuleUtils.getSelectedSlot();

        class_2338 waterPos = mc.field_1724.method_24515();
        class_2338 support = waterPos.method_10074();
        if (!mc.field_1687.method_8320(waterPos).method_26215()) return;
        if (mc.field_1687.method_8320(support).method_26215()) return;

        ModuleUtils.switchToSlot(waterSlot);
        class_243 hitPos = class_243.method_24953(support).method_1031(0.0d, 0.5d, 0.0d);
        float[] rotations = ModuleUtils.getRotations(mc.field_1724.method_33571(), hitPos);
        RotationManager.keepRotated(rotations[0], rotations[1], 180.0f, false);
        if (!RotationManager.isAtTarget()) return;

        class_3965 hit = new class_3965(hitPos, class_2350.field_11036, support, false);
        mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, hit);
        mc.field_1724.method_6104(class_1268.field_5808);
        placed = true;
        cooldown = 5;
    }

    private int findItem(String name) {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (class_7923.field_41178.method_10221(stack.method_7909()).method_12832().equals(name)) return i;
        }
        return -1;
    }

    private void restoreSlot() {
        if (originalSlot >= 0 && originalSlot < 9) ModuleUtils.switchToSlot(originalSlot);
        originalSlot = -1;
        RotationManager.requestReturn();
    }

    @Override
    public void onDisable() {
        if (mc != null && mc.field_1724 != null) restoreSlot();
        placed = false;
        waterSlot = -1;
        cooldown = 0;
    }
}
