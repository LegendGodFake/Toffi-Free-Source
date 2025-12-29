package toffi.free.ui.clickGui;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.MainWindow;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.ITextComponent;
import toffi.free.fonts.Fonts;
import toffi.free.module.api.Category;
import toffi.free.util.color.ColorUtil;
import toffi.free.util.IMinecraft;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.RenderUtil2D;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by @Weximus
 *
 * @created 27.12.2025
 */

public class ClickGui extends Screen implements IMinecraft {

    private final List<Panel> panels = new ArrayList<>();

    public ClickGui() {
        super(ITextComponent.getTextComponentOrEmpty(""));

        /* Инициализация панелей для каждой категории модулей */
        for (Category category : Category.values()) {
            panels.add(new Panel(category));
        }
    }

    @Override
    protected void init() {
        super.init();
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        /* Фон с полупрозрачным затемнением */
        RenderUtil2D.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(),
                ColorUtil.rgba(0, 0, 0, 120));

        renderPanels(matrixStack, mouseX, mouseY);
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    private void renderPanels(MatrixStack matrixStack, int mouseX, int mouseY) {
        int windowWidth = calculateScaledValue(mc.getMainWindow().getScaledWidth());
        int windowHeight = calculateScaledValue(mc.getMainWindow().getScaledHeight());

        /* Позиционирование панелей по центру экрана */
        float panelSpacing = 5;
        float totalPanelsWidth = panels.size() * (110 + panelSpacing);
        float startX = (windowWidth / 2f) - (totalPanelsWidth / 2f) + panelSpacing / 2f;
        float centerY = windowHeight / 2f - 110;

        for (int i = 0; i < panels.size(); i++) {
            Panel panel = panels.get(i);
            panel.x = startX + i * (110 + panelSpacing);
            panel.y = centerY;

            renderPanelBackground(panel);
            panel.draw(matrixStack, mouseX, mouseY);
        }
    }

    private void renderPanelBackground(Panel panel) {
        /* Основной фон панели */
        RenderUtil2D.drawOutlineRoundRect(panel.x, panel.y, panel.width, panel.height - 2, 6, ColorUtil.rgba(26, 18, 19), ColorUtil.rgba(51, 30, 32));

        /* Декоративная линия под заголовком */
        RenderUtil2D.drawRectVerticalW(panel.x + 10, panel.y + 19.5f, panel.width / 2f, 0.5f, ColorUtil.rgba(51, 30, 32, 255), ColorUtil.rgba(51, 30, 32, 0));

        RenderUtil2D.drawRectVerticalW(panel.x + panel.width / 2f, panel.y + 19.5f, panel.width / 2f - 10, 0.5f, ColorUtil.rgba(51, 30, 32, 0), ColorUtil.rgba(51, 30, 32, 255));

        /* Заголовок категории */
        Fonts.mstr.get(14).drawCenterXY(panel.category.name, panel.x + panel.width / 2f, panel.y + 10, ColorUtil.rgba(102, 80, 82));
        Fonts.categoryIcon.get(15).drawCenterXY(panel.category.icon, panel.x + 10, panel.y + 10, ColorUtil.rgba(82, 60, 62));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (Panel panel : panels) {
            if (MathUtil.isHover((int) mouseX, (int) mouseY, panel.x, panel.y, panel.width, panel.height)) {
                panel.mouseClicked((int) mouseX, (int) mouseY, button);
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        panels.forEach(panel -> panel.keyTyped(keyCode, scanCode, modifiers));
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        panels.forEach(panel -> panel.mouseReleased((int) mouseX, (int) mouseY, button));
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        for (Panel panel : panels) {
            if (MathUtil.isHover((int) mouseX, (int) mouseY, panel.x, panel.y, panel.width, panel.height)) {
                panel.scroll = ((float) (panel.scroll + (delta * (18 * 2) / 1.5f)));
            }
            panel.mouseScrolled((int) mouseX, (int) mouseY, delta);
        }
        return super.mouseScrolled(mouseX, mouseY, delta);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        panels.forEach(panel -> panel.charTyped(codePoint, modifiers));
        return super.charTyped(codePoint, modifiers);
    }

    private int calculateScaledValue(int value) {
        MainWindow mainWindow = mc.getMainWindow();
        return (int) (value * mainWindow.getGuiScaleFactor() / 2);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return super.shouldCloseOnEsc();
    }
}