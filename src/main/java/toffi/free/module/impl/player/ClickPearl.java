package toffi.free.module.impl.player;

import com.google.common.eventbus.Subscribe;
import net.minecraft.item.Items;
import net.minecraft.util.Hand;
import toffi.free.event.EventKey;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;
import toffi.free.module.settings.BindOption;

public class ClickPearl extends Module {

    int lastSlot;

    BindOption keyUse = new BindOption("Кнопка", -98);

    public ClickPearl() {
        super("ClickPearl", Category.PLAYER);
        add(keyUse);
    }

    @Subscribe
    public void onUpdate(EventKey event) {
        if (mc.player == null || mc.world == null || mc.currentScreen != null) return;

        if (event.key == keyUse.key) {
            throwPearl();
        }
    }

    private void throwPearl() {
        if (mc.player.getCooldownTracker().hasCooldown(Items.ENDER_PEARL)) return;

        int pearlSlot = findPearlSlot();
        if (pearlSlot == -1) return;

        lastSlot = mc.player.inventory.currentItem;

        if (pearlSlot < 9) {
            mc.player.inventory.currentItem = pearlSlot;
        }

        mc.playerController.processRightClick(mc.player, mc.world, Hand.MAIN_HAND);

        if (pearlSlot < 9) {
            mc.player.inventory.currentItem = lastSlot;
        }
    }

    private int findPearlSlot() {
        for (int i = 0; i < 9; i++) {
            if (mc.player.inventory.getStackInSlot(i).getItem() == Items.ENDER_PEARL) {
                return i;
            }
        }
        return -1;
    }
}