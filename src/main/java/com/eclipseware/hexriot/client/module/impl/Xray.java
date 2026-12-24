package com.eclipseware.hexriot.client.module.impl;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.setting.SettingsManager;
import java.util.HashSet;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/impl/Xray.class */
@Environment(EnvType.CLIENT)
public class Xray extends Module {
    public static Xray INSTANCE;
    private final Set<String> customBlocks;

    public Xray() {
        super("Xray", Category.Render, "Only renders ores, chests, and custom blocks.");
        this.customBlocks = new HashSet();
        INSTANCE = this;
        addDefault("diamond_ore");
        addDefault("ancient_debris");
        addDefault("gold_ore");
        addDefault("iron_ore");
        addDefault("chest");
        addDefault("spawner");
    }

    private void addDefault(String id) {
        this.customBlocks.add(id);
        SettingsManager sm = HexRiotClient.INSTANCE.settingsManager;
        if (sm.getSettingByName(this, "Show " + id) == null) {
            sm.rSetting(new Setting("Show " + id, this, true));
        }
    }

    public boolean isImportantBlock(String blockName) {
        if (blockName.contains("ore") && !this.customBlocks.contains(blockName)) {
            addDefault(blockName);
        }
        Setting s = HexRiotClient.INSTANCE.settingsManager.getSettingByName(this, "Show " + blockName);
        if (s != null) {
            return s.getValBoolean();
        }
        return false;
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onEnable() {
        if (mc.field_1769 != null) {
            mc.field_1769.method_3279();
        }
    }

    @Override // com.eclipseware.hexriot.client.module.Module
    public void onDisable() {
        if (mc.field_1769 != null) {
            mc.field_1769.method_3279();
        }
    }
}
