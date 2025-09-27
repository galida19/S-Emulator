package ui_fx.theme;

import javafx.scene.Scene;

public final class ThemeManager {
    public enum Theme { REGULAR, OCEAN, SUNSET } // הוספנו REGULAR

    private static final String OCEAN  = "/resources/ui_fx/theme/theme-ocean.css";
    private static final String SUNSET = "/resources/ui_fx/theme/theme-sunset.css";

    private ThemeManager(){}

    public static void apply(Scene scene, Theme theme){
        var ss = scene.getStylesheets();
        ss.removeIf(u -> u.endsWith("theme-ocean.css") || u.endsWith("theme-sunset.css"));

        if (theme == Theme.OCEAN)
            ss.add(ThemeManager.class.getResource(OCEAN).toExternalForm());
        else if (theme == Theme.SUNSET)
            ss.add(ThemeManager.class.getResource(SUNSET).toExternalForm());
        // REGULAR
    }
}
