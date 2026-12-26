package com.eclipseware.hexriot.client.clickgui;

import com.eclipseware.hexriot.client.HexRiotClient;
import com.eclipseware.hexriot.client.i18n.LanguageManager;
import com.eclipseware.hexriot.client.clickgui.components.BindButton;
import com.eclipseware.hexriot.client.clickgui.components.Item;
import com.eclipseware.hexriot.client.clickgui.components.ModuleButton;
import com.eclipseware.hexriot.client.clickgui.components.Widget;
import com.eclipseware.hexriot.client.module.Category;
import com.eclipseware.hexriot.client.module.Module;
import java.awt.Color;
import java.util.ArrayList;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_1109;
import net.minecraft.class_11905;
import net.minecraft.class_11908;
import net.minecraft.class_11909;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_3417;
import com.eclipseware.hexriot.client.utils.GuiTextures;
import net.minecraft.class_437;

/* JADX INFO: loaded from: hexriot-1-.jar:com/eclipseware/hexriot/client/clickgui/Clickgui.class */
@Environment(EnvType.CLIENT)
public class Clickgui extends class_437 {
    private static Clickgui INSTANCE;
    private final ArrayList<Widget> widgets;

    public Clickgui() {
        super(class_2561.method_43470("ClickGui"));
        this.widgets = new ArrayList<>();
        setInstance();
        load();
    }

    public static Clickgui getInstance() {
        if (INSTANCE == null) {
            INSTANCE = new Clickgui();
        }
        return INSTANCE;
    }

    private void setInstance() {
        INSTANCE = this;
    }

    private void load() {
        int x = 20;
        for (Category category : Category.values()) {
            Widget panel = new Widget(LanguageManager.category(category.name()), x, 20, true);
            for (Module m : HexRiotClient.INSTANCE.moduleManager.getModules(category)) {
                if (!m.isHidden()) {
                    panel.addButton(new ModuleButton(m));
                }
            }
            this.widgets.add(panel);
            x += 120;
        }
    }

    public void method_25394(class_332 context, int mouseX, int mouseY, float delta) {
        Item.context = context;
        GuiTextures.drawBackground(context, context.method_51421(), context.method_51443());
        context.method_25294(0, 0, context.method_51421(), context.method_51443(), new Color(5, 12, 25, 105).getRGB());
        int mascotWidth = Math.min(190, Math.max(112, context.method_51421() / 5));
        int mascotHeight = mascotWidth * 1195 / 900;
        int mascotX = Math.max(8, context.method_51421() - mascotWidth - 18);
        int mascotY = Math.max(42, (context.method_51443() - mascotHeight) / 2);
        GuiTextures.drawMascot(context, mascotX, mascotY, mascotWidth, mascotHeight);
        this.widgets.forEach(components -> {
            components.drawScreen(context, mouseX, mouseY, delta);
        });
    }

    public boolean method_25402(class_11909 click, boolean doubled) {
        this.widgets.forEach(components -> {
            components.mouseClicked((int) click.comp_4798(), (int) click.comp_4799(), click.method_74245());
        });
        return super.method_25402(click, doubled);
    }

    public boolean method_25406(class_11909 click) {
        this.widgets.forEach(components -> {
            components.mouseReleased((int) click.comp_4798(), (int) click.comp_4799(), click.method_74245());
        });
        return super.method_25406(click);
    }

    public boolean method_25401(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        if (verticalAmount < 0.0d) {
            this.widgets.forEach(component -> {
                component.setY(component.getY() - 10);
            });
        } else if (verticalAmount > 0.0d) {
            this.widgets.forEach(component2 -> {
                component2.setY(component2.getY() + 10);
            });
        }
        return super.method_25401(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    public boolean method_25404(class_11908 input) {
        boolean wasBinding = false;
        for (Widget widget : this.widgets) {
            for (Item item : widget.getItems()) {
                if (item instanceof ModuleButton) {
                    for (Item subItem : ((ModuleButton) item).getItems()) {
                        if ((subItem instanceof BindButton) && ((BindButton) subItem).isListening) {
                            wasBinding = true;
                        }
                    }
                }
            }
        }
        this.widgets.forEach(component -> {
            component.onKeyPressed(input.method_74228());
        });
        if (wasBinding && input.method_74228() == 256) {
            return true;
        }
        return super.method_25404(input);
    }

    public boolean method_25400(class_11905 input) {
        this.widgets.forEach(component -> {
            component.onKeyTyped(input.method_74226(), input.comp_4794());
        });
        return super.method_25400(input);
    }

    public boolean method_25421() {
        return false;
    }

    public void method_25420(class_332 context, int mouseX, int mouseY, float delta) {
    }

    public final ArrayList<Widget> getComponents() {
        return this.widgets;
    }

    public static void playSound() {
        class_310 mc = class_310.method_1551();
        if (mc.method_1483() != null) {
            mc.method_1483().method_4873(class_1109.method_47978(class_3417.field_15015, 1.0f));
        }
    }
}
