package toffi.free.module.impl.combat;

import com.google.common.eventbus.Subscribe;
import net.minecraft.item.Items;
import toffi.free.event.EventUpdate;
import toffi.free.module.api.Category;
import toffi.free.module.api.Module;
import toffi.free.module.settings.SliderOption;
import toffi.free.util.time.StopWatch;

public class AutoGapple extends Module {
    private final SliderOption healthSetting = new SliderOption("Здоровье", 19.0f, 1.0f, 20.0f, 0.1f);
    private final StopWatch stopWatch = new StopWatch();
    public boolean isEating;

    public AutoGapple() {
        super("AutoGapple", Category.COMBAT);
        add(healthSetting);
    }

    @Subscribe
    public void onUpdate(EventUpdate e) {
        if (mc.player == null || mc.world == null) return;
        eatGapple();
    }

    private void eatGapple() {
        if (shouldEat()) {
            startEating();
        } else if (isEating) {
            stopEating();
        }
    }

    private void startEating() {
        if (mc.currentScreen != null) {
            mc.currentScreen.passEvents = true;
        }
        if (!mc.gameSettings.keyBindUseItem.isKeyDown()) {
            mc.gameSettings.keyBindUseItem.setPressed(true);
            isEating = true;
        }
    }

    private void stopEating() {
        mc.gameSettings.keyBindUseItem.setPressed(false);
        isEating = false;
    }

    private boolean shouldEat() {
        float health = mc.player.getHealth();
        boolean healthLow = health <= healthSetting.getValue().floatValue();
        boolean hasGapple = hasGappleInHand();
        boolean noCooldown = !isGappleOnCooldown();

        return healthLow && hasGapple && noCooldown;
    }

    private boolean isGappleOnCooldown() {
        return mc.player.getCooldownTracker().hasCooldown(Items.GOLDEN_APPLE);
    }

    private boolean hasGappleInHand() {
        return mc.player.getHeldItemMainhand().getItem() == Items.GOLDEN_APPLE ||
                mc.player.getHeldItemOffhand().getItem() == Items.GOLDEN_APPLE;
    }

    private void reset() {
        stopWatch.reset();
    }

    @Override
    public void onDisable() {
        reset();
        super.onDisable();
    }
}