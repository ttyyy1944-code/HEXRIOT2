package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_2824;
import net.minecraft.class_2868;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_9362;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/BreachSwap.class */
@Environment(EnvType.CLIENT)
public class BreachSwap extends Module {
    private boolean needsSwapBack;
    private int originalSlot;
    private int maceSlot;
    private int ticksWaited;

    public BreachSwap() {
        super("BreachSwap", Category.Combat);
        this.needsSwapBack = false;
        this.originalSlot = -1;
        this.maceSlot = -1;
        this.ticksWaited = 0;
    }

    public boolean handleAttack(class_1297 target, class_1657 player) {
        int oldSlot;
        if (!isToggled()) {
            return false;
        }
        this.maceSlot = findBreachMace(player);
        if (this.maceSlot == -1 || (oldSlot = player.method_31548().method_67532()) == this.maceSlot) {
            return false;
        }
        Setting modeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Mode");
        String mode = modeSetting != null ? modeSetting.getValString() : "Swap";
        if (mode.equals("Silent")) {
            if (mc.method_1562() != null) {
                mc.method_1562().method_52787(new class_2868(this.maceSlot));
                mc.method_1562().method_52787(class_2824.method_34206(target, player.method_5715()));
            }
            player.method_6104(class_1268.field_5808);
            player.method_7350();
            this.needsSwapBack = true;
            this.originalSlot = oldSlot;
            this.ticksWaited = 0;
            return true;
        }
        player.method_31548().method_61496(this.maceSlot);
        if (mc.method_1562() != null) {
            mc.method_1562().method_52787(new class_2868(this.maceSlot));
        }
        this.needsSwapBack = true;
        this.originalSlot = oldSlot;
        this.ticksWaited = 0;
        return false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (this.needsSwapBack && mc.field_1724 != null && mc.method_1562() != null) {
            this.ticksWaited++;
            if (this.ticksWaited >= 1) {
                mc.field_1724.method_31548().method_61496(this.originalSlot);
                mc.method_1562().method_52787(new class_2868(this.originalSlot));
                this.needsSwapBack = false;
                this.maceSlot = -1;
            }
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (this.needsSwapBack && mc.field_1724 != null && mc.method_1562() != null) {
            mc.field_1724.method_31548().method_61496(this.originalSlot);
            mc.method_1562().method_52787(new class_2868(this.originalSlot));
        }
        this.needsSwapBack = false;
        this.maceSlot = -1;
    }

    private int findBreachMace(class_1657 player) {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = player.method_31548().method_5438(i);
            if (stack.method_7909() instanceof class_9362) {
                for (class_6880<class_1887> enchant : stack.method_58657().method_57534()) {
                    if (enchant.method_40230().isPresent() && ((class_5321) enchant.method_40230().get()).toString().contains("breach")) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }
}
