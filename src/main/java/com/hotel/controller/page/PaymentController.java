package com.hotel.controller.page;

import com.hotel.gui.GuiContext;
import com.hotel.gui.component.PaymentDetailsPane;
import com.hotel.gui.dialog.PaymentForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.*;
import com.hotel.service.PaymentService;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.List;

/**
 * Controls payment management and revenue summaries.
 */
public final class PaymentController {

    private final GuiContext context;

    private final ApplicationData data;

    private final PaymentService service;

    private final ScrollPane root = new ScrollPane();

    private final VBox content = new VBox(20);

    private final TableView<Payment> table =
            EntityPageSupport.table();

    private final TextField reservationSearch =
            EntityPageSupport.field("");

    private final ComboBox<PaymentMethod> methodFilter =
            new ComboBox<>();

    private final Label recordCount = new Label();

    private final Label totalRevenue = new Label();

    private final Label totalPayments = new Label();

    private final Label cashRevenue = new Label();

    private final Label cardRevenue = new Label();

    private final Label transferRevenue = new Label();

    private final ProgressBar cashProgress =
            new ProgressBar(0);

    private final ProgressBar cardProgress =
            new ProgressBar(0);

    private final ProgressBar transferProgress =
            new ProgressBar(0);

    private final PaymentDetailsPane details;

    private long searchVersion;

    /**
     * Constructs the payment management controller.
     *
     * @param context the graphical application context
     */
    public PaymentController(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        service = context.getApplicationContext()
                .getPaymentService();

        details = new PaymentDetailsPane(context);

        build();

        updateSummary();

        displayPayments(data.getPayments());

        data.revisionProperty().addListener(

                (observable, oldValue, newValue) -> {

                    updateSummary();

                    searchPayments();
                }
        );
    }

    /**
     * Builds the payment management page.
     */
    private void build() {

        root.setContent(content);

        root.setFitToWidth(true);

        root.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        root.getStyleClass().add("entity-scroll");

        content.getStyleClass().add("page-container");

        configureTable();

        VBox tableCard = new VBox(

                14,

                createSearchBar(),

                table,

                recordCount
        );

        tableCard.getStyleClass().add("card");

        content.getChildren().addAll(

                createHeader(),

                createSummary(),

                createRevenueDistribution(),

                tableCard,

                details
        );
    }

    /**
     * Creates the page heading and CRUD actions.
     *
     * @return the page heading
     */
    private HBox createHeader() {

        Label title = new Label("Payments");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(

                "Manage transactions and recorded revenue.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = EntityPageSupport.button(

                "+ Record payment",

                "primary-button"
        );

        Button edit = EntityPageSupport.button(

                "Edit",

                "secondary-button"
        );

        Button delete = EntityPageSupport.button(

                "Delete",

                "danger-button"
        );

        add.setOnAction(event -> createPayment());

        edit.setOnAction(event -> editPayment());

        delete.setOnAction(event -> deletePayment());

        add.disableProperty().bind(

                context.getTaskManager().busyProperty()
        );

        edit.disableProperty().bind(

                table.getSelectionModel()
                        .selectedItemProperty().isNull()

                        .or(context.getTaskManager().busyProperty())
        );

        delete.disableProperty().bind(

                table.getSelectionModel()
                        .selectedItemProperty().isNull()

                        .or(context.getTaskManager().busyProperty())
        );

        context.getAnimationManager()
                .installButtonFeedback(add);

        context.getAnimationManager()
                .installButtonFeedback(edit);

        context.getAnimationManager()
                .installButtonFeedback(delete);

        HBox header = new HBox(

                10,

                heading,

                spacer,

                edit,

                delete,

                add
        );

        header.setAlignment(Pos.CENTER_LEFT);

        return header;
    }

    /**
     * Creates the financial summary cards.
     *
     * @return the financial summary container
     */
    private HBox createSummary() {

        return new HBox(

                14,

                summaryCard(

                        "Total recorded revenue",

                        totalRevenue,

                        "payment-revenue-value"
                ),

                summaryCard(

                        "Total recorded payments",

                        totalPayments,

                        "payment-count-value"
                )
        );
    }

