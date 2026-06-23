package com.importease.admin.util;

import javafx.concurrent.Task;
import java.util.concurrent.Callable;
import java.util.function.Consumer;

public final class FxTasks {
    private FxTasks() {}

    @FunctionalInterface
    public interface ThrowingRunnable {
        void run() throws Exception;
    }

    public static <T> void run(Callable<T> work, Consumer<T> onSuccess, Consumer<Throwable> onError) {
        Task<T> task = new Task<>() {
            @Override protected T call() throws Exception { return work.call(); }
        };
        task.setOnSucceeded(e -> onSuccess.accept(task.getValue()));
        task.setOnFailed(e -> onError.accept(task.getException()));
        Thread thread = new Thread(task, "importease-api-task");
        thread.setDaemon(true);
        thread.start();
    }

    public static void runVoid(ThrowingRunnable work, Runnable onSuccess, Consumer<Throwable> onError) {
        Task<Void> task = new Task<>() {
            @Override protected Void call() throws Exception { 
                work.run(); 
                return null; 
            }
        };
        task.setOnSucceeded(e -> onSuccess.run());
        task.setOnFailed(e -> onError.accept(task.getException()));
        Thread thread = new Thread(task, "importease-api-task");
        thread.setDaemon(true);
        thread.start();
    }
}
