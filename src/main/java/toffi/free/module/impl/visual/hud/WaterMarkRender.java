package toffi.free.module.impl.visual.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.util.math.vector.Vector4f;
import toffi.free.Toffi;
import toffi.free.drag.Dragging;
import toffi.free.event.EventRender2D;
import toffi.free.fonts.Fonts;
import toffi.free.module.impl.visual.hud.impl.IRenderHud;
import toffi.free.util.color.ColorUtil;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.RenderUtil2D;

import java.util.Arrays;

/**
 * Class WaterMarkRender
 *
 * @author @Weximus
 * @version 1.0
 * @created 18.11.2025
 */

public class WaterMarkRender implements IRenderHud {

    final Dragging dragging;

    public WaterMarkRender(Dragging dragging) {
        this.dragging = dragging;
    }

    float x, y, width, height;

    float[] widthOut = new float[4];

    @Override
    public void render(EventRender2D e) {
        setPosition();

        drawBackGround();

        drawUserName();

        drawPing();

        drawFps();

        setWH(widthOut[0] + widthOut[1] + widthOut[2] + widthOut[3] + 20 + 7, 18);
    }

    private void drawFps() {

        String userName = Minecraft.debugFPS + "fps";
        float wUserName = Fonts.mstr.get(15).getWidth(userName);

        Fonts.waterIcon.get(15).drawCenterY("C", x + 20 + 5 + widthOut[0] + widthOut[1] + 7, y + height / 2f, ColorUtil.rgba(113, 61, 125));
        Fonts.mstr.get(15).drawCenterY(userName, x + 20 + 15 + widthOut[0] + widthOut[1] + 7, y + height / 2f, ColorUtil.rgba(255, 114, 253));

        widthOut[2] = wUserName + 22;
    }

    private void drawPing() {

        String userName = mc.isSingleplayer() ? "Single" : calculatePing() + "ms";
        float wUserName = Fonts.mstr.get(15).getWidth(userName);

        Fonts.waterIcon.get(15).drawCenterY("B", x + 20 + 5 + widthOut[0] + 7, y + height / 2f, ColorUtil.rgba(113, 61, 125));
        Fonts.mstr.get(15).drawCenterY(userName, x + 20 + 15 + widthOut[0] + 7, y + height / 2f, ColorUtil.rgba(255, 114, 253));

        widthOut[1] = wUserName + 21;
    }

    private void drawUserName() {

        String userName = "Weximus";
        float wUserName = Fonts.mstr.get(15).getWidth(userName);

        Fonts.waterIcon.get(15).drawCenterY("A", x + 20 + 5, y + height / 2f, ColorUtil.rgba(113, 61, 125));
        Fonts.mstr.get(15).drawCenterY(userName, x + 20 + 15, y + height / 2f, ColorUtil.rgba(255, 114, 253));

        widthOut[0] = wUserName + 15;
    }

    private void drawBackGround() {
        RenderUtil2D.drawRoundedRect(x, y, width, height, new Vector4f(6), ColorUtil.rgba(47, 35, 63));

        // left bar
        RenderUtil2D.drawRoundedRect(x, y, 20, height, new Vector4f(6, 6, 0, 0), ColorUtil.rgba(44, 27, 55));

        // split
        RenderUtil2D.drawRoundedRect(x + 20, y, 0.5f, height, new Vector4f(0), ColorUtil.rgba(113, 81, 125));
        RenderUtil2D.drawRoundedRect(x + 20 + widthOut[0] + 7, y, 0.5f, height, new Vector4f(0), ColorUtil.rgba(113, 81, 125));
        RenderUtil2D.drawRoundedRect(x + 20 + widthOut[0] + widthOut[1] + 7, y, 0.5f, height, new Vector4f(0), ColorUtil.rgba(113, 81, 125));
    }

    private void setPosition() {
        x = dragging.getX();
        y = dragging.getY();
        dragging.setWidth(width);
        dragging.setHeight(height);
    }

    private void setWH(float width, float height) {
        this.width = width;
        this.height = height;
    }

    public static int calculatePing() {
        return Minecraft.getInstance().player.connection.getPlayerInfo(Minecraft.getInstance().player.getUniqueID()) != null ?
                Minecraft.getInstance().player.connection.getPlayerInfo(Minecraft.getInstance().player.getUniqueID()).getResponseTime() : 0;
    }
}
