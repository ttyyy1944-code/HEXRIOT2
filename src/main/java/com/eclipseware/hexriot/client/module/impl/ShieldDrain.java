package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1268;
import net.minecraft.class_1657;
import net.minecraft.class_1297;
import net.minecraft.class_746;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/ShieldDrain.class */
@Environment(EnvType.CLIENT)
public class ShieldDrain extends Module {
    private double attackDebt;
    private long lastGuiTime;

    public ShieldDrain() {
        super("ShieldDrain", Category.Combat, "Massively inflates CPS against shielding enemies to break/drain their shield.");
        this.attackDebt = 0.0d;
        this.lastGuiTime = 0L;
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("CPS", this, 90.0d, 20.0d, 200.0d, true));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Range", this, 4.0d, 1.0d, 6.0d, false));
        HexRiotClient.INSTANCE.settingsManager.rSetting(new Setting("Legit Mode", this, true));
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onTick() {
        class_1657 class_746Var;
        if (mc.field_1724 == null || mc.field_1687 == null) {
            return;
        }
        if (mc.field_1755 != null) {
            this.lastGuiTime = System.currentTimeMillis();
        }
        Setting legitSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Legit Mode");
        if (legitSetting != null && legitSetting.getValBoolean()) {
            if (mc.field_1755 != null) {
                this.attackDebt = 0.0d;
                return;
            } else if (System.currentTimeMillis() - this.lastGuiTime < 3000) {
                this.attackDebt = 0.0d;
                return;
            }
        }
        Setting cpsSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "CPS");
        Setting rangeSetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Range");
        double cps = cpsSetting != null ? cpsSetting.getValDouble() : 90.0d;
        double range = rangeSetting != null ? rangeSetting.getValDouble() : 4.0d;
        class_1657 class_746Var2 = null;
        double bestDist = range + 0.1d;
        for (class_1297 class_746Var3 : mc.field_1687.method_18112()) {
            if ((class_746Var3 instanceof class_1657) && (class_746Var = (class_1657) class_746Var3) != mc.field_1724 && class_746Var.method_5805()) {
                double dist = mc.field_1724.method_5739(class_746Var);
                if (dist <= range && class_746Var.method_6039() && dist < bestDist) {
                    bestDist = dist;
                    class_746Var2 = class_746Var;
                }
            }
        }
        if (class_746Var2 != null) {
            double attacksPerTick = cps / 20.0d;
            this.attackDebt += attacksPerTick;
            int attacksThisTick = (int) this.attackDebt;
            if (attacksThisTick > 0) {
                for (int i = 0; i < attacksThisTick; i++) {
                    mc.field_1761.method_2918(mc.field_1724, class_746Var2);
                    mc.field_1724.method_6104(class_1268.field_5808);
                }
                this.attackDebt -= (double) attacksThisTick;
                return;
            }
            return;
        }
        this.attackDebt = 0.0d;
    }
}
