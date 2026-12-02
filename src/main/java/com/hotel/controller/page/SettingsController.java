package com.hotel.controller.page;

import com.hotel.config.ApplicationSettings;
import com.hotel.gui.GuiContext;
import com.hotel.gui.state.SettingsState;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Theme;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

/**
 * Controls application preferences and settings.
 */
public final class SettingsController {

    private final GuiContext context;

    private final SettingsState settingsState;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(20);

    private final ToggleGroup themeGroup =
            new ToggleGroup();

    private final ToggleButton lightTheme =
            new ToggleButton("Light theme");

    private final ToggleButton darkTheme =
            new ToggleButton("Dark theme");

    private final CheckBox animations =
            new CheckBox();

    private final CheckBox sounds =
            new CheckBox();

    private final CheckBox collapsedSidebar =
            new CheckBox();

    private final CheckBox maximized =
            new CheckBox();

    private final CheckBox startupScreen =
            new CheckBox();

    private final CheckBox autoRefresh =
            new CheckBox();

    private final Slider volume =
            new Slider(0, 100, 40);

    private final ComboBox<Integer> refreshInterval =
            new ComboBox<>();

    private final ComboBox<Integer> interfaceScale = new ComboBox<>();

    private final Label volumeValue =
            new Label();

    private final Label lastRefresh =
            new Label();

    private final Label saveStatus =
            new Label("Preferences are saved automatically.");

    private boolean synchronizing;

    /**
     * Constructs the application settings controller.
     *
     * @param context the graphical application context
     */
    public SettingsController(GuiContext context) {

        this.context = context;

        settingsState = context.getSettingsState();

        configureControls();

        build();

        synchronize(settingsState.getSettings());

        installListeners();

        updateRefreshStatus();
    }

    /**
     * Configures the settings input controls.
     */
    private void configureControls() {

        interfaceScale.getItems().setAll(90, 100, 110, 125, 150);
        interfaceScale.setPrefWidth(180);
        interfaceScale.setConverter(new StringConverter<>() {
            /** Formats the scale percentage. */
            @Override
            public String toString(Integer value) {
                return value == null ? "" : value + "%"
                        + (value == 100 ? " (Default)" : "");
            }

            /** Converts a percentage to an integer. */
            @Override
            public Integer fromString(String text) {
                return Integer.valueOf(text.replace("%", "")
                        .replace(" (Default)", "").trim());
            }
        });

        lightTheme.setToggleGroup(themeGroup);

        darkTheme.setToggleGroup(themeGroup);

        lightTheme.setUserData(Theme.LIGHT);

        darkTheme.setUserData(Theme.DARK);

        lightTheme.getStyleClass().add(
                "settings-theme-button");

        darkTheme.getStyleClass().add(
                "settings-theme-button");

        lightTheme.setMaxWidth(Double.MAX_VALUE);

        darkTheme.setMaxWidth(Double.MAX_VALUE);

        volume.setBlockIncrement(5);

        volume.setMajorTickUnit(25);

        volume.setMinorTickCount(4);

        volume.setSnapToTicks(true);

        volume.setShowTickLabels(true);

        volume.setShowTickMarks(true);

        volume.setMaxWidth(Double.MAX_VALUE);

        volume.disableProperty().bind(
                sounds.selectedProperty().not());

        refreshInterval.getItems().setAll(
                15, 30, 60, 120, 180, 300);

        refreshInterval.setPrefWidth(180);

        refreshInterval.disableProperty().bind(
                autoRefresh.selectedProperty().not());

        refreshInterval.setConverter(new StringConverter<>() {

            /**
             * Formats an interval for display.
             */
            @Override
            public String toString(Integer value) {

                if (value == null) {
                    return "";
                }

                if (value < 60 || value % 60 != 0) {
                    return value + " seconds";
                }

                int minutes = value / 60;

                return minutes == 1
                        ? "1 minute"
                        : minutes + " minutes";
            }

            /**
             * Converts editable text into seconds.
             */
            @Override
            public Integer fromString(String text) {
                return null;
            }
        });
    }

