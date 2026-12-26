package com.eclipseware.hexriot.client.clickgui;

import com.eclipseware.hexriot.client.i18n.LanguageManager;
import com.eclipseware.hexriot.client.utils.FontUtils;
import java.awt.Color;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;
import com.eclipseware.hexriot.client.utils.GuiTextures;

@Environment(EnvType.CLIENT)
public class LanguageScreen extends class_437 {
    private static final int ACCENT = new Color(55, 145, 255).getRGB();
    private static final int PANEL = new Color(10, 22, 40, 166).getRGB();
    private final class_437 parent;
    private int selected;
    private boolean dontAskAgain;
    private final long openedAt = System.currentTimeMillis();

    public LanguageScreen(class_437 parent) {
        super(class_2561.method_43470("HEXRIOT2 Language"));
        this.parent = parent;
        String[] languages = LanguageManager.getLanguages();
        for (int i = 0; i < languages.length; i++) {
            if (languages[i].equals(LanguageManager.getLanguage())) selected = i;
        }
    }

    @Override
    public boolean method_25421() { return false; }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        int w = this.field_22789, h = this.field_22790;
        float fade = Math.min(1.0f, (System.currentTimeMillis() - openedAt) / 450.0f);
        int alpha = (int) (255 * fade);
        GuiTextures.drawBackground(context, w, h);
        context.method_25294(0, 0, w, h, new Color(4, 12, 28, 105).getRGB());
        int panelW = Math.min(560, w - 32);
        int left = (w - panelW) / 2;
        int top = Math.max(12, (h - 360) / 2);
        context.method_25294(left - 3, top - 3, left + panelW + 3, top + 363, new Color(35, 115, 235, 30).getRGB());
        context.method_25294(left, top, left + panelW, top + 360, PANEL);
        context.method_25294(left, top, left + panelW, top + 3, ACCENT);
        FontUtils.drawCenteredString(context, "HEXRIOT2", w / 2, top + 22, new Color(255,255,255,alpha).getRGB());
        FontUtils.drawCenteredString(context, LanguageManager.tr("welcome"), w / 2, top + 48, new Color(100,175,255,alpha).getRGB());
        FontUtils.drawCenteredString(context, LanguageManager.tr("choose_language"), w / 2, top + 78, new Color(205,210,225,alpha).getRGB());

        String[] names = LanguageManager.getLanguages();
        int columns = panelW >= 430 ? 2 : 1;
        int gap = 10;
        int buttonW = (panelW - 48 - gap * (columns - 1)) / columns;
        int buttonH = 38;
        int startX = left + 24;
        int startY = top + 105;
        for (int i = 0; i < names.length; i++) {
            int col = i % columns, row = i / columns;
            int x = startX + col * (buttonW + gap);
            int y = startY + row * (buttonH + 8);
            boolean active = i == selected;
            boolean hover = mouseX >= x && mouseX <= x + buttonW && mouseY >= y && mouseY <= y + buttonH;
            context.method_25294(x, y, x + buttonW, y + buttonH,
                    active ? new Color(32, 105, 190, 178).getRGB() :
                    hover ? new Color(34, 75, 120, 165).getRGB() : new Color(17, 45, 78, 150).getRGB());
            if (active) context.method_25294(x, y, x + 3, y + buttonH, ACCENT);
            FontUtils.drawCenteredString(context, LanguageManager.getLanguageName(i),
                    x + buttonW / 2, y + 14, active ? Color.WHITE.getRGB() : new Color(190,200,215).getRGB());
        }

        int rows = (names.length + columns - 1) / columns;
        int checkY = startY + rows * (buttonH + 8) + 4;
        int checkX = left + 25;
        context.method_25294(checkX, checkY, checkX + 14, checkY + 14,
                dontAskAgain ? ACCENT : new Color(65,75,90).getRGB());
        if (dontAskAgain) {
            context.method_25294(checkX + 3, checkY + 6, checkX + 6, checkY + 10, Color.WHITE.getRGB());
            context.method_25294(checkX + 6, checkY + 8, checkX + 12, checkY + 5, Color.WHITE.getRGB());
        }
        FontUtils.drawString(context, LanguageManager.tr("dont_ask"), checkX + 22, checkY + 4,
                new Color(205,210,225).getRGB(), false);

        int continueY = top + 323;
        int continueW = Math.min(210, panelW - 48);
        int continueX = w / 2 - continueW / 2;
        boolean hoverContinue = mouseX >= continueX && mouseX <= continueX + continueW && mouseY >= continueY && mouseY <= continueY + 25;
        context.method_25294(continueX, continueY, continueX + continueW, continueY + 25,
                hoverContinue ? new Color(75,155,255).getRGB() : ACCENT);
        FontUtils.drawCenteredString(context, LanguageManager.tr("continue"), w / 2, continueY + 8, Color.WHITE.getRGB());
    }

    @Override
    public boolean method_25402(class_11909 event, boolean doubleClick) {
        if (event.method_74245() != 0) return super.method_25402(event, doubleClick);
        int mx = (int) event.comp_4798(), my = (int) event.comp_4799();
        int w = this.field_22789, h = this.field_22790;
        int panelW = Math.min(560, w - 32);
        int left = (w - panelW) / 2;
        int top = Math.max(12, (h - 360) / 2);
        int columns = panelW >= 430 ? 2 : 1;
        int gap = 10, buttonW = (panelW - 48 - gap * (columns - 1)) / columns, buttonH = 38;
        int startX = left + 24, startY = top + 105;
        for (int i = 0; i < LanguageManager.getLanguages().length; i++) {
            int col = i % columns, row = i / columns;
            int x = startX + col * (buttonW + gap), y = startY + row * (buttonH + 8);
            if (mx >= x && mx <= x + buttonW && my >= y && my <= y + buttonH) {
                selected = i;
                LanguageManager.previewLanguage(LanguageManager.getLanguages()[selected]);
                return true;
            }
        }
        int rows = (LanguageManager.getLanguages().length + columns - 1) / columns;
        int checkY = startY + rows * (buttonH + 8) + 4;
        if (mx >= left + 20 && mx <= left + panelW - 20 && my >= checkY - 4 && my <= checkY + 20) {
            dontAskAgain = !dontAskAgain;
            return true;
        }
        int continueY = top + 323, continueW = Math.min(210, panelW - 48), continueX = w / 2 - continueW / 2;
        if (mx >= continueX && mx <= continueX + continueW && my >= continueY && my <= continueY + 25) {
            LanguageManager.saveSelection(LanguageManager.getLanguages()[selected], dontAskAgain);
            LanguageManager.applyMinecraftLanguage();
            class_310.method_1551().method_1507(parent);
            return true;
        }
        return super.method_25402(event, doubleClick);
    }
}
