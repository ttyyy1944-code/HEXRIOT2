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
 * Hold right-click with a sword to place obsidian, place an end crystal,
 * and detonate it repeatedly at the selected block position.
 */
@Environment(EnvType.CLIENT)
public final class CrystalThrow extends Module {
    private class_2338 targetPos;
    private int deferredRevertSlot = -1;

    public CrystalThrow() {
        super("CrystalThrow", Category.Crystal, "Hold right-click with a sword to rapidly place and detonate end crystals.");
    }

    @Override
    public void onEnable() {
        targetPos = null;
        deferredRevertSlot = -1;
    }

    @Override
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.field_1687 == null
                || mc.field_1761 == null || mc.field_1690 == null) {
            resetCycle();
            return;
        }

        // Restore BOTH client and server hotbar selection on the next tick.
        // Without restoring the client slot, the sword check below fails after
        // the first obsidian/crystal interaction and the placement cycle stops.
        if (deferredRevertSlot != -1) {
            ModuleUtils.switchToSlot(deferredRevertSlot);
            ModuleUtils.setServerSlot(deferredRevertSlot);
            deferredRevertSlot = -1;
        }

        boolean usePressed = mc.field_1690.field_1904.method_1436();
        if (!usePressed || mc.field_1755 != null || !isSwordInMainHand()) {
            targetPos = null;
            return;
        }

        if (targetPos == null) {
            class_239 crosshair = mc.field_1765;
            if (!(crosshair instanceof class_3965)) return;
            class_3965 hit = (class_3965) crosshair;
            if (hit.method_17783() != class_239.class_240.field_1332) return;
            targetPos = hit.method_17777().method_10093(hit.method_17780());
        }

        class_2338 pos = targetPos;
        if (!mc.field_1687.method_22347(pos.method_10084())
                || !mc.field_1687.method_22347(pos.method_10086(2))) {
            return;
        }

        if (mc.field_1687.method_8320(pos).method_27852(class_2246.field_10540)) {
            class_1511 crystal = findCrystal(pos);
            if (crystal != null) {
                mc.field_1761.method_2918(mc.field_1724, crystal);
                mc.field_1724.method_6104(class_1268.field_5808);
                return;
            }

            int crystalSlot = ModuleUtils.findItemInHotbar(class_1802.field_8301);
            if (crystalSlot < 0) return;

            int originalSlot = ModuleUtils.getSelectedSlot();
            // Change the local selected slot as well as the server slot. A packet-only
            // slot spoof leaves the client interaction manager holding the sword stack.
            ModuleUtils.switchToSlot(crystalSlot);
            // End crystals must be placed using a hit point on the TOP surface
            // of the obsidian block, not at the block center.
            class_243 hitLocation = new class_243(
                    pos.method_10263() + 0.5d,
                    pos.method_10264() + 1.0d,
                    pos.method_10260() + 0.5d);
            class_3965 crystalHit = new class_3965(
                    hitLocation, class_2350.field_11036, pos, false);
            mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, crystalHit);
            mc.field_1724.method_6104(class_1268.field_5808);
            deferredRevertSlot = originalSlot;
            return;
        }

        int obsidianSlot = ModuleUtils.findItemInHotbar(class_1802.field_8281);
        if (obsidianSlot < 0) return;
        class_239 crosshair = mc.field_1765;
        if (!(crosshair instanceof class_3965)) return;
        class_3965 supportHit = (class_3965) crosshair;
        int originalSlot = ModuleUtils.getSelectedSlot();
        ModuleUtils.switchToSlot(obsidianSlot);
        mc.field_1761.method_2896(mc.field_1724, class_1268.field_5808, supportHit);
        mc.field_1724.method_6104(class_1268.field_5808);
        deferredRevertSlot = originalSlot;
    }

    private class_1511 findCrystal(class_2338 pos) {
        for (class_1511 crystal : mc.field_1687.method_18467(class_1511.class,
                new class_238(
                        pos.method_10263(), pos.method_10264() + 1.0d, pos.method_10260(),
                        pos.method_10263() + 1.0d, pos.method_10264() + 3.0d, pos.method_10260() + 1.0d))) {
            if (crystal.method_24515().equals(pos.method_10084())) return crystal;
        }
        return null;
    }

    private boolean isSwordInMainHand() {
        class_1799 held = mc.field_1724.method_5998(class_1268.field_5808);
        if (held.method_7960()) return false;
        String itemPath = class_7923.field_41178.method_10221(held.method_7909()).method_12832();
        return itemPath.endsWith("_sword");
    }

    private void resetCycle() {
        targetPos = null;
        if (deferredRevertSlot != -1) {
            ModuleUtils.switchToSlot(deferredRevertSlot);
            ModuleUtils.setServerSlot(deferredRevertSlot);
            deferredRevertSlot = -1;
        }
    }

    @Override
    public void onDisable() {
        resetCycle();
    }
}
