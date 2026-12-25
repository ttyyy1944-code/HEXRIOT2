package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.module.impl.AutoSign;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_7743;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/AutoSignScreenMixin.class */
@Mixin({class_7743.class})
@Environment(EnvType.CLIENT)
public class AutoSignScreenMixin {
    @Inject(method = {"method_25426"}, at = {@At("HEAD")})
    private void onInit(CallbackInfo ci) {
        Module autoSign;
        if (HexRiotClient.INSTANCE != null && HexRiotClient.INSTANCE.moduleManager != null && (autoSign = HexRiotClient.INSTANCE.moduleManager.getModule("AutoSign")) != null && autoSign.isToggled()) {
            AutoSign.handleScreen((class_7743) (Object) this);
        }
    }
}
