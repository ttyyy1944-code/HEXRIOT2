package com.eclipseware.hexriot.client.macro;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/macro/Macro.class */
@Environment(EnvType.CLIENT)
public class Macro {
    private String name;
    private int keybind;
    private boolean holdMode;
    private List<MacroAction> actions = new ArrayList();
    private boolean enabled = true;

    public Macro(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public List<MacroAction> getActions() {
        return this.actions;
    }

    public void addAction(MacroAction action) {
        this.actions.add(action);
    }

    public void removeAction(int index) {
        if (index < 0 || index >= this.actions.size()) {
            return;
        }
        this.actions.remove(index);
    }

    public void clear() {
        this.actions.clear();
    }

    public int getKeybind() {
        return this.keybind;
    }

    public void setKeybind(int keybind) {
        this.keybind = keybind;
    }

    public boolean isEnabled() {
        return this.enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public boolean isHoldMode() {
        return this.holdMode;
    }

    public void setHoldMode(boolean holdMode) {
        this.holdMode = holdMode;
    }
}
