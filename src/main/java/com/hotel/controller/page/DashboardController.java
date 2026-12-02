package com.hotel.controller.page;

import com.hotel.dto.*;
import com.hotel.gui.GuiContext;
import com.hotel.gui.component.StatCard;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.state.DashboardSnapshot;
import com.hotel.gui.util.IconFactory;
import com.hotel.model.Hotel;
import com.hotel.model.Reservation;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.FXCollections;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import org.kordamp.ikonli.materialdesign2.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Function;

/**
 * Constructs and manages the application dashboard.
 */
public final class DashboardController {

    private final GuiContext context;

    private final ApplicationData data;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(22);

    private final ComboBox<Hotel> hotelFilter =
            new ComboBox<>();

    private final Label filterStatus = new Label();

    private final ProgressIndicator loadingIndicator =
            new ProgressIndicator();

    private final StatCard hotelsCard = new StatCard(
            "Total hotels",
            "Hotels in the selected scope",
            MaterialDesignO.OFFICE_BUILDING);

    private final StatCard roomsCard = new StatCard(
            "Total rooms",
            "Across selected hotels",
            MaterialDesignB.BED);

    private final StatCard guestsCard = new StatCard(
            "Total guests",
            "Registered guests",
            MaterialDesignA.ACCOUNT_GROUP);

    private final StatCard occupancyCard = new StatCard(
            "Occupancy rate",
            "Operational rooms currently occupied",
            MaterialDesignC.CHART_PIE);

    private final StatCard reservationsCard = new StatCard(
            "Active reservations",
            "Confirmed and checked-in",
            MaterialDesignC.CALENDAR);

    private final StatCard revenueCard = new StatCard(
            "Monthly revenue",
            "Payments received this month",
            MaterialDesignW.WALLET);

    private final StatCard checkInsCard = new StatCard(
            "Today's check-ins",
            "Scheduled arrivals",
            MaterialDesignL.LOGIN);

    private final StatCard checkOutsCard = new StatCard(
            "Today's check-outs",
            "Scheduled departures",
            MaterialDesignL.LOGOUT);

    private final BarChart<String, Number> revenueChart =
            createRevenueChart();

    private final PieChart reservationChart =
            new PieChart();

    private final VBox roomStatusContainer =
            new VBox(18);

    private final TableView<HotelStatistics> hotelTable =
            new TableView<>();

    private final TableView<Reservation> reservationTable =
            new TableView<>();

    private final Label totalRevenueLabel = new Label();

    private final Label availableRoomsLabel = new Label();

    private final Label employeesLabel = new Label();

    private long requestVersion;

    private boolean updatingFilter;

    /**
     * Constructs the dashboard controller.
     *
     * @param context the graphical application context
     */
    public DashboardController(GuiContext context) {

        this.context = context;

        this.data = context.getApplicationData();

        build();

        updateHotelFilter();

        displayGlobalStatistics();

        data.revisionProperty().addListener(
                (observable, oldValue, newValue) -> {

                    updateHotelFilter();

                    refreshDashboard();
                });
    }

    /**
     * Builds the complete dashboard layout.
     */
    private void build() {

        content.getStyleClass().add("page-container");

        root.setContent(content);

        root.setFitToWidth(true);

        root.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        root.getStyleClass().add("dashboard-scroll");

        content.getChildren().addAll(

                createHeader(),

                createMetrics(),

                createSummaryStrip(),

                createChartSection(),

                createHotelPerformanceSection(),

                createRecentReservationsSection()
        );
    }

