package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.utils.ModuleUtils;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1802;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/PearlBind.class */
@Environment(EnvType.CLIENT)
public class PearlBind extends Module {
    private int originalSlot;
    private int phase;

    public PearlBind() {
        super("PearlBind", Category.Movement, "Throws an ender pearl automatically when bound key is pressed");
        this.originalSlot = -1;
        this.phase = 0;
        setSubCategory("Crystal PvP");
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        if (mc.field_1724 == null || mc.field_1687 == null) {
            setToggled(false);
            return;
        }
        int pearlSlot = -1;
        for (int i = 0; i < 9; i++) {
            if (mc.field_1724.method_31548().method_5438(i).method_7909() == class_1802.field_8634) {
                pearlSlot = i;
                break;
            }
        }
        if (pearlSlot != -1) {
            this.originalSlot = ModuleUtils.getSelectedSlot();
            ModuleUtils.switchToSlot(pearlSlot);
            this.phase = 1;
            return;
        }
        setToggled(false);
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        if (mc.field_1724 == null) {
            return;
        }
        if (this.phase == 1) {
            mc.field_1761.method_2919(mc.field_1724, class_1268.field_5808);
            mc.field_1724.method_6104(class_1268.field_5808);
            this.phase = 2;
        } else if (this.phase == 2) {
            ModuleUtils.switchToSlot(this.originalSlot);
            setToggled(false);
            this.phase = 0;
        }
    }
}
