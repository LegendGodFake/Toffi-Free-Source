package toffi.free.module.impl.movement;

import com.google.common.eventbus.Subscribe;
import toffi.free.event.EventTick;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;

/**
 * Create by Weximus
 * @author Weximus
 * @version 1.0
 * @since 24.10.2025 13:46
 */

public class Sprint extends Module {

    public Sprint() {
        super("Sprint", Category.MOVEMENT);
    }
}