    /**
     * Creates a financial summary card.
     *
     * @param name the metric name
     * @param value the metric value
     * @param style the CSS style class
     * @return the summary card
     */
    private VBox summaryCard(
            String name,
            Label value,
            String style) {

        Label label = new Label(name);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().addAll(

                "stat-value",

                style
        );

        VBox box = new VBox(10, label, value);

        box.getStyleClass().add("card");

        box.setMaxWidth(Double.MAX_VALUE);

        box.setPrefWidth(0);

        HBox.setHgrow(box, Priority.ALWAYS);

        return box;
    }

    /**
     * Creates the payment method revenue distribution.
     *
     * @return the revenue distribution card
     */
    private VBox createRevenueDistribution() {

        Label title = new Label(
                "Revenue by payment method");

        title.getStyleClass().add("section-title");

        VBox card = new VBox(

                16,

                title,

                distributionRow(

                        "Cash",

                        cashRevenue,

                        cashProgress,

                        "payment-cash-progress"
                ),

                distributionRow(

                        "Card",

                        cardRevenue,

                        cardProgress,

                        "payment-card-progress"
                ),

                distributionRow(

                        "Bank transfer",

                        transferRevenue,

                        transferProgress,

                        "payment-transfer-progress"
                )
        );

        card.getStyleClass().add("card");

        return card;
    }

    /**
     * Creates a payment method distribution row.
     *
     * @param name the payment method name
     * @param value the revenue label
     * @param progress the revenue progress bar
     * @param style the progress bar style
     * @return the distribution row
     */
    private VBox distributionRow(
            String name,
            Label value,
            ProgressBar progress,
            String style) {

        Label label = new Label(name);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox heading = new HBox(

                10, label, spacer, value);

        heading.setAlignment(Pos.CENTER_LEFT);

        progress.setMaxWidth(Double.MAX_VALUE);

        progress.getStyleClass().addAll(

                "payment-progress",

                style
        );

        return new VBox(8, heading, progress);
    }

    /**
     * Updates all global payment statistics.
     */
    private void updateSummary() {

        BigDecimal cash = sumRevenue(PaymentMethod.CASH);

        BigDecimal card = sumRevenue(PaymentMethod.CARD);

        BigDecimal transfer =
                sumRevenue(PaymentMethod.BANK_TRANSFER);

        BigDecimal total = cash.add(card).add(transfer);

        totalRevenue.setText(total.toPlainString());

        totalPayments.setText(

                String.valueOf(data.getPayments().size()));

        updateDistribution(

                cash, total, cashRevenue, cashProgress);

        updateDistribution(

                card, total, cardRevenue, cardProgress);

        updateDistribution(

                transfer, total,
                transferRevenue, transferProgress);
    }

