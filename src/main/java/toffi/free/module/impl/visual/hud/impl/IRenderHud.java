package toffi.free.module.impl.visual.hud.impl;

import toffi.free.event.EventRender2D;
import toffi.free.util.IMinecraft;

/**
 * Класс IRenderHud
 *
 * @author @Weximus
 * @version 1.0
 * @created 18.11.2025
 */

public interface IRenderHud extends IMinecraft {

    void render(EventRender2D e);
}
