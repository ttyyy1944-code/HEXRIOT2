package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2874;
import net.minecraft.class_765;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/LightTextureMixin.class */
@Mixin({class_765.class})
@Environment(EnvType.CLIENT)
public class LightTextureMixin {
    @Inject(method = {"method_23284"}, at = {@At("HEAD")}, cancellable = true)
    private static void onGetBrightness(class_2874 dimensionType, int lightLevel, CallbackInfoReturnable<Float> cir) {
        Setting mode;
        Module fbMod = HexRiotClient.INSTANCE.moduleManager.getModule("Fullbright");
        if (fbMod != null && fbMod.isToggled() && (mode = HexRiotClient.INSTANCE.settingsManager.getSettingByName(fbMod, "Mode")) != null && mode.getValString().equals("Gamma")) {
            cir.setReturnValue(Float.valueOf(15.0f));
        }
    }
}
