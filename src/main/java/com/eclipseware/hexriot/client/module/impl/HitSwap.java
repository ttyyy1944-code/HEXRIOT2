package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1799;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/HitSwap.class */
@Environment(EnvType.CLIENT)
public class HitSwap extends Module {
    public static HitSwap INSTANCE;
    private int originalSlot;
    private boolean swapped;
    private int deferredSlot;

    public HitSwap() {
        super("HitSwap", Category.Combat, "Automatically swaps to best weapon before hitting, then swaps back.");
        this.originalSlot = -1;
        this.swapped = false;
        this.deferredSlot = -1;
        INSTANCE = this;
    }

    public void onPreAttack(class_1297 target) {
        if (!isToggled() || mc.field_1724 == null) {
            return;
        }
        int bestSlot = getBestWeapon();
        this.originalSlot = mc.field_1724.method_31548().method_67532();
        if (bestSlot != -1 && bestSlot != this.originalSlot) {
            ModuleUtils.setServerSlot(bestSlot);
            this.swapped = true;
        }
    }

    public void onPostAttack(class_1297 target) {
        if (this.swapped) {
            this.deferredSlot = this.originalSlot;
            this.swapped = false;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (this.deferredSlot != -1) {
            ModuleUtils.setServerSlot(this.deferredSlot);
            this.deferredSlot = -1;
        }
    }

    private int getBestWeapon() {
        int bestSlot = -1;
        double bestDamage = -1.0d;
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            if (!stack.method_7960()) {
                double dmg = 1.0d;
                String name = stack.method_7909().toString().toLowerCase();
                if (name.contains("sword")) {
                    if (name.contains("netherite")) {
                        dmg = 8.0d;
                    } else if (name.contains("diamond")) {
                        dmg = 7.0d;
                    } else {
                        dmg = name.contains("iron") ? 6.0d : 5.0d;
                    }
                } else if (name.contains("axe")) {
                    dmg = (name.contains("netherite") || name.contains("diamond")) ? 9.0d : 7.0d;
                }
                if (dmg > bestDamage) {
                    bestDamage = dmg;
                    bestSlot = i;
                }
            }
        }
        return bestSlot;
    }
}
