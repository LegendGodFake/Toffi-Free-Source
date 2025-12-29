package toffi.free.module.impl.visual;

import com.google.common.eventbus.Subscribe;
import net.minecraft.potion.Effects;
import toffi.free.event.EventCancelOverlay;
import toffi.free.event.EventUpdate;
import toffi.free.module.api.Module;
import toffi.free.module.api.Category;
import toffi.free.module.settings.BooleanOption;
import toffi.free.module.settings.MultiBoxOption;

/**
 * Created by @Weximus
 *
 * @created 29.12.2025
 */

public class NoRender extends Module {

    public MultiBoxOption element = new MultiBoxOption("Удалять",
            new BooleanOption("Огонь на экране", true),
            new BooleanOption("Линия босса", true),
            new BooleanOption("Анимация тотема", true),
            new BooleanOption("Тайтлы", true),
            new BooleanOption("Таблица", true),
            new BooleanOption("Туман", true),
            new BooleanOption("Тряску камеры", true),
            new BooleanOption("Плохие эффекты", true),
            new BooleanOption("Дождь", true));
    
    public NoRender() {
        super("NoRender", Category.VISUAL);
        add(element);
    }

    @Subscribe
    private void onUpdate(EventUpdate e) {
        if (mc.player == null || mc.world == null) return;

        boolean isRaining = mc.world.isRaining() && element.get("Дождь");

        boolean hasEffects = (mc.player.isPotionActive(Effects.BLINDNESS)
                || mc.player.isPotionActive(Effects.NAUSEA)) && element.get("Плохие эффекты");

        if (isRaining) {
            mc.world.setRainStrength(0);
            mc.world.setThunderStrength(0);
        }

        if (hasEffects) {
            mc.player.removePotionEffect(Effects.NAUSEA);
            mc.player.removePotionEffect(Effects.BLINDNESS);
        }
    }

    @Subscribe
    private void onEventCancelOverlay(EventCancelOverlay eventCancelOverlay) {
        boolean cancelOverlay = switch (eventCancelOverlay.overlayType) {
            case FIRE_OVERLAY -> element.get("Огонь на экране");
            case BOSS_LINE -> element.get("Линия босса");
            case SCOREBOARD -> element.get("Таблица");
            case TITLES -> element.get("Тайтлы");
            case TOTEM -> element.get("Анимация тотема");
            case FOG -> element.get("Туман");
            case HURT -> element.get("Тряску камеры");
        };

        if (cancelOverlay) {
            eventCancelOverlay.cancel();
        }
    }
}