    /**
     * Builds the complete settings page.
     */
    private void build() {

        root.setContent(content);

        root.setFitToWidth(true);

        root.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        root.getStyleClass().add("entity-scroll");

        content.getStyleClass().addAll(
                "page-container",
                "settings-page");

        content.getChildren().addAll(

                createHeader(),

                createAppearanceSection(),

                createAudioSection(),

                createStartupSection(),

                createSynchronizationSection(),

                createMaintenanceSection(),

                createAboutSection()
        );
    }

    /**
     * Creates the settings page heading.
     *
     * @return the heading container
     */
    private VBox createHeader() {

        Label title = new Label("Settings");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Personalize your AUREL experience.");

        subtitle.getStyleClass().add("subtitle");

        saveStatus.getStyleClass().add(
                "settings-save-status");

        return new VBox(
                7, title, subtitle, saveStatus);
    }

    /**
     * Creates the appearance settings section.
     *
     * @return the appearance section
     */
    private VBox createAppearanceSection() {

        VBox card = section(

                "Appearance",

                "Customize the visual appearance "
                        + "and navigation experience.");

        VBox lightPreview = createThemePreview(false);

        VBox darkPreview = createThemePreview(true);

        lightTheme.setGraphic(lightPreview);

        darkTheme.setGraphic(darkPreview);

        lightTheme.setContentDisplay(
                ContentDisplay.TOP);

        darkTheme.setContentDisplay(
                ContentDisplay.TOP);

        HBox.setHgrow(
                lightTheme, Priority.ALWAYS);

        HBox.setHgrow(
                darkTheme, Priority.ALWAYS);

        lightTheme.setPrefWidth(0);

        darkTheme.setPrefWidth(0);

        HBox themes = new HBox(
                16, lightTheme, darkTheme);

        card.getChildren().addAll(

                themes,

                new Separator(),

                settingRow("Interface scale",
                        "Adjust text size throughout the application.",
                        interfaceScale),

                new Separator(),

                settingRow(

                        "Interface animations",

                        "Enable smooth transitions "
                                + "and visual feedback.",

                        animations
                ),

                new Separator(),

                settingRow(

                        "Collapse sidebar",

                        "Use a compact icon-only "
                                + "navigation sidebar.",

                        collapsedSidebar
                )
        );

        return card;
    }

    /**
     * Creates a miniature application theme preview.
     *
     * @param dark whether to preview the dark theme
     * @return the preview container
     */
    private VBox createThemePreview(boolean dark) {

        Region sidebar = new Region();

        sidebar.getStyleClass().add(
                "settings-preview-sidebar");

        sidebar.setPrefWidth(36);

        Region topBar = new Region();

        topBar.getStyleClass().add(
                "settings-preview-surface");

        topBar.setPrefHeight(14);

        Region firstCard = new Region();

        Region secondCard = new Region();

        firstCard.getStyleClass().add(
                "settings-preview-surface");

        secondCard.getStyleClass().add(
                "settings-preview-surface");

        firstCard.setPrefHeight(32);

        secondCard.setPrefHeight(32);

        HBox.setHgrow(
                firstCard, Priority.ALWAYS);

        HBox.setHgrow(
                secondCard, Priority.ALWAYS);

        HBox cards = new HBox(
                6, firstCard, secondCard);

        Region table = new Region();

        table.getStyleClass().add(
                "settings-preview-surface");

        table.setPrefHeight(25);

        VBox workspace = new VBox(
                6, topBar, cards, table);

        HBox.setHgrow(
                workspace, Priority.ALWAYS);

        HBox layout = new HBox(
                8, sidebar, workspace);

        VBox preview = new VBox(layout);

        preview.setPrefWidth(190);

        preview.getStyleClass().addAll(

                "settings-theme-preview",

                dark
                        ? "settings-preview-dark"
                        : "settings-preview-light"
        );

        return preview;
    }

