package toffi.free.module.impl.movement;

import com.google.common.eventbus.Subscribe;
import toffi.free.event.EventTick;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 24.10.2025 13:57
 */

public class Fly extends Module {

    public Fly() {
        super("Fly", Category.MOVEMENT);
    }

    @Subscribe
    public void onTick(EventTick e) {
        if (mc.player == null) return;

        mc.player.abilities.isFlying = true;
    }

    @Override
    public void onDisable() {
        if (mc.player == null) return;

        mc.player.abilities.isFlying = false;
        super.onDisable();
    }
}
