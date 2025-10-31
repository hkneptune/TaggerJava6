/*
 * TaggerJava6 - Audio File Metadata Editor
 * 
 * Copyright 2025 TaggerJava6 Project
 * 
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *     http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 * 
 * @author Claude, Gemini and GPT
 * @version 6.0
 * @since JDK 17
 */
package tagger;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Comprehensive error handling and resilience utilities for the Tagger application.
 * 
 * This class provides modern error handling patterns using JDK 17+ features including
 * sealed interfaces, pattern matching, and functional programming constructs. It
 * implements various resilience patterns commonly used in robust applications:
 * 
 * Key Features:
 * - Result pattern for explicit error handling without exceptions
 * - Circuit breaker pattern for fault tolerance
 * - Retry mechanisms with exponential backoff
 * - Comprehensive logging and error reporting
 * - File I/O error recovery strategies
 * - Async error handling with CompletableFuture
 * 
 * Design Patterns:
 * - Uses sealed interfaces to create a closed hierarchy of error types
 * - Implements the Result monad pattern for functional error handling
 * - Provides circuit breaker implementation for external service calls
 * - Includes retry logic with configurable policies
 * 
 * The class centralizes error handling logic to provide consistent behavior
 * across the application and demonstrates modern Java practices for building
 * resilient applications.
 * 
 * @see ApplicationError
 * @see Result
 * @see CircuitBreaker
 * @since JDK 17
 */
public final class ErrorHandling {
    private static final Logger LOGGER = Logger.getLogger(ErrorHandling.class.getName());
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy - MM - dd HH:mm:ss");

    private ErrorHandling() {
    }

    public static <T> Result<T> execute(Supplier<T> operation) {
        return execute(operation, "Operation");
    }

    /**
     * Executes the supplied operation capturing and mapping common exception types
     * into {@link ApplicationError} variants wrapped in a {@link Result}. This avoids
     * unchecked exceptions propagating through the application and provides uniform
     * logging.
     *
     * @param operation      code to run
     * @param operationName  human-readable name for logging/context
     * @param <T>            result type
     * @return success result containing the value or failure containing an error description
     */
    public static <T> Result<T> execute(Supplier<T> operation, String operationName) {
        try {
            var result = operation.get();
            LOGGER.fine(() -> operationName + " completed successfully");
            return Result.success(result);
        } catch (IOException e) {
            var error = new FileError("File operation failed: " + operationName, e, "unknown");
            LOGGER.log(Level.WARNING, "File operation failed", e);
            return Result.failure(error);
        } catch (IllegalArgumentException | IllegalStateException e) {
            var error = new ValidationError("Validation failed: " + operationName, "unknown", e.getMessage());
            LOGGER.log(Level.WARNING, "Validation error", e);
            return Result.failure(error);
        } catch (Exception e) {
            var error = new UnknownError("Unexpected error in " + operationName, e);
            LOGGER.log(Level.SEVERE, "Unexpected error", e);
            return Result.failure(error);
        }
    }

    public static <T> CompletableFuture<Result<T>> executeAsync(Supplier<T> operation) {
        return executeAsync(operation, "Async Operation");
    }

    /**
     * Asynchronously executes an operation returning a {@link CompletableFuture} of a {@link Result}.
     *
     * @param operation     code to run asynchronously
     * @param operationName name for logging context
     * @param <T>           result type
     * @return future that will complete with a success or failure result
     */
    public static <T> CompletableFuture<Result<T>> executeAsync(Supplier<T> operation, String operationName) {
        return CompletableFuture.supplyAsync(() -> execute(operation, operationName));
    }

    /**
     * Reads a file fully into a string applying existence and readability checks.
     *
     * @param filePath path to read
     * @return success containing file contents, or failure describing IO error
     */
    public static Result<String> readFile(Path filePath) {
        return execute(() -> {
            if (!Files.exists(filePath)) {
                throw new IOException("File does not exist: " + filePath);
            }
            if (!Files.isReadable(filePath)) {
                throw new IOException("File is not readable: " + filePath);
            }
            return Files.readString(filePath);
        }, "Read file: " + filePath);
    }

