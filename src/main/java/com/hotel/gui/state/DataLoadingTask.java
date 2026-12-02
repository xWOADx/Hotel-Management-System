package com.hotel.gui.state;

import com.hotel.app.ApplicationContext;
import com.hotel.database.ConnectionFactory;

import javafx.concurrent.Task;

import java.sql.Connection;
import java.sql.SQLException;

/**
 * Retrieves all application records and statistics
 * from the database in a background thread.
 */
public final class DataLoadingTask
        extends Task<ApplicationDataSnapshot> {

    private static final int TOTAL_STEPS = 15;

    private final ApplicationContext context;

    /**
     * Constructs the application data loading task.
     *
     * @param context the application context
     */
    public DataLoadingTask(ApplicationContext context) {

        this.context = context;
    }

    /**
     * Retrieves the complete application data snapshot.
     *
     * @return the retrieved snapshot
     * @throws Exception if loading fails
     */
    @Override
    protected ApplicationDataSnapshot call() throws Exception {

        report(0, "Connecting to database...");

        verifyConnection();

        report(1, "Loading hotels...");

        var hotels =
                context.getHotelService().findAll();

        report(2, "Loading hotel phone numbers...");

        var hotelPhones =
                context.getHotelService().getAllPhoneNumbers();

        report(3, "Loading room types...");

        var roomTypes =
                context.getRoomTypeService().findAll();

        report(4, "Loading rooms...");

        var rooms =
                context.getRoomService().findAll();

        report(5, "Loading guests...");

        var guests =
                context.getGuestService().findAll();

        report(6, "Loading reservations...");

        var reservations =
                context.getReservationService().findAll();

        report(7, "Loading room assignments...");

        var reservationRooms =
                context.getReservationService()
                        .getAllRoomAssignments();

        report(8, "Loading payments...");

        var payments =
                context.getPaymentService().findAll();

        report(9, "Loading employees...");

        var employees =
                context.getEmployeeService().findAll();

        var statisticsService =
                context.getStatisticsService();

        report(10, "Calculating dashboard statistics...");

        var dashboardStatistics =
                statisticsService.getDashboardStatistics(null);

        report(11, "Loading revenue statistics...");

        var monthlyRevenue =
                statisticsService.getMonthlyRevenue(null);

        report(12, "Loading reservation statistics...");

        var reservationStatusCounts =
                statisticsService.getReservationStatusCounts(null);

        report(13, "Loading room statistics...");

        var roomStatusCounts =
                statisticsService.getRoomStatusCounts(null);

        report(14, "Loading hotel performance...");

        var hotelStatistics =
                statisticsService.getHotelStatistics(null);

        ApplicationDataSnapshot snapshot =
                new ApplicationDataSnapshot(

                        hotels,
                        hotelPhones,
                        roomTypes,
                        rooms,
                        guests,
                        reservations,
                        reservationRooms,
                        payments,
                        employees,

                        dashboardStatistics,
                        monthlyRevenue,
                        reservationStatusCounts,
                        roomStatusCounts,
                        hotelStatistics
                );

        report(15, "Ready");

        return snapshot;
    }

    /**
     * Verifies connectivity to the database server.
     *
     * @throws SQLException if the connection is invalid
     */
    private void verifyConnection() throws SQLException {

        try (Connection connection =
                     ConnectionFactory.getConnection()) {

            if (!connection.isValid(5)) {

                throw new SQLException(
                        "The database connection is not valid.");
            }
        }
    }

    /**
     * Updates loading progress and checks cancellation.
     *
     * @param step the completed step count
     * @param message the current loading message
     * @throws InterruptedException if loading was cancelled
     */
    private void report(
            int step,
            String message) throws InterruptedException {

        if (isCancelled()
                || Thread.currentThread().isInterrupted()) {

            throw new InterruptedException(
                    "Data loading was cancelled.");
        }

        updateMessage(message);

        updateProgress(step, TOTAL_STEPS);
    }
}