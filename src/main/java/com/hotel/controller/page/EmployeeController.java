package com.hotel.controller.page;

import com.hotel.gui.GuiContext;
import com.hotel.gui.component.EmployeeDetailsPane;
import com.hotel.gui.dialog.EmployeeForm;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.util.EntityPageSupport;
import com.hotel.model.Employee;
import com.hotel.model.Hotel;
import com.hotel.service.EmployeeService;

import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Controls employee management and hotel assignments.
 */
public final class EmployeeController {

    private final GuiContext context;

    private final ApplicationData data;

    private final EmployeeService service;

    private final ScrollPane root =
            new ScrollPane();

    private final VBox content =
            new VBox(20);

    private final TableView<Employee> table =
            EntityPageSupport.table();

    private final ComboBox<Hotel> hotelFilter =
            new ComboBox<>();

    private final TextField nameSearch =
            EntityPageSupport.field("");

    private final TextField identitySearch =
            EntityPageSupport.field("");

    private final Label recordCount =
            new Label();

    private final Label employeeCount =
            new Label();

    private final Label staffedHotelCount =
            new Label();

    private final Label jobTitleCount =
            new Label();

    private final EmployeeDetailsPane details;

    private long searchVersion;

    /**
     * Constructs the employee management controller.
     *
     * @param context the graphical application context
     */
    public EmployeeController(GuiContext context) {

        this.context = context;

        data = context.getApplicationData();

        service = context.getApplicationContext()
                .getEmployeeService();

        details = new EmployeeDetailsPane(context);

        build();

        updateHotelFilter();

        updateSummary();

        displayEmployees(data.getEmployees());

        data.revisionProperty().addListener(

                (observable, oldValue, newValue) -> {

                    updateHotelFilter();

                    updateSummary();

                    searchEmployees();
                }
        );
    }

