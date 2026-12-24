package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.module.impl.Xray;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2338;
import net.minecraft.class_852;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/VisGraphMixin.class */
@Mixin({class_852.class})
@Environment(EnvType.CLIENT)
public class VisGraphMixin {
    @Inject(method = {"method_3682"}, at = {@At("HEAD")}, cancellable = true)
    private void onSetOpaque(class_2338 pos, CallbackInfo ci) {
        if (Xray.INSTANCE != null && Xray.INSTANCE.isToggled()) {
            ci.cancel();
        }
    }
}
