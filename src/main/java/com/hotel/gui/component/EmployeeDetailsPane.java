package com.hotel.gui.component;

import com.hotel.gui.GuiContext;
import com.hotel.model.Employee;
import com.hotel.model.Hotel;

import javafx.concurrent.Task;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/**
 * Displays employee information and hotel relationships.
 */
public final class EmployeeDetailsPane extends VBox {

    private final GuiContext context;

    private Task<HotelDetails> hotelTask;

    private final Label initials = new Label();

    private final Label name = new Label();

    private final Label jobTitle = new Label();

    private final Label employeeId = new Label();

    private final Label assignedHotel = new Label();

    private final Label phoneNumber = new Label();

    private final Label idNumber = new Label();

    private final Label email = new Label();

    private final Label hotelInformation = new Label();

    private final TabPane tabs = new TabPane();

    /**
     * Constructs the employee details component.
     *
     * @param context the graphical application context
     */
    public EmployeeDetailsPane(GuiContext context) {

        this.context = context;

        setSpacing(18);

        getStyleClass().add("card");

        build();

        setEmployee(null);
    }

    /**
     * Builds the employee details interface.
     */
    private void build() {

        initials.getStyleClass().add(
                "employee-avatar-text");

        StackPane avatar = new StackPane(initials);

        avatar.getStyleClass().add("employee-avatar");

        avatar.setMinSize(64, 64);

        avatar.setPrefSize(64, 64);

        avatar.setMaxSize(64, 64);

        name.getStyleClass().add("section-title");

        jobTitle.getStyleClass().add("subtitle");

        VBox heading = new VBox(6, name, jobTitle);

        HBox profile = new HBox(16, avatar, heading);

        profile.setAlignment(Pos.CENTER_LEFT);

        tabs.setTabClosingPolicy(
                TabPane.TabClosingPolicy.UNAVAILABLE);

        tabs.getTabs().addAll(

                new Tab(
                        "Employee information",
                        createInformationPane()),

                new Tab(
                        "Assigned hotel",
                        createHotelPane())
        );

        tabs.setPrefHeight(280);

        getChildren().addAll(profile, tabs);
    }

    /**
     * Creates the employee information pane.
     *
     * @return the employee information container
     */
    private GridPane createInformationPane() {

        GridPane grid = new GridPane();

        grid.getStyleClass().add("relationship-pane");

        grid.setHgap(24);

        grid.setVgap(18);

        ColumnConstraints first =
                new ColumnConstraints();

        first.setPercentWidth(50);

        ColumnConstraints second =
                new ColumnConstraints();

        second.setPercentWidth(50);

        grid.getColumnConstraints().addAll(
                first, second);

        grid.add(
                information("Employee ID", employeeId),
                0, 0);

        grid.add(
                information("Assigned hotel", assignedHotel),
                1, 0);

        grid.add(
                information("Phone number", phoneNumber),
                0, 1);

        grid.add(
                information("Identity number", idNumber),
                1, 1);

        grid.add(
                information("Email address", email),
                0, 2, 2, 1);

        return grid;
    }

    /**
     * Creates a labeled information field.
     *
     * @param title the field title
     * @param value the displayed value
     * @return the information field
     */
    private VBox information(
            String title,
            Label value) {

        Label label = new Label(title);

        label.getStyleClass().add("muted-text");

        value.getStyleClass().add(
                "employee-detail-value");

        value.setWrapText(true);

        return new VBox(7, label, value);
    }

    /**
     * Creates the associated hotel pane.
     *
     * @return the hotel information container
     */
    private VBox createHotelPane() {

        Label title = new Label("Associated hotel");

        title.getStyleClass().add("section-title");

        hotelInformation.setWrapText(true);

        hotelInformation.getStyleClass().add(
                "employee-hotel-information");

        VBox pane = new VBox(
                14, title, hotelInformation);

        pane.getStyleClass().add("relationship-pane");

        return pane;
    }

