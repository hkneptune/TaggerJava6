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

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;

/**
 * Modern JDK 17+ implementation of AtomicParsley integration for metadata manipulation.
 * 
 * This class provides a comprehensive interface to the AtomicParsley command-line tool,
 * which is used for reading and writing metadata in MPEG-4 audio and video files.
 * The implementation leverages modern Java features for improved performance, safety,
 * and maintainability.
 * 
 * Modern Java Features Used:
 * - Switch expressions with pattern matching for OS detection
 * - CompletableFuture for asynchronous process execution
 * - Stream API with collectors for data processing
 * - Optional for null-safe operations
 * - Records for immutable data structures (ExecutionResult)
 * - Text blocks for multi-line string literals
 * - Enhanced instance of pattern matching
 * 
 * Key Capabilities:
 * - Cross-platform executable detection and execution
 * - Asynchronous metadata extraction and writing
 * - Comprehensive error handling and logging
 * - Timeout management for long-running operations
 * - Support for all common MPEG-4 metadata atoms
 * - Artwork extraction and embedding
 * 
 * The class maintains full compatibility with the original AtomicParsley interface
 * while providing enhanced reliability and performance through modern language
 * constructs and patterns.
 * 
 * @see ExecutionResult
 * @see ErrorHandling
 * @since JDK 17
 */
public final class AtomicParsley {
    public static final Map<String, Optional<String>> ATOMS = Map.of("©ART", Optional.of("artist"), "©alb", Optional.of("album"), "©cmt", Optional.of("comment"), "©day", Optional.of("year"), "©gen", Optional.of("genre"), "©grp", Optional.of("grouping"), "©lyr", Optional.of("lyrics"), "©nam", Optional.of("title"), "©too", Optional.of("encodingTool"), "©wrt", Optional.of("composer"), "aART", Optional.of("albumArtist"), "akID", Optional.empty(), "apID", Optional.empty(), "atID", Optional.empty(), "catg", Optional.of("category"), "cmID", Optional.empty(), "cnID", Optional.empty(), "cpil", Optional.of("compilation"), "cprt", Optional.of("copyright"), "desc", Optional.of("description"), "disk", Optional.of("disk"), "egid", Optional.of("podcastGUID"), "geID", Optional.empty(), "iTunEXTC", Optional.empty(), "iTunMOVI", Optional.empty(), "iTunNORM", Optional.empty(), "iTunSMPB", Optional.empty(), "iTunes_CDDB_1", Optional.empty(), "iTunes_CDDB_IDs", Optional.empty(), "iTunes_CDDB_TrackNumber", Optional.empty(), "keyw", Optional.of("keyword"), "pcst", Optional.of("podcastFlag"), "plID", Optional.empty(), "pgap", Optional.of("gapless"), "purd", Optional.of("purchaseDate"), "purl", Optional.of("podcastURL"), "rtng", Optional.of("advisory"), "sfID", Optional.empty(), "soaa", Optional.empty(), "soal", Optional.empty(), "soar", Optional.empty(), "soco", Optional.empty(), "sonm", Optional.empty(), "sosn", Optional.empty(), "stik", Optional.of("kind"), "tmpo", Optional.of("bpm"), "trkn", Optional.of("track"), "tven", Optional.of("tvEpisodeID"), "tves", Optional.of("tvEpisode"), "tvnn", Optional.of("tvNetworkName"), "tvsh", Optional.of("tvShowName"), "tvsn", Optional.of("tvSeason"), "vndr", Optional.empty());
    private static final Logger LOGGER = Logger.getLogger(AtomicParsley.class.getName());
    private static final int DEFAULT_TIMEOUT_SECONDS = 30;

    private AtomicParsley() {
    }

    /**
     * Determines the platform-specific AtomicParsley executable path.
     * <p>Uses OS name inspection and searches common installation locations.
     * Falls back to the plain executable name if none of the probed paths are executable.</p>
     *
     * @return absolute path or executable name to invoke
     */
    public static String getExecutable() {
        var osName = System.getProperty("os.name").toLowerCase();
        return switch (osName) {
            case String os when os.contains("windows") -> findExecutable("AtomicParsley.exe");
            case String os when os.contains("mac") -> findExecutable("AtomicParsley");
            case String os when os.contains("linux") -> findExecutable("AtomicParsley");
            default -> {
                LOGGER.warning("Unknown operating system: " + osName);
                yield "AtomicParsley";
            }
        };
    }

