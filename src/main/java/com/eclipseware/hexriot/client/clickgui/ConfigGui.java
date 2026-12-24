package com.eclipseware.hexriot.client.clickgui;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.ConfigManager;
import com.eclipseware.hexriot.client.utils.FontUtils;
import java.awt.Color;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/ConfigGui.class */
@Environment(EnvType.CLIENT)
public class ConfigGui extends class_437 {
    private final ArrayList<Module> includedModules;
    private double scrollY;

    public ConfigGui() {
        super(class_2561.method_43470("Config Manager"));
        this.includedModules = new ArrayList<>();
        this.scrollY = 0.0d;
        this.includedModules.addAll(HexRiotClient.INSTANCE.moduleManager.modules);
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25394(class_332 guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.method_25394(guiGraphics, mouseX, mouseY, partialTick);
        int w = this.field_22789;
        int h = this.field_22790;
        Module theme = HexRiotClient.INSTANCE.moduleManager.getModule("Theme");
        int r = 55;
        int g = 145;
        int b = 255;
        if (theme != null) {
            r = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent R").getValDouble();
            g = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent G").getValDouble();
            b = (int) HexRiotClient.INSTANCE.settingsManager.getSettingByName(theme, "Accent B").getValDouble();
        }
        int accent = new Color(r, g, b).getRGB();
        guiGraphics.method_25294(0, 0, w, h, new Color(5, 12, 25, 240).getRGB());
        FontUtils.drawCenteredString(guiGraphics, "Cloud Config Manager", w / 2, 20, accent);
        FontUtils.drawCenteredString(guiGraphics, "Select modules to include in your export", w / 2, 35, new Color(170, 170, 170).getRGB());
        boolean exportHovered = mouseX >= (w / 2) - 160 && mouseX <= (w / 2) - 10 && mouseY >= h - 40 && mouseY <= h - 20;
        guiGraphics.method_25294((w / 2) - 160, h - 40, (w / 2) - 10, h - 20, exportHovered ? new Color(30, 61, 96).getRGB() : new Color(16, 32, 54).getRGB());
        FontUtils.drawCenteredString(guiGraphics, "Export to Clipboard", (w / 2) - 85, h - 34, -1);
        boolean importHovered = mouseX >= (w / 2) + 10 && mouseX <= (w / 2) + 160 && mouseY >= h - 40 && mouseY <= h - 20;
        guiGraphics.method_25294((w / 2) + 10, h - 40, (w / 2) + 160, h - 20, importHovered ? new Color(30, 61, 96).getRGB() : new Color(16, 32, 54).getRGB());
        FontUtils.drawCenteredString(guiGraphics, "Import from Clipboard", (w / 2) + 85, h - 34, accent);
        guiGraphics.method_44379((w / 2) - 100, 55, (w / 2) + 100, h - 60);
        guiGraphics.method_51448().pushMatrix();
        guiGraphics.method_51448().translate(0.0f, (float) this.scrollY);
        int y = 60;
        for (Module m : HexRiotClient.INSTANCE.moduleManager.modules) {
            boolean included = this.includedModules.contains(m);
            guiGraphics.method_25294((w / 2) - 80, y, (w / 2) - 65, y + 15, included ? accent : new Color(40, 40, 45).getRGB());
            FontUtils.drawString(guiGraphics, m.getName(), (w / 2) - 55, y + 4, included ? -1 : new Color(140, 140, 140).getRGB(), false);
            y += 20;
        }
        guiGraphics.method_51448().popMatrix();
        guiGraphics.method_44380();
    }

    public boolean method_25402(class_11909 event, boolean doubleClick) {
        double mouseX = event.comp_4798();
        double mouseY = event.comp_4799();
        event.method_74245();
        int w = this.field_22789;
        int h = this.field_22790;
        if (mouseX >= (w / 2) - 160 && mouseX <= (w / 2) - 10 && mouseY >= h - 40 && mouseY <= h - 20) {
            String exported = ConfigManager.exportSpecific(this.includedModules);
            class_310.method_1551().field_1774.method_1455(exported);
            Clickgui.playSound();
            method_25419();
            return true;
        }
        if (mouseX >= (w / 2) + 10 && mouseX <= (w / 2) + 160 && mouseY >= h - 40 && mouseY <= h - 20) {
            String clipboard = class_310.method_1551().field_1774.method_1460();
            ConfigManager.importString(clipboard);
            Clickgui.playSound();
            method_25419();
            return true;
        }
        int y = 60 + ((int) this.scrollY);
        for (Module m : HexRiotClient.INSTANCE.moduleManager.modules) {
            if (mouseX >= (w / 2) - 80 && mouseX <= (w / 2) + 80 && mouseY >= y && mouseY <= y + 15) {
                if (this.includedModules.contains(m)) {
                    this.includedModules.remove(m);
                } else {
                    this.includedModules.add(m);
                }
                Clickgui.playSound();
                return true;
            }
            y += 20;
        }
        return super.method_25402(event, doubleClick);
    }

    public boolean method_25401(double mouseX, double mouseY, double scrollX, double scrollY) {
        return handleScroll(scrollY);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollDelta) {
        return handleScroll(scrollDelta);
    }

    private boolean handleScroll(double scrollDelta) {
        this.scrollY += scrollDelta * 15.0d;
        if (this.scrollY > 0.0d) {
            this.scrollY = 0.0d;
            return true;
        }
        return true;
    }
}