    /**
     * Creates the dashboard heading and hotel filter.
     *
     * @return the dashboard header
     */
    private Node createHeader() {

        Label title = new Label("Performance overview");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(
                "Monitor performance and daily hotel operations.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        hotelFilter.setPrefWidth(220);

        hotelFilter.setPromptText("All hotels");

        hotelFilter.setConverter(new StringConverter<>() {

            /**
             * Formats a hotel for display.
             */
            @Override
            public String toString(Hotel hotel) {

                return hotel == null
                        ? "All hotels"
                        : hotel.name();
            }

            /**
             * Converts editable text into a hotel.
             */
            @Override
            public Hotel fromString(String text) {

                return null;
            }
        });

        hotelFilter.setOnAction(event -> {

            if (!updatingFilter) {

                refreshDashboard();
            }
        });

        Button resetButton = new Button("All hotels");

        resetButton.getStyleClass().add("secondary-button");

        resetButton.setOnAction(event -> {

            hotelFilter.getSelectionModel().clearSelection();

            hotelFilter.setValue(null);
        });

        loadingIndicator.setPrefSize(24, 24);

        loadingIndicator.setMaxSize(24, 24);

        loadingIndicator.setVisible(false);

        loadingIndicator.managedProperty().bind(
                loadingIndicator.visibleProperty());

        filterStatus.getStyleClass().add("muted-text");

        HBox controls = new HBox(
                10,
                loadingIndicator,
                hotelFilter,
                resetButton);

        controls.setAlignment(Pos.CENTER_RIGHT);

        VBox filterContainer = new VBox(
                6, controls, filterStatus);

        filterContainer.setAlignment(Pos.CENTER_RIGHT);

        HBox header = new HBox(
                15, heading, spacer, filterContainer);

        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    /**
     * Creates the dashboard metric grid.
     *
     * @return the metric grid
     */
    private Node createMetrics() {

        GridPane grid = new GridPane();

        grid.setHgap(16);

        grid.setVgap(16);

        for (int i = 0; i < 4; i++) {

            ColumnConstraints column =
                    new ColumnConstraints();

            column.setPercentWidth(25);

            column.setHgrow(Priority.ALWAYS);

            grid.getColumnConstraints().add(column);
        }

        grid.add(hotelsCard, 0, 0);

        grid.add(roomsCard, 1, 0);

        grid.add(guestsCard, 2, 0);

        grid.add(occupancyCard, 3, 0);

        grid.add(reservationsCard, 0, 1);

        grid.add(revenueCard, 1, 1);

        grid.add(checkInsCard, 2, 1);

        grid.add(checkOutsCard, 3, 1);

        return grid;
    }

    /**
     * Creates the supplementary statistics strip.
     *
     * @return the statistics strip
     */
    private Node createSummaryStrip() {

        HBox strip = new HBox(

                24,

                createSummaryItem(
                        "Total recorded revenue",
                        totalRevenueLabel),

                createSummaryItem(
                        "Available operational rooms",
                        availableRoomsLabel),

                createSummaryItem(
                        "Total employees",
                        employeesLabel)
        );

        strip.getStyleClass().add("dashboard-summary");

        return strip;
    }

    /**
     * Creates an individual supplementary metric.
     *
     * @param title the metric title
     * @param value the metric value label
     * @return the metric container
     */
    private VBox createSummaryItem(
            String title, Label value) {

        Label label = new Label(title);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().add("summary-value");

        VBox item = new VBox(5, label, value);

        item.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(item, Priority.ALWAYS);

        return item;
    }

    /**
     * Creates the dashboard chart section.
     *
     * @return the chart section
     */
    private Node createChartSection() {

        reservationChart.setAnimated(false);

        reservationChart.setLabelsVisible(false);

        reservationChart.setLegendVisible(true);

        reservationChart.setPrefHeight(300);

        reservationChart.getStyleClass().add(
                "reservation-chart");

        VBox revenueCard = createSection(

                "Revenue performance",

                "Recorded payments over the last 12 months",

                revenueChart
        );

        VBox reservationsCard = createSection(

                "Reservation distribution",

                "Reservations grouped by status",

                reservationChart
        );

        VBox roomCard = createSection(

                "Room operational status",

                "Distribution of room conditions",

                roomStatusContainer
        );

        HBox distributions = new HBox(
                16, reservationsCard, roomCard);

        HBox.setHgrow(reservationsCard, Priority.ALWAYS);

        HBox.setHgrow(roomCard, Priority.ALWAYS);

        reservationsCard.setPrefWidth(0);

        roomCard.setPrefWidth(0);

        reservationsCard.setMaxWidth(Double.MAX_VALUE);

        roomCard.setMaxWidth(Double.MAX_VALUE);

        return new VBox(
                16, revenueCard, distributions);
    }

    /**
     * Creates the monthly revenue chart.
     *
     * @return the revenue bar chart
     */
    private BarChart<String, Number> createRevenueChart() {

        CategoryAxis xAxis = new CategoryAxis();

        NumberAxis yAxis = new NumberAxis();

        yAxis.setForceZeroInRange(true);

        BarChart<String, Number> chart =
                new BarChart<>(xAxis, yAxis);

        chart.setAnimated(false);

        chart.setLegendVisible(false);

        chart.setCategoryGap(16);

        chart.setBarGap(4);

        chart.setPrefHeight(300);

        chart.getStyleClass().add("revenue-chart");

        return chart;
    }

    /**
     * Creates the hotel performance table.
     *
     * @return the hotel performance section
     */
    private Node createHotelPerformanceSection() {

        hotelTable.getStyleClass().add("data-table");

        hotelTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        hotelTable.setPrefHeight(280);

        hotelTable.setPlaceholder(
                new Label("No hotel records available."));

        hotelTable.getColumns().add(
                textColumn(
                        "Hotel",
                        HotelStatistics::hotelName));

        hotelTable.getColumns().add(
                textColumn(
                        "Rooms",
                        hotel -> formatNumber(hotel.totalRooms())));

        hotelTable.getColumns().add(
                textColumn(
                        "Occupied",
                        hotel -> formatNumber(hotel.occupiedRooms())));

        hotelTable.getColumns().add(
                createOccupancyColumn());

        hotelTable.getColumns().add(
                textColumn(
                        "Active bookings",
                        hotel -> formatNumber(
                                hotel.activeReservations())));

        hotelTable.getColumns().add(
                textColumn(
                        "Revenue",
                        hotel -> formatMoney(hotel.totalRevenue())));

        return createSection(

                "Hotel performance",

                "Compare individual hotel operations",

                hotelTable
        );
    }

    /**
     * Creates the graphical occupancy table column.
     *
     * @return the occupancy column
     */
    private TableColumn<HotelStatistics, Double>
    createOccupancyColumn() {

        TableColumn<HotelStatistics, Double> column =
                new TableColumn<>("Occupancy");

        column.setCellValueFactory(
                cell -> new ReadOnlyObjectWrapper<>(
                        cell.getValue().occupancyRate()));

        column.setCellFactory(table -> new TableCell<>() {

            private final ProgressBar bar =
                    new ProgressBar();

            private final Label label = new Label();

            private final VBox container =
                    new VBox(4, label, bar);

            /**
             * Updates the occupancy cell.
             */
            @Override
            protected void updateItem(
                    Double value, boolean empty) {

                super.updateItem(value, empty);

                setText(null);

                if (empty || value == null) {

                    setGraphic(null);

                    return;
                }

                label.setText(formatPercentage(value));

                bar.setProgress(
                        Math.max(0, Math.min(1, value / 100)));

                bar.setMaxWidth(Double.MAX_VALUE);

                bar.getStyleClass().setAll(
                        "progress-bar",
                        "dashboard-progress");

                setGraphic(container);
            }
        });

        column.setMinWidth(120);

        return column;
    }

    /**
     * Creates the recent reservations table.
     *
     * @return the recent reservations section
     */
    private Node createRecentReservationsSection() {

        reservationTable.getStyleClass().add("data-table");

        reservationTable.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        reservationTable.setPrefHeight(330);

        reservationTable.setPlaceholder(
                new Label("No reservations available."));

        reservationTable.getColumns().add(
                textColumn(
                        "Reservation",
                        reservation -> "#" + reservation.reservationId()));

        reservationTable.getColumns().add(
                textColumn(
                        "Guest",
                        reservation -> guestName(reservation.guestId())));

        reservationTable.getColumns().add(
                textColumn(
                        "Hotel",
                        reservation -> hotelName(reservation.hotelId())));

        reservationTable.getColumns().add(
                textColumn(
                        "Check-in",
                        reservation -> reservation.checkInDate().toString()));

        reservationTable.getColumns().add(
                textColumn(
                        "Check-out",
                        reservation -> reservation.checkOutDate().toString()));

        reservationTable.getColumns().add(
                createReservationStatusColumn());

        return createSection(

                "Recent reservations",

                "The five most recently created reservations",

                reservationTable
        );
    }

    /**
     * Creates the styled reservation status column.
     *
     * @return the reservation status column
     */
    private TableColumn<Reservation, String>
    createReservationStatusColumn() {

        TableColumn<Reservation, String> column =
                textColumn(
                        "Status",
                        reservation -> reservation.status().name());

        column.setCellFactory(table -> new TableCell<>() {

            private final Label badge = new Label();

            /**
             * Updates the reservation status badge.
             */
            @Override
            protected void updateItem(
                    String status, boolean empty) {

                super.updateItem(status, empty);

                setText(null);

                if (empty || status == null) {

                    setGraphic(null);

                    return;
                }

                String style = switch (status) {

                    case "CONFIRMED" -> "status-info";

                    case "CHECKED_IN" -> "status-success";

                    case "COMPLETED" -> "status-neutral";

                    case "CANCELLED" -> "status-danger";

                    default -> "status-neutral";
                };

                badge.setText(formatStatus(status));

                badge.getStyleClass().setAll(
                        "label",
                        "status-badge",
                        style);

                setGraphic(badge);
            }
        });

        return column;
    }

    /**
     * Creates a text-based table column.
     *
     * @param title the column title
     * @param extractor the cell value extractor
     * @param <T> the table record type
     * @return the configured column
     */
    private <T> TableColumn<T, String> textColumn(
            String title,
            Function<T, String> extractor) {

        TableColumn<T, String> column =
                new TableColumn<>(title);

        column.setCellValueFactory(
                cell -> new ReadOnlyStringWrapper(
                        extractor.apply(cell.getValue())));

        return column;
    }

    /**
     * Creates a standard dashboard section.
     *
     * @param title the section title
     * @param description the section description
     * @param node the section content
     * @return the section container
     */
    private VBox createSection(
            String title,
            String description,
            Node node) {

        Label titleLabel = new Label(title);

        titleLabel.getStyleClass().add("section-title");

        Label descriptionLabel = new Label(description);

        descriptionLabel.getStyleClass().add("subtitle");

        VBox section = new VBox(

                12,

                new VBox(4, titleLabel, descriptionLabel),

                node
        );

        section.getStyleClass().add("chart-card");

        return section;
    }

    /**
     * Updates the available hotel filter options.
     */
    private void updateHotelFilter() {

        Integer selectedId = getSelectedHotelId();

        updatingFilter = true;

        try {

            hotelFilter.getItems().setAll(data.getHotels());

            Hotel selected = data.getHotels().stream()

                    .filter(hotel -> Objects.equals(
                            hotel.hotelId(), selectedId))

                    .findFirst()

                    .orElse(null);

            hotelFilter.setValue(selected);

        } finally {

            updatingFilter = false;
        }
    }

    /**
     * Returns the selected hotel identifier.
     *
     * @return the hotel identifier, or null for all hotels
     */
    private Integer getSelectedHotelId() {

        Hotel hotel = hotelFilter.getValue();

        return hotel == null
                ? null
                : hotel.hotelId();
    }

    /**
     * Refreshes the dashboard for the selected hotel scope.
     */
    private void refreshDashboard() {

        long version = ++requestVersion;

        Integer hotelId = getSelectedHotelId();

        if (hotelId == null) {

            loadingIndicator.setVisible(false);

            displayGlobalStatistics();

            return;
        }

        loadingIndicator.setVisible(true);

        filterStatus.setText("Loading hotel statistics...");

        var service = context.getApplicationContext()
                .getStatisticsService();

        context.getTaskManager().execute(

                () -> new DashboardSnapshot(

                        service.getDashboardStatistics(hotelId),

                        service.getMonthlyRevenue(hotelId),

                        service.getReservationStatusCounts(hotelId),

                        service.getRoomStatusCounts(hotelId),

                        service.getHotelStatistics(hotelId)
                ),

                snapshot -> {

                    if (version != requestVersion) {

                        return;
                    }

                    displaySnapshot(snapshot, hotelId);

                    loadingIndicator.setVisible(false);

                    filterStatus.setText(
                            "Showing selected hotel");
                },

                error -> {

                    if (version != requestVersion) {

                        return;
                    }

                    loadingIndicator.setVisible(false);

                    filterStatus.setText(
                            "Refresh failed — previous data displayed");

                    context.getNotificationManager().error(
                            "Unable to load hotel statistics.");
                }
        );
    }

    /**
     * Displays the globally cached application statistics.
     */
    private void displayGlobalStatistics() {

        if (!data.isLoaded()) {

            return;
        }

        DashboardSnapshot snapshot =
                new DashboardSnapshot(

                        data.getDashboardStatistics(),

                        data.getMonthlyRevenue(),

                        data.getReservationStatusCounts(),

                        data.getRoomStatusCounts(),

                        data.getHotelStatistics()
                );

        displaySnapshot(snapshot, null);

        filterStatus.setText("Showing all hotels");
    }

    /**
     * Updates all dashboard components.
     *
     * @param snapshot the dashboard statistics
     * @param hotelId the selected hotel identifier
     */
    private void displaySnapshot(
            DashboardSnapshot snapshot,
            Integer hotelId) {

        DashboardStatistics stats = snapshot.statistics();

        hotelsCard.setValue(
                formatNumber(stats.totalHotels()));

        roomsCard.setValue(
                formatNumber(stats.totalRooms()));

        guestsCard.setValue(
                formatNumber(stats.totalGuests()));

        occupancyCard.setValue(
                formatPercentage(stats.occupancyRate()));

        reservationsCard.setValue(
                formatNumber(stats.activeReservations()));

        revenueCard.setValue(
                formatMoney(stats.monthlyRevenue()));

        checkInsCard.setValue(
                formatNumber(stats.todayCheckIns()));

        checkOutsCard.setValue(
                formatNumber(stats.todayCheckOuts()));

        totalRevenueLabel.setText(
                formatMoney(stats.totalRevenue()));

        availableRoomsLabel.setText(
                formatNumber(stats.availableRooms()));

        employeesLabel.setText(
                formatNumber(stats.totalEmployees()));

        updateRevenueChart(snapshot);

        updateReservationChart(snapshot);

        updateRoomStatus(snapshot);

        hotelTable.getItems().setAll(
                snapshot.hotelStatistics());

        updateRecentReservations(hotelId);
    }

    /**
     * Updates the monthly revenue chart.
     *
     * @param snapshot the dashboard snapshot
     */
    private void updateRevenueChart(
            DashboardSnapshot snapshot) {

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern(
                        "MMM yy", Locale.ENGLISH);

        for (MonthlyRevenue revenue
                : snapshot.monthlyRevenue()) {

            XYChart.Data<String, Number> point =
                    new XYChart.Data<>(

                            revenue.month().format(formatter),

                            revenue.revenue()
                    );

            point.nodeProperty().addListener(
                    (observable, oldNode, newNode) -> {

                        if (newNode != null) {

                            Tooltip.install(

                                    newNode,

                                    new Tooltip(

                                            point.getXValue()
                                                    + ": "
                                                    + formatMoney(
                                                    revenue.revenue())
                                    )
                            );
                        }
                    });

            series.getData().add(point);
        }

        revenueChart.getData().clear();

        revenueChart.getData().add(series);
    }

    /**
     * Updates the reservation distribution chart.
     *
     * @param snapshot the dashboard snapshot
     */
    private void updateReservationChart(
            DashboardSnapshot snapshot) {

        reservationChart.setData(
                FXCollections.observableArrayList());

        for (StatusCount status
                : snapshot.reservationStatuses()) {

            if (status.count() <= 0) {

                continue;
            }

            PieChart.Data slice = new PieChart.Data(

                    formatStatus(status.status()),

                    status.count()
            );

            slice.nodeProperty().addListener(
                    (observable, oldNode, newNode) -> {

                        if (newNode != null) {

                            newNode.getStyleClass().add(
                                    "reservation-"
                                            + status.status()
                                            .toLowerCase(Locale.ROOT));

                            Tooltip.install(
                                    newNode,
                                    new Tooltip(
                                            slice.getName()
                                                    + ": "
                                                    + status.count()));
                        }
                    });

            reservationChart.getData().add(slice);
        }

        reservationChart.setTitle(
                reservationChart.getData().isEmpty()
                        ? "No reservation data"
                        : null);
    }

    /**
     * Updates the room status distribution.
     *
     * @param snapshot the dashboard snapshot
     */
    private void updateRoomStatus(
            DashboardSnapshot snapshot) {

        roomStatusContainer.getChildren().clear();

        long total = snapshot.roomStatuses().stream()

                .mapToLong(StatusCount::count)

                .sum();

        for (StatusCount status : snapshot.roomStatuses()) {

            double ratio = total == 0
                    ? 0
                    : (double) status.count() / total;

            Label title = new Label(
                    formatStatus(status.status()));

            Label value = new Label(

                    formatNumber(status.count())

                            + "  •  "

                            + formatPercentage(ratio * 100)
            );

            value.getStyleClass().add("muted-text");

            Region spacer = new Region();

            HBox.setHgrow(spacer, Priority.ALWAYS);

            HBox header = new HBox(
                    8, title, spacer, value);

            ProgressBar bar = new ProgressBar(ratio);

            bar.setMaxWidth(Double.MAX_VALUE);

            bar.getStyleClass().addAll(

                    "dashboard-progress",

                    switch (status.status()) {

                        case "OPERATIONAL" -> "progress-success";

                        case "MAINTENANCE" -> "progress-warning";

                        default -> "progress-danger";
                    }
            );

            roomStatusContainer.getChildren().add(
                    new VBox(8, header, bar));
        }
    }

    /**
     * Updates the recent reservation records.
     *
     * @param hotelId the selected hotel identifier
     */
    private void updateRecentReservations(
            Integer hotelId) {

        var recent = data.getReservations().stream()

                .filter(reservation ->

                        hotelId == null

                                || reservation.hotelId() == hotelId)

                .sorted(

                        Comparator.comparing(
                                        Reservation::reservationDate)

                                .reversed()

                                .thenComparing(
                                        Comparator.comparingInt(
                                                        Reservation::reservationId)
                                                .reversed())
                )

                .limit(5)

                .toList();

        reservationTable.getItems().setAll(recent);

        reservationTable.refresh();
    }

    /**
     * Resolves a guest's full name.
     *
     * @param guestId the guest identifier
     * @return the guest name
     */
    private String guestName(int guestId) {

        return data.getGuests().stream()

                .filter(guest -> guest.guestId() == guestId)

                .map(guest -> guest.firstName()
                        + " " + guest.lastName())

                .findFirst()

                .orElse("#" + guestId);
    }

    /**
     * Resolves a hotel name.
     *
     * @param hotelId the hotel identifier
     * @return the hotel name
     */
    private String hotelName(int hotelId) {

        return data.getHotels().stream()

                .filter(hotel -> hotel.hotelId() == hotelId)

                .map(Hotel::name)

                .findFirst()

                .orElse("#" + hotelId);
    }

    /**
     * Formats an integer metric.
     *
     * @param value the numeric value
     * @return the formatted number
     */
    private String formatNumber(long value) {

        return NumberFormat.getIntegerInstance(
                Locale.US).format(value);
    }

    /**
     * Formats a monetary metric.
     *
     * @param value the monetary value
     * @return the formatted monetary amount
     */
    private String formatMoney(BigDecimal value) {

        NumberFormat formatter =
                NumberFormat.getNumberInstance(Locale.US);

        formatter.setMinimumFractionDigits(2);

        formatter.setMaximumFractionDigits(2);

        return formatter.format(value);
    }

    /**
     * Formats a percentage metric.
     *
     * @param value the percentage value
     * @return the formatted percentage
     */
    private String formatPercentage(double value) {

        return String.format(
                Locale.US, "%.1f%%", value);
    }

    /**
     * Formats a database status for display.
     *
     * @param status the database status
     * @return the formatted status
     */
    private String formatStatus(String status) {

        String text = status.replace('_', ' ')
                .toLowerCase(Locale.ROOT);

        return Character.toUpperCase(text.charAt(0))
                + text.substring(1);
    }

    /**
     * Returns the dashboard root.
     *
     * @return the dashboard interface
     */
    public Node getRoot() {

        return root;
    }
}