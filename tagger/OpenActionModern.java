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

import java.awt.event.ActionEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;

import net.iharder.dnd.FileDrop;

/**
 * Modernized action for opening audio files in the editor, supporting file chooser and drag-and-drop.
 * Uses parallel streams and CompletableFuture for async processing and artwork extraction.
 * Integrates with Tab management and provides robust error handling and logging.
 */
public final class OpenAction extends AbstractAction implements FileDrop.Listener {
    private static final Logger LOGGER = Logger.getLogger(OpenAction.class.getName());
    private static final AtomicInteger fileCounter = new AtomicInteger(0);
    private final Tagger tagger;

    /**
     * Constructs the modern open action, localizing label, accelerator, and mnemonic, and wiring
     * to the main application for dialog and tab access.
     *
     * @param tagger main application reference
     */
    public OpenAction(Tagger tagger) {
        super(Tagger.getString("open.menu.label"));
        putValue(ACCELERATOR_KEY, KeyStroke.getKeyStroke('O', java.awt.event.InputEvent.CTRL_DOWN_MASK));
        putValue(MNEMONIC_KEY, Tagger.getMnemonic("open.menu.mnemonic"));
        this.tagger = tagger;
    }

    /**
     * Handles the open action from the file chooser. Dispatches to open routine for selected files.
     *
     * @param e action event (unused)
     */
    @Override
    public void actionPerformed(ActionEvent e) {
        tagger.showOpenDialog().ifPresent(this::open);
    }

    /**
     * Opens the given files asynchronously, creating tabs for each and enabling actions.
     * Filters for valid MPEG-4 files and processes each in parallel.
     *
     * @param files array of files to open
     */
    public void open(File[] files) {
        if (files == null || files.length == 0) return;
        var validFiles = Arrays.stream(files).filter(file -> file != null && Tagger.MPEG4_FILTER.accept(file)).collect(Collectors.toList());
        if (validFiles.isEmpty()) {
            LOGGER.warning("No valid MPEG-4 files found in selection");
            return;
        }
        var worker = new SwingWorker<Void, Tab>() {
            @Override
            protected Void doInBackground() throws Exception {
                validFiles.parallelStream().forEach(this::processFile);
                return null;
            }

            private void processFile(File file) {
                try {
                    var tab = new Tab(file);
                    extractArt(tab);
                    publish(tab);
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Failed to process file: " + file.getName(), e);
                    tagger.showError("Failed to open file: " + file.getName(), e);
                }
            }

            @Override
            protected void process(List<Tab> tabs) {
                tabs.forEach(tab -> {
                    tagger.addTab(tab);
                    tab.setSaved(true);
                });
                tagger.setActionsEnabled(true);
            }

            @Override
            protected void done() {
                try {
                    get();
                    LOGGER.info("Successfully opened " + validFiles.size() + " files");
                } catch (Exception e) {
                    LOGGER.log(Level.SEVERE, "Error during file opening process", e);
                    tagger.showError("Error opening files", (Exception) e.getCause());
                }
            }
        };
        worker.execute();
    }

    /**
     * Extracts artwork from the given tab's file using AtomicParsley, saving images to a temp directory.
     * Runs asynchronously and processes extracted artwork files.
     *
     * @param tab tab whose file to extract artwork from
     */
    private void extractArt(Tab tab) {
        var tempDir = createTempDirectory();
        CompletableFuture.runAsync(() -> {
            try {
                var file = tab.getFile();
                var outputPath = tempDir.resolve(file.getName());
                var process = AtomicParsley.execute(AtomicParsley.getExecutable(), file.getAbsolutePath(), " -  - extractPixToPath", outputPath.toString());
                var exitCode = process.waitFor();
                if (exitCode != 0) {
                    LOGGER.warning("AtomicParsley extraction failed with exit code: " + exitCode);
                }
                try (var stream = Files.list(tempDir)) {
                    stream.filter(Files::isRegularFile).filter(path -> isImageFile(path)).forEach(imagePath -> processExtractedArtwork(tab, imagePath));
                }
            } catch (Exception e) {
                LOGGER.log(Level.WARNING, "Failed to extract artwork for: " + tab.getFile().getName(), e);
            }
        });
    }

    /**
     * Creates a unique temporary directory for artwork extraction and registers a shutdown hook
     * for cleanup.
     *
     * @return path to the created temp directory
     */
    private Path createTempDirectory() {
        try {
            var tempDir = Path.of("temp", String.valueOf(fileCounter.incrementAndGet()));
            Files.createDirectories(tempDir);
            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                try {
                    deleteDirectoryRecursively(tempDir);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Failed to cleanup temp directory: " + tempDir, e);
                }
            }));
            return tempDir;
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to create temp directory", e);
            throw new RuntimeException("Could not create temporary directory", e);
        }
    }

    /**
     * Checks if the given path is an image file based on extension.
     *
     * @param path file path to check
     * @return true if image file, false otherwise
     */
    private boolean isImageFile(Path path) {
        var fileName = path.getFileName().toString().toLowerCase();
        return fileName.endsWith(".jpg") || fileName.endsWith(".jpeg") || fileName.endsWith(".png") || fileName.endsWith(".gif") || fileName.endsWith(".bmp") || fileName.endsWith(".webp");
    }

    /**
     * Processes an extracted artwork file for the given tab. Intended for future expansion.
     *
     * @param tab tab to add artwork to
     * @param imagePath path to the extracted image file
     */
    private void processExtractedArtwork(Tab tab, Path imagePath) {
        try {
            LOGGER.info("Processing extracted artwork: " + imagePath.getFileName());
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to process extracted artwork: " + imagePath, e);
        }
    }

    /**
     * Recursively deletes a directory and its contents.
     *
     * @param directory path to delete
     * @throws Exception if deletion fails
     */
    private void deleteDirectoryRecursively(Path directory) throws Exception {
        if (!Files.exists(directory)) return;
        try (var stream = Files.walk(directory)) {
            stream.sorted((a, b) -> -a.compareTo(b)).forEach(path -> {
                try {
                    Files.delete(path);
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Failed to delete: " + path, e);
                }
            });
        }
    }

    /**
     * Handles drag-and-drop of files, filtering for valid audio files and opening them.
     *
     * @param files array of dropped files
     */
    @Override
    public void filesDropped(File[] files) {
        var validFiles = Arrays.stream(files).filter(file -> file != null && file.exists() && file.canRead()).filter(Tagger.MPEG4_FILTER::accept).toArray(File[]::new);
        if (validFiles.length == 0) {
            tagger.showError("No valid audio files found in dropped items");
            return;
        }
        if (validFiles.length != files.length) {
            var invalidCount = files.length - validFiles.length;
            LOGGER.info("Filtered out " + invalidCount + " invalid files from drop operation");
        }
        open(validFiles);
    }

    /**
     * Options for processing files during open operations.
     *
     * @param extractArtwork whether to extract artwork
     * @param validateMetadata whether to validate metadata
     * @param createBackups whether to create backups
     * @param maxConcurrentFiles max number of files to process concurrently
     */
    public record ProcessingOptions(boolean extractArtwork, boolean validateMetadata, boolean createBackups,
                                    int maxConcurrentFiles) {
        /**
         * Returns default processing options based on available processors.
         *
         * @return default options
         */
        public static ProcessingOptions getDefault() {
            return new ProcessingOptions(true, true, false, Runtime.getRuntime().availableProcessors());
        }
    }
}
