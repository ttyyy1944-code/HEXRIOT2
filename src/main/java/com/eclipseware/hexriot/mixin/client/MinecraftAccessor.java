package com.eclipseware.hexriot.mixin.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_310;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/mixin/client/MinecraftAccessor.class */
@Mixin({class_310.class})
@Environment(EnvType.CLIENT)
public interface MinecraftAccessor {
    @Invoker("method_1536")
    boolean invokeStartAttack();

    @Invoker("method_1583")
    void invokeStartUseItem();
}
