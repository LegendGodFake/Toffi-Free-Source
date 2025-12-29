package toffi.free.ui.clickGui;

import com.mojang.blaze3d.matrix.MatrixStack;
import org.lwjgl.glfw.GLFW;
import toffi.free.fonts.Fonts;
import toffi.free.module.api.Module;
import toffi.free.module.settings.*;
import toffi.free.ui.clickGui.settings.Setting;
import toffi.free.ui.clickGui.settings.Settings;
import toffi.free.ui.clickGui.settings.impl.BindObject;
import toffi.free.ui.clickGui.settings.impl.BooleanObject;
import toffi.free.ui.clickGui.settings.impl.SliderObject;
import toffi.free.util.color.ColorUtil;
import toffi.free.util.key.KeyUtil;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.RenderUtil2D;
import toffi.free.util.render.SmartScissor;

import java.util.ArrayList;

/**
 * Created by @Weximus
 *
 * @created 27.12.2025
 */

public class ModuleRender extends Settings {

    public Module module;
    public ArrayList<Settings> settings = new ArrayList<>();
    public boolean extended;
    public float animY;

    float renderAnimation;
    float animationOffset = 0;
    float enabledAnimation = 0;

    public boolean binding = false;

    public ModuleRender(Module module) {
        this.module = module;
        updateSetting();
    }

    @Override
    public void draw(MatrixStack stack, int mouseX, int mouseY) {
        int offset = getSettingHeight(0);
        setAnimation(offset);

        drawBackGroundExtended();

        renderNameModule();
        drawState();
        drawBind();

        drawSettings(stack, mouseX, mouseY);

        super.draw(stack, mouseX, mouseY);
    }

    private void drawBind() {
        float fontSize = 12;

        boolean keyUnBind = module.key == 0;
        String key = binding ? "..." : KeyUtil.getKey(module.key).toUpperCase();
        float wKey = Fonts.mstr.get(fontSize).getWidth(key) + 4;

        if (!keyUnBind || binding) {
            RenderUtil2D.drawRoundRect(x + width - 22 - 1 - wKey, y + (18 / 2f) - 5, wKey, 10, 2, ColorUtil.rgba(52, 30, 32));

            Fonts.mstr.get(fontSize).drawCenterY(key, x + width - 22 - wKey, y + (18 / 2f) + 1, -1);
        }
    }

    private void drawState() {
        /* Анимация переключения состояния модуля */
        double max = !module.enable ? 0 : 9;
        enabledAnimation = MathUtil.lerp(enabledAnimation, (float) max, 10);

        int color = ColorUtil.interpolateColor(
                ColorUtil.rgba(81, 50, 52, 255),
                ColorUtil.rgba(51, 30, 32, 255),
                enabledAnimation / 9
        );

        RenderUtil2D.drawRoundRect(x + width - 22, y + 5.5f, 17, 7, 3, color);
        RenderUtil2D.drawCircle(x + width - 22 + 4 + enabledAnimation, y + 9, 5, -1);
    }

    private void drawBackGroundExtended() {
        RenderUtil2D.drawOutlineRoundRect(
                x, y, width, 18 + renderAnimation, 4,
                ColorUtil.rgba(26, 18, 19),
                ColorUtil.rgba(51, 30, 32)
        );
    }

    private void renderNameModule() {
        Fonts.mstr.get(14).drawCenterY(module.name, x + 4 + animationOffset, y + 18 / 2f, -1);
    }

    private void setAnimation(int offset) {
        renderAnimation = MathUtil.lerp(renderAnimation, offset, 15);
    }

    private void drawSettings(MatrixStack stack, int mouseX, int mouseY) {
        SmartScissor.push();
        SmartScissor.set(panel.x, panel.y, panel.width, panel.height - 3);
        setSetting(stack, mouseX, mouseY);
        SmartScissor.unSet();
        SmartScissor.pop();
    }

    private int getSettingHeight(int offset) {
        if (extended) {
            for (Settings e : settings) {
                if (!e.setting.visible()) continue;
                offset += (int) e.height;
            }
        }
        return offset;
    }

    private void setSetting(MatrixStack stack, int mouseX, int mouseY) {
        float offset = 0;

        SmartScissor.push();
        SmartScissor.set((int) x, (int) y, (int) width, (int) (18 + renderAnimation));

        if (extended || renderAnimation >= 0.05f) {
            for (Settings object : settings) {
                if (object.setting.visible()) {
                    object.x = x;
                    object.y = y + 18 + offset;
                    object.width = 110;
                    object.height = 18;
                    object.draw(stack, mouseX, mouseY);
                    offset += object.height;
                }
            }
        }

        SmartScissor.unSet();
        SmartScissor.pop();
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        if (extended) {
            settings.forEach(p -> p.mouseClicked(mouseX, mouseY, mouseButton));
        }

        /* Обработка кликов по заголовку модуля */
        if (isHovered(mouseX, mouseY, x, y, width, 18) && !isHovered(mouseX, mouseY, x + 10, y, 11, 18)) {
            if (mouseButton == 0) {
                module.toggle();
            } else if (mouseButton == 1 && !module.settingList.isEmpty()) {
                extended = !extended;
            } else if (mouseButton == 2) {
                binding = !binding;
            }
        }
    }

    @Override
    public void mouseScrolled(int mouseX, int mouseY, double delta) {
        if (extended) {
            settings.forEach(p -> p.mouseScrolled(mouseX, mouseY, delta));
        }
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        if (extended) {
            settings.forEach(p -> p.mouseReleased(mouseX, mouseY, mouseButton));
        }
    }

    @Override
    public void keyTyped(int keyCode, int scanCode, int modifiers) {
        if (extended) {
            settings.forEach(p -> p.keyTyped(keyCode, scanCode, modifiers));
        }

        if (binding) {
            if (keyCode != GLFW.GLFW_KEY_DELETE && keyCode != GLFW.GLFW_KEY_ESCAPE) {
                module.key = keyCode;
                binding = false;
            } else {
                module.key = 0;
                binding = false;
            }
        }
    }

    @Override
    public void charTyped(char codePoint, int modifiers) {
        if (extended) {
            settings.forEach(p -> p.charTyped(codePoint, modifiers));
        }
    }

    public void updateSetting() {
        settings.clear();
        for (Setting setting : module.settingList) {
            if (setting instanceof BooleanOption option) {
                settings.add(new BooleanObject(this, option));
            }
            if (setting instanceof SliderOption option) {
                settings.add(new SliderObject(this, option));
            }
            if (setting instanceof BindOption option) {
                settings.add(new BindObject(this, option));
            }
            if (setting instanceof MultiBoxOption option) {
                settings.add(new MultiObject(this, option));
            }
        }
    }
}