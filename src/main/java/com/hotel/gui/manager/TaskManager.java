package com.hotel.gui.manager;

import javafx.application.Platform;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.concurrent.Task;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;

/**
 * Executes background operations without blocking
 * the JavaFX Application Thread.
 */
public final class TaskManager implements AutoCloseable {

    private final ExecutorService executor;

    private final Set<Task<?>> activeTasks =
            new HashSet<>();

    private final ReadOnlyBooleanWrapper busy =
            new ReadOnlyBooleanWrapper(false);

    private boolean closed;

    /**
     * Constructs the background task manager.
     */
    public TaskManager() {

        executor = Executors.newFixedThreadPool(
                4,
                Thread.ofPlatform()
                        .daemon(true)
                        .name("aurel-worker-", 1)
                        .factory()
        );
    }

    /**
     * Returns whether background operations are running.
     *
     * @return true if at least one task is active
     */
    public boolean isBusy() {

        return busy.get();
    }

    /**
     * Returns the observable busy property.
     *
     * @return the read-only busy property
     */
    public ReadOnlyBooleanProperty busyProperty() {

        return busy.getReadOnlyProperty();
    }

    /**
     * Executes a background operation.
     *
     * @param operation the background operation
     * @param onSuccess the successful completion callback
     * @param onFailure the failure callback
     * @param <T> the operation result type
     * @return the submitted task
     */
    public <T> Task<T> execute(
            Callable<T> operation,
            Consumer<T> onSuccess,
            Consumer<Throwable> onFailure) {

        Task<T> task = new Task<>() {

            @Override
            protected T call() throws Exception {

                return operation.call();
            }
        };

        return execute(task, onSuccess, onFailure);
    }

    /**
     * Executes an existing JavaFX task.
     *
     * @param task the task to execute
     * @param onSuccess the successful completion callback
     * @param onFailure the failure callback
     * @param <T> the task result type
     * @return the submitted task
     */
    public <T> Task<T> execute(
            Task<T> task,
            Consumer<T> onSuccess,
            Consumer<Throwable> onFailure) {

        requireFxThread();

        if (closed) {

            throw new IllegalStateException(
                    "Task manager has been closed.");
        }

        task.setOnSucceeded(event -> {

            finish(task);

            if (!closed) {

                onSuccess.accept(task.getValue());
            }
        });

        task.setOnFailed(event -> {

            finish(task);

            if (!closed) {

                onFailure.accept(task.getException());
            }
        });

        task.setOnCancelled(event -> finish(task));

        activeTasks.add(task);

        busy.set(true);

        try {

            executor.execute(task);

        } catch (RuntimeException e) {

            finish(task);

            throw e;
        }

        return task;
    }

    /**
     * Removes a completed task and updates the busy state.
     *
     * @param task the completed task
     */
    private void finish(Task<?> task) {

        activeTasks.remove(task);

        busy.set(!activeTasks.isEmpty());
    }

    /**
     * Cancels all active background operations.
     */
    public void cancelAll() {

        requireFxThread();

        for (Task<?> task : Set.copyOf(activeTasks)) {

            task.cancel(true);
        }
    }

    /**
     * Ensures that task management occurs on the
     * JavaFX Application Thread.
     */
    private void requireFxThread() {

        if (!Platform.isFxApplicationThread()) {

            throw new IllegalStateException(
                    "This operation requires the JavaFX Application Thread.");
        }
    }

    /**
     * Cancels active tasks and shuts down the executor.
     */
    @Override
    public void close() {

        requireFxThread();

        closed = true;

        cancelAll();

        executor.shutdownNow();
    }
}