    public static Result<Void> writeFile(Path filePath, String content) {
        return execute(() -> {
            try {
                var parent = filePath.getParent();
                if (parent != null && !Files.exists(parent)) {
                    Files.createDirectories(parent);
                }
                Files.writeString(filePath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
                return null;
            } catch (IOException e) {
                throw new RuntimeException("Failed to write file: " + filePath, e);
            }
        }, "Write file: " + filePath);
    }

    /**
     * Logs an application error selecting severity based on concrete error subtype
     * and persists a simplified entry to an error log file.
     *
     * @param error the application error to log
     */
    public static void logError(ApplicationError error) {
        var logLevel = switch (error) {
            case FileError fe -> Level.WARNING;
            case NetworkError ne -> Level.WARNING;
            case ValidationError ve -> Level.INFO;
            case UnknownError ue -> Level.SEVERE;
        };
        LOGGER.log(logLevel, error.getFormattedMessage(), error.getCause().orElse(null));
        writeErrorToFile(error);
    }

    private static void writeErrorToFile(ApplicationError error) {
        try {
            var errorLogPath = Path.of("errors.log");
            var logEntry = """
                    [%s] %s
                    %s -  -  - """.formatted(error.getTimestamp().format(TIMESTAMP_FORMAT), error.getErrorCode(), error.getFormattedMessage());
            Files.writeString(errorLogPath, logEntry, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to write error to log file", e);
        }
    }

    public static String getStackTrace(Throwable throwable) {
        var stringWriter = new StringWriter();
        try (var printWriter = new PrintWriter(stringWriter)) {
            throwable.printStackTrace(printWriter);
        }
        return stringWriter.toString();
    }

    /**
     * Executes an operation that itself returns a {@link Result}, retrying on failure
     * up to {@code maxAttempts}. Uses exponential backoff starting at {@code initialDelayMs}.
     * The delay doubles after each failed attempt. If interrupted, returns a failure
     * indicating interruption.
     *
     * @param operation       supplier producing a result each attempt
     * @param maxAttempts     maximum number of attempts (>=1)
     * @param initialDelayMs  initial backoff delay in milliseconds
     * @param <T>             result value type
     * @return success if any attempt succeeds; failure from last attempt otherwise
     */
    public static <T> Result<T> retryWithBackoff(Supplier<Result<T>> operation, int maxAttempts, long initialDelayMs) {
        var attempt = 1;
        var delay = initialDelayMs;
        while (attempt <= maxAttempts) {
            var result = operation.get();
            if (result.isSuccess()) {
                LOGGER.info("Operation succeeded on attempt " + attempt);
                return result;
            }
            if (attempt == maxAttempts) {
                LOGGER.warning("Operation failed after " + maxAttempts + " attempts");
                return result;
            }
            try {
                Thread.sleep(delay);
                delay *= 2;
                attempt++;
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return Result.failure(new UnknownError("Operation interrupted", e));
            }
        }
        return Result.failure(new UnknownError("Retry mechanism failed", new RuntimeException()));
    }

    public sealed interface ApplicationError
            permits FileError, NetworkError, ValidationError, UnknownError {
        /**
         * Human-readable message describing the error.
         */
        String getMessage();

        /**
         * Optional underlying cause (exception) associated with this error.
         */
        Optional<Throwable> getCause();

        /**
         * Stable error code used for logging, analytics, or UI mapping.
         */
        String getErrorCode();

        /**
         * Timestamp at which the error object was created.
         */
        LocalDateTime getTimestamp();

        /**
         * Formatted multi-line message including core fields and optionally the cause's message.
         *
         * @return formatted diagnostic string
         */
        default String getFormattedMessage() {
            return """
                    Error: %s
                    Code: %s
                    Time: %s
                    %s""".formatted(getMessage(), getErrorCode(), getTimestamp().format(TIMESTAMP_FORMAT), getCause().map(t -> "Cause: " + t.getMessage()).orElse(""));
        }
    }

    public sealed interface Result<T> permits Success<T>, Failure<T> {
        /** Creates a successful result wrapper. */
        static <T> Result<T> success(T value) {
            return new Success<>(value);
        }

        /** Creates a failure result wrapper for the given application error. */
        static <T> Result<T> failure(ApplicationError error) {
            return new Failure<>(error);
        }

        /** Executes a supplier capturing unknown exceptions into an {@link UnknownError}. */
        static <T> Result<T> of(Supplier<T> supplier) {
            try {
                return success(supplier.get());
            } catch (Exception e) {
                return failure(new UnknownError("Operation failed", e));
            }
        }

        /** @return true if successful */
        boolean isSuccess();

        /** @return true if failure */
        boolean isFailure();

        /** @return optional value when success */
        Optional<T> getValue();

        /** @return optional error when failure */
        Optional<ApplicationError> getError();

        /** Maps the contained value (if any) producing a new {@link Result}. */
        <U> Result<U> map(Function<T, U> mapper);

        /** Flat maps the contained value using a function that returns a {@link Result}. */
        <U> Result<U> flatMap(Function<T, Result<U>> mapper);

        /**
         * Returns the wrapped value or the provided default if failure.
         */
        T orElse(T defaultValue);

        /**
         * Returns the wrapped value or the supplier's value if failure.
         */
        T orElseGet(Supplier<T> supplier);

        /**
         * Returns the wrapped value or throws a runtime exception representing the failure cause.
         */
        T orElseThrow();

        /** Executes an action if success. */
        void ifSuccess(Consumer<T> action);

        /** Executes an action if failure. */
        void ifFailure(Consumer<ApplicationError> action);
    }

    public record FileError(String message, Optional<Throwable> cause, String filePath,
                            LocalDateTime timestamp) implements ApplicationError {
        /** Convenience constructor capturing current timestamp. */
        public FileError(String message, Throwable cause, String filePath) {
            this(message, Optional.of(cause), filePath, LocalDateTime.now());
        }

        @Override
        public String getErrorCode() {
            return "FILE_ERROR";
        }
    }

    public record NetworkError(String message, Optional<Throwable> cause, String url, int responseCode,
                               LocalDateTime timestamp) implements ApplicationError {
        /** Convenience constructor capturing current timestamp. */
        public NetworkError(String message, Throwable cause, String url, int responseCode) {
            this(message, Optional.of(cause), url, responseCode, LocalDateTime.now());
        }

        @Override
        public String getErrorCode() {
            return "NETWORK_ERROR";
        }
    }

    public record ValidationError(String message, Optional<Throwable> cause, String fieldName, String invalidValue,
                                  LocalDateTime timestamp) implements ApplicationError {
        /** Convenience constructor capturing current timestamp (no underlying cause). */
        public ValidationError(String message, String fieldName, String invalidValue) {
            this(message, Optional.empty(), fieldName, invalidValue, LocalDateTime.now());
        }

        @Override
        public String getErrorCode() {
            return "VALIDATION_ERROR";
        }
    }

    public record UnknownError(String message, Optional<Throwable> cause,
                               LocalDateTime timestamp) implements ApplicationError {
        /** Convenience constructor capturing current timestamp. */
        public UnknownError(String message, Throwable cause) {
            this(message, Optional.of(cause), LocalDateTime.now());
        }

        @Override
        public String getErrorCode() {
            return "UNKNOWN_ERROR";
        }
    }

    public record Success<T>(T value) implements Result<T> {
        @Override
        public boolean isSuccess() {
            return true;
        }

        @Override
        public boolean isFailure() {
            return false;
        }

        @Override
        public Optional<T> getValue() {
            return Optional.of(value);
        }

        @Override
        public Optional<ApplicationError> getError() {
            return Optional.empty();
        }

        @Override
        public <U> Result<U> map(Function<T, U> mapper) {
            try {
                return Result.success(mapper.apply(value));
            } catch (Exception e) {
                return Result.failure(new UnknownError("Mapping failed", e));
            }
        }

        @Override
        public <U> Result<U> flatMap(Function<T, Result<U>> mapper) {
            try {
                return mapper.apply(value);
            } catch (Exception e) {
                return Result.failure(new UnknownError("FlatMap failed", e));
            }
        }

        @Override
        public T orElse(T defaultValue) {
            return value;
        }

        @Override
        public T orElseGet(Supplier<T> supplier) {
            return value;
        }

        @Override
        public T orElseThrow() {
            return value;
        }

        @Override
        public void ifSuccess(Consumer<T> action) {
            action.accept(value);
        }

        @Override
        public void ifFailure(Consumer<ApplicationError> action) {
        }
    }

    public record Failure<T>(ApplicationError error) implements Result<T> {
        @Override
        public boolean isSuccess() {
            return false;
        }

        @Override
        public boolean isFailure() {
            return true;
        }

        @Override
        public Optional<T> getValue() {
            return Optional.empty();
        }

        @Override
        public Optional<ApplicationError> getError() {
            return Optional.of(error);
        }

        @Override
        public <U> Result<U> map(Function<T, U> mapper) {
            return Result.failure(error);
        }

        @Override
        public <U> Result<U> flatMap(Function<T, Result<U>> mapper) {
            return Result.failure(error);
        }

        @Override
        public T orElse(T defaultValue) {
            return defaultValue;
        }

        @Override
        public T orElseGet(Supplier<T> supplier) {
            return supplier.get();
        }

        @Override
        public T orElseThrow() {
            var cause = error.getCause();
            if (cause.isPresent() && cause.get() instanceof RuntimeException re) {
                throw re;
            }
            throw new RuntimeException(error.getMessage(), cause.orElse(null));
        }

        @Override
        public void ifSuccess(Consumer<T> action) {
        }

        @Override
        public void ifFailure(Consumer<ApplicationError> action) {
            action.accept(error);
        }
    }

    public static class CircuitBreaker<T> {
        private final int failureThreshold;
        private final long timeoutMs;
        private int failureCount = 0;
        private long lastFailureTime = 0;
        private boolean isOpen = false;

        /**
         * Constructs a circuit breaker with a failure threshold (number of consecutive
         * failures before opening) and a timeout determining how long the breaker stays
         * open before allowing a trial request.
         *
         * @param failureThreshold number of consecutive failures to trigger opening
         * @param timeoutMs        open-state duration in milliseconds before half-open trial
         */
        public CircuitBreaker(int failureThreshold, long timeoutMs) {
            this.failureThreshold = failureThreshold;
            this.timeoutMs = timeoutMs;
        }

        /**
         * Executes an operation guarded by the breaker. If open and timeout not yet
         * elapsed returns a failure immediately. On success resets counters; on failure
         * increments counters and possibly opens the breaker.
         *
         * @param operation operation producing a {@link Result}
         * @return the operation's result or failure if breaker is open
         */
        public Result<T> execute(Supplier<Result<T>> operation) {
            if (isOpen && (System.currentTimeMillis() - lastFailureTime) < timeoutMs) {
                return Result.failure(new UnknownError("Circuit breaker is open", new RuntimeException("Service temporarily unavailable")));
            }
            var result = operation.get();
            if (result.isSuccess()) {
                reset();
            } else {
                recordFailure();
            }
            return result;
        }

        private void recordFailure() {
            failureCount++;
            lastFailureTime = System.currentTimeMillis();
            if (failureCount >= failureThreshold) {
                isOpen = true;
                LOGGER.warning("Circuit breaker opened after " + failureCount + " failures");
            }
        }

        /** Resets breaker to closed state clearing failure count. */
        private void reset() {
            failureCount = 0;
            isOpen = false;
        }
    }
}
