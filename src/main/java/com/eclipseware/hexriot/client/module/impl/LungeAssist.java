package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1657;
import net.minecraft.class_3966;
import net.minecraft.class_1799;
import net.minecraft.class_1887;
import net.minecraft.class_2868;
import net.minecraft.class_5321;
import net.minecraft.class_6880;
import net.minecraft.class_7923;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/LungeAssist.class */
@Environment(EnvType.CLIENT)
public class LungeAssist extends Module {
    private boolean needsSwapBack;
    private int originalSlot;
    private int swapDelayTicks;
    private boolean waitingForApex;

    public LungeAssist() {
        super("LungeAssist", Category.Combat);
        this.needsSwapBack = false;
        this.originalSlot = -1;
        this.swapDelayTicks = -1;
        this.waitingForApex = false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onKeybind() {
        if (mc == null || mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        int spearSlot = findLungeSpear(mc.field_1724);
        if (spearSlot == -1) {
            super.onKeybind();
            return;
        }
        Setting autoJump = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "AutoJump");
        boolean doJump = autoJump != null && autoJump.getValBoolean();
        if (doJump && mc.field_1724.method_24828()) {
            mc.field_1724.method_6043();
            this.waitingForApex = true;
        } else {
            executeLunge(spearSlot);
        }
    }

    private void executeLunge(int spearSlot) {
        int oldSlot = mc.field_1724.method_31548().method_67532();
        if (oldSlot == spearSlot) {
            mc.invokeStartAttack();
            return;
        }
        mc.field_1724.method_31548().method_61496(spearSlot);
        mc.method_1562().method_52787(new class_2868(spearSlot));
        mc.invokeStartAttack();
        this.needsSwapBack = true;
        this.originalSlot = oldSlot;
        this.swapDelayTicks = 1;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc == null || mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        if (this.waitingForApex && (mc.field_1724.method_18798().field_1351 <= 0.0d || mc.field_1724.method_24828())) {
            int spearSlot = findLungeSpear(mc.field_1724);
            if (spearSlot != -1) {
                executeLunge(spearSlot);
            }
            this.waitingForApex = false;
        }
        if (this.needsSwapBack && !this.waitingForApex) {
            this.swapDelayTicks--;
            if (this.swapDelayTicks <= 0) {
                mc.field_1724.method_31548().method_61496(this.originalSlot);
                mc.method_1562().method_52787(new class_2868(this.originalSlot));
                this.needsSwapBack = false;
            }
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.needsSwapBack = false;
        this.waitingForApex = false;
    }

    private void attackTarget() {
        if (mc.field_1761 != null && mc.field_1765 instanceof class_3966 hit) {
            mc.field_1761.method_2918(mc.field_1724, hit.method_17782());
        }
    }

    private int findLungeSpear(class_1657 player) {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = player.method_31548().method_5438(i);
            String itemName = class_7923.field_41178.method_10221(stack.method_7909()).method_12832();
            if (itemName.contains("spear")) {
                for (class_6880<class_1887> enchant : stack.method_58657().method_57534()) {
                    if (enchant.method_40230().isPresent() && ((class_5321) enchant.method_40230().get()).toString().contains("lunge")) {
                        return i;
                    }
                }
            }
        }
        return -1;
    }
}
