package com.eclipseware.hexriot.client.clickgui;

import com.eclipseware.hexriot.client.module.Module;
import java.awt.Color;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_4185;
import net.minecraft.class_437;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/DetectionWarningScreen.class */
@Environment(EnvType.CLIENT)
public class DetectionWarningScreen extends class_437 {
    private final List<Module> detectedModules;

    public DetectionWarningScreen(List<Module> detectedModules) {
        super(class_2561.method_43470("Detection Warning"));
        this.detectedModules = detectedModules;
    }

    protected void method_25426() {
        super.method_25426();
        int boxY = (this.field_22790 / 2) + 30;
        method_37063(class_4185.method_46430(class_2561.method_43470("Yes, disable them"), btn -> {
            for (Module m : this.detectedModules) {
                if (m.isToggled()) {
                    m.toggle();
                }
            }
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437) null);
            }
        }).method_46434((this.field_22789 / 2) - 110, boxY, 100, 20).method_46431());
        method_37063(class_4185.method_46430(class_2561.method_43470("No, ignore"), btn2 -> {
            if (this.field_22787 != null) {
                this.field_22787.method_1507((class_437) null);
            }
        }).method_46434((this.field_22789 / 2) + 10, boxY, 100, 20).method_46431());
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25420(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.method_25420(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.method_25294(0, 0, this.field_22789, this.field_22790, new Color(40, 5, 5, 150).getRGB());
    }

    public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
        int startY = (this.field_22790 / 2) - 60;
        guiGraphics.method_25300(this.field_22793, "§c§lWARNING!", this.field_22789 / 2, startY, -1);
        StringBuilder mods = new StringBuilder();
        for (int i = 0; i < this.detectedModules.size(); i++) {
            mods.append(this.detectedModules.get(i).getName());
            if (i < this.detectedModules.size() - 1) {
                mods.append(", ");
            }
        }
        guiGraphics.method_25300(this.field_22793, "§e" + mods.toString() + " §fare enabled.", this.field_22789 / 2, startY + 20, -1);
        guiGraphics.method_25300(this.field_22793, "This is detected on the server you are playing on!", this.field_22789 / 2, startY + 35, -1);
        guiGraphics.method_25300(this.field_22793, "Would you like to disable them?", this.field_22789 / 2, startY + 50, -1);
    }
}
