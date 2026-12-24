package com.eclipseware.hexriot.mixin.client;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.clickgui.ConfigGui;
import com.eclipseware.hexriot.client.setting.ConfigManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import net.minecraft.class_408;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/ChatScreenMixin.class */
@Mixin({class_408.class})
@Environment(EnvType.CLIENT)
public class ChatScreenMixin {
    @Inject(method = {"method_44056"}, at = {@At("HEAD")}, cancellable = true)
    private void onHandleChatInput(String message, boolean addToHistory, CallbackInfo ci) {
        if (message.toLowerCase().startsWith("/config")) {
            if (message.toLowerCase().contains("gui")) {
                class_310.method_1551().method_1507(new ConfigGui());
            } else if (message.toLowerCase().contains("export")) {
                String exp = ConfigManager.exportSpecific(HexRiotClient.INSTANCE.moduleManager.modules);
                class_310.method_1551().field_1774.method_1455(exp);
            }
            ci.cancel();
        }
    }
}
