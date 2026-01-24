package toffi.free.module.impl.visual.hud;

import net.minecraft.client.resources.I18n;
import net.minecraft.potion.EffectInstance;
import net.minecraft.util.math.MathHelper;
import toffi.free.drag.Dragging;
import toffi.free.event.EventRender2D;
import toffi.free.fonts.Fonts;
import toffi.free.module.impl.visual.hud.impl.IRenderHud;
import toffi.free.util.color.ColorUtil;
import toffi.free.util.math.MathUtil;
import toffi.free.util.render.RenderUtil2D;
import toffi.free.util.render.SmartScissor;

import java.util.ArrayList;
import java.util.List;

/**
 * Class PotionRender
 *
 * @author @Weximus
 * @version 1.0
 * @created 18.11.2025
 */

public class PotionsRender implements IRenderHud {

    float x, y, width, height;
    float widthOut, heightOut;
    float alpha;

    final Dragging dragging;

    public PotionsRender(Dragging dragging) {
        this.dragging = dragging;
    }

    @Override
    public void render(EventRender2D e) {
        setPosition();

        RenderUtil2D.drawRoundRect(x - 0.5f, y - 0.5f, widthOut + 1, heightOut + 1, 4, ColorUtil.rgba(36, 36, 36, 255));
        RenderUtil2D.drawRoundRect(x, y, widthOut, heightOut, 4, ColorUtil.rgba(24, 24, 24, 255));

        RenderUtil2D.drawRect(x + 10, y + 15, widthOut - 20, 0.5f, ColorUtil.rgba(94, 94, 94, (int) (255 * alpha)));

        Fonts.mstr.get(14).drawCenterXY("Potions", x + widthOut / 2, y + 8, -1);

        float yy = 0, maxWidth = 60, h = 16;

        SmartScissor.push();
        SmartScissor.set(x, y, widthOut, heightOut);

        for (EffectInstance f : mc.player.getActivePotionEffects()) {

            String namePotion = I18n.format(f.getEffectName());
            float wName = Fonts.mstr.get(14).getWidth(namePotion);
            Fonts.mstr.get(14).drawString(namePotion, x + 4, y + 16 + 7 - Fonts.mstr.get(14).getHeight() / 2f + yy, ColorUtil.rgba(255, 255, 255, 255));

            String lvlText = getLvl(f.getAmplifier());
            float wLvl = Fonts.mstr.get(14).getWidth(lvlText);
            Fonts.mstr.get(14).drawString(lvlText, x + 4 + wName + 2, y + 16 + 7 - Fonts.mstr.get(14).getHeight() / 2f + yy, ColorUtil.rgba(255, 72, 72, 255));

            String textDuration = getDuration(f, 1);
            float wDuration = Fonts.mstr.get(14).getWidth(textDuration);
            Fonts.mstr.get(14).drawString(textDuration, x + widthOut - 4 - wDuration, y + 16 + 7 - Fonts.mstr.get(14).getHeight() / 2f + yy,
                    ColorUtil.rgba(255, 255, 255, 255));

            float localWidth = wName + wLvl + wDuration + 16;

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

    private String getDuration(EffectInstance f, float duration) {
        if (f.getIsPotionDurationMax()) {
            return "**:**";
        } else {
            int i = MathHelper.floor(f.getDuration() * duration);
            return getTime(i);
        }
    }

    private String getTime(int ticks) {
        int i = ticks / 20;
        int j = i / 60;
        i = i % 60;
        return i < 10 ? j + ":0" + i : j + ":" + i;
    }

    private String getLvl(int amp) {
        String lvlString;

        if (amp == 0) {
            lvlString = "1";
        } else if (amp == 1) {
            lvlString = "2";
        } else if (amp == 2) {
            lvlString = "3";
        } else if (amp == 3) {
            lvlString = "4";
        } else if (amp == 4) {
            lvlString = "5";
        } else {
            lvlString = "+++";
        }

        return lvlString;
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
