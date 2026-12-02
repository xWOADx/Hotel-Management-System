package com.hotel.controller;

import com.hotel.gui.GuiContext;
import com.hotel.gui.Page;
import com.hotel.gui.component.Sidebar;
import com.hotel.gui.component.TopBar;
import com.hotel.gui.manager.NavigationManager;
import com.hotel.controller.page.ReservationController;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import com.hotel.controller.page.DashboardController;
import com.hotel.controller.page.HotelController;
import com.hotel.controller.page.RoomTypeController;
import com.hotel.controller.page.RoomController;
import com.hotel.controller.page.GuestController;
import com.hotel.controller.page.PaymentController;
import com.hotel.controller.page.EmployeeController;
import com.hotel.controller.page.SettingsController;

/**
 * Constructs and controls the main application interface.
 */
public final class MainController {

    private final GuiContext context;

    private final StackPane root = new StackPane();

    private final StackPane contentArea = new StackPane();

    private final NavigationManager navigationManager;

    /**
     * Constructs the main application controller.
     *
     * @param context the graphical application context
     */
    public MainController(GuiContext context) {

        this.context = context;

        navigationManager = new NavigationManager(
                contentArea,
                context.getAnimationManager());

        registerPages();

        build();

        navigationManager.navigate(Page.DASHBOARD);
    }

    /**
     * Registers all application pages.
     */
    private void registerPages() {

        navigationManager.register(

                Page.DASHBOARD,

                () -> new DashboardController(context)
                        .getRoot());

        navigationManager.register(

                Page.HOTELS,

                () -> new HotelController(context)
                        .getRoot());

        navigationManager.register(

                Page.ROOM_TYPES,

                () -> new RoomTypeController(context)
                        .getRoot());

        navigationManager.register(

                Page.ROOMS,

                () -> new RoomController(context)
                        .getRoot());

        navigationManager.register(

                Page.GUESTS,

                () -> new GuestController(context)
                        .getRoot());

        navigationManager.register(

                Page.RESERVATIONS,

                () -> new ReservationController(context)
                        .getRoot());

        navigationManager.register(

                Page.PAYMENTS,

                () -> new PaymentController(context)
                        .getRoot());

        navigationManager.register(

                Page.EMPLOYEES,

                () -> new EmployeeController(context)
                        .getRoot());

        navigationManager.register(

                Page.SETTINGS,

                () -> new SettingsController(context)
                        .getRoot());
    }

    /**
     * Builds the main application layout.
     */
    private void build() {

        root.getStyleClass().add("app-background");

        Sidebar sidebar = new Sidebar(
                context, navigationManager);

        TopBar topBar = new TopBar(
                context, navigationManager);

        contentArea.getStyleClass().add("content-area");

        BorderPane workspace = new BorderPane();

        workspace.setTop(topBar);
        workspace.setCenter(contentArea);

        BorderPane layout = new BorderPane();

        layout.setLeft(sidebar);
        layout.setCenter(workspace);

        VBox notifications =
                context.getNotificationManager().getContainer();

        StackPane.setAlignment(
                notifications, Pos.TOP_RIGHT);

        StackPane.setMargin(
                notifications, new Insets(76, 12, 0, 0));

        root.getChildren().addAll(
                layout, notifications);
    }

    /**
     * Creates a temporary page until its controller is implemented.
     *
     * @param page the application page
     * @return the placeholder page
     */
    private Node createPlaceholder(Page page) {

        Label title = new Label(page.getTitle());

        title.getStyleClass().add("display-title");

        Label description = new Label(
                page.getDescription());

        description.getStyleClass().add("subtitle");

        Label status = new Label(
                "This module is currently under development.");

        status.getStyleClass().add("muted-text");

        VBox card = new VBox(
                12, title, description, status);

        card.getStyleClass().add("card");

        card.setAlignment(Pos.CENTER);

        card.setMaxWidth(520);
        card.setMaxHeight(220);

        StackPane container = new StackPane(card);

        container.getStyleClass().add("page-container");

        return container;
    }

    /**
     * Returns the main application root.
     *
     * @return the root layout
     */
    public StackPane getRoot() {

        return root;
    }

    /**
     * Returns the application navigation manager.
     *
     * @return the navigation manager
     */
    public NavigationManager getNavigationManager() {

        return navigationManager;
    }
}