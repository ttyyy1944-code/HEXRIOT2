package com.eclipseware.hexriot.client.clickgui.components;

import com.eclipseware.hexriot.client.clickgui.Clickgui;
import com.eclipseware.hexriot.client.setting.Setting;
import com.eclipseware.hexriot.client.utils.RenderUtils;
import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_124;
import net.minecraft.class_332;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/components/Slider.class */
@Environment(EnvType.CLIENT)
public class Slider extends Button {
    private final Setting setting;
    private boolean isDragging;

    public Slider(Setting setting) {
        super(setting.getName());
        this.setting = setting;
        this.width = 15;
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void drawScreen(class_332 context, int mouseX, int mouseY, float partialTicks) {
        int i;
        if (this.isDragging) {
            dragSetting(mouseX, mouseY);
        }
        if (!isHovering(mouseX, mouseY)) {
            i = 570425344;
        } else {
            i = 1143087650;
        }
        int fill = i;
        context.method_25294((int) this.x, (int) this.y, (int) (this.x + this.width), (int) (this.y + this.height), fill);
        float length = this.x + (this.width * partialMultiplier());
        if (length > this.x) {
            Color theme = RenderUtils.getThemeAccentColor();
            int accent = new Color(theme.getRed(), theme.getGreen(), theme.getBlue(), 120).getRGB();
            context.method_25294((int) this.x, (int) this.y, (int) length, (int) (this.y + this.height), accent);
        }
        String val = String.valueOf(this.setting.getValDouble());
        if (this.setting.onlyInt()) {
            val = String.valueOf((int) this.setting.getValDouble());
        }
        drawString(getName() + " " + String.valueOf(class_124.field_1080) + val, this.x + 2.3f, (this.y - 1.7f) + 6.0f, -1);
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Button, com.eclipseware.hexriot.client.clickgui.components.Item
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        super.mouseClicked(mouseX, mouseY, mouseButton);
        if (isHovering(mouseX, mouseY) && mouseButton == 0) {
            this.isDragging = true;
            setSettingFromX(mouseX);
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public void mouseReleased(int mouseX, int mouseY, int releaseButton) {
        if (releaseButton == 0) {
            this.isDragging = false;
        }
    }

    @Override // com.eclipseware.hexriot.client.clickgui.components.Item
    public boolean isHovering(int mouseX, int mouseY) {
        for (Widget widget : Clickgui.getInstance().getComponents()) {
            if (widget.drag) {
                return false;
            }
        }
        return ((float) mouseX) >= getX() && ((float) mouseX) <= getX() + ((float) getWidth()) && ((float) mouseY) >= getY() && ((float) mouseY) < getY() + ((float) this.height);
    }

    private void dragSetting(int mouseX, int mouseY) {
        setSettingFromX(mouseX);
    }

    private void setSettingFromX(int mouseX) {
        float percent = (mouseX - this.x) / this.width;
        float percent2 = Math.max(0.0f, Math.min(1.0f, percent));
        double range = this.setting.getMax() - this.setting.getMin();
        double result = this.setting.getMin() + (range * ((double) percent2));
        if (this.setting.onlyInt()) {
            this.setting.setValDouble(Math.round(result));
        } else {
            this.setting.setValDouble(Math.round(10.0d * result) / 10.0d);
        }
    }

    private float partialMultiplier() {
        float mult = (float) ((this.setting.getValDouble() - this.setting.getMin()) / (this.setting.getMax() - this.setting.getMin()));
        return Math.max(0.0f, Math.min(1.0f, mult));
    }
}