    /**
     * Creates the audio settings section.
     *
     * @return the audio section
     */
    private VBox createAudioSection() {

        VBox card = section(

                "Sound and feedback",

                "Configure notification sounds "
                        + "and audio feedback.");

        Label volumeLabel = new Label(
                "Sound volume");

        volumeLabel.getStyleClass().add(
                "settings-option-title");

        volumeValue.getStyleClass().add(
                "settings-volume-value");

        Region spacer = new Region();

        HBox.setHgrow(
                spacer, Priority.ALWAYS);

        HBox volumeHeading = new HBox(

                10,

                volumeLabel,

                spacer,

                volumeValue
        );

        volumeHeading.setAlignment(
                Pos.CENTER_LEFT);

        Button preview = EntityPageSupport.button(

                "Play test sound",

                "secondary-button"
        );

        preview.disableProperty().bind(
                sounds.selectedProperty().not());

        preview.setOnAction(event -> {

            savePreferences();

            context.getSoundManager().success();
        });

        card.getChildren().addAll(

                settingRow(

                        "Sound effects",

                        "Play sounds for successful actions, "
                                + "warnings and errors.",

                        sounds
                ),

                new Separator(),

                volumeHeading,

                volume,

                preview
        );

        return card;
    }

    /**
     * Creates the startup behavior section.
     *
     * @return the startup section
     */
    private VBox createStartupSection() {

        VBox card = section(

                "Startup behavior",

                "Configure how AUREL opens "
                        + "when launched.");

        Label hint = new Label(

                "These preferences take effect "
                        + "the next time the application starts.");

        hint.setWrapText(true);

        hint.getStyleClass().add("form-hint");

        card.getChildren().addAll(

                settingRow(

                        "Start maximized",

                        "Open the main window "
                                + "in maximized mode.",

                        maximized
                ),

                new Separator(),

                settingRow(

                        "Show startup screen",

                        "Display the branded loading screen "
                                + "during initialization.",

                        startupScreen
                ),

                hint
        );

        return card;
    }

    /**
     * Creates the data synchronization section.
     *
     * @return the synchronization section
     */
    private VBox createSynchronizationSection() {

        VBox card = section(

                "Data synchronization",

                "Control how frequently AUREL "
                        + "refreshes database records.");

        Label notice = new Label(

                "Database records are always loaded "
                        + "at startup. Disabling automatic "
                        + "refresh does not disable initial "
                        + "loading or refresh after modifications.");

        notice.setWrapText(true);

        notice.setMaxWidth(Double.MAX_VALUE);

        notice.getStyleClass().add(
                "settings-information");

        lastRefresh.getStyleClass().add(
                "muted-text");

        Button refresh = EntityPageSupport.button(

                "Refresh now",

                "secondary-button"
        );

        refresh.disableProperty().bind(

                context.getDataManager().loadingProperty()

                        .or(context.getTaskManager()
                                .busyProperty())
        );

        refresh.setOnAction(event -> refreshData());

        card.getChildren().addAll(

                settingRow(

                        "Automatic refresh",

                        "Periodically retrieve the latest "
                                + "records from MySQL.",

                        autoRefresh
                ),

                new Separator(),

                settingRow(

                        "Refresh interval",

                        "Time between automatic "
                                + "synchronization attempts.",

                        refreshInterval
                ),

                notice,

                new Separator(),

                lastRefresh,

                refresh
        );

        return card;
    }

    /**
     * Creates the settings maintenance section.
     *
     * @return the maintenance section
     */
    private VBox createMaintenanceSection() {

        VBox card = section(

                "Maintenance",

                "Manage locally stored preferences.");

        Button reset = EntityPageSupport.button(

                "Restore defaults",

                "danger-button"
        );

        reset.setOnAction(
                event -> restoreDefaults());

        card.getChildren().add(

                settingRow(

                        "Reset application preferences",

                        "Restore the original appearance, "
                                + "audio and startup settings. "
                                + "Database records are not affected.",

                        reset
                )
        );

        return card;
    }

