package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1511;
import net.minecraft.class_1713;
import net.minecraft.class_1792;
import net.minecraft.class_1802;
import net.minecraft.class_238;
import net.minecraft.class_490;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoDHand.class */
@Environment(EnvType.CLIENT)
public class AutoDHand extends Module {
    private int oldOffhandSlot;
    private boolean swapped;

    public AutoDHand() {
        super("AutoDHand", Category.Combat, "Automatically swaps to a totem if above a crystal.");
        this.oldOffhandSlot = -1;
        this.swapped = false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        int offhandItemSlot;
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        boolean aboveCrystal = false;
        class_238 checkArea = mc.field_1724.method_5829().method_1009(1.0d, 3.0d, 1.0d).method_989(0.0d, -1.0d, 0.0d);
        for (class_1297 entity : mc.field_1687.method_8335(mc.field_1724, checkArea)) {
            if (entity instanceof class_1511) {
                aboveCrystal = true;
                break;
            }
        }
        boolean needsTotem = mc.field_1724.method_6079().method_7909() != class_1802.field_8288;
        if (aboveCrystal && needsTotem) {
            int totemSlot = findItem(class_1802.field_8288, true);
            if (totemSlot != -1) {
                if (!this.swapped) {
                    this.oldOffhandSlot = findCurrentOffhandItemSlot();
                }
                performSilentSwap(totemSlot);
                this.swapped = true;
                return;
            }
            return;
        }
        if (!aboveCrystal && this.swapped) {
            if (this.oldOffhandSlot != -1 && (offhandItemSlot = findItem(mc.field_1724.method_6079().method_7909(), true)) != -1 && offhandItemSlot != 40) {
                performSilentSwap(this.oldOffhandSlot);
            }
            this.swapped = false;
            this.oldOffhandSlot = -1;
        }
    }

    private int findCurrentOffhandItemSlot() {
        return 40;
    }

    private void performSilentSwap(int slot) {
        if (mc.field_1724 == null) {
            return;
        }
        mc.field_1724.method_5728(false);
        if (mc.field_1755 == null || (mc.field_1755 instanceof class_490)) {
            int containerId = mc.field_1724.field_7498.field_7763;
            mc.field_1761.method_2906(containerId, slot, 40, class_1713.field_7791, mc.field_1724);
        }
    }

    private int findItem(class_1792 item, boolean prioritizeHotbar) {
        if (prioritizeHotbar) {
            for (int i = 0; i < 9; i++) {
                if (mc.field_1724.method_31548().method_5438(i).method_7909() == item) {
                    return i + 36;
                }
            }
            for (int i2 = 9; i2 < 36; i2++) {
                if (mc.field_1724.method_31548().method_5438(i2).method_7909() == item) {
                    return i2;
                }
            }
            return -1;
        }
        for (int i3 = 9; i3 < 36; i3++) {
            if (mc.field_1724.method_31548().method_5438(i3).method_7909() == item) {
                return i3;
            }
        }
        for (int i4 = 0; i4 < 9; i4++) {
            if (mc.field_1724.method_31548().method_5438(i4).method_7909() == item) {
                return i4 + 36;
            }
        }
        return -1;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (this.swapped && this.oldOffhandSlot != -1 && mc.field_1724 != null) {
            performSilentSwap(this.oldOffhandSlot);
        }
        this.swapped = false;
        this.oldOffhandSlot = -1;
    }
}
