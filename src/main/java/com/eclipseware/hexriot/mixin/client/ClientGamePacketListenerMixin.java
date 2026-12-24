package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.module.impl.AutoTotem;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2663;
import net.minecraft.class_310;
import net.minecraft.class_634;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/ClientGamePacketListenerMixin.class */
@Mixin({class_634.class})
@Environment(EnvType.CLIENT)
public class ClientGamePacketListenerMixin {
    @Inject(method = {"method_11148"}, at = {@At("TAIL")})
    private void onHandleEntityEvent(class_2663 packet, CallbackInfo ci) {
        if (packet.method_11470() != 35 || HexRiotClient.INSTANCE == null || HexRiotClient.INSTANCE.moduleManager == null) {
            return;
        }
        class_310 mc = class_310.method_1551();
        if (mc.field_1724 == null || mc.field_1687 == null || packet.method_11469(mc.field_1687) != mc.field_1724) {
            return;
        }
        Module autoTotemModule = HexRiotClient.INSTANCE.moduleManager.getModule("AutoTotem");
        if (autoTotemModule instanceof AutoTotem) {
            AutoTotem autoTotem = (AutoTotem) autoTotemModule;
            if (autoTotemModule.isToggled()) {
                autoTotem.onLocalTotemPop();
            }
        }
    }
}
