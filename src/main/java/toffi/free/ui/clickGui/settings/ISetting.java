package toffi.free.ui.clickGui.settings;

import com.mojang.blaze3d.matrix.MatrixStack;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 06.05.2025 22:49
 */

public interface ISetting {

    void init();

    void draw(MatrixStack stack, int mouseX, int mouseY);

    void mouseClicked(int mouseX, int mouseY, int mouseButton);

    void mouseReleased(int mouseX, int mouseY, int mouseButton);

    void mouseScrolled(int mouseX, int mouseY, double delta);

    void keyTyped(int keyCode, int scanCode, int modifiers);

    void charTyped(char codePoint, int modifiers);
}
