package com.factory.util;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Function;

/**
 * Небольшой пул потоков для параллельной обработки элементов данных.
 */
public final class ParallelExecutor {
    private static final AtomicInteger THREAD_COUNTER = new AtomicInteger(1);
    private static final int THREAD_COUNT = Math.max(2,
            Math.min(8, Runtime.getRuntime().availableProcessors()));
    private static final ExecutorService POOL = Executors.newFixedThreadPool(THREAD_COUNT, runnable -> {
        Thread thread = new Thread(runnable, "parallel-read-" + THREAD_COUNTER.getAndIncrement());
        thread.setDaemon(true);
        return thread;
    });

    private ParallelExecutor() {
    }

    public static <T, R> List<R> map(List<T> items, Function<T, R> mapper) {
        List<R> results = new ArrayList<>(items.size());
        if (items.isEmpty()) {
            return results;
        }
        if (items.size() == 1) {
            results.add(mapper.apply(items.get(0)));
            return results;
        }

        List<Future<R>> futures = new ArrayList<>(items.size());
        for (T item : items) {
            futures.add(POOL.submit(() -> mapper.apply(item)));
        }
        for (Future<R> future : futures) {
            try {
                results.add(future.get());
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Параллельная обработка прервана", e);
            } catch (ExecutionException e) {
                Throwable cause = e.getCause();
                if (cause instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }
                throw new IllegalStateException("Ошибка параллельной обработки", cause);
            }
        }
        return results;
    }
}
