package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.impl.Hitboxes;
import com.eclipseware.hexriot.client.setting.Setting;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1297;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/EntityMixin.class */
@Mixin({class_1297.class})
@Environment(EnvType.CLIENT)
public class EntityMixin {
    @Inject(method = {"method_5871"}, at = {@At("RETURN")}, cancellable = true)
    private void adjustPickRadius(CallbackInfoReturnable<Float> cir) {
        Setting size;
        Hitboxes hitboxes = (Hitboxes) HexRiotClient.INSTANCE.moduleManager.getModule("Hitboxes");
        if (hitboxes != null && hitboxes.isToggled() && (size = HexRiotClient.INSTANCE.settingsManager.getSettingByName(hitboxes, "Expand Size")) != null) {
            cir.setReturnValue(Float.valueOf(((Float) cir.getReturnValue()).floatValue() + ((float) size.getValDouble())));
        }
    }
}
