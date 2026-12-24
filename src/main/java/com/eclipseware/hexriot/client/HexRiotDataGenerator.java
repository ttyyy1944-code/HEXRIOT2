package com.eclipseware.hexriot.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/HexRiotDataGenerator.class */
@Environment(EnvType.CLIENT)
public class HexRiotDataGenerator implements DataGeneratorEntrypoint {
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        fabricDataGenerator.createPack();
    }
}