    /**
     * Creates the application information section.
     *
     * @return the application information section
     */
    private VBox createAboutSection() {

        Label brand = new Label("AUREL");

        brand.getStyleClass().add(
                "settings-about-brand");

        Label subtitle = new Label(
                "Hotel Management System");

        subtitle.getStyleClass().add(
                "subtitle");

        Label version = new Label(
                "Version 1.0");

        version.getStyleClass().add(
                "muted-text");

        Label technologies = new Label(

                "Java 25  •  JavaFX 25  •  JDBC  •  MySQL");

        technologies.getStyleClass().add(
                "muted-text");

        Label project = new Label(

                "CSC380 — Database Systems Project");

        project.getStyleClass().add(
                "muted-text");

        VBox card = new VBox(

                9,

                brand,

                subtitle,

                version,

                new Separator(),

                technologies,

                project
        );

        card.getStyleClass().addAll(

                "card",

                "settings-about"
        );

        card.setAlignment(Pos.CENTER);

        return card;
    }

    /**
     * Creates a standard settings section.
     *
     * @param title the section title
     * @param description the section description
     * @return the settings section
     */
    private VBox section(
            String title,
            String description) {

        Label heading = new Label(title);

        heading.getStyleClass().add(
                "section-title");

        Label subtitle = new Label(description);

        subtitle.setWrapText(true);

        subtitle.getStyleClass().add(
                "subtitle");

        VBox card = new VBox(

                18,

                heading,

                subtitle
        );

        card.getStyleClass().addAll(

                "card",

                "settings-section"
        );

        return card;
    }

    /**
     * Creates a labeled settings option.
     *
     * @param title the option title
     * @param description the option description
     * @param control the associated input control
     * @return the settings option container
     */
    private HBox settingRow(
            String title,
            String description,
            Node control) {

        Label heading = new Label(title);

        heading.getStyleClass().add(
                "settings-option-title");

        Label subtitle = new Label(description);

        subtitle.setWrapText(true);

        subtitle.getStyleClass().add(
                "muted-text");

        VBox text = new VBox(
                5, heading, subtitle);

        text.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(
                text, Priority.ALWAYS);

        HBox row = new HBox(

                24,

                text,

                control
        );

        row.setAlignment(Pos.CENTER_LEFT);

        return row;
    }

    /**
     * Installs settings and synchronization listeners.
     */
    private void installListeners() {

        themeGroup.selectedToggleProperty()
                .addListener(

                        (observable, oldValue, newValue) -> {

                            if (synchronizing) {
                                return;
                            }

                            if (newValue == null) {

                                synchronize(
                                        settingsState.getSettings());

                                return;
                            }

                            savePreferences();
                        }
                );

        Consumer<CheckBox> register = checkbox ->

                checkbox.selectedProperty().addListener(

                        (observable, oldValue, newValue) ->

                                savePreferences()
                );

        register.accept(animations);

        register.accept(sounds);

        register.accept(collapsedSidebar);

        register.accept(maximized);

        register.accept(startupScreen);

        register.accept(autoRefresh);

        interfaceScale.valueProperty().addListener(
                (observable, oldValue, newValue) -> savePreferences());

        refreshInterval.valueProperty().addListener(

                (observable, oldValue, newValue) ->

                        savePreferences()
        );

        volume.valueProperty().addListener(

                (observable, oldValue, newValue) -> {

                    updateVolumeLabel();

                    if (!volume.isValueChanging()) {

                        savePreferences();
                    }
                }
        );

        volume.valueChangingProperty().addListener(

                (observable, oldValue, newValue) -> {

                    if (!newValue) {

                        savePreferences();
                    }
                }
        );

        settingsState.settingsProperty().addListener(

                (observable, oldValue, newValue) ->

                        synchronize(newValue)
        );

        context.getApplicationData()
                .lastRefreshProperty().addListener(

                        (observable, oldValue, newValue) ->

                                updateRefreshStatus()
                );
    }

