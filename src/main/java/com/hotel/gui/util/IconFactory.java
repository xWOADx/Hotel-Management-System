package com.hotel.gui.util;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.javafx.FontIcon;

/**
 * Creates consistently styled application icons.
 */
public final class IconFactory {

    /**
     * Prevents utility class instantiation.
     */
    private IconFactory() {
    }

    /**
     * Creates an icon with the default size.
     *
     * @param icon the icon definition
     * @return the configured icon
     */
    public static FontIcon create(Ikon icon) {

        return create(icon, 18);
    }

    /**
     * Creates an icon with a specified size.
     *
     * @param icon the icon definition
     * @param size the icon size
     * @return the configured icon
     */
    public static FontIcon create(Ikon icon, int size) {

        FontIcon fontIcon = new FontIcon(icon);

        fontIcon.setIconSize(size);

        fontIcon.getStyleClass().add("app-icon");

        return fontIcon;
    }

    /**
     * Creates an icon with a custom style class.
     *
     * @param icon the icon definition
     * @param size the icon size
     * @param styleClass the additional style class
     * @return the configured icon
     */
    public static FontIcon create(
            Ikon icon,
            int size,
            String styleClass) {

        FontIcon fontIcon = create(icon, size);

        fontIcon.getStyleClass().add(styleClass);

        return fontIcon;
    }
}