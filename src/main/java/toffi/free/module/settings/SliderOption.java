package toffi.free.module.settings;

import net.minecraft.util.math.MathHelper;
import toffi.free.ui.clickGui.settings.Setting;
import toffi.free.util.IMinecraft;

import java.util.function.Supplier;

/**
 * Created by @Weximus
 *
 * @created 26.12.2025
 */

public class SliderOption extends Setting implements IMinecraft {

    public float value;
    public final float max;
    public final float min;
    public final float increment;

    public SliderOption(String name, float value, float min, float max, float increment) {
        super(name);
        this.value = value;
        this.min = min;
        this.max = max;
        this.increment = increment;
    }

    public SliderOption setVisible(Supplier<Boolean> bool) {
        visible = bool;
        return this;
    }

    public Number getValue() {
        return MathHelper.clamp(value, min, max);
    }

    public void setValue(float value) {
        this.value = MathHelper.clamp(value, min, max);
    }
}
