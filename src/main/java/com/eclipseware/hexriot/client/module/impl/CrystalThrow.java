package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1511;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_2246;
import net.minecraft.class_2338;
import net.minecraft.class_2350;
import net.minecraft.class_238;
import net.minecraft.class_239;
import net.minecraft.class_243;
import net.minecraft.class_3965;
import net.minecraft.class_7923;

/**
 * Hold right-click with a sword to place obsidian, then a crystal, and detonate it.
 * The obsidian slot is kept selected until the world confirms the block placement.
 */
@Environment(EnvType.CLIENT)
public final class CrystalThrow extends Module {
    private class_2338 targetPos;
    private class_3965 supportHit;
    private int returnSlot = -1;
    private boolean waitingForObsidian;
    private long lastObsidianAttempt;

    public CrystalThrow() {
        super("CrystalThrow", Category.Crystal,
                "Hold right-click with a sword to place obsidian, place an end crystal, and detonate it.");
    }

    @Override
    public void onEnable() {
        targetPos = null;
        supportHit = null;
        returnSlot = -1;
        waitingForObsidian = false;
        lastObsidianAttempt = 0L;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null
                || mc.field_1761 == null || mc.field_1690 == null) {
            resetCycle();
            return;
        }

        boolean usePressed = mc.field_1690.field_1904.method_1436();
        if (!usePressed || mc.field_1755 != null) {
            resetCycle();
            return;
        }

        if (targetPos == null) {
            class_239 crosshair = mc.field_1765;
            if (!(crosshair instanceof class_3965 hit)
                    || hit.method_17783() != class_239.class_240.field_1332) return;
            supportHit = hit;
            targetPos = hit.method_17777().method_10093(hit.method_17780());
        }

        class_2338 pos = targetPos;
        if (!mc.field_1687.method_22347(pos.method_10084())
                || !mc.field_1687.method_22347(pos.method_10086(2))) {
            if (waitingForObsidian) restoreOriginalSlot();
            waitingForObsidian = false;
            return;
        }

        boolean isObsidian = mc.field_1687.method_8320(pos)
                .method_27852(class_2246.field_10540);

        // We placed (or attempted to place) obsidian on the previous tick.
        // Do not switch back to the sword until the world confirms the block.
        if (waitingForObsidian) {
            if (!isObsidian) {
                int obsidianSlot = ModuleUtils.findItemInHotbar(class_1802.field_8281);
                if (obsidianSlot >= 0 && supportHit != null
                        && System.currentTimeMillis() - lastObsidianAttempt >= 250L) {
                    ModuleUtils.switchToSlot(obsidianSlot);
                    ModuleUtils.setServerSlot(obsidianSlot);
                    mc.field_1761.method_2896(mc.field_1724,
                            class_1268.field_5808, supportHit);
                    mc.field_1724.method_6104(class_1268.field_5808);
                    lastObsidianAttempt = System.currentTimeMillis();
                }
                return;
            }

            int crystalSlot = ModuleUtils.findItemInHotbar(class_1802.field_8301);
            if (crystalSlot < 0) {
                restoreOriginalSlot();
                waitingForObsidian = false;
                return;
            }

            ModuleUtils.switchToSlot(crystalSlot);
            ModuleUtils.setServerSlot(crystalSlot);
            placeCrystal(pos);
            restoreOriginalSlot();
            waitingForObsidian = false;
            return;
        }

        // Only start a new cycle while the sword is actually in the main hand.
        if (!isSwordInMainHand()) {
            targetPos = null;
            supportHit = null;
            return;
        }

        if (isObsidian) {
            class_1511 crystal = findCrystal(pos);
            if (crystal != null) {
                mc.field_1761.method_2918(mc.field_1724, crystal);
                mc.field_1724.method_6104(class_1268.field_5808);
                return;
            }

            int crystalSlot = ModuleUtils.findItemInHotbar(class_1802.field_8301);
            if (crystalSlot < 0) return;

            int original = ModuleUtils.getSelectedSlot();
            ModuleUtils.switchToSlot(crystalSlot);
            ModuleUtils.setServerSlot(crystalSlot);
            placeCrystal(pos);
            ModuleUtils.switchToSlot(original);
            ModuleUtils.setServerSlot(original);
            return;
        }

        int obsidianSlot = ModuleUtils.findItemInHotbar(class_1802.field_8281);
        if (obsidianSlot < 0 || supportHit == null) return;

        returnSlot = ModuleUtils.getSelectedSlot();
        ModuleUtils.switchToSlot(obsidianSlot);
        ModuleUtils.setServerSlot(obsidianSlot);
        mc.field_1761.method_2896(mc.field_1724,
                class_1268.field_5808, supportHit);
        mc.field_1724.method_6104(class_1268.field_5808);
        waitingForObsidian = true;
        lastObsidianAttempt = System.currentTimeMillis();
    }

    private void placeCrystal(class_2338 pos) {
        class_243 hitLocation = new class_243(
                pos.method_10263() + 0.5d,
                pos.method_10264() + 1.0d,
                pos.method_10260() + 0.5d);
        class_3965 crystalHit = new class_3965(
                hitLocation, class_2350.field_11036, pos, false);
        mc.field_1761.method_2896(mc.field_1724,
                class_1268.field_5808, crystalHit);
        mc.field_1724.method_6104(class_1268.field_5808);
    }

    private class_1511 findCrystal(class_2338 pos) {
        for (class_1511 crystal : mc.field_1687.method_18467(class_1511.class,
                new class_238(
                        pos.method_10263(), pos.method_10264() + 1.0d, pos.method_10260(),
                        pos.method_10263() + 1.0d, pos.method_10264() + 3.0d,
                        pos.method_10260() + 1.0d))) {
            if (crystal.method_24515().equals(pos.method_10084())) return crystal;
        }
        return null;
    }

    private boolean isSwordInMainHand() {
        class_1799 held = mc.field_1724.method_5998(class_1268.field_5808);
        if (held.method_7960()) return false;
        String itemPath = class_7923.field_41178
                .method_10221(held.method_7909()).method_12832();
        return itemPath.endsWith("_sword");
    }

    private void restoreOriginalSlot() {
        if (returnSlot >= 0) {
            ModuleUtils.switchToSlot(returnSlot);
            ModuleUtils.setServerSlot(returnSlot);
            returnSlot = -1;
        }
    }

    private void resetCycle() {
        restoreOriginalSlot();
        targetPos = null;
        supportHit = null;
        waitingForObsidian = false;
        lastObsidianAttempt = 0L;
    }

    @Override
    public void onDisable() {
        resetCycle();
    }
}
