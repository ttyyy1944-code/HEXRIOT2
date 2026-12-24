package com.eclipseware.hexriot.client.macro;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/macro/MacroAction.class */
@Environment(EnvType.CLIENT)
public class MacroAction {
    private final ActionType type;
    private final int keyCode;
    private final boolean pressed;
    private final long delayMs;

    /* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/macro/MacroAction$ActionType.class */
    @Environment(EnvType.CLIENT)
    public enum ActionType {
        KEY_PRESS,
        KEY_RELEASE,
        MOUSE_CLICK,
        MOUSE_RELEASE,
        DELAY
    }

    public MacroAction(ActionType type, int keyCode, boolean pressed, long delayMs) {
        this.type = type;
        this.keyCode = keyCode;
        this.pressed = pressed;
        this.delayMs = delayMs;
    }

    public ActionType getType() {
        return this.type;
    }

    public int getKeyCode() {
        return this.keyCode;
    }

    public boolean isPressed() {
        return this.pressed;
    }

    public long getDelayMs() {
        return this.delayMs;
    }
}
