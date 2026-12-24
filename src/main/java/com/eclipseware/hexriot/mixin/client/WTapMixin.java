package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.impl.WTap;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_636;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/WTapMixin.class */
@Mixin({class_636.class})
@Environment(EnvType.CLIENT)
public class WTapMixin {
    @Inject(method = {"method_2918"}, at = {@At("RETURN")})
    private void onAttackReturn(class_1657 player, class_1297 target, CallbackInfo ci) {
        WTap wTap;
        if (HexRiotClient.INSTANCE != null && HexRiotClient.INSTANCE.moduleManager != null && (wTap = (WTap) HexRiotClient.INSTANCE.moduleManager.getModule("WTap")) != null && wTap.isToggled()) {
            wTap.onAttackLanded();
        }
    }
}
