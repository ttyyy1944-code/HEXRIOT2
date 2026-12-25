package com.eclipseware.hexriot.client.clickgui;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import com.eclipseware.hexriot.client.setting.ConfigManager;
import com.eclipseware.hexriot.client.utils.FontUtils;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_332;
import net.minecraft.class_310;
import net.minecraft.class_437;

@Environment(EnvType.CLIENT)
public class WelcomeScreen extends class_437 {
    private static final int ACCENT = new Color(55, 145, 255).getRGB();
    private static final int PANEL = new Color(13, 24, 43, 235).getRGB();
    private final List<Category> categories = new ArrayList<>();
    private final List<List<Module>> modulesByCategory = new ArrayList<>();
    private int categoryIndex = -1;
    private long pageStartedAt;
    private float scrollOffset;

    public WelcomeScreen() {
        super(class_2561.method_43470("HexRiot Welcome"));
        this.pageStartedAt = System.currentTimeMillis();
        for (Category category : Category.values()) {
            List<Module> modules = new ArrayList<>();
            for (Module module : HexRiotClient.INSTANCE.moduleManager.getModules(category)) {
                if (!module.isHidden()) {
                    modules.add(module);
                }
            }
            if (!modules.isEmpty()) {
                this.categories.add(category);
                this.modulesByCategory.add(modules);
            }
        }
    }

    @Override
    public boolean method_25421() {
        return false;
    }

