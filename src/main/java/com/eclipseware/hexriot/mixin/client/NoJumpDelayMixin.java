package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1309;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/NoJumpDelayMixin.class */
@Mixin({class_1309.class})
@Environment(EnvType.CLIENT)
public abstract class NoJumpDelayMixin {

    @Shadow
    private int field_6228;

    @Inject(method = {"method_5773"}, at = {@At("HEAD")})
    private void removeJumpDelay(CallbackInfo ci) {
        Module jumpMod = HexRiotClient.INSTANCE.moduleManager.getModule("NoJumpDelay");
        if (jumpMod != null && jumpMod.isToggled()) {
            this.field_6228 = 0;
        }
    }
}
