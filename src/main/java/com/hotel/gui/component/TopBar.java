package com.hotel.gui.component;

import com.hotel.config.ApplicationSettings;
import com.hotel.gui.GuiContext;
import com.hotel.gui.Page;
import com.hotel.gui.manager.NavigationManager;
import com.hotel.gui.util.IconFactory;
import com.hotel.model.Theme;

import javafx.beans.binding.Bindings;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import org.kordamp.ikonli.materialdesign2.MaterialDesignR;
import org.kordamp.ikonli.materialdesign2.MaterialDesignW;

import java.time.format.DateTimeFormatter;

/**
 * Provides the application header and global controls.
 */
public final class TopBar extends HBox {

    private final GuiContext context;

    private final Label pageTitle = new Label();

    private final Label pageDescription = new Label();

    private final Label refreshStatus = new Label();

    private final Button themeButton = new Button();

    /**
     * Constructs the application top bar.
     *
     * @param context the graphical application context
     * @param navigationManager the navigation manager
     */
    public TopBar(
            GuiContext context,
            NavigationManager navigationManager) {

        this.context = context;

        getStyleClass().add("top-bar");

        setAlignment(Pos.CENTER_LEFT);

        build();

        navigationManager.currentPageProperty().addListener(
                (observable, oldPage, newPage) ->
                        updatePage(newPage));

        context.getSettingsState().settingsProperty().addListener(
                (observable, oldSettings, newSettings) ->
                        updateThemeButton());

        context.getApplicationData().lastRefreshProperty()
                .addListener(
                        (observable, oldValue, newValue) ->
                                updateRefreshStatus());

        updateThemeButton();
        updateRefreshStatus();
    }

    /**
     * Builds the header components.
     */
    private void build() {

        pageTitle.getStyleClass().add("topbar-title");

        pageDescription.getStyleClass().add("subtitle");

        VBox heading = new VBox(
                4, pageTitle, pageDescription);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        refreshStatus.getStyleClass().add("muted-text");

        ProgressIndicator indicator =
                new ProgressIndicator();

        indicator.setPrefSize(20, 20);
        indicator.setMaxSize(20, 20);

        indicator.visibleProperty().bind(
                context.getTaskManager().busyProperty());

        indicator.managedProperty().bind(
                indicator.visibleProperty());

        Button refreshButton = new Button();

        refreshButton.setGraphic(
                IconFactory.create(
                        MaterialDesignR.REFRESH, 20));

        refreshButton.getStyleClass().add("icon-button");

        refreshButton.setTooltip(
                new Tooltip("Refresh application data"));

        refreshButton.disableProperty().bind(
                Bindings.or(
                        context.getDataManager().loadingProperty(),
                        context.getTaskManager().busyProperty()));

        refreshButton.setOnAction(
                event -> refresh());

        themeButton.getStyleClass().add("icon-button");

        themeButton.setOnAction(
                event -> toggleTheme());

        context.getAnimationManager()
                .installButtonFeedback(refreshButton);

        context.getAnimationManager()
                .installButtonFeedback(themeButton);

        getChildren().addAll(
                heading,
                spacer,
                indicator,
                refreshStatus,
                refreshButton,
                themeButton);
    }

    /**
     * Updates the page heading.
     *
     * @param page the current page
     */
    private void updatePage(Page page) {

        if (page != null) {

            pageTitle.setText(page.getTitle());

            pageDescription.setText(
                    page.getDescription());
        }
    }

    /**
     * Refreshes the application data.
     */
    private void refresh() {

        context.getDataManager().refresh(

                () -> context.getNotificationManager()
                        .success("Application data refreshed."),

                error -> context.getNotificationManager()
                        .error("Unable to refresh application data.")
        );
    }

    /**
     * Updates the last successful refresh label.
     */
    private void updateRefreshStatus() {

        var lastRefresh =
                context.getApplicationData().getLastRefresh();

        refreshStatus.setText(
                lastRefresh == null
                        ? "Not synchronized"
                        : "Updated " + lastRefresh.format(
                        DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    /**
     * Updates the theme toggle appearance.
     */
    private void updateThemeButton() {

        boolean dark =
                context.getSettingsState()
                        .getSettings().theme() == Theme.DARK;

        themeButton.setGraphic(
                IconFactory.create(
                        dark
                                ? MaterialDesignW.WHITE_BALANCE_SUNNY
                                : MaterialDesignW.WEATHER_NIGHT,
                        20));

        themeButton.setTooltip(
                new Tooltip(
                        dark ? "Switch to light theme"
                                : "Switch to dark theme"));
    }

    /**
     * Toggles and persists the selected theme.
     */
    private void toggleTheme() {

        ApplicationSettings old =
                context.getSettingsState().getSettings();

        Theme theme = old.theme() == Theme.LIGHT
                ? Theme.DARK
                : Theme.LIGHT;

        context.getSettingsState().update(
                new ApplicationSettings(
                        theme,
                        old.animationsEnabled(),
                        old.soundsEnabled(),
                        old.soundVolume(),
                        old.sidebarCollapsed(),
                        old.startMaximized(),
                        old.showStartupScreen(),
                        old.autoRefreshEnabled(),
                        old.autoRefreshInterval(),
                        old.interfaceScale()
                ));
    }
}