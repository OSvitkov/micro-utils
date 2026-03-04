package com.osv.utils;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class OptionalUtilsTest {

    @Test
    public void testRunSafelyWithSuccessful() {
        Optional<String> result = OptionalUtils.runSafely(() -> "String of value!", "Default of value");
        assertTrue(result.isPresent());
        assertEquals("String of value!", result.get());
    }

    @Test
    public void testRunSafelyWithException() {
        Optional<String> result = OptionalUtils.runSafely(() -> {
            throw new RuntimeException("Test exception");
        }, "Default of value");

        assertTrue(result.isPresent());
        assertEquals("Default of value", result.get());
    }

    @Test
    public void testRunSafelyWithNullResult() {
        Optional<String> result = OptionalUtils.runSafely(() -> null, "Default of value");
        assertFalse(result.isPresent());
    }

    @Test
    public void testRunSafelyDefaultNull() {
        Optional<String> result = OptionalUtils.runSafely(() -> null, null);
        assertFalse(result.isPresent());
        assertEquals(Optional.empty(), result);
    }

    @Test
    public void testRunSafelyWithConsumer() {
        var builderOk = new StringBuilder();
        var builderError = new StringBuilder();
        Consumer<String> onOk = s -> builderOk.append("Ok: [").append(s).append("]");
        Consumer<Exception> onError = ex -> builderError.append("Error: [").append(ex.getMessage()).append("]");

        OptionalUtils.runSafely(() -> "Transformed", onOk, onError);
        assertEquals("Ok: [Transformed]", builderOk.toString());

        OptionalUtils.runSafely(() -> {
            throw new RuntimeException("Runtime Exception");
        }, onOk, onError);
        assertEquals("Error: [Runtime Exception]", builderError.toString());
    }
}