    /**
     * Displays an employee and retrieves the associated hotel.
     *
     * @param employee the selected employee
     */
    public void setEmployee(Employee employee) {

        if (hotelTask != null) {

            hotelTask.cancel();

            hotelTask = null;
        }

        clear();

        if (employee == null) {

            return;
        }

        tabs.setDisable(false);

        initials.setText(

                getInitial(employee.firstName())

                        + getInitial(employee.lastName())
        );

        name.setText(

                employee.firstName()

                        + " "

                        + employee.lastName()
        );

        jobTitle.setText(employee.jobTitle());

        employeeId.setText(

                "EMP-" + employee.employeeId());

        phoneNumber.setText(employee.phoneNumber());

        idNumber.setText(employee.idNumber());

        email.setText(

                employee.email() == null

                        ? "Not provided"

                        : employee.email()
        );

        assignedHotel.setText("Loading...");

        hotelInformation.setText(
                "Loading associated hotel...");

        loadHotel(employee);
    }

    /**
     * Retrieves the associated hotel and employee count
     * from the database.
     *
     * @param employee the selected employee
     */
    private void loadHotel(Employee employee) {

        hotelTask = context.getTaskManager().execute(

                () -> {

                    Hotel hotel = context.getApplicationContext()
                            .getEmployeeService()
                            .getHotel(employee.employeeId())
                            .orElse(null);

                    long employees = hotel == null

                            ? 0

                            : context.getApplicationContext()
                            .getHotelService()
                            .getEmployees(hotel.hotelId())
                            .size();

                    return new HotelDetails(hotel, employees);
                },

                details -> {

                    hotelTask = null;

                    displayHotel(
                            employee.hotelId(),
                            details.hotel(),
                            details.employees());
                },

                error -> {

                    hotelTask = null;

                    assignedHotel.setText(
                            "#" + employee.hotelId());

                    hotelInformation.setText(
                            "Failed to load associated hotel.");

                    String message = error.getMessage();

                    context.getNotificationManager().error(

                            message == null || message.isBlank()

                                    ? "Failed to load employee hotel."

                                    : message
                    );
                }
        );
    }

    /**
     * Holds the associated hotel and its employee count.
     */
    private record HotelDetails(

            Hotel hotel,

            long employees
    ) {
    }

    /**
     * Returns the initial character of a name.
     *
     * @param value the name
     * @return the uppercase initial
     */
    private String getInitial(String value) {

        if (value == null || value.isBlank()) {
            return "";
        }

        return value.substring(0, 1).toUpperCase();
    }

    /**
     * Displays the associated hotel information.
     *
     * @param hotelId the hotel identifier
     * @param hotel the associated hotel
     * @param employees the number of assigned employees
     */
    private void displayHotel(
            int hotelId,
            Hotel hotel,
            long employees) {

        if (hotel == null) {

            assignedHotel.setText("#" + hotelId);

            hotelInformation.setText(
                    "Associated hotel unavailable.");

            return;
        }

        assignedHotel.setText(hotel.name());

        hotelInformation.setText(

                "Hotel ID: " + hotel.hotelId()

                        + "\nHotel name: " + hotel.name()

                        + "\nCountry: " + hotel.country()

                        + "\nRegion: " + hotel.region()

                        + "\nCity: " + hotel.city()

                        + "\nStreet: " + hotel.street()

                        + "\nStar rating: "

                        + (hotel.starRating() == null

                        ? "Not rated"

                        : hotel.starRating())

                        + "\nAssigned employees: " + employees
        );
    }

    /**
     * Clears the displayed employee information.
     */
    private void clear() {

        initials.setText("—");

        name.setText("No employee selected");

        jobTitle.setText(
                "Select an employee to inspect their details.");

        employeeId.setText("—");

        assignedHotel.setText("—");

        phoneNumber.setText("—");

        idNumber.setText("—");

        email.setText("—");

        hotelInformation.setText("");

        tabs.setDisable(true);
    }
}