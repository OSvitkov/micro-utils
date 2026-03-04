/*
 * Copyright © 2026 OSV
 *
 * Licensed under the MIT License;
 */
package com.osv.utils;

import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Supplier;

public final class OptionalUtils {

    /**
     * Executes an action wrapped in a try-catch block.
     * If an exception occurs, it returns an Optional with a default value.
     * If the result is null, it returns Optional.empty().
     *
     * @param supplier   a method that may throw an exception
     * @param defaultVal the default value to return in case of an exception
     * @param <T>        the type of the result
     * @return Optional<T> with the result or the default value
     */
    public static <T> Optional<T> runSafely(Supplier<T> supplier, T defaultVal) {
        try {
            T ret = supplier.get();
            return Optional.ofNullable(ret); // Return [ Optional.empty() ] if [ result == null ];
        } catch (Exception ex) {
            return Optional.of(defaultVal);
        }
    }

    /**
     * Executes an action wrapped in a try-catch block and handles the result with a consumer.
     * If an exception occurs, it executes the error handler.
     *
     * @param supplier a method that may throw an exception
     * @param onOk     consumer to handle successful result
     * @param onError  consumer to handle exception
     * @param <T>      the type of the result
     */
    public static <T> void runSafely(Supplier<T> supplier,
                                     Consumer<T> onOk,
                                     Consumer<Exception> onError) {
        try {
            T ret = supplier.get();
            if (ret != null) {
                onOk.accept(ret);
            }
        } catch (Exception ex) {
            onError.accept(ex);
        }
    }
}