    /**
     * Synchronizes controls with the current settings.
     *
     * @param settings the current application settings
     */
    private void synchronize(
            ApplicationSettings settings) {

        synchronizing = true;

        try {

            themeGroup.selectToggle(

                    settings.theme() == Theme.LIGHT

                            ? lightTheme

                            : darkTheme
            );

            interfaceScale.setValue(settings.interfaceScale());

            animations.setSelected(
                    settings.animationsEnabled());

            sounds.setSelected(
                    settings.soundsEnabled());

            volume.setValue(
                    settings.soundVolume() * 100);

            collapsedSidebar.setSelected(
                    settings.sidebarCollapsed());

            maximized.setSelected(
                    settings.startMaximized());

            startupScreen.setSelected(
                    settings.showStartupScreen());

            autoRefresh.setSelected(
                    settings.autoRefreshEnabled());

            int interval =
                    settings.autoRefreshInterval();

            if (!refreshInterval.getItems()
                    .contains(interval)) {

                refreshInterval.getItems()
                        .add(interval);

                refreshInterval.getItems()
                        .sort(Integer::compareTo);
            }

            refreshInterval.setValue(interval);

            updateVolumeLabel();

        } finally {

            synchronizing = false;
        }
    }

    /**
     * Updates the displayed audio volume.
     */
    private void updateVolumeLabel() {

        volumeValue.setText(

                Math.round(volume.getValue()) + "%");
    }

    /**
     * Collects and persists the current preferences.
     */
    private void savePreferences() {

        if (synchronizing) {
            return;
        }

        Toggle selected =
                themeGroup.getSelectedToggle();

        Integer interval =
                refreshInterval.getValue();

        if (selected == null || interval == null || interfaceScale.getValue() == null) {
            return;
        }

        ApplicationSettings updated =
                new ApplicationSettings(

                        (Theme) selected.getUserData(),

                        animations.isSelected(),

                        sounds.isSelected(),

                        volume.getValue() / 100.0,

                        collapsedSidebar.isSelected(),

                        maximized.isSelected(),

                        startupScreen.isSelected(),

                        autoRefresh.isSelected(),

                        interval,
                        interfaceScale.getValue()
                );

        if (updated.equals(
                settingsState.getSettings())) {

            return;
        }

        try {

            settingsState.update(updated);

            saveStatus.setText(
                    "All preferences saved.");

            saveStatus.getStyleClass().remove(
                    "settings-save-error");

        } catch (RuntimeException e) {

            synchronize(settingsState.getSettings());

            saveStatus.setText(
                    "Unable to save preferences.");

            if (!saveStatus.getStyleClass()
                    .contains("settings-save-error")) {

                saveStatus.getStyleClass().add(
                        "settings-save-error");
            }

            context.getNotificationManager().error(

                    "Unable to save application settings.");
        }
    }

    /**
     * Updates the last successful synchronization time.
     */
    private void updateRefreshStatus() {

        var timestamp = context.getApplicationData()
                .getLastRefresh();

        if (timestamp == null) {

            lastRefresh.setText(
                    "No successful synchronization yet.");

            return;
        }

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(

                        "dd MMM yyyy, HH:mm:ss");

        lastRefresh.setText(

                "Last synchronized: "

                        + timestamp.format(formatter));
    }

    /**
     * Requests a manual database refresh.
     */
    private void refreshData() {

        context.getDataManager().refresh(

                () -> context.getNotificationManager()
                        .success(
                                "Database records refreshed."),

                error -> context.getNotificationManager()
                        .error(
                                "Unable to refresh database records.")
        );
    }

    /**
     * Restores the default application preferences.
     */
    private void restoreDefaults() {

        boolean confirmed =
                context.getDialogManager().confirm(

                        "Restore default settings?",

                        "All application preferences will "
                                + "be restored to their original "
                                + "values. Hotel records and other "
                                + "database data will not be affected."
                );

        if (!confirmed) {
            return;
        }

        try {

            settingsState.reset();

            synchronize(settingsState.getSettings());

            saveStatus.setText(
                    "Default preferences restored.");

            saveStatus.getStyleClass().remove(
                    "settings-save-error");

            context.getNotificationManager().success(

                    "Default settings restored.");

        } catch (RuntimeException e) {

            synchronize(settingsState.getSettings());

            context.getNotificationManager().error(

                    "Unable to restore default settings.");
        }
    }

    /**
     * Returns the settings page.
     *
     * @return the page root
     */
    public Node getRoot() {

        return root;
    }


}