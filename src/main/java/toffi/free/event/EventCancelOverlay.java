package toffi.free.event;

/**
 * Created by @Weximus
 *
 * @created 29.12.2025
 */

public class EventCancelOverlay extends EventCancel {

    public final Overlays overlayType;

    public EventCancelOverlay(Overlays overlays) {
        this.overlayType = overlays;
    }

    public enum Overlays {
        FIRE_OVERLAY, BOSS_LINE, SCOREBOARD, TITLES, TOTEM, FOG, HURT,
    }
}
