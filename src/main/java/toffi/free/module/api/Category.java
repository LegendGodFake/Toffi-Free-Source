package toffi.free.module.api;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 24.10.2025 13:41
 */

public enum Category {

    COMBAT("Combat", "A"),
    MOVEMENT("Movement", "B"),
    VISUAL("Visual", "C"),
    PLAYER("Player", "D"),
    MISC("Misc", "E");

    public final String name;
    public final String icon;

    Category(String name, String icon) {
        this.name = name;
        this.icon = icon;
    }
}
