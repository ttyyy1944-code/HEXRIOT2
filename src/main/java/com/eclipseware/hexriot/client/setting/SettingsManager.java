package com.eclipseware.hexriot.client.setting;

import com.eclipseware.hexriot.client.module.Module;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/setting/SettingsManager.class */
@Environment(EnvType.CLIENT)
public class SettingsManager {
    private List<Setting> settings = new ArrayList();

    public void rSetting(Setting in) {
        this.settings.add(in);
    }

    public List<Setting> getSettingsByMod(Module mod) {
        return (List) this.settings.stream().filter(s -> {
            return s.getParentMod().equals(mod);
        }).collect(Collectors.toList());
    }

    public Setting getSettingByName(Module mod, String name) {
        for (Setting s : getSettingsByMod(mod)) {
            if (s.getName().equalsIgnoreCase(name)) {
                return s;
            }
        }
        return null;
    }
}
