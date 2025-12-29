package toffi.free.ui.clickGui.settings;

import java.awt.*;
import java.util.function.Supplier;

/**
 * Created by @Weximus
 *
 * @created 25.12.2025
 */

public abstract class Setting {

    public String name;
    public Supplier<Boolean> visible = () -> true;

    public Setting(String name) {
        this.name = name;
    }

    public Boolean visible() {
        return visible.get();
    }
}