    /**
     * Attempts to resolve the executable name to an absolute path by probing
     * a list of common installation directories.
     *
     * @param executableName base executable file name (platform specific)
     * @return resolved absolute path string or the original name if not found
     */
    private static String findExecutable(String executableName) {
        var localPath = Paths.get(executableName);
        if (Files.exists(localPath) && Files.isExecutable(localPath)) {
            return localPath.toAbsolutePath().toString();
        }
        var commonPaths = List.of(" / usr / local / bin / " + executableName, " / usr / bin / " + executableName, " / opt / local / bin / " + executableName, "C:\\Program Files\\AtomicParsley\\" + executableName, "C:\\Program Files(x86)\\AtomicParsley\\" + executableName);
        return commonPaths.stream().map(Paths::get).filter(Files::exists).filter(Files::isExecutable).map(Path::toString).findFirst().orElse(executableName);
    }

    /**
     * Synchronously executes an AtomicParsley command using the default configuration.
     * <p>Blocks the calling thread until the process object is available (process may still be running).</p>
     *
     * @param command full command including executable and arguments
     * @return started {@link Process}
     * @throws IOException if process creation fails
     */
    public static Process execute(String... command) throws IOException {
        return executeWithConfig(AtomicParsleyConfig.getDefault(), command).toCompletableFuture().join();
    }

