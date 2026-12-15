package com.factory.gui;

import com.factory.io.DataFileManager;
import com.factory.io.DataFileManager.DataFormat;
import com.factory.model.Truck;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Сервис фоновых операций чтения/записи данных.
 */
public class FileTaskService implements AutoCloseable {
    private final AtomicInteger threadCounter = new AtomicInteger(1);
    private final ExecutorService executor = Executors.newFixedThreadPool(4, runnable -> {
        Thread thread = new Thread(runnable, "file-io-" + threadCounter.getAndIncrement());
        thread.setDaemon(true);
        return thread;
    });
    private final DataFileManager manager = DataFileManager.getInstance();

    public CompletableFuture<Void> saveAsync(String fileName, DataFormat format, List<Truck> trucks) {
        List<Truck> snapshot = new ArrayList<>(trucks);
        return submit(() -> {
            manager.saveTrucks(snapshot, fileName, format);
            return null;
        });
    }

    public CompletableFuture<List<Truck>> loadAsync(String fileName, DataFormat format) {
        return submit(() -> manager.loadTrucks(fileName, format));
    }

    private <T> CompletableFuture<T> submit(Callable<T> task) {
        CompletableFuture<T> future = new CompletableFuture<>();
        executor.execute(() -> {
            try {
                future.complete(task.call());
            } catch (Throwable e) {
                future.completeExceptionally(e);
            }
        });
        return future;
    }

    @Override
    public void close() {
        executor.shutdownNow();
    }
}
