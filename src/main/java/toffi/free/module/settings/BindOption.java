package toffi.free.module.settings;

import toffi.free.ui.clickGui.settings.Setting;

import java.util.function.Supplier;

/**
 * Created by @Weximus
 *
 * @created 29.12.2025
 */

public class BindOption extends Setting {

    public int key;

    public BindOption(String name, int key) {
        super(name);
        this.key = key;
    }

    public BindOption setVisible(Supplier<Boolean> bool) {
        visible = bool;
        return this;
    }
}
