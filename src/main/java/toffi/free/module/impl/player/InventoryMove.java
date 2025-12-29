package toffi.free.module.impl.player;

import com.google.common.eventbus.Subscribe;
import net.minecraft.client.settings.KeyBinding;
import toffi.free.event.EventUpdate;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;

public class InventoryMove extends Module {

    public InventoryMove() {
        super("InventoryMove", Category.PLAYER);
    }

    @Subscribe
    public void onUpdate(EventUpdate event) {
        if (mc.currentScreen == null) {
            return;
        }

        KeyBinding[] moveKeys = {
                mc.gameSettings.keyBindForward,
                mc.gameSettings.keyBindBack,
                mc.gameSettings.keyBindLeft,
                mc.gameSettings.keyBindRight,
                mc.gameSettings.keyBindJump,
                mc.gameSettings.keyBindSprint,
                mc.gameSettings.keyBindSneak
        };

        for (KeyBinding key : moveKeys) {
            key.setPressed(key.isKeyDown());
        }
    }

    @Override
    public void onDisable() {
        super.onDisable();
        KeyBinding[] moveKeys = {
                mc.gameSettings.keyBindForward,
                mc.gameSettings.keyBindBack,
                mc.gameSettings.keyBindLeft,
                mc.gameSettings.keyBindRight,
                mc.gameSettings.keyBindJump,
                mc.gameSettings.keyBindSprint,
                mc.gameSettings.keyBindSneak
        };

        for (KeyBinding key : moveKeys) {
            key.setPressed(false);
        }
    }
}