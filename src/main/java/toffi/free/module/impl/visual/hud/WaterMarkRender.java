package toffi.free.module.impl.visual.hud;

import net.minecraft.client.Minecraft;
import toffi.free.Toffi;
import toffi.free.drag.Dragging;
import toffi.free.event.EventRender2D;
import toffi.free.fonts.Fonts;
import toffi.free.module.impl.visual.hud.impl.IRenderHud;
import toffi.free.util.color.ColorUtil;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.RenderUtil2D;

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

    @Override
    public void render(EventRender2D e) {
        setPosition();

        String name = Toffi.NAME + " UID: " + Toffi.instance.uid;
        String version = Toffi.VERSION;
        String gameName = mc.session.getUsername();
        String fps = String.valueOf(Minecraft.debugFPS);

        String finalString = name + " | " + version + " | " + gameName + " | " + fps;

        float wNameAndVersion = Fonts.mstr.get(15).getWidth(finalString) + 6;

        RenderUtil2D.drawRoundRect(x - 1, y - 1, wNameAndVersion + 2, 12 + 2, 4, ColorUtil.rgba(36, 36, 36, 255));
        RenderUtil2D.drawRoundRect(x, y, wNameAndVersion, 12, 4, ColorUtil.rgba(24, 24, 24, 255));

        Fonts.mstr.get(15).drawCenterY(finalString, x + 2, y + (12 / 2f), -1);

        width = wNameAndVersion;
        height = 12;
    }

    private void setPosition() {
        x = dragging.getX();
        y = dragging.getY();
        dragging.setWidth(width);
        dragging.setHeight(height);
    }
}
