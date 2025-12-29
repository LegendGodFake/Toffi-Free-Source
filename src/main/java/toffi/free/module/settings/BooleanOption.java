package toffi.free.module.settings;

import toffi.free.ui.clickGui.settings.Setting;
import toffi.free.util.IMinecraft;

import java.util.function.Supplier;

public class BooleanOption extends Setting implements IMinecraft {

    private boolean value;

    public BooleanOption(String name, boolean value) {
        super(name);
        this.value = value;
    }

    public boolean get() {
        return value;
    }

    public void toggle() {
        value = !value;
    }

    public void set(boolean value) {
        this.value = value;
    }

    public BooleanOption setVisible(Supplier<Boolean> bool) {
        visible = bool;
        return this;
    }
}
