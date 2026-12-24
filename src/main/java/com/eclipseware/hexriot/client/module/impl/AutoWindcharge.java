package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import com.eclipseware.hexriot.client.utils.SilentAimUtil;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1799;
import net.minecraft.class_2886;
import net.minecraft.class_7923;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/AutoWindcharge.class */
@Environment(EnvType.CLIENT)
public class AutoWindcharge extends Module {
    private boolean active;
    private int ticksElapsed;
    private int originalSlot;

    public AutoWindcharge() {
        super("AutoWindcharge", Category.Movement, "Automatically throws a windcharge at your feet.");
        this.active = false;
        this.ticksElapsed = 0;
        this.originalSlot = -1;
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Delay Ticks", this, 2.0d, 1.0d, 10.0d, true));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onKeybind() {
        if (mc.field_1724 == null || mc.method_1562() == null || this.active) {
            return;
        }
        int chargeSlot = findItem("wind_charge");
        if (chargeSlot == -1) {
            super.onKeybind();
            return;
        }
        this.originalSlot = ModuleUtils.getSelectedSlot();
        ModuleUtils.setServerSlot(chargeSlot);
        this.active = true;
        this.ticksElapsed = 0;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (!this.active || mc.field_1724 == null || mc.method_1562() == null) {
            return;
        }
        SilentAimUtil.setRotation(mc.field_1724.method_36454(), 90.0f, 2);
        this.ticksElapsed++;
        Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Delay Ticks");
        int delay = delaySetting != null ? (int) delaySetting.getValDouble() : 2;
        if (this.ticksElapsed == delay) {
            mc.method_1562().method_52787(new class_2886(class_1268.field_5808, 0, mc.field_1724.method_36454(), 90.0f));
            mc.field_1724.method_6104(class_1268.field_5808);
        } else if (this.ticksElapsed > delay) {
            ModuleUtils.resetServerSlot();
            ModuleUtils.setServerSlot(this.originalSlot);
            this.active = false;
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        this.active = false;
    }

    private int findItem(String targetName) {
        for (int i = 0; i < 9; i++) {
            class_1799 stack = mc.field_1724.method_31548().method_5438(i);
            String itemName = class_7923.field_41178.method_10221(stack.method_7909()).method_12832();
            if (itemName.equals(targetName)) {
                return i;
            }
        }
        return -1;
    }
}
