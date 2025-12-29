package toffi.free.module.impl.visual.hud;

import toffi.free.Toffi;
import toffi.free.drag.Dragging;
import toffi.free.event.EventRender2D;
import toffi.free.fonts.Fonts;
import toffi.free.module.api.Module;
import toffi.free.module.impl.visual.hud.impl.IRenderHud;
import toffi.free.util.color.ColorUtil;
import toffi.free.util.key.KeyUtil;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.RenderUtil2D;
import toffi.free.util.render.SmartScissor;

/**
 * Class KeyBinds
 *
 * @author @Weximus
 * @version 1.0
 * @created 18.11.2025
 */

public class KeyBindsRender implements IRenderHud {

    final Dragging dragging;

    float x, y, width, height;
    float widthOut, heightOut;
    float alpha;

    public KeyBindsRender(Dragging dragging) {
        this.dragging = dragging;
    }

    @Override
    public void render(EventRender2D e) {
        setPosition();

        float h = 16;

        RenderUtil2D.drawRoundRect(x - 1, y - 1, widthOut + 2, heightOut + 2, 4, ColorUtil.rgba(36, 36, 36, 255));
        RenderUtil2D.drawRoundRect(x, y, widthOut, heightOut, 4, ColorUtil.rgba(24, 24, 24, 255));

        Fonts.mstr.get(14).drawCenterXY("KeyBinds", x + widthOut / 2, y + 8, -1);

        RenderUtil2D.drawRect(x + 10, y + 15, widthOut - 20, 0.5f, ColorUtil.rgba(94, 94, 94, (int) (255 * alpha)));

        float yy = 0, maxWidth = 60;

        SmartScissor.push();
        SmartScissor.set(x, y, widthOut, heightOut);

        for (Module f : Toffi.instance.manager.modules) {

            f.animAlpha = MathUtil.lerp(f.animAlpha, f.enable ? 1.0f : 0.0f, 10);

            if (f.key == 0 || f.animAlpha <= 0.05f) continue;

            String textName = f.name;
            float wName = Fonts.mstr.get(14).getWidth(textName);

            Fonts.mstr.get(14).drawString(textName, x + 4, y + 16 + 7 - Fonts.mstr.get(14).getHeight() / 2f + yy,
                    ColorUtil.rgba(255, 255, 255, (int) (255 * f.animAlpha)));

            String textKey = KeyUtil.getKey(f.key);
            float wKey = Fonts.mstr.get(14).getWidth(textKey);
            Fonts.mstr.get(14).drawString(textKey, x + width - 4 - wKey, y + 16 + 7 - Fonts.mstr.get(14).getHeight() / 2f + yy,
                    ColorUtil.rgba(255, 255, 255, (int) (255 * f.animAlpha)));

            float localWidth = wName + wKey + 14;

            if (localWidth > maxWidth) {
                maxWidth = localWidth;
            }

            h += 14;
            yy += 14;
        }

        SmartScissor.unSet();
        SmartScissor.pop();

        this.width = maxWidth;
        this.height = h;
    }

    private void setPosition() {
        x = dragging.getX();
        y = dragging.getY();
        dragging.setWidth(width);
        dragging.setHeight(height);

        widthOut = MathUtil.lerp(widthOut, width, 10);
        heightOut = MathUtil.lerp(heightOut, height, 10);

        alpha = MathUtil.lerp(alpha, height > 16 ? 1.0f : 0.0f, 10);
    }
}
