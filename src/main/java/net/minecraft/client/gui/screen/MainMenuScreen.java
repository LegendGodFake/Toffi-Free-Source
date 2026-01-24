package net.minecraft.client.gui.screen;

import com.google.common.util.concurrent.Runnables;
import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.io.IOException;
import java.util.Random;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import javax.annotation.Nullable;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AccessibilityScreen;
import net.minecraft.client.gui.DialogTexts;
import net.minecraft.client.gui.toasts.SystemToast;
import net.minecraft.client.gui.widget.Widget;
import net.minecraft.client.gui.widget.button.Button;
import net.minecraft.client.gui.widget.button.ImageButton;
import net.minecraft.client.renderer.RenderSkybox;
import net.minecraft.client.renderer.RenderSkyboxCube;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.realms.RealmsBridgeScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SharedConstants;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.DynamicRegistries;
import net.minecraft.util.text.TranslationTextComponent;
import net.minecraft.world.gen.settings.DimensionGeneratorSettings;
import net.minecraft.world.storage.SaveFormat;
import net.minecraft.world.storage.WorldSummary;
import net.optifine.reflect.Reflector;
import net.optifine.reflect.ReflectorForge;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import toffi.free.Toffi;
import toffi.free.altManager.AltManagerScreen;
import toffi.free.fonts.Font;
import toffi.free.fonts.Fonts;
import toffi.free.ui.mainMenu.MainScreen;
import toffi.free.util.IMinecraft;
import toffi.free.util.color.ColorUtil;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.RenderUtil2D;

public class MainMenuScreen extends Screen implements IMinecraft {

    public MainMenuScreen()
    {
        super(new TranslationTextComponent("narrator.screen.title"));
    }

    protected void init() {

    }

    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {

        RenderUtil2D.drawRect(0, 0, sr.getScaledWidth(), sr.getScaledHeight(), ColorUtil.rgba(16, 16, 16, 255));

        drawButtonMenu(matrixStack, mouseX, mouseY);

        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    private void drawButtonMenu(MatrixStack matrixStack, int mouseX, int mouseY) {

        int yy = 0, xx = 0;

        float h = 20;
        float x = sr.getScaledWidth() / 2f - 100 / 2f;
        float y = sr.getScaledHeight() / 2f - (Button.values().length * 20) / 2f;

        int i = 0;
        for (Button f : Button.values()) {

            boolean hoverButton = MathUtil.isHover(mouseX, mouseY, x, y + yy, f.width, h);
            int colorHover = hoverButton ? ColorUtil.rgba(66, 66, 66, 255) : ColorUtil.rgba(36, 36, 36, 255);
            int colorHoverText = hoverButton ? ColorUtil.rgba(255, 255, 255, 255) : ColorUtil.rgba(144, 144, 144, 255);

            RenderUtil2D.drawRoundRect(x - 0.5f, y + yy - 0.5f, f.width + 1, h + 1, 4, colorHover);
            RenderUtil2D.drawRoundRect(x, y + yy, f.width, h, 4, ColorUtil.rgba(24, 24, 24, 255));

            Fonts.mstr.get(16).drawCenterXY(f.name, x + f.width / 2, y + h / 2 + yy, colorHoverText);

            yy += 20 + 3;
            i++;

            if (i > 1) {
                yy = 0;
                xx += (i > 2 ? 22 : 0);
            }
        }
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {

        int yy = 0;

        float w = 100;
        float h = 20;
        float x = sr.getScaledWidth() / 2f - w / 2f;
        float y = sr.getScaledHeight() / 2f - (Button.values().length * 20) / 2f;

        for (Button f : Button.values()) {

            boolean hoverButton = MathUtil.isHover((int) mouseX, (int) mouseY, x, y + yy, w, h);

            if (hoverButton && button == 0) {
                mc.displayGuiScreen(f.screen);
            }

            yy += 20 + 3;
        }

        return super.mouseClicked(mouseX, mouseY, button);
    }

    public boolean isPauseScreen()
    {
        return false;
    }

    public boolean shouldCloseOnEsc()
    {
        return false;
    }

    private static final ResourceLocation MINECRAFT_TITLE_TEXTURES = new ResourceLocation("textures/gui/title/minecraft.png");
    private static final ResourceLocation MINECRAFT_TITLE_EDITION = new ResourceLocation("textures/gui/title/edition.png");
    public static final RenderSkyboxCube PANORAMA_RESOURCES = new RenderSkyboxCube(new ResourceLocation("textures/gui/title/background/panorama"));
    private static final ResourceLocation PANORAMA_OVERLAY_TEXTURES = new ResourceLocation("textures/gui/title/background/panorama_overlay.png");

    public static CompletableFuture<Void> loadAsync(TextureManager texMngr, Executor backgroundExecutor) {
        return CompletableFuture.allOf(texMngr.loadAsync(MINECRAFT_TITLE_TEXTURES, backgroundExecutor), texMngr.loadAsync(MINECRAFT_TITLE_EDITION, backgroundExecutor),
                texMngr.loadAsync(PANORAMA_OVERLAY_TEXTURES, backgroundExecutor), PANORAMA_RESOURCES.loadAsync(texMngr, backgroundExecutor));
    }

    private enum Button {

        SINGLEPLAYER("Одиночная игра", new WorldSelectionScreen(new MainScreen()), 100),
        MULTIPLAYER("Сетевая игра", new MultiplayerScreen(new MainScreen()), 100),
        ALTMANAGER("Учетная запись", Toffi.instance.altManagerScreen, 56),
        SETTINGS("Настройки", new OptionsScreen(new MainScreen(), mc.gameSettings), 20),
        EXIT("Выход", () -> System.exit(-1), 20);

        public final String name;
        public final Screen screen;
        public final Runnable runnable;
        public final float width;

        Button(String name, Screen screen, float width) {
            this.name = name;
            this.screen = screen;
            this.width = width;
            this.runnable = null;
        }

        Button(String name, Runnable runnable, float width) {
            this.name = name;
            this.runnable = runnable;
            this.width = width;
            this.screen = null;
        }
    }

}
