package popcornclient12.gui;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import popcornclient12.PopcornClient;
import popcornclient12.module.Category;
import popcornclient12.module.Module;
import popcornclient12.setting.BooleanSetting;
import popcornclient12.setting.NumberSetting;
import popcornclient12.setting.Setting;

public final class ClickGuiScreen extends Screen {
    private Category selected = Category.MOVEMENT;
    private Module settingsModule;
    private Module bindingModule;
    private static final int PANEL_W = 620;
    private static final int PANEL_H = 470;
    private int left, top;

    public ClickGuiScreen() { super(Component.literal("Popcorn Client")); }

    @Override protected void init() {
        left = (width - PANEL_W) / 2;
        top = (height - PANEL_H) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        renderBackground(g, mouseX, mouseY, delta);
        g.fill(left, top, left + PANEL_W, top + PANEL_H, 0xF0101010);
        g.fill(left, top, left + PANEL_W, top + 2, 0xFFB8B8B8);
        g.fill(left, top + 35, left + PANEL_W, top + 36, 0xFF393939);
        g.drawString(font, "POPCORN", left + 14, top + 12, 0xFFE6E6E6, false);
        g.drawString(font, "CLIENT  /  1.21.11", left + PANEL_W - 150, top + 13, 0xFF777777, false);

        int cy = top + 49;
        for (Category category : Category.values()) {
            boolean active = category == selected;
            g.fill(left + 10, cy - 4, left + 120, cy + 18, active ? 0xFF454545 : 0xFF202020);
            g.drawString(font, category.title(), left + 18, cy + 2, active ? 0xFFFFFFFF : 0xFF999999, false);
            cy += 27;
        }

        if (settingsModule == null) renderModules(g);
        else renderSettings(g);
        String footer = bindingModule == null
                ? "LEFT CLICK: TOGGLE   RIGHT CLICK: SETTINGS / BIND   ESC: CLOSE"
                : "PRESS A KEY TO BIND  •  ESC TO CANCEL";
        g.drawString(font, footer, left + 14, top + PANEL_H - 18, 0xFF777777, false);
        super.render(g, mouseX, mouseY, delta);
    }

    private void renderModules(GuiGraphics g) {
        List<Module> visible = PopcornClient.MODULES.in(selected);
        g.drawString(font, selected.title().toUpperCase(), left + 140, top + 49, 0xFFBDBDBD, false);
        if (visible.isEmpty()) {
            g.drawString(font, "No modules implemented in this category yet.", left + 140, top + 80, 0xFF777777, false);
            return;
        }
        int y = top + 72;
        for (Module module : visible) {
            g.fill(left + 136, y - 5, left + PANEL_W - 12, y + 27, module.isEnabled() ? 0xFF303A33 : 0xFF242424);
            g.drawString(font, module.name(), left + 148, y, module.isEnabled() ? 0xFFE5E5E5 : 0xFFB0B0B0, false);
            g.drawString(font, keyName(module.keyCode()), left + PANEL_W - 75, y, 0xFF888888, false);
            g.drawString(font, module.description(), left + 148, y + 13, 0xFF777777, false);
            y += 39;
        }
    }

    private void renderSettings(GuiGraphics g) {
        g.drawString(font, "< BACK", left + 140, top + 49, 0xFF999999, false);
        g.drawString(font, settingsModule.name().toUpperCase() + " SETTINGS", left + 140, top + 75, 0xFFDDDDDD, false);
        int y = top + 104;
        g.fill(left + 136, y - 5, left + PANEL_W - 12, y + 25, bindingModule == settingsModule ? 0xFF414141 : 0xFF242424);
        g.drawString(font, "Module keybind", left + 148, y + 4, 0xFFCCCCCC, false);
        String bindText = bindingModule == settingsModule ? "PRESS A KEY..." : keyName(settingsModule.keyCode());
        g.drawString(font, bindText, left + PANEL_W - 145, y + 4, 0xFFE0E0E0, false);
        y += 38;
        if (settingsModule.settings().isEmpty()) {
            g.drawString(font, "No additional settings.", left + 140, y + 4, 0xFF777777, false);
            return;
        }
        for (Setting<?> setting : settingsModule.settings()) {
            g.fill(left + 136, y - 5, left + PANEL_W - 12, y + 25, 0xFF242424);
            g.drawString(font, setting.name(), left + 148, y + 4, 0xFFCCCCCC, false);
            String value = setting instanceof BooleanSetting b ? (b.get() ? "ON" : "OFF")
                    : setting instanceof NumberSetting n ? String.format("%.1f", n.get()) : String.valueOf(setting.get());
            g.drawString(font, value, left + PANEL_W - 70, y + 4, 0xFFE0E0E0, false);
            if (setting instanceof NumberSetting) g.drawString(font, "CLICK: +   SHIFT+CLICK: -", left + 300, y + 4, 0xFF777777, false);
            y += 38;
        }
    }

    private String keyName(int keyCode) {
        if (keyCode == 0) return "NONE";
        String name = GLFW.glfwGetKeyName(keyCode, 0);
        return name == null ? "KEY " + keyCode : name.toUpperCase();
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mouseX = event.x();
        double mouseY = event.y();
        int button = event.button();
        if (button != 0 && button != 1) return super.mouseClicked(event, doubleClick);
        if (settingsModule != null) {
            if (mouseX >= left + 132 && mouseX <= left + 220 && mouseY >= top + 43 && mouseY <= top + 65) {
                settingsModule = null;
                return true;
            }
            if (mouseX >= left + 136 && mouseX <= left + PANEL_W - 12 && mouseY >= top + 99 && mouseY <= top + 129) {
                bindingModule = settingsModule;
                return true;
            }
            int y = top + 142;
            for (Setting<?> setting : settingsModule.settings()) {
                if (mouseX >= left + 136 && mouseX <= left + PANEL_W - 12 && mouseY >= y - 5 && mouseY <= y + 25) {
                    if (setting instanceof BooleanSetting bool) bool.toggle();
                    else if (setting instanceof NumberSetting number) {
                        if (event.hasShiftDown()) number.decrease(); else number.increase();
                    }
                    PopcornClient.MODULES.save();
                    return true;
                }
                y += 38;
            }
            return true;
        }

        int cy = top + 49;
        for (Category category : Category.values()) {
            if (mouseX >= left + 10 && mouseX <= left + 120 && mouseY >= cy - 4 && mouseY <= cy + 18) {
                selected = category;
                return true;
            }
            cy += 27;
        }
        int y = top + 72;
        for (Module module : PopcornClient.MODULES.in(selected)) {
            if (mouseX >= left + 136 && mouseX <= left + PANEL_W - 12 && mouseY >= y - 5 && mouseY <= y + 27) {
                if (button == 1) {
                    settingsModule = module;
                    bindingModule = null;
                } else {
                    module.toggle();
                    PopcornClient.MODULES.save();
                }
                return true;
            }
            y += 39;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int keyCode = event.key();
        if (bindingModule != null) {
            if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
                bindingModule = null;
                return true;
            }
            if (keyCode == GLFW.GLFW_KEY_DELETE || keyCode == GLFW.GLFW_KEY_BACKSPACE) {
                PopcornClient.MODULES.bind(bindingModule, 0);
            } else {
                PopcornClient.MODULES.bind(bindingModule, keyCode);
            }
            bindingModule = null;
            PopcornClient.MODULES.save();
            return true;
        }
        if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
            if (settingsModule != null) settingsModule = null;
            else onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean isPauseScreen() { return false; }
}
