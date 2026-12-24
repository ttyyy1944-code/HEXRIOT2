package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_2868;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AttributeSwap.class */
@Environment(EnvType.CLIENT)
public class AttributeSwap extends Module {
    public static AttributeSwap INSTANCE;
    private boolean needsSwapBack;
    private int originalSlot;
    private int ticksWaited;

    public AttributeSwap() {
        super("AttributeSwap", Category.Combat, "Attacks with Primary weapon and swaps to Secondary in the same tick.");
        this.needsSwapBack = false;
        this.originalSlot = -1;
        this.ticksWaited = 0;
        INSTANCE = this;
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Primary Slot (0=Any)", this, 1.0d, 0.0d, 9.0d, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Secondary Slot", this, 2.0d, 1.0d, 9.0d, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Fix Delay (Ticks)", this, 1.0d, 0.0d, 10.0d, true));
    }

    public void onAttack(class_1297 target) {
        if (!isToggled() || mc.field_1724 == null) {
            return;
        }
        Setting primarySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Primary Slot (0=Any)");
        Setting secondarySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Secondary Slot");
        int primary = primarySetting != null ? ((int) primarySetting.getValDouble()) - 1 : 0;
        int secondary = secondarySetting != null ? ((int) secondarySetting.getValDouble()) - 1 : 1;
        int currentSlot = mc.field_1724.method_31548().method_67532();
        if (primary == -1 || currentSlot == primary) {
            mc.method_1562().method_52787(new class_2868(secondary));
            mc.field_1724.method_31548().method_61496(secondary);
            this.needsSwapBack = true;
            this.originalSlot = currentSlot;
            this.ticksWaited = 0;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (isToggled() && mc.field_1724 != null && this.needsSwapBack) {
            Setting fixDelaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Fix Delay (Ticks)");
            int delay = fixDelaySetting != null ? (int) fixDelaySetting.getValDouble() : 1;
            if (this.ticksWaited >= delay) {
                mc.field_1724.method_31548().method_61496(this.originalSlot);
                mc.method_1562().method_52787(new class_2868(this.originalSlot));
                this.needsSwapBack = false;
                return;
            }
            this.ticksWaited++;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (this.needsSwapBack && mc.field_1724 != null && mc.method_1562() != null) {
            mc.field_1724.method_31548().method_61496(this.originalSlot);
            mc.method_1562().method_52787(new class_2868(this.originalSlot));
            this.needsSwapBack = false;
        }
    }
}
