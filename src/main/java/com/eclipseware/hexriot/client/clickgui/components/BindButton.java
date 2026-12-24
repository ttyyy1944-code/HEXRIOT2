package com.eclipseware.hexriot.client.clickgui.components;

import com.eclipseware.hexriot.client.clickgui.Clickgui;
import com.eclipseware.hexriot.client.module.Module;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_124;
import net.minecraft.class_332;
import org.lwjgl.glfw.GLFW;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/BindButton.class */
@Environment(EnvType.CLIENT)
public class BindButton extends Button {
    private final Module module;
    public boolean isListening;

    public BindButton(Module module) {
        super("Bind");
        this.module = module;
        this.width = 15;
    }

    private String getKeyName(int key) {
        if (key == -1) {
            return "NONE";
        }
        if (key >= 0 && key <= 7) {
            if (key == 1) {
                return "RMB";
            }
            return key == 2 ? "MMB" : "MB" + (key + 1);
        }
        switch (key) {
            case 32:
                return "SPACE";
            case 256:
                return "NONE";
            case 257:
                return "ENTER";
            case 258:
                return "TAB";
            case 340:
                return "LSHIFT";
            case 341:
                return "LCTRL";
            case 342:
                return "LALT";
            case 344:
                return "RSHIFT";
            case 345:
                return "RCTRL";
            case 346:
                return "RALT";
            default:
                String str = GLFW.glfwGetKeyName(key, 0);
                return str == null ? "UNKNOWN: " + key : str.toUpperCase();
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        int i;
        if (!isHovering(mouseX, mouseY)) {
            i = 570425344;
        } else {
            i = 1143087650;
        }
        int fill = i;
        context.method_25294((int) this.x, (int) this.y, (int) (this.x + this.width), (int) (this.y + this.height), fill);
        if (this.isListening) {
            drawString("Listening...", this.x + 2.3f, (this.y - 1.7f) + 6.0f, -1);
        } else {
            drawString("Bind " + String.valueOf(class_124.field_1080) + getKeyName(this.module.getKeyBind()), this.x + 2.3f, (this.y - 1.7f) + 6.0f, -1);
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        boolean wasListening = this.isListening;
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (wasListening) {
            if (mouseButton != 0 && mouseButton != 1) {
                this.module.setKeyBind(mouseButton);
            }
            this.isListening = false;
            return;
        }
        if (isHovering(mouseX, mouseY)) {
            Clickgui.playSound();
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public void onKeyPressed(int key) {
        if (this.isListening) {
            int targetKey = key;
            if (key == 261 || key == 259 || key == 256) {
                targetKey = -1;
            }
            this.module.setKeyBind(targetKey);
            this.isListening = false;
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button
    public void toggle() {
        this.isListening = !this.isListening;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button
    public boolean getState() {
        return !this.isListening;
    }
}