    @Override
    public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
    }

    @Override
    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        int width = this.field_22789;
        int height = this.field_22790;
        float animation = Math.min(1.0f, (System.currentTimeMillis() - this.pageStartedAt) / 420.0f);
        int slide = (int) ((1.0f - animation) * 18.0f);
        context.method_25294(0, 0, width, height, new Color(9, 11, 19).getRGB());
        context.method_25294(0, 0, width, 3, ACCENT);
        context.method_25294(0, height - 3, width, height, new Color(29, 22, 54).getRGB());

        if (this.categoryIndex < 0) {
            drawIntro(context, width, height, slide, animation);
        } else {
            drawCategory(context, mouseX, mouseY, width, height, slide);
        }

        drawButton(context, "Saltar", 24, height - 42, 105, height - 16, mouseX, mouseY);
        if (this.categoryIndex >= 0) {
            drawButton(context, "Anterior", width - 278, height - 42, width - 174, height - 16, mouseX, mouseY);
        }
        String nextLabel = this.categoryIndex == this.categories.size() - 1 ? "Terminar" : "Siguiente";
        drawButton(context, nextLabel, width - 160, height - 42, width - 24, height - 16, mouseX, mouseY);
    }

    private void drawIntro(class_332 context, int width, int height, int slide, float animation) {
        long now = System.currentTimeMillis();
        float pulse = (float) (0.5 + 0.5 * Math.sin(now / 430.0));
        int centerX = width / 2;
        int centerY = height / 2;
        int glowAlpha = 28 + (int) (42.0f * pulse);

        // Subtle animated particles with deterministic positions and no extra render state.
        for (int i = 0; i < 12; i++) {
            int particleX = (i * 83 + (int) (now / (18 + (i % 4) * 5)) + width) % Math.max(1, width);
            int particleY = (i * 47 + (int) (now / (30 + (i % 3) * 9)) + height) % Math.max(1, height);
            int particleAlpha = 24 + (int) (30.0f * pulse);
            context.method_25294(particleX, particleY, particleX + 2, particleY + 2,
                    new Color(55, 145, 255, particleAlpha).getRGB());
        }

        context.method_25294(centerX - 194, centerY - 114, centerX + 194, centerY + 114,
                new Color(8, 18, 34, 242).getRGB());
        context.method_25294(centerX - 194, centerY - 114, centerX + 194, centerY - 111, ACCENT);
        context.method_25294(centerX - 194, centerY - 114, centerX - 191, centerY + 114,
                new Color(55, 145, 255, glowAlpha).getRGB());
        context.method_25294(centerX + 191, centerY - 114, centerX + 194, centerY + 114,
                new Color(55, 145, 255, glowAlpha).getRGB());

        int alpha = (int) (255.0f * animation);
        int accentWidth = (int) (220.0f * animation);
        context.method_25294(centerX - (accentWidth / 2), centerY - 32,
                centerX + (accentWidth / 2), centerY - 30, new Color(55, 145, 255, alpha).getRGB());
        int pulseWidth = 150 + (int) (24.0f * pulse);
        context.method_25294(centerX - (pulseWidth / 2), centerY + 94,
                centerX + (pulseWidth / 2), centerY + 95,
                new Color(55, 145, 255, glowAlpha).getRGB());

        FontUtils.drawCenteredString(context, "HEXRIOT", centerX, centerY - 54 + slide,
                new Color(255, 255, 255, alpha).getRGB());
        FontUtils.drawCenteredString(context, "Bienvenido a tu cliente", centerX, centerY - 22 + slide,
                new Color(75, 165, 255, alpha).getRGB());
        FontUtils.drawCenteredString(context, "Una visita rapida por sus categorias y modulos",
                centerX, centerY + 18, new Color(205, 207, 220, alpha).getRGB());
        FontUtils.drawCenteredString(context, this.categories.size() + " categorias  |  " + getModuleCount() + " modulos",
                centerX, centerY + 48, new Color(175, 190, 215, alpha).getRGB());
        FontUtils.drawCenteredString(context, "Pulsa Siguiente para comenzar",
                centerX, centerY + 78, new Color(175, 190, 215, alpha).getRGB());
    }

    private void drawCategory(class_332 context, int mouseX, int mouseY, int width, int height, int slide) {
        Category category = this.categories.get(this.categoryIndex);
        List<Module> modules = this.modulesByCategory.get(this.categoryIndex);
        FontUtils.drawCenteredString(context, category.name().toUpperCase(), width / 2, 34 + slide, ACCENT);
        FontUtils.drawCenteredString(context, "Categoria " + (this.categoryIndex + 1) + " de " + this.categories.size()
                + "  |  " + modules.size() + " modulos", width / 2, 58, new Color(180, 183, 199).getRGB());

        int columns = width >= 1100 ? 3 : width >= 680 ? 2 : 1;
        int margin = 28;
        int gap = 12;
        int cardWidth = (width - (margin * 2) - (gap * (columns - 1))) / columns;
        int cardHeight = 48;
        int rowGap = 8;
        int listTop = 90;
        int listBottom = height - 58;
        int rows = (modules.size() + columns - 1) / columns;
        float contentHeight = rows * (cardHeight + rowGap);
        clampScroll(Math.max(0, contentHeight - (listBottom - listTop)));

        if (listBottom > listTop) {
            context.method_44379(margin, listTop, width - margin, listBottom);
            context.method_51448().pushMatrix();
            context.method_51448().translate(0.0f, this.scrollOffset);
            for (int i = 0; i < modules.size(); i++) {
                int column = i % columns;
                int row = i / columns;
                int x = margin + (column * (cardWidth + gap));
                int y = listTop + (row * (cardHeight + rowGap));
                Module module = modules.get(i);
                context.method_25294(x, y, x + cardWidth, y + cardHeight, PANEL);
                context.method_25294(x, y, x + 3, y + cardHeight, ACCENT);
                FontUtils.drawString(context, fitText(module.getName(), cardWidth - 20), x + 12, y + 7, Color.WHITE.getRGB(), false);
                FontUtils.drawString(context, fitText(module.getDescription(), cardWidth - 20), x + 12, y + 25,
                        new Color(165, 168, 185).getRGB(), false);
            }
            context.method_51448().popMatrix();
            context.method_44380();
        }
        if (contentHeight > listBottom - listTop) {
            FontUtils.drawRightAlignedString(context, "Desplaza para ver todos", width - margin, height - 54,
                    new Color(155, 158, 177).getRGB());
        }
    }

    private boolean inside(int mouseX, int mouseY, int left, int top, int right, int bottom) {
        return mouseX >= left && mouseX <= right && mouseY >= top && mouseY <= bottom;
    }

    private void drawButton(class_332 context, String label, int left, int top, int right, int bottom, int mouseX, int mouseY) {
        boolean hovered = mouseX >= left && mouseX <= right && mouseY >= top && mouseY <= bottom;
        context.method_25294(left, top, right, bottom, hovered ? new Color(58, 49, 88).getRGB() : PANEL);
        FontUtils.drawCenteredString(context, label, (left + right) / 2, top + 8,
                hovered ? Color.WHITE.getRGB() : new Color(205, 207, 220).getRGB());
    }

    private String fitText(String text, int maxWidth) {
        if (text == null || FontUtils.width(text) <= maxWidth) {
            return text == null ? "" : text;
        }
        String shortened = text;
        while (!shortened.isEmpty() && FontUtils.width(shortened + "...") > maxWidth) {
            shortened = shortened.substring(0, shortened.length() - 1);
        }
        return shortened + "...";
    }

    private int getModuleCount() {
        int count = 0;
        for (List<Module> modules : this.modulesByCategory) {
            count += modules.size();
        }
        return count;
    }

    private void clampScroll(float maxScroll) {
        this.scrollOffset = Math.max(-maxScroll, Math.min(0.0f, this.scrollOffset));
    }

    private void resetPageAnimation() {
        this.pageStartedAt = System.currentTimeMillis();
        this.scrollOffset = 0.0f;
    }

    private void nextPage() {
        if (this.categoryIndex + 1 >= this.categories.size()) {
            finish();
            return;
        }
        this.categoryIndex++;
        resetPageAnimation();
    }

    private void previousPage() {
        if (this.categoryIndex < 0) {
            return;
        }
        this.categoryIndex--;
        resetPageAnimation();
    }

    private void finish() {
        ConfigManager.markWelcomeCompleted();
        if (HexRiotClient.INSTANCE.clickGui == null) {
            HexRiotClient.INSTANCE.clickGui = new Clickgui();
        }
        class_310.method_1551().method_1507(HexRiotClient.INSTANCE.clickGui);
    }

    @Override
    public boolean method_25402(class_11909 event, boolean doubleClick) {
        if (event.method_74245() != 0) {
            return super.method_25402(event, doubleClick);
        }
        int mouseX = (int) event.comp_4798();
        int mouseY = (int) event.comp_4799();
        int width = this.field_22789;
        int height = this.field_22790;
        if (inside(mouseX, mouseY, 24, height - 42, 105, height - 16)) {
            finish();
            return true;
        }
        if (inside(mouseX, mouseY, width - 160, height - 42, width - 24, height - 16)) {
            nextPage();
            return true;
        }
        if (this.categoryIndex >= 0 && inside(mouseX, mouseY, width - 278, height - 42, width - 174, height - 16)) {
            previousPage();
            return true;
        }
        return super.method_25402(event, doubleClick);
    }

    @Override
    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int listTop = 90;
        int listBottom = this.field_22790 - 58;
        if (this.categoryIndex >= 0 && mouseY >= listTop && mouseY <= listBottom) {
            int columns = this.field_22789 >= 1100 ? 3 : this.field_22789 >= 680 ? 2 : 1;
            int rows = (this.modulesByCategory.get(this.categoryIndex).size() + columns - 1) / columns;
            float contentHeight = rows * 56.0f;
            float maxScroll = Math.max(0, contentHeight - (listBottom - listTop));
            this.scrollOffset -= (float) verticalAmount * 30.0f;
            clampScroll(maxScroll);
            return true;
        }
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public boolean method_25404(class_11908 input) {
        int key = input.method_74228();
        if (key == 256) {
            finish();
            return true;
        }
        if (key == 262 || key == 257) {
            nextPage();
            return true;
        }
        if (key == 263) {
            previousPage();
            return true;
        }
        return super.method_25404(input);
    }
}
