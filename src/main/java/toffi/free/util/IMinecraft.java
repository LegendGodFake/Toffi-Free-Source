package toffi.free.util;

import net.minecraft.client.MainWindow;
import net.minecraft.client.Minecraft;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.util.text.TextFormatting;

/**
 * Create by Weximus
 * @author Weximus
 * @version 1.0
 * @since 25.10.2025 2:00
 */

public interface IMinecraft {

    Minecraft mc = Minecraft.getInstance();
    MainWindow sr = Minecraft.getInstance().getMainWindow();
}
