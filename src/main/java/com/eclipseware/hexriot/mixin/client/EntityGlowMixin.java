package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.impl.ESP;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1308;
import net.minecraft.class_1657;
import net.minecraft.class_310;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/EntityGlowMixin.class */
@Mixin({class_1297.class})
@Environment(EnvType.CLIENT)
public abstract class EntityGlowMixin {
    @Inject(method = {"method_5851"}, at = {@At("HEAD")}, cancellable = true)
    private void forceGlowForESP(CallbackInfoReturnable<Boolean> cir) {
        ESP esp;
        Setting mode;
        if (HexRiotClient.INSTANCE == null || HexRiotClient.INSTANCE.moduleManager == null || (esp = (ESP) HexRiotClient.INSTANCE.moduleManager.getModule("ESP")) == null || !esp.isToggled() || (mode = HexRiotClient.INSTANCE.settingsManager.getSettingByName(esp, "Mode")) == null) {
            return;
        }
        if (mode.getValString().equals("Outline") || mode.getValString().equals("Hybrid")) {
            class_746 class_746Var = (class_1297) this;
            Setting showMobs = HexRiotClient.INSTANCE.settingsManager.getSettingByName(esp, "Show Mobs");
            boolean mobs = showMobs != null && showMobs.getValBoolean();
            if ((class_746Var instanceof class_1657) && class_746Var != class_310.method_1551().field_1724) {
                cir.setReturnValue(true);
            } else if ((class_746Var instanceof class_1308) && mobs) {
                cir.setReturnValue(true);
            }
        }
    }

    @Inject(method = {"method_22861"}, at = {@At("HEAD")}, cancellable = true)
    private void forceGlowColor(CallbackInfoReturnable<Integer> cir) {
        ESP esp;
        Setting mode;
        if (HexRiotClient.INSTANCE == null || HexRiotClient.INSTANCE.moduleManager == null || (esp = (ESP) HexRiotClient.INSTANCE.moduleManager.getModule("ESP")) == null || !esp.isToggled() || (mode = HexRiotClient.INSTANCE.settingsManager.getSettingByName(esp, "Mode")) == null) {
            return;
        }
        if (mode.getValString().equals("Outline") || mode.getValString().equals("Hybrid")) {
            class_746 class_746Var = (class_1297) this;
            Setting showMobs = HexRiotClient.INSTANCE.settingsManager.getSettingByName(esp, "Show Mobs");
            boolean mobs = showMobs != null && showMobs.getValBoolean();
            if ((class_746Var instanceof class_1657) && class_746Var != class_310.method_1551().field_1724) {
                cir.setReturnValue(10173695);
            } else if ((class_746Var instanceof class_1308) && mobs) {
                cir.setReturnValue(16737330);
            }
        }
    }
}
