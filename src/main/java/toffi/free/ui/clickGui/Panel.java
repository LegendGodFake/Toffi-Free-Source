package toffi.free.ui.clickGui;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.util.math.MathHelper;
import toffi.free.Toffi;
import toffi.free.fonts.Fonts;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;
import toffi.free.ui.clickGui.settings.Settings;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.SmartScissor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Created by @Weximus
 *
 * @created 27.12.2025
 */

public class Panel extends Settings {

    public final Category category;
    private final List<ModuleRender> moduleRenders = new ArrayList<>();

    protected float x;
    protected float y;
    protected final float width = 110;
    protected final float height = 245;

    private float maxHeight = 0;
    public float scroll, scrollOut;

    public Panel(Category category) {
        this.category = category;

        /* Инициализация рендеров модулей для данной категории */
        for (Module module : Toffi.instance.manager.modules) {
            if (module.category == category) {
                ModuleRender render = new ModuleRender(module);
                moduleRenders.add(render);
                render.panel = this;
            }
        }
    }

    @Override
    public void draw(MatrixStack stack, int mouseX, int mouseY) {
        setAnimationScroll();
        drawSetting(stack, mouseX, mouseY);
        super.draw(stack, mouseX, mouseY);
    }

    private void setAnimationScroll() {
        scrollOut = MathUtil.lerp(scrollOut, scroll, 10);
    }

    private void drawSetting(MatrixStack stack, int mouseX, int mouseY) {
        float animationValue = 1;
        float halfAnimationValueRest = (1 - animationValue) / 2f;

        float panelHeight = this.height;
        float panelX = this.x + (this.width * halfAnimationValueRest);
        float panelY = this.y + (panelHeight * halfAnimationValueRest - 3);
        float panelWidth = this.width * animationValue;
        float panelHeightAnimated = panelHeight * animationValue;

        panelX = panelX * animationValue +
                ((Minecraft.getInstance().getMainWindow().getScaledWidth() - panelWidth) * halfAnimationValueRest);

        renderWithScrolling(stack, panelX, panelY, panelWidth, panelHeightAnimated, mouseX, mouseY);
    }

    private void renderWithScrolling(MatrixStack stack, float panelX, float panelY,
                                     float panelWidth, float panelHeight, int mouseX, int mouseY) {

        SmartScissor.push();
        SmartScissor.set(panelX, panelY + 23, panelWidth, panelHeight - 23);

        updateScrolling();
        renderModules(stack, mouseX, mouseY);

        SmartScissor.unSet();
        SmartScissor.pop();
    }

    private void updateScrolling() {
        /* Ограничение скролла в пределах контента */
        if (maxHeight > height) {
            scroll = MathHelper.clamp(scroll, -maxHeight + height - 28, 0);
            scrollOut = MathHelper.clamp(scrollOut, -maxHeight + height - 28, 0);
        } else {
            scroll = 0;
            scrollOut = 0;
        }
    }

    private void renderModules(MatrixStack stack, int mouseX, int mouseY) {
        /* Сортировка модулей по ширине названия (от самого широкого к узкому) */
        List<ModuleRender> sortedModules = moduleRenders.stream()
                .sorted(Comparator.comparing(
                        render -> Fonts.mstr.get(14).getWidth(render.module.name),
                        Comparator.reverseOrder()
                ))
                .toList();

        float offset = 0;

        for (ModuleRender render : sortedModules) {
            render.x = this.x + 3;
            render.animY = MathUtil.lerp(render.animY, this.y + offset + scrollOut + 25, 15);
            render.y = render.animY;
            render.width = this.width - 6;
            render.height = calculateModuleHeight(render);

            render.draw(stack, mouseX, mouseY);
            offset += render.height + 3;
        }

        maxHeight = offset;
    }

    private float calculateModuleHeight(ModuleRender render) {
        float baseHeight = 18;
        float settingsHeight = 0;

        if (render.extended) {
            for (Settings setting : render.settings) {
                if (setting.setting.visible()) {
                    settingsHeight += setting.height;
                }
            }
        }

        return baseHeight + settingsHeight;
    }

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) {
        moduleRenders.forEach(render -> render.mouseClicked(mouseX, mouseY, mouseButton));
    }

    @Override
    public void mouseScrolled(int mouseX, int mouseY, double delta) {
        moduleRenders.forEach(render -> render.mouseScrolled(mouseX, mouseY, delta));
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int mouseButton) {
        moduleRenders.forEach(render -> render.mouseReleased(mouseX, mouseY, mouseButton));
    }

    @Override
    public void keyTyped(int keyCode, int scanCode, int modifiers) {
        moduleRenders.forEach(render -> render.keyTyped(keyCode, scanCode, modifiers));
    }

    @Override
    public void charTyped(char codePoint, int modifiers) {
        moduleRenders.forEach(render -> render.charTyped(codePoint, modifiers));
    }
}