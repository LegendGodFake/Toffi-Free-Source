package toffi.free.module.impl.movement;

import toffi.free.module.api.Category;
import toffi.free.module.api.Module;
import toffi.free.module.settings.BooleanOption;

public class Freezing extends Module {

    public final BooleanOption rw = new BooleanOption("ReallyWorld", false);

    public Freezing() {
        super("Freezing", Category.MOVEMENT);
        add(rw);
    }
}
