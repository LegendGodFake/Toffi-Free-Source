package toffi.free.module.api;

import toffi.free.Toffi;
import toffi.free.ui.clickGui.settings.Setting;
import toffi.free.util.IMinecraft;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * Create by Weximus
 * @author Weximus
 * @version 1.0
 * @since 24.10.2025 13:41
 */

public class Module implements IMinecraft {

    public String name;
    public int key;
    public boolean enable;
    public Category category;

    public float animAlpha;

    public ArrayList<Setting> settingList = new ArrayList<>();

    public Module(String name, Category category) {
        this.name = name;
        this.key = 0;
        this.category = category;
        this.enable = false;
    }

    public final void add(Setting... options) {
        settingList.addAll(Arrays.asList(options));
    }

    public void onEnable() {
        enable = true;
        Toffi.instance.eventBus.register(this);
    }

    public void onDisable() {
        enable = false;
        Toffi.instance.eventBus.unregister(this);
    }

    public void toggle() {
        if (enable) {
            onDisable();
        } else {
            onEnable();
        }
    }
}
