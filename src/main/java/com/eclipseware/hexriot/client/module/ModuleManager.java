package com.eclipseware.hexriot.client.module;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/module/ModuleManager.class */
@Environment(EnvType.CLIENT)
public class ModuleManager {
    public List<Module> modules = new ArrayList();

    public List<Module> getModules(Category category) {
        return (List) this.modules.stream().filter(m -> {
            return m.getCategory() == category;
        }).collect(Collectors.toList());
    }

    public Module getModule(String name) {
        for (Module m : this.modules) {
            if (m.getName().equalsIgnoreCase(name)) {
                return m;
            }
        }
        return null;
    }
}