    /**
     * Asynchronously executes an AtomicParsley command under a provided configuration.
     * <p>Spawns a timeout watcher that forcibly terminates the process if it exceeds
     * the configured timeout.</p>
     *
     * @param config execution configuration (timeout, logging, working dir)
     * @param command executable and arguments
     * @return future completing with the started process instance
     */
    public static CompletableFuture<Process> executeWithConfig(AtomicParsleyConfig config, String... command) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                var processBuilder = new ProcessBuilder(command);
                processBuilder.directory(Paths.get(config.workingDirectory()).toFile());
                processBuilder.redirectErrorStream(false);
                if (config.logOutput()) {
                    LOGGER.info("Executing AtomicParsley: " + String.join(" ", command));
                }
                var process = processBuilder.start();
                var timeoutFuture = CompletableFuture.runAsync(() -> {
                    try {
                        if (!process.waitFor(config.timeoutSeconds(), TimeUnit.SECONDS)) {
                            LOGGER.warning("AtomicParsley process timed out, terminating");
                            process.destroyForcibly();
                        }
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        process.destroyForcibly();
                    }
                });
                return process;
            } catch (IOException e) {
                LOGGER.log(Level.SEVERE, "Failed to execute AtomicParsley", e);
                throw new RuntimeException("AtomicParsley execution failed", e);
            }
        });
    }

    /**
     * Executes a command and captures stdout/stderr lines using the default configuration.
     * <p>Blocks until completion or timeout, returning a structured result.</p>
     *
     * @param command executable and arguments
     * @return execution result containing output, errors and timing data
     */
    public static ExecutionResult executeAndCapture(String... command) {
        return executeAndCaptureWithConfig(AtomicParsleyConfig.getDefault(), command);
    }

    /**
     * Executes a command with a custom configuration and captures its output streams.
     * <p>Stdout and stderr are collected asynchronously. On timeout the process is
     * destroyed forcibly and a failure result returned.</p>
     *
     * @param config execution configuration
     * @param command executable and arguments
     * @return structured execution result
     */
    public static ExecutionResult executeAndCaptureWithConfig(AtomicParsleyConfig config, String... command) {
        var startTime = System.currentTimeMillis();
        try {
            var processBuilder = new ProcessBuilder(command);
            processBuilder.directory(Paths.get(config.workingDirectory()).toFile());
            var process = processBuilder.start();
            var outputFuture = CompletableFuture.supplyAsync(() -> captureStream(process.getInputStream()));
            var errorFuture = CompletableFuture.supplyAsync(() -> captureStream(process.getErrorStream()));
            var completed = process.waitFor(config.timeoutSeconds(), TimeUnit.SECONDS);
            if (!completed) {
                process.destroyForcibly();
                throw new RuntimeException("Process timed out after " + config.timeoutSeconds() + " seconds");
            }
            var output = outputFuture.get();
            var errors = errorFuture.get();
            var executionTime = System.currentTimeMillis() - startTime;
            var result = new ExecutionResult(process.exitValue(), output, errors, executionTime);
            if (config.logOutput()) {
                LOGGER.info("AtomicParsley execution completed in " + executionTime + "ms with exit code: " + result.exitCode());
                if (!result.isSuccess()) {
                    LOGGER.warning("AtomicParsley errors: " + result.getErrorsAsString());
                }
            }
            return result;
        } catch (Exception e) {
            var executionTime = System.currentTimeMillis() - startTime;
            LOGGER.log(Level.SEVERE, "AtomicParsley execution failed", e);
            return new ExecutionResult(-1, List.of(), List.of(e.getMessage()), executionTime);
        }
    }

    /**
     * Reads all lines from the given input stream into an immutable list.
     *
     * @param inputStream process stream (stdout or stderr)
     * @return collected lines or a single-element list describing the error
     */
    private static List<String> captureStream(java.io.InputStream inputStream) {
        try (var reader = new BufferedReader(new InputStreamReader(inputStream))) {
            return reader.lines().collect(Collectors.toList());
        } catch (IOException e) {
            LOGGER.log(Level.WARNING, "Failed to capture stream", e);
            return List.of("Error capturing stream: " + e.getMessage());
        }
    }

    /**
     * Convenience metadata extraction using the default configuration.
     *
     * @param filePath target media file
     * @return map of logical field names to extracted values (may be empty)
     */
    public static Map<String, String> extractMetadata(Path filePath) {
        return extractMetadataWithConfig(filePath, AtomicParsleyConfig.getDefault());
    }

    /**
     * Extracts metadata atoms from a media file using a custom configuration.
     * <p>Parses AtomicParsley textual output lines that describe atom values.</p>
     *
     * @param filePath target media file
     * @param config execution configuration
     * @return map of logical field names to values; empty on failure
     */
    public static Map<String, String> extractMetadataWithConfig(Path filePath, AtomicParsleyConfig config) {
        var result = executeAndCaptureWithConfig(config, getExecutable(), filePath.toString(), " -  - textdata");
        if (!result.isSuccess()) {
            LOGGER.warning("Failed to extract metadata from: " + filePath);
            return Map.of();
        }
        return result.output().stream().filter(line -> line.contains("Atom ")).map(AtomicParsley::parseAtomLine).filter(Optional::isPresent).map(Optional::get).collect(Collectors.toMap(entry -> entry.getKey(), entry -> entry.getValue(), (existing, replacement) -> replacement));
    }

    /**
     * Attempts to parse a single atom description line produced by AtomicParsley.
     *
     * @param line raw output line
     * @return optional key/value entry where key is logical field name and value atom content
     */
    private static Optional<Map.Entry<String, String>> parseAtomLine(String line) {
        try {
            var parts = line.split(" contains: ", 2);
            if (parts.length = = 2) {
                var atomCode = parts[0].replaceAll(". * \"([^\"] + )\". * ", "$1");
                var value = parts[1].trim();
                return ATOMS.get(atomCode).map(fieldName -> Map.entry(fieldName, value));
            }
            return Optional.empty();
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to parse atom line: " + line, e);
            return Optional.empty();
        }
    }

    /**
     * Asynchronously extracts embedded artwork from the given media file.
     * <p>Returns the first discovered image (JPG/PNG/GIF) in the output directory.</p>
     *
     * @param filePath source media file
     * @param outputDirectory directory where artwork will be written
     * @return future yielding an optional path to extracted artwork
     */
    public static CompletableFuture<Optional<Path>> extractArtwork(Path filePath, Path outputDirectory) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                Files.createDirectories(outputDirectory);
                var result = executeAndCapture(getExecutable(), filePath.toString(), " -  - extractPixToPath", outputDirectory.toString());
                if (result.isSuccess()) {
                    try (var stream = Files.list(outputDirectory)) {
                        return stream
                                .filter(Files::isRegularFile).filter(path -> {
                                    var name = path.getFileName().toString().toLowerCase();
                                    return name.endsWith(".jpg") || name.endsWith(".png") || name.endsWith(".gif");
                                }).findFirst();
                    }
                }
                return Optional.<Path>empty();
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Failed to extract artwork", e);
                return Optional.<Path>empty();
            }
        });
    }

    /**
     * Asynchronously writes provided metadata to the target file using default configuration.
     *
     * @param filePath target media file
     * @param metadata logical field names mapped to values
     * @return future resolving to true if write succeeded, false otherwise
     */
    public static CompletableFuture<Boolean> writeMetadata(Path filePath, Map<String, String> metadata) {
        return writeMetadataWithConfig(filePath, metadata, AtomicParsleyConfig.getDefault());
    }

    /**
     * Asynchronously writes provided metadata using a custom configuration.
     * <p>Builds an AtomicParsley command translating logical field names back
     * into raw atom codes before invoking the process.</p>
     *
     * @param filePath target media file
     * @param metadata logical field names mapped to values
     * @param config execution configuration
     * @return future resolving to success indicator
     */
    public static CompletableFuture<Boolean> writeMetadataWithConfig(Path filePath, Map<String, String> metadata, AtomicParsleyConfig config) {
        return CompletableFuture.supplyAsync(() -> {
            try {
                var command = buildWriteCommand(filePath, metadata);
                var result = executeAndCaptureWithConfig(config, command.toArray(String[]::new));
                if (result.isSuccess()) {
                    LOGGER.info("Successfully wrote metadata to: " + filePath);
                    return true;
                } else {
                    LOGGER.warning("Failed to write metadata: " + result.getErrorsAsString());
                    return false;
                }
            } catch (Exception e) {
                LOGGER.log(Level.SEVERE, "Error writing metadata", e);
                return false;
            }
        });
    }

    /**
     * Builds the command line arguments needed to write metadata atoms to a file.
     *
     * @param filePath target media file
     * @param metadata logical field names mapped to values
     * @return ordered argument list ready for execution
     */
    private static List<String> buildWriteCommand(Path filePath, Map<String, String> metadata) {
        var command = new java.util.ArrayList<String>();
        command.add(getExecutable());
        command.add(filePath.toString());
        metadata.forEach((fieldName, value) -> {
            findAtomCodeForField(fieldName).ifPresent(atomCode -> {
                command.add(" -  - " + atomCode);
                command.add(value);
            });
        });
        command.add(" -  - overWrite");
        return command;
    }

    /**
     * Resolves the raw atom code for a given logical metadata field name.
     *
     * @param fieldName logical field name
     * @return optional raw atom identifier
     */
    private static Optional<String> findAtomCodeForField(String fieldName) {
        return ATOMS.entrySet().stream().filter(entry -> entry.getValue().map(fieldName::equals).orElse(false)).map(Map.Entry::getKey).findFirst();
    }

    /**
     * Checks if AtomicParsley is available and can be invoked on the current system.
     *
     * @return true if version command succeeds, false otherwise
     */
    public static boolean isAvailable() {
        try {
            var result = executeAndCapture(getExecutable(), " -  - version");
            return result.isSuccess();
        } catch (Exception e) {
            LOGGER.log(Level.INFO, "AtomicParsley not available", e);
            return false;
        }
    }

    /**
     * Retrieves the AtomicParsley version string if available.
     *
     * @return optional version line
     */
    public static Optional<String> getVersion() {
        try {
            var result = executeAndCapture(getExecutable(), " -  - version");
            if (result.isSuccess() && !result.output().isEmpty()) {
                return Optional.of(result.output().get(0));
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to get AtomicParsley version", e);
        }
        return Optional.empty();
    }

    /**
     * Immutable container describing the outcome of an AtomicParsley invocation.
     *
     * @param exitCode process exit code (0 indicates success)
     * @param output captured stdout lines
     * @param errors captured stderr lines or synthesized error messages
     * @param executionTimeMs wall-clock execution duration in milliseconds
     */
    public record ExecutionResult(int exitCode, List<String> output, List<String> errors, long executionTimeMs) {
        /**
         * Indicates whether the process terminated successfully.
         *
         * @return true if {@code exitCode == 0}
         */
        public boolean isSuccess() {
            return exitCode == 0;
        }
        /**
         * Joins stdout lines into a single string separated by platform line separators.
         *
         * @return concatenated stdout content
         */
        public String getOutputAsString() {
            return String.join(System.lineSeparator(), output);
        }
        /**
         * Joins stderr lines (or error messages) into a single string.
         *
         * @return concatenated error content
         */
        public String getErrorsAsString() {
            return String.join(System.lineSeparator(), errors);
        }
    }

    /**
     * Immutable configuration for AtomicParsley process execution.
     *
     * @param timeoutSeconds maximum allowed runtime before forced termination
     * @param logOutput whether to emit informational logs for execution
     * @param preserveTimestamps indicates whether original file timestamps should be preserved (future use)
     * @param workingDirectory directory used as the process working directory
     */
    public record AtomicParsleyConfig(int timeoutSeconds, boolean logOutput, boolean preserveTimestamps,
                                      String workingDirectory) {
        /**
         * Creates a default configuration suitable for typical metadata operations.
         *
         * @return default configuration instance
         */
        public static AtomicParsleyConfig getDefault() {
            return new AtomicParsleyConfig(DEFAULT_TIMEOUT_SECONDS, true, true, System.getProperty("user.dir"));
        }
    }
}
