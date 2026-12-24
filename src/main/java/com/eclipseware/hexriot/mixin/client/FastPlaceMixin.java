package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.impl.FastPlace;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/FastPlaceMixin.class */
@Mixin({class_310.class})
@Environment(EnvType.CLIENT)
public class FastPlaceMixin {

    @Shadow
    private int field_1752;

    @Inject(method = {"method_1574"}, at = {@At("HEAD")})
    private void onTick(CallbackInfo ci) {
        if (FastPlace.INSTANCE != null && FastPlace.INSTANCE.isToggled()) {
            Setting delaySetting = HexRiotClient.INSTANCE.settingsManager.getSettingByName(FastPlace.INSTANCE, "Delay (Ticks)");
            int targetDelay = delaySetting != null ? (int) delaySetting.getValDouble() : 0;
            if (this.field_1752 > targetDelay) {
                this.field_1752 = targetDelay;
            }
        }
    }
}
