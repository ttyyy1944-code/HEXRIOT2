package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_746;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/AutoSprintMixin.class */
@Mixin({class_746.class})
@Environment(EnvType.CLIENT)
public class AutoSprintMixin {
    @Inject(method = {"method_5773"}, at = {@At("HEAD")})
    private void onTick(CallbackInfo ci) {
        Module sprintMod = HexRiotClient.INSTANCE.moduleManager.getModule("AutoSprint");
        if (sprintMod == null || !sprintMod.isToggled()) {
            return;
        }
        class_746 player = (class_746) (Object) this;
        if (player.field_6250 > 0.0f && !player.method_5715() && !player.method_6115()) {
            player.method_5728(true);
        }
    }
}