    /**
     * Builds the employee management page.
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

                tableCard,

                details
        );
    }

    /**
     * Creates the page heading and CRUD controls.
     *
     * @return the page heading
     */
    private HBox createHeader() {

        Label title = new Label("Employees");

        title.getStyleClass().add("page-title");

        Label subtitle = new Label(

                "Manage personnel and hotel assignments.");

        subtitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(5, title, subtitle);

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        Button add = EntityPageSupport.button(

                "+ New employee",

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

        add.setOnAction(event -> createEmployee());

        edit.setOnAction(event -> editEmployee());

        delete.setOnAction(event -> deleteEmployee());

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
     * Creates the employee summary cards.
     *
     * @return the summary container
     */
    private HBox createSummary() {

        return new HBox(

                12,

                summaryCard(

                        "Total employees",

                        employeeCount
                ),

                summaryCard(

                        "Hotels staffed",

                        staffedHotelCount
                ),

                summaryCard(

                        "Distinct job titles",

                        jobTitleCount
                )
        );
    }

    /**
     * Creates an employee summary card.
     *
     * @param title the metric title
     * @param value the metric value
     * @return the summary card
     */
    private VBox summaryCard(
            String title,
            Label value) {

        Label label = new Label(title);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().addAll(

                "stat-value",

                "employee-stat-value"
        );

        VBox card = new VBox(10, label, value);

        card.getStyleClass().add("card");

        card.setMaxWidth(Double.MAX_VALUE);

        card.setPrefWidth(0);

        HBox.setHgrow(card, Priority.ALWAYS);

        return card;
    }

    /**
     * Updates employee statistics using loaded records.
     */
    private void updateSummary() {

        employeeCount.setText(

                String.valueOf(data.getEmployees().size())
        );

        staffedHotelCount.setText(

                String.valueOf(

                        data.getEmployees().stream()

                                .map(Employee::hotelId)

                                .distinct()

                                .count()
                )
        );

        jobTitleCount.setText(

                String.valueOf(

                        data.getEmployees().stream()

                                .map(Employee::jobTitle)

                                .map(String::trim)

                                .map(value -> value.toLowerCase(
                                        java.util.Locale.ROOT))

                                .distinct()

                                .count()
                )
        );
    }

    /**
     * Creates the employee search controls.
     *
     * @return the search toolbar
     */
    private FlowPane createSearchBar() {

        hotelFilter.setPromptText("All hotels");

        hotelFilter.setPrefWidth(210);

        hotelFilter.setConverter(new StringConverter<>() {

            /**
             * Formats a hotel filter value.
             */
            @Override
            public String toString(Hotel value) {

                return value == null

                        ? "All hotels"

                        : value.name();
            }

            /**
             * Converts editable text into a hotel.
             */
            @Override
            public Hotel fromString(String text) {
                return null;
            }
        });

        nameSearch.setPromptText("Employee name");

        nameSearch.setPrefWidth(200);

        identitySearch.setPromptText("Identity number");

        identitySearch.setPrefWidth(180);

        Button search = EntityPageSupport.button(

                "Search",

                "primary-button"
        );

        Button reset = EntityPageSupport.button(

                "Reset",

                "secondary-button"
        );

        search.setOnAction(event -> searchEmployees());

        reset.setOnAction(event -> resetSearch());

        nameSearch.setOnAction(
                event -> searchEmployees());

        identitySearch.setOnAction(
                event -> searchEmployees());

        recordCount.getStyleClass().add("muted-text");

        FlowPane filters = new FlowPane(

                10,

                10,

                hotelFilter,

                nameSearch,

                identitySearch,

                search,

                reset
        );

        filters.setAlignment(Pos.CENTER_LEFT);

        return filters;
    }

    /**
     * Configures the employee records table.
     */
    private void configureTable() {

        table.setPrefHeight(370);

        table.getColumns().add(

                EntityPageSupport.column(

                        "ID",

                        Employee::employeeId
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Employee name",

                        value -> value.firstName()

                                + " "

                                + value.lastName()
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Job title",

                        Employee::jobTitle
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Hotel",

                        value -> resolveHotelName(
                                value.hotelId())
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Phone",

                        Employee::phoneNumber
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Identity number",

                        Employee::idNumber
                ));

        table.getColumns().add(

                EntityPageSupport.column(

                        "Email",

                        value -> value.email() == null

                                ? "—"

                                : value.email()
                ));

        table.getSelectionModel()

                .selectedItemProperty().addListener(

                        (observable, oldValue, newValue) ->

                                details.setEmployee(newValue)
                );

        table.setRowFactory(view -> {

            TableRow<Employee> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2

                        && !row.isEmpty()

                        && !context.getTaskManager().isBusy()) {

                    table.getSelectionModel()
                            .select(row.getItem());

                    editEmployee();
                }
            });

            return row;
        });
    }

    /**
     * Resolves a hotel identifier to its name.
     *
     * @param hotelId the hotel identifier
     * @return the hotel name
     */
    private String resolveHotelName(int hotelId) {

        return data.getHotels().stream()

                .filter(hotel ->
                        hotel.hotelId() == hotelId)

                .map(Hotel::name)

                .findFirst()

                .orElse("#" + hotelId);
    }

    /**
     * Refreshes the hotel filter options.
     */
    private void updateHotelFilter() {

        Hotel previous = hotelFilter.getValue();

        hotelFilter.getItems().setAll(
                data.getHotels());

        hotelFilter.setValue(

                previous == null

                        ? null

                        : data.getHotels().stream()

                        .filter(value ->

                                value.hotelId()

                                        == previous.hotelId())

                        .findFirst()

                        .orElse(null)
        );
    }

    /**
     * Displays the supplied employee records.
     *
     * @param employees the employee records
     */
    private void displayEmployees(
            List<Employee> employees) {

        Employee previous = table.getSelectionModel()
                .getSelectedItem();

        int selectedId = previous == null

                ? -1

                : previous.employeeId();

        table.getItems().setAll(employees);

        table.getSelectionModel().clearSelection();

        employees.stream()

                .filter(employee ->
                        employee.employeeId() == selectedId)

                .findFirst()

                .ifPresent(employee ->

                        table.getSelectionModel()
                                .select(employee)
                );

        details.setEmployee(

                table.getSelectionModel()
                        .getSelectedItem()
        );

        table.refresh();

        recordCount.setText(

                employees.size() + " employee(s)");
    }

    /**
     * Searches employees using the selected filters.
     */
    private void searchEmployees() {

        long version = ++searchVersion;

        Integer hotelId = hotelFilter.getValue() == null

                ? null

                : hotelFilter.getValue().hotelId();

        String name = nameSearch.getText().trim();

        String identity = identitySearch.getText().trim();

        if (hotelId == null

                && name.isEmpty()

                && identity.isEmpty()) {

            displayEmployees(data.getEmployees());

            return;
        }

        context.getTaskManager().execute(

                () -> service.search(

                        hotelId,

                        name,

                        identity
                ),

                employees -> {

                    if (version == searchVersion) {

                        displayEmployees(employees);
                    }
                },

                error -> {

                    if (version == searchVersion) {

                        context.getNotificationManager().error(

                                "Unable to search employees.");
                    }
                }
        );
    }

    /**
     * Clears all employee search filters.
     */
    private void resetSearch() {

        hotelFilter.setValue(null);

        nameSearch.clear();

        identitySearch.clear();

        searchEmployees();
    }

    /**
     * Displays the employee creation form.
     */
    private void createEmployee() {

        if (data.getHotels().isEmpty()) {

            context.getNotificationManager().warning(

                    "Create a hotel before registering employees.");

            return;
        }

        EmployeeForm form = new EmployeeForm(

                context, null);

        context.getDialogManager().showForm(

                "Register employee",

                form,

                620,

                form::collect

        ).ifPresent(employee ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.create(employee),

                        "Employee registered successfully."
                ));
    }

    /**
     * Displays the selected employee editing form.
     */
    private void editEmployee() {

        Employee selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            return;
        }

        EmployeeForm form = new EmployeeForm(

                context, selected);

        context.getDialogManager().showForm(

                "Edit employee",

                form,

                620,

                form::collect

        ).ifPresent(employee ->

                EntityPageSupport.mutate(

                        context,

                        () -> service.update(employee),

                        "Employee updated successfully."
                ));
    }

    /**
     * Deletes the selected employee after confirmation.
     */
    private void deleteEmployee() {

        Employee selected = table.getSelectionModel()
                .getSelectedItem();

        if (selected == null) {
            return;
        }

        boolean confirmed =
                context.getDialogManager().confirmDelete(

                        "Delete employee?",

                        "Permanently delete "

                                + selected.firstName()

                                + " "

                                + selected.lastName()

                                + " from the employee records?"
                );

        if (confirmed) {

            EntityPageSupport.mutate(

                    context,

                    () -> service.delete(selected.employeeId()),

                    "Employee deleted successfully."
            );
        }
    }

    /**
     * Returns the employee management page.
     *
     * @return the page root
     */
    public Node getRoot() {

        return root;
    }
}