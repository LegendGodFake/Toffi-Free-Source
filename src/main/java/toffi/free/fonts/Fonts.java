package toffi.free.fonts;

import it.unimi.dsi.fastutil.floats.Float2ObjectArrayMap;
import it.unimi.dsi.fastutil.floats.Float2ObjectMap;

/**
 * Create by Weximus
 *
 * @author Weximus
 * @version 1.0
 * @since 30.10.2025 10:13
 */

public enum Fonts {

    mstr("montserrat.ttf"),
    toffiIcon("toffiIcon.ttf"),
    mainButtonIcon("mainButtonIcon.ttf"),
    categoryIcon("categoryIcon.ttf"),
    waterIcon("waterIcon.ttf"),
    mainIcon("mainIcon.ttf");

    public final String file;
    public final Float2ObjectMap<Font> fontFloat2ObjectMap = new Float2ObjectArrayMap<>();

    Fonts(String file) {
        this.file = file;
    }

    public Font get(float size) {
        return fontFloat2ObjectMap.computeIfAbsent(size, font -> {
            try {
                return Font.create(file, size, false, false, false);
            } catch (Exception e) {
                throw new RuntimeException("load font failed: " + this + ", " + e);
            }
        });
    }
}