    /**
     * Calculates revenue for a payment method.
     *
     * @param method the payment method
     * @return the recorded revenue
     */
    private BigDecimal sumRevenue(PaymentMethod method) {

        return data.getPayments().stream()

                .filter(payment ->
                        payment.paymentMethod() == method)

                .map(Payment::amount)

                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Updates a revenue distribution indicator.
     *
     * @param amount the payment method revenue
     * @param total the total recorded revenue
     * @param label the revenue label
     * @param progress the distribution progress bar
     */
    private void updateDistribution(
            BigDecimal amount,
            BigDecimal total,
            Label label,
            ProgressBar progress) {

        label.setText(amount.toPlainString());

        progress.setProgress(

                total.signum() == 0

                        ? 0

                        : amount.divide(

                        total,

                        MathContext.DECIMAL64

                ).doubleValue()
        );
    }

    /**
     * Creates the payment search controls.
     *
     * @return the search toolbar
     */
    private HBox createSearchBar() {

        reservationSearch.setPromptText(
                "Reservation ID");

        HBox.setHgrow(
                reservationSearch, Priority.ALWAYS);

        methodFilter.getItems().setAll(
                PaymentMethod.values());

        methodFilter.setPromptText(
                "All payment methods");

        methodFilter.setPrefWidth(210);

        methodFilter.setConverter(new StringConverter<>() {

            /**
             * Formats a payment method filter.
             */
            @Override
            public String toString(PaymentMethod value) {

                return value == null

                        ? "All payment methods"

                        : value.name().replace('_', ' ');
            }

            /**
             * Converts editable text into a payment method.
             */
            @Override
            public PaymentMethod fromString(String text) {
                return null;
            }
        });

        Button search = EntityPageSupport.button(

                "Search", "primary-button");

        Button reset = EntityPageSupport.button(

                "Reset", "secondary-button");

        search.setOnAction(event -> searchPayments());

        reset.setOnAction(event -> resetSearch());

        reservationSearch.setOnAction(
                event -> searchPayments());

        methodFilter.setOnAction(
                event -> searchPayments());

        recordCount.getStyleClass().add("muted-text");

        HBox toolbar = new HBox(

                10,

                reservationSearch,

                methodFilter,

                search,

                reset
        );

        toolbar.setAlignment(Pos.CENTER_LEFT);

        return toolbar;
    }

    /**
     * Configures the payment records table.
     */
    private void configureTable() {

        table.setPrefHeight(350);

        table.getColumns().add(

                EntityPageSupport.column(

                        "Payment ID",

                        Payment::paymentId
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Reservation ID",

                        Payment::reservationId
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Guest",

                        payment -> resolveGuestName(
                                payment.reservationId())
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Amount",

                        Payment::amount
                ));

        table.getColumns().add(
                createMethodColumn());

        table.getColumns().add(

                EntityPageSupport.column(

                        "Payment date",

                        Payment::paymentDate
                ));

        table.getSelectionModel()

                .selectedItemProperty().addListener(

                        (observable, oldValue, newValue) ->

                                details.setPayment(newValue)
                );

        table.setRowFactory(view -> {

            TableRow<Payment> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2

                        && !row.isEmpty()

                        && !context.getTaskManager().isBusy()) {

                    table.getSelectionModel()
                            .select(row.getItem());

                    editPayment();
                }
            });

            return row;
        });
    }

    /**
     * Creates the styled payment method column.
     *
     * @return the payment method column
     */
    private TableColumn<Payment, PaymentMethod>
    createMethodColumn() {

        TableColumn<Payment, PaymentMethod> column =

                EntityPageSupport.column(

                        "Payment method",

                        Payment::paymentMethod
                );

        column.setCellFactory(view -> new TableCell<>() {

            private final Label badge = new Label();

            /**
             * Updates the displayed payment method.
             */
            @Override
            protected void updateItem(
                    PaymentMethod value,
                    boolean empty) {

                super.updateItem(value, empty);

                setText(null);

                if (empty || value == null) {

                    setGraphic(null);

                    return;
                }

                badge.setText(

                        value.name().replace('_', ' '));

                badge.getStyleClass().setAll(

                        "label",

                        "status-badge",

                        switch (value) {

                            case CASH -> "status-success";

                            case CARD -> "status-info";

                            case BANK_TRANSFER ->
                                    "payment-transfer-badge";
                        }
                );

                setGraphic(badge);
            }
        });

        column.setMinWidth(130);

        return column;
    }

    /**
     * Resolves the guest associated with a reservation.
     *
     * @param reservationId the reservation identifier
     * @return the associated guest name
     */
    private String resolveGuestName(int reservationId) {

        return data.getReservations().stream()

                .filter(reservation ->
                        reservation.reservationId()
                                == reservationId)

                .findFirst()

                .flatMap(reservation ->

                        data.getGuests().stream()

                                .filter(guest ->
                                        guest.guestId()
                                                == reservation.guestId())

                                .findFirst())

                .map(guest ->

                        guest.firstName()
                                + " "
                                + guest.lastName())

                .orElse("—");
    }

    /**
     * Displays the supplied payment records.
     *
     * @param payments the payment records
     */
    private void displayPayments(List<Payment> payments) {

        Payment previous = table.getSelectionModel()
                .getSelectedItem();

        int selectedId = previous == null

                ? -1

                : previous.paymentId();

        table.getItems().setAll(payments);

        table.getSelectionModel().clearSelection();

        payments.stream()

                .filter(payment ->
                        payment.paymentId() == selectedId)

                .findFirst()

                .ifPresent(payment ->

                        table.getSelectionModel()
                                .select(payment));

        details.setPayment(

                table.getSelectionModel()
                        .getSelectedItem());

        table.refresh();

        recordCount.setText(

                payments.size() + " payment(s)");
    }

    /**
     * Applies the selected payment method filter.
     *
     * @param payments the payment records
     * @param method the selected payment method
     * @return the filtered payment records
     */
    private List<Payment> filterByMethod(
            List<Payment> payments,
            PaymentMethod method) {

        if (method == null) {

            return payments;
        }

        return payments.stream()

                .filter(payment ->
                        payment.paymentMethod() == method)

                .toList();
    }

    /**
     * Searches payments using the selected filters.
     */
    private void searchPayments() {

        long version = ++searchVersion;

        String search = reservationSearch.getText().trim();

        PaymentMethod method = methodFilter.getValue();

        if (search.isEmpty()) {

            displayPayments(

                    filterByMethod(data.getPayments(), method));

            return;
        }

        int reservationId;

        try {

            reservationId = Integer.parseInt(search);

            if (reservationId <= 0) {

                throw new NumberFormatException();
            }

        } catch (NumberFormatException e) {

            context.getNotificationManager().warning(

                    "Reservation ID must be a positive integer.");

            return;
        }

        context.getTaskManager().execute(

                () -> service.findByReservationId(reservationId),

                payment -> {

                    if (version == searchVersion) {

                        displayPayments(

                                filterByMethod(

                                        payment.stream().toList(),

                                        method
                                ));
                    }
                },

                error -> {

                    if (version == searchVersion) {

                        context.getNotificationManager().error(

                                "Unable to retrieve payment records.");
                    }
                }
        );
    }

    /**
     * Clears all payment search filters.
     */
    private void resetSearch() {

        reservationSearch.clear();

        methodFilter.setValue(null);

        ++searchVersion;

        displayPayments(data.getPayments());
    }

    /**
     * Displays the payment creation form.
     */
    private void createPayment() {

        boolean eligibleReservation =

                data.getReservations().stream()

                        .anyMatch(reservation ->

                                data.getPayments().stream()

                                        .noneMatch(payment ->

                                                payment.reservationId()
                                                        == reservation.reservationId()));

        if (!eligibleReservation) {

            context.getNotificationManager().warning(

                    "There are no reservations without a payment.");

            return;
        }

        PaymentForm form = new PaymentForm(

                context, null);

        context.getDialogManager().showForm(

                "Record payment",

                form,

                600,

                form::collect

        ).ifPresent(payment ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.create(payment),

                        "Payment recorded successfully."
                ));
    }

    /**
     * Displays the selected payment editing form.
     */
    private void editPayment() {

        Payment selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        PaymentForm form = new PaymentForm(

                context, selected);

        context.getDialogManager().showForm(

                "Edit payment",

                form,

                600,

                form::collect

        ).ifPresent(payment ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.update(payment),

                        "Payment updated successfully."
                ));
    }

    /**
     * Deletes the selected payment after confirmation.
     */
    private void deletePayment() {

        Payment selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {

            return;
        }

        boolean confirmed =

                context.getDialogManager().confirmDelete(

                        "Delete payment?",

                        "Permanently delete payment #"

                                + selected.paymentId()

                                + "? The associated reservation "
                                + "will not be deleted."
                );

        if (confirmed) {

            EntityPageSupport.mutate(

                    context,

                    () -> service.delete(selected.paymentId()),

                    "Payment deleted successfully."
            );
        }
    }

    /**
     * Returns the payment management page.
     *
     * @return the page root
     */
    public Node getRoot() {

        return root;
    }
}