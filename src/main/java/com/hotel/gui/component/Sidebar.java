package com.hotel.gui.component;

import com.hotel.config.ApplicationSettings;
import com.hotel.gui.GuiContext;
import com.hotel.gui.Page;
import com.hotel.gui.manager.NavigationManager;
import com.hotel.gui.util.IconFactory;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.kordamp.ikonli.Ikon;
import org.kordamp.ikonli.materialdesign2.*;

import java.util.EnumMap;
import java.util.Map;

/**
 * Provides the application's collapsible navigation sidebar.
 */
public final class Sidebar extends VBox {

    private final GuiContext context;
    private final NavigationManager navigationManager;

    private final Map<Page, Button> navigationButtons =
            new EnumMap<>(Page.class);

    private final VBox brandText = new VBox(2);

    private final Label mainHeading =
            new Label("WORKSPACE");

    private final Label systemHeading =
            new Label("SYSTEM");

    private final Label footerLabel =
            new Label("AUREL  •  Version 1.0");

    private final Button collapseButton = new Button();

    /**
     * Constructs the application sidebar.
     *
     * @param context the graphical application context
     * @param navigationManager the navigation manager
     */
    public Sidebar(
            GuiContext context,
            NavigationManager navigationManager) {

        this.context = context;
        this.navigationManager = navigationManager;

        getStyleClass().add("sidebar");

        setFillWidth(true);

        build();

        applyCollapsedState(
                context.getSettingsState()
                        .getSettings().sidebarCollapsed());

        navigationManager.currentPageProperty().addListener(
                (observable, oldPage, newPage) ->
                        updateSelection(newPage));

        context.getSettingsState().settingsProperty().addListener(
                (observable, oldSettings, newSettings) -> {

                    if (oldSettings.sidebarCollapsed()
                            != newSettings.sidebarCollapsed()) {

                        applyCollapsedState(
                                newSettings.sidebarCollapsed());
                    }
                });
    }

    /**
     * Builds the sidebar components.
     */
    private void build() {

        Label brandMark = new Label("A");

        brandMark.getStyleClass().add("brand-mark");

        Label brandTitle = new Label("AUREL");
        brandTitle.getStyleClass().add("brand-title");

        Label brandSubtitle = new Label("HOTEL MANAGEMENT");
        brandSubtitle.getStyleClass().add("brand-subtitle");

        brandText.getChildren().addAll(
                brandTitle, brandSubtitle);

        HBox brand = new HBox(
                12, brandMark, brandText);

        brand.setAlignment(Pos.CENTER_LEFT);

        brand.getStyleClass().add("sidebar-brand");

        mainHeading.getStyleClass().add(
                "navigation-heading");

        systemHeading.getStyleClass().add(
                "navigation-heading");

        getChildren().addAll(brand, mainHeading);

        for (Page page : Page.values()) {

            if (page != Page.SETTINGS) {

                getChildren().add(
                        createNavigationButton(page));
            }
        }

        Region spacer = new Region();

        VBox.setVgrow(spacer, Priority.ALWAYS);

        getChildren().addAll(
                spacer,
                systemHeading,
                createNavigationButton(Page.SETTINGS));

        collapseButton.getStyleClass().add(
                "navigation-button");

        collapseButton.setMaxWidth(Double.MAX_VALUE);

        collapseButton.setOnAction(
                event -> toggleCollapsed());

        footerLabel.getStyleClass().add(
                "sidebar-footer-label");

        VBox footer = new VBox(
                12, collapseButton, footerLabel);

        footer.getStyleClass().add("sidebar-footer");

        getChildren().add(footer);
    }

    /**
     * Creates a navigation button.
     *
     * @param page the destination page
     * @return the navigation button
     */
    private Button createNavigationButton(Page page) {

        Button button = new Button(page.getTitle());

        button.setGraphic(
                IconFactory.create(getIcon(page), 20));

        button.setMaxWidth(Double.MAX_VALUE);

        button.getStyleClass().add("navigation-button");

        button.setTooltip(new Tooltip(page.getTitle()));

        button.setOnAction(
                event -> navigationManager.navigate(page));

        context.getAnimationManager()
                .installButtonFeedback(button);

        navigationButtons.put(page, button);

        return button;
    }

    /**
     * Resolves the icon for an application page.
     *
     * @param page the application page
     * @return the corresponding icon
     */
    private Ikon getIcon(Page page) {

        return switch (page) {

            case DASHBOARD -> MaterialDesignV.VIEW_DASHBOARD;

            case HOTELS -> MaterialDesignO.OFFICE_BUILDING;

            case ROOM_TYPES -> MaterialDesignF.FORMAT_LIST_BULLETED;

            case ROOMS -> MaterialDesignB.BED;

            case GUESTS -> MaterialDesignA.ACCOUNT_GROUP;

            case RESERVATIONS -> MaterialDesignC.CALENDAR;

            case PAYMENTS -> MaterialDesignC.CREDIT_CARD;

            case EMPLOYEES -> MaterialDesignA.ACCOUNT_TIE;

            case SETTINGS -> MaterialDesignC.COG;
        };
    }

    /**
     * Updates the selected navigation button.
     *
     * @param selectedPage the selected page
     */
    private void updateSelection(Page selectedPage) {

        navigationButtons.forEach((page, button) -> {

            button.getStyleClass().remove("active");

            if (page == selectedPage) {

                button.getStyleClass().add("active");
            }
        });
    }

    /**
     * Applies the expanded or collapsed sidebar state.
     *
     * @param collapsed whether the sidebar is collapsed
     */
    private void applyCollapsedState(boolean collapsed) {

        double width = collapsed ? 76 : 240;

        setMinWidth(width);
        setPrefWidth(width);
        setMaxWidth(width);

        brandText.setVisible(!collapsed);
        brandText.setManaged(!collapsed);

        mainHeading.setVisible(!collapsed);
        mainHeading.setManaged(!collapsed);

        systemHeading.setVisible(!collapsed);
        systemHeading.setManaged(!collapsed);

        footerLabel.setVisible(!collapsed);
        footerLabel.setManaged(!collapsed);

        navigationButtons.forEach((page, button) -> {

            button.setText(
                    collapsed ? "" : page.getTitle());

            button.setAlignment(
                    collapsed ? Pos.CENTER : Pos.CENTER_LEFT);
        });

        collapseButton.setText(
                collapsed ? "" : "Collapse sidebar");

        collapseButton.setGraphic(
                IconFactory.create(
                        collapsed
                                ? MaterialDesignC.CHEVRON_RIGHT
                                : MaterialDesignC.CHEVRON_LEFT,
                        20));

        collapseButton.setAlignment(
                collapsed ? Pos.CENTER : Pos.CENTER_LEFT);

        collapseButton.setTooltip(
                new Tooltip(
                        collapsed ? "Expand sidebar"
                                : "Collapse sidebar"));
    }

    /**
     * Toggles and persists the sidebar preference.
     */
    private void toggleCollapsed() {

        ApplicationSettings old =
                context.getSettingsState().getSettings();

        context.getSettingsState().update(
                new ApplicationSettings(
                        old.theme(),
                        old.animationsEnabled(),
                        old.soundsEnabled(),
                        old.soundVolume(),
                        !old.sidebarCollapsed(),
                        old.startMaximized(),
                        old.showStartupScreen(),
                        old.autoRefreshEnabled(),
                        old.autoRefreshInterval(),
                        old.interfaceScale()
                ));
    }
}