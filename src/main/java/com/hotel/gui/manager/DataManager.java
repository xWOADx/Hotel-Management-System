package com.hotel.gui.manager;

import com.hotel.app.ApplicationContext;
import com.hotel.gui.state.ApplicationData;
import com.hotel.gui.state.ApplicationDataSnapshot;
import com.hotel.gui.state.DataLoadingTask;

import javafx.application.Platform;
import javafx.beans.property.*;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;

import java.util.function.Consumer;

/**
 * Coordinates initial database loading and subsequent
 * application data refresh operations.
 */
public final class DataManager {

    private final ApplicationContext context;
    private final ApplicationData data;
    private final TaskManager taskManager;

    private final ReadOnlyBooleanWrapper loading =
            new ReadOnlyBooleanWrapper(false);

    private final ReadOnlyDoubleWrapper progress =
            new ReadOnlyDoubleWrapper(0);

    private final ReadOnlyStringWrapper message =
            new ReadOnlyStringWrapper("Ready");

    private Task<ApplicationDataSnapshot> currentTask;

    private boolean refreshPending;

    /**
     * Constructs the application data manager.
     *
     * @param context the application context
     * @param data the shared application data
     * @param taskManager the background task manager
     */
    public DataManager(
            ApplicationContext context,
            ApplicationData data,
            TaskManager taskManager) {

        this.context = context;
        this.data = data;
        this.taskManager = taskManager;
    }

    /**
     * Returns the shared application data.
     *
     * @return the application data
     */
    public ApplicationData getData() {

        return data;
    }

    /**
     * Returns whether data loading is in progress.
     *
     * @return true if loading is active
     */
    public boolean isLoading() {

        return loading.get();
    }

    /**
     * Returns the observable loading state.
     *
     * @return the read-only loading property
     */
    public ReadOnlyBooleanProperty loadingProperty() {

        return loading.getReadOnlyProperty();
    }

    /**
     * Returns the observable loading progress.
     *
     * @return the read-only progress property
     */
    public ReadOnlyDoubleProperty progressProperty() {

        return progress.getReadOnlyProperty();
    }

    /**
     * Returns the observable loading message.
     *
     * @return the read-only message property
     */
    public ReadOnlyStringProperty messageProperty() {

        return message.getReadOnlyProperty();
    }

    /**
     * Loads the initial application data.
     *
     * @param onSuccess the successful loading callback
     * @param onFailure the loading failure callback
     */
    public void loadInitialData(
            Runnable onSuccess,
            Consumer<Throwable> onFailure) {

        refresh(onSuccess, onFailure);
    }

    /**
     * Refreshes application data from the database.
     *
     * @param onSuccess the successful refresh callback
     * @param onFailure the refresh failure callback
     */
    public void refresh(
            Runnable onSuccess,
            Consumer<Throwable> onFailure) {

        requireFxThread();

        if (isLoading()) {

            refreshPending = true;

            return;
        }

        refreshPending = false;

        DataLoadingTask task =
                new DataLoadingTask(context);

        currentTask = task;

        loading.set(true);

        progress.bind(task.progressProperty());

        message.bind(task.messageProperty());

        task.stateProperty().addListener(
                (observable, oldState, newState) -> {

                    if (newState == Worker.State.CANCELLED
                            && currentTask == task) {

                        refreshPending = false;

                        finishLoading("Cancelled");
                    }
                });

        try {

            taskManager.execute(

                    task,

                    snapshot -> {

                        data.applySnapshot(snapshot);

                        finishLoading("Ready");

                        onSuccess.run();

                        runPendingRefresh(
                                onSuccess, onFailure);
                    },

                    error -> {

                        refreshPending = false;

                        finishLoading("Loading failed");

                        onFailure.accept(error);
                    }
            );

        } catch (RuntimeException e) {

            refreshPending = false;

            finishLoading("Loading failed");

            onFailure.accept(e);
        }
    }

    /**
     * Executes a refresh requested during an active load.
     *
     * @param onSuccess the successful refresh callback
     * @param onFailure the refresh failure callback
     */
    private void runPendingRefresh(
            Runnable onSuccess,
            Consumer<Throwable> onFailure) {

        if (refreshPending && !isLoading()) {

            refreshPending = false;

            refresh(onSuccess, onFailure);
        }
    }

    /**
     * Cancels the current loading operation.
     */
    public void cancel() {

        requireFxThread();

        refreshPending = false;

        if (currentTask != null) {

            currentTask.cancel(true);
        }
    }

    /**
     * Resets the loading state after task completion.
     *
     * @param finalMessage the final loading message
     */
    private void finishLoading(String finalMessage) {

        progress.unbind();

        message.unbind();

        progress.set(data.isLoaded() ? 1 : 0);

        message.set(finalMessage);

        currentTask = null;

        loading.set(false);
    }

    /**
     * Ensures that data management occurs on the FX thread.
     */
    private void requireFxThread() {

        if (!Platform.isFxApplicationThread()) {

            throw new IllegalStateException(
                    "Data management requires the JavaFX Application Thread.");
        }
    }
}