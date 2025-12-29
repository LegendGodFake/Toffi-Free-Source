package toffi.free.module.impl.visual;

import com.google.common.eventbus.Subscribe;
import toffi.free.Toffi;
import toffi.free.drag.Dragging;
import toffi.free.event.EventRender2D;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;
import toffi.free.module.impl.visual.hud.KeyBindsRender;
import toffi.free.module.impl.visual.hud.PotionsRender;
import toffi.free.module.impl.visual.hud.WaterMarkRender;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 25.10.2025 2:07
 */

public class Hud extends Module {

    public Hud() {
        super("Hud", Category.VISUAL);

        initHud();
    }

    KeyBindsRender keyBindsRender;
    WaterMarkRender waterMarkRender;
    PotionsRender potionsRender;

    @Subscribe
    public void onRender2d(EventRender2D e) {
        if (mc.player == null || mc.world == null) return;

        waterMarkRender.render(e);
        potionsRender.render(e);
        keyBindsRender.render(e);
    }

    private void initHud() {
        Dragging keyBind = Toffi.instance.createDrag(this, "KeyBind", 0, 0);
        keyBindsRender = new KeyBindsRender(keyBind);

        Dragging waterMark = Toffi.instance.createDrag(this, "WaterMark", 0, 50);
        waterMarkRender = new WaterMarkRender(waterMark);

        Dragging potions = Toffi.instance.createDrag(this, "Potions", 0, 100);
        potionsRender = new PotionsRender(potions);
    }
}
