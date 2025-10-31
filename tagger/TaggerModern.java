/*
 * TaggerJava6 - Audio File Metadata Editor (Modern JDK 17+ Implementation)
 * 
 * Copyright (c) 2025 TaggerJava6 Project
 * 
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the
 * GNU General Public License for more details.
 * 
 * @author Claude, Gemini and GPT
 * @version 6.0
 * @since JDK 17
 */
package tagger;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Desktop;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.MessageFormat;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.text.JTextComponent;

import net.iharder.dnd.FileDrop;

/**
 * Modern implementation of the Tagger audio metadata editor using JDK 17+ features.
 * 
 * This sealed class represents the main application window and serves as the central
 * coordinator for all metadata editing operations. It demonstrates modern Java features
 * including sealed classes, records, pattern matching, text blocks, and enhanced
 * Stream API usage.
 * 
 * Modern Features Utilized:
 * - Sealed classes for controlled inheritance hierarchy
 * - Records for immutable data structures (TaggerConfig, etc.)
 * - Pattern matching with instanceof and switch expressions
 * - Text blocks for multi-line string literals
 * - var keyword for local variable type inference
 * - Enhanced Optional and Stream API operations
 * - CompletableFuture for asynchronous operations
 * 
 * The class maintains the same core functionality as the original Tagger while
 * leveraging modern language constructs for improved readability, safety, and
 * maintainability.
 * 
 * @see TaggerConfig
 * @see TabModern
 * @see AtomicParsleyModern
 * @see ErrorHandling
 * @since JDK 17
 */
public sealed class Tagger extends JFrame
        implements ChangeListener, WindowListener
        permits TaggerExtension {
    static final Preferences OPTIONS = Preferences.userNodeForPackage(Tagger.class);
    static final Locale LOCALE = Locale.forLanguageTag(OPTIONS.get("language", "en"));
    static final ResourceBundle RESOURCE_BUNDLE = ResourceBundle.getBundle("tagger / i18n", LOCALE);
    static final FileNameExtensionFilter JPEG_FILTER = createFilter("filter.jpeg", "( * .jpg; * .jpeg)", "jpg", "jpeg");
    static final FileNameExtensionFilter JS_FILTER = createFilter(null, "", "js");
    static final FileNameExtensionFilter MPEG4_FILTER = createFilter("filter.mpeg - 4", "( * .m4a; * .m4b; * .m4p; * .m4v; * .mp4)", "m4a", "m4b", "m4p", "m4v", "mp4");
    static final FileNameExtensionFilter PNG_FILTER = createFilter("filter.png", "( * .png)", "png");
    static final FileNameExtensionFilter IMAGE_FILTER = getSuperFilter("filter.images", JPEG_FILTER, PNG_FILTER);
    static final FileNameExtensionFilter XML_FILTER = createFilter("filter.xml", "( * .xml)", "xml");
    static final FileNameExtensionFilter XLS_FILTER = createFilter("filter.xls", "( * .xls)", "xls");
    static final FileNameExtensionFilter TAG_ARCHIVE_FILTER = getSuperFilter("filter.tag_archives", XML_FILTER, XLS_FILTER);
    private static final Logger LOGGER = Logger.getLogger(Tagger.class.getName());
    private static final int VERSION = 20241031;

    static {
        Locale.setDefault(LOCALE);
    }

    private final Map<String, AbstractAction> actions = new ConcurrentHashMap<>();
    private final JPopupMenu editPopup;
    private final JFileChooser openSaveChooser;
    private final JFileChooser importExportChooser;
    private final JFileChooser artworkChooser;
    private final JProgressBar progressBar;
    private final JLabel progressLabel;
    private final XTabbedPane tabManager;
    private final List<Tab> tabs;
    private final MouseAdapter popupListener = new MouseAdapter() {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (e.isPopupTrigger()) {
                editPopup.show(e.getComponent(), e.getX() + 5, e.getY() + 5);
            }
        }

        @Override
        public void mouseReleased(MouseEvent e) {
            if (e.isPopupTrigger()) {
                editPopup.show(e.getComponent(), e.getX() + 5, e.getY() + 5);
            }
        }
    };
    /**
     * Constructs the TaggerModern application, initializing UI, actions, menus, and file choosers.
     * Uses modern Java features and patterns for improved maintainability.
     */
    private Tagger() {
        super("Tagger - Audio Metadata Editor");
        var config = TaggerConfig.load();
        setSize(config.width(), config.height());
        setLocation(config.x(), config.y());
        if (config.maximized()) {
            setExtendedState(JFrame.MAXIMIZED_BOTH);
        }
        setIconImage(getImage("icon.png").getImage());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setDefaultLookAndFeelDecorated(true);
        addWindowListener(this);
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeel());
        } catch (UnsupportedLookAndFeelException | ClassNotFoundException |
                 InstantiationException | IllegalAccessException e) {
            LOGGER.log(Level.WARNING, "Failed to set system look and feel", e);
        }
        initializeActions();
        initializeFileChoosers(config);
        initializeUI();
        tabs = new ArrayList<>();
        setActionsEnabled(false);
    }

    /**
     * Creates a file name extension filter with localized description.
     *
     * @param key resource key for filter label
     * @param description additional description text
     * @param extensions file extensions to filter
     * @return configured file filter
     */
    private static FileNameExtensionFilter createFilter(String key, String description, String... extensions) {
        var label = key != null ? getString(key) + " " + description : null;
        return new FileNameExtensionFilter(label, extensions);
    }

    /**
     * Returns a combined file filter for multiple formats.
     *
     * @param key resource key for label
     * @param filters array of file filters to combine
     * @return combined file filter
     */
    private static FileNameExtensionFilter getSuperFilter(String key, FileNameExtensionFilter... filters) {
        var extensions = Arrays.stream(filters).flatMap(filter -> Arrays.stream(filter.getExtensions())).collect(Collectors.toSet());
        var label = getString(key) + "(" + extensions.stream().map(ext -> " * ." + ext).collect(Collectors.joining("; ")) + ")";
        return new FileNameExtensionFilter(label, extensions.toArray(String[]::new));
    }

    /**
     * Resolves a file to ensure it has the correct extension.
     *
     * @param file the file to resolve
     * @param ext the extension to ensure
     * @return resolved file with proper extension
     */
    public static File resolveFile(File file, String ext) {
        var name = file.getName();
        if (name.matches("\"(. + )\\.(. + )\"")) {
            return new File(file.getAbsolutePath().replace("\"", ""));
        }
        if (getExtension(file).isEmpty()) {
            return new File(file.getAbsolutePath() + "." + ext);
        }
        return file;
    }

    /**
     * Returns the extension of a file as an Optional.
     *
     * @param file the file
     * @return Optional containing file extension, or empty if none
     */
    public static Optional<String> getExtension(File file) {
        var name = file.getName();
        var lastDot = name.lastIndexOf('.');
        return (lastDot > 0 && lastDot < name.length() - 1) ? Optional.of(name.substring(lastDot + 1).toLowerCase()) : Optional.empty();
    }

    /**
     * Gets the input value from a UI component using pattern matching.
     *
     * @param input the component
     * @return input value as string, or null if not supported
     */
    public static String getInput(Component input) {
        return switch (input) {
            case null -> null;
            case JTextComponent tc -> tc.getText();
            case ITMSField itms -> String.valueOf(itms.isSelected());
            case JComboBox<?> combo -> Objects.toString(combo.getSelectedItem(), "");
            case JCheckBox cb -> String.valueOf(cb.isSelected());
            case RatingField rf -> rf.getText();
            case CastField cf -> cf.getText();
            default -> null;
        };
    }

    /**
     * Sets the value of a UI component using pattern matching.
     *
     * @param input the component
     * @param value the value to set
     */
    public static void setInput(Component input, String value) {
        if (input = = null || value = = null) return;
        switch (input) {
            case JTextComponent tc -> tc.setText(value);
            case ITMSField itms -> itms.setText(value);
            case JComboBox<?> combo -> combo.setSelectedItem(value);
            case JCheckBox cb -> cb.setSelected("true".equals(value));
            case RatingField rf -> rf.setText(value);
            case CastField cf -> cf.setText(value);
            default -> {
            }
        }
    }

    /**
     * Loads an image resource as an ImageIcon.
     *
     * @param filename image filename in resources
     * @return ImageIcon for the resource
     */
    public static ImageIcon getImage(String filename) {
        return new ImageIcon(Objects.requireNonNull(Tagger.class.getResource("images / " + filename)));
    }

    /**
     * Gets a localized string from the resource bundle.
     *
     * @param key resource key
     * @return localized string
     */
    public static String getString(String key) {
        return RESOURCE_BUNDLE.getString(key);
    }

    /**
     * Returns the application version identifier.
     *
     * @return version number
     */
    public static int getVersion() {
        return VERSION;
    }

    /**
     * Gets the mnemonic key code for a menu item from resource bundle.
     *
     * @param key resource key
     * @return key code, or -1 if not found
     */
    public static int getMnemonic(String key) {
        try {
            return KeyEvent.class.getField("VK_" + getString(key)).getInt(null);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Failed to get mnemonic for key: " + key, e);
            return -1;
        }
    }

    /**
     * Main entry point for the application. Launches the modern UI on the EDT.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Tagger().setVisible(true));
    }

    /**
     * Initializes all application actions and stores them in the actions map.
     */
    private void initializeActions() {
        actions.put("close", new CloseAction(this));
        actions.put("closeAll", new CloseAllAction(this));
        actions.put("copy", new CopyAction());
        actions.put("cut", new CutAction());
        actions.put("delete", new DeleteAction());
        actions.put("exportArtwork", new ExportArtworkAction(this));
        actions.put("exportTags", new ExportTagsAction(this));
        actions.put("importArtwork", new ImportArtworkAction(this));
        actions.put("importTags", new ImportTagsAction(this));
        actions.put("open", new OpenAction(this));
        actions.put("paste", new PasteAction());
        actions.put("redo", new RedoAction(this));
        actions.put("removeArtwork", new RemoveArtworkAction(this));
        actions.put("save", new SaveAction(this));
        actions.put("saveAll", new SaveAllAction(this));
        actions.put("saveAs", new SaveAsAction(this));
        actions.put("selectAll", new SelectAllAction());
        actions.put("undo", new UndoAction(this));
    }

    /**
     * Initializes file choosers for open/save, import/export, and artwork operations.
     *
     * @param config application configuration with directory paths
     */
    private void initializeFileChoosers(TaggerConfig config) {
        openSaveChooser = new JFileChooser(config.lastOpenSaveDir());
        openSaveChooser.setAcceptAllFileFilterUsed(false);
        openSaveChooser.setFileFilter(MPEG4_FILTER);
        importExportChooser = new JFileChooser(config.lastImportExportDir());
        importExportChooser.setAcceptAllFileFilterUsed(false);
        importExportChooser.addChoosableFileFilter(TAG_ARCHIVE_FILTER);
        importExportChooser.addChoosableFileFilter(XLS_FILTER);
        importExportChooser.addChoosableFileFilter(XML_FILTER);
        importExportChooser.setFileFilter(TAG_ARCHIVE_FILTER);
        importExportChooser.setMultiSelectionEnabled(false);
        artworkChooser = new JFileChooser(config.lastArtworkDir());
        artworkChooser.setAcceptAllFileFilterUsed(false);
        artworkChooser.addChoosableFileFilter(IMAGE_FILTER);
        artworkChooser.addChoosableFileFilter(JPEG_FILTER);
        artworkChooser.addChoosableFileFilter(PNG_FILTER);
        artworkChooser.setFileFilter(IMAGE_FILTER);
        artworkChooser.setMultiSelectionEnabled(true);
        importExportChooser.addPropertyChangeListener("fileFilterChanged", e -> updateFileChooserExtension(importExportChooser));
        artworkChooser.addPropertyChangeListener("fileFilterChanged", e -> updateFileChooserExtension(artworkChooser));
    }

    /**
     * Initializes the main UI including menus, tab manager, and progress indicators.
     */
    private void initializeUI() {
        var menuBar = new JMenuBar();
        setJMenuBar(menuBar);
        createFileMenu(menuBar);
        createEditMenu(menuBar);
        createArtworkMenu(menuBar);
        createOptionsMenu(menuBar);
        createHelpMenu(menuBar);
        var main = new JPanel(new BorderLayout());
        new FileDrop(main, null, (OpenAction) actions.get("open"));
        add(main);
        tabManager = new XTabbedPane(this);
        tabManager.addChangeListener(this);
        main.add(tabManager, BorderLayout.CENTER);
        var progressPanel = new JPanel(new BorderLayout());
        main.add(progressPanel, BorderLayout.SOUTH);
        progressBar = new JProgressBar(0, 100);
        progressBar.setStringPainted(true);
        progressPanel.add(progressBar, BorderLayout.EAST);
        progressLabel = new JLabel();
        progressPanel.add(progressLabel, BorderLayout.WEST);
        editPopup = createEditPopup();
    }

    /**
     * Creates and populates the File menu.
     *
     * @param menuBar the menu bar to add the menu to
     */
    private void createFileMenu(JMenuBar menuBar) {
        var fileMenu = new JMenu(getString("file.menu.label"));
        fileMenu.setMnemonic(getMnemonic("file.menu.mnemonic"));
        menuBar.add(fileMenu);
        fileMenu.add(actions.get("open"));
        fileMenu.addSeparator();
        fileMenu.add(actions.get("close"));
        fileMenu.add(actions.get("closeAll"));
        fileMenu.addSeparator();
        fileMenu.add(actions.get("save"));
        fileMenu.add(actions.get("saveAll"));
        fileMenu.add(actions.get("saveAs"));
        fileMenu.addSeparator();
        fileMenu.add(actions.get("importTags"));
        fileMenu.add(actions.get("exportTags"));
        fileMenu.addSeparator();
        fileMenu.add(new ExitAction());
    }

    /**
     * Creates and populates the Edit menu.
     *
     * @param menuBar the menu bar to add the menu to
     */
    private void createEditMenu(JMenuBar menuBar) {
        var editMenu = new JMenu(getString("edit.menu.label"));
        editMenu.setMnemonic(getMnemonic("edit.menu.mnemonic"));
        menuBar.add(editMenu);
        editMenu.add(actions.get("undo"));
        editMenu.add(actions.get("redo"));
        editMenu.addSeparator();
        editMenu.add(actions.get("cut"));
        editMenu.add(actions.get("copy"));
        editMenu.add(actions.get("paste"));
        editMenu.add(actions.get("delete"));
        editMenu.addSeparator();
        editMenu.add(actions.get("selectAll"));
    }

    /**
     * Creates and populates the Artwork menu.
     *
     * @param menuBar the menu bar to add the menu to
     */
    private void createArtworkMenu(JMenuBar menuBar) {
        var artworkMenu = new JMenu(getString("artwork.menu.label"));
        artworkMenu.setMnemonic(getMnemonic("artwork.menu.mnemonic"));
        menuBar.add(artworkMenu);
        artworkMenu.add(actions.get("importArtwork"));
        artworkMenu.add(actions.get("exportArtwork"));
        artworkMenu.add(actions.get("removeArtwork"));
    }

    /**
     * Creates and populates the Options menu.
     *
     * @param menuBar the menu bar to add the menu to
     */
    private void createOptionsMenu(JMenuBar menuBar) {
        var optionsMenu = new JMenu(getString("options.menu.label"));
        optionsMenu.setMnemonic(getMnemonic("options.menu.mnemonic"));
        menuBar.add(optionsMenu);
        optionsMenu.add(new CloseOnSaveOption());
        optionsMenu.add(new GleanInfoOption());
        optionsMenu.add(new LanguageOption());
    }

    /**
     * Creates and populates the Help menu.
     *
     * @param menuBar the menu bar to add the menu to
     */
    private void createHelpMenu(JMenuBar menuBar) {
        var helpMenu = new JMenu(getString("help.menu.label"));
        helpMenu.setMnemonic(getMnemonic("help.menu.mnemonic"));
        menuBar.add(helpMenu);
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            helpMenu.add(new GoToSiteAction(this));
        }
        helpMenu.add(new CheckForUpdatesAction(this));
        helpMenu.addSeparator();
        helpMenu.add(new AboutAction(this));
    }

    /**
     * Creates the right-click context menu for editing operations.
     *
     * @return configured popup menu
     */
    private JPopupMenu createEditPopup() {
        var popup = new JPopupMenu();
        popup.add(actions.get("undo"));
        popup.add(actions.get("redo"));
        popup.addSeparator();
        popup.add(actions.get("cut"));
        popup.add(actions.get("copy"));
        popup.add(actions.get("paste"));
        popup.add(actions.get("delete"));
        popup.addSeparator();
        popup.add(actions.get("selectAll"));
        return popup;
    }

    /**
     * Shows the import artwork dialog and returns selected files as Optional.
     *
     * @return Optional containing array of selected artwork files, or empty if cancelled
     */
    public Optional<File[]> showImportArtworkDialog() {
        artworkChooser.setDialogTitle(getString("import_artwork.dialog.title"));
        artworkChooser.setMultiSelectionEnabled(true);
        return switch (artworkChooser.showOpenDialog(this)) {
            case JFileChooser.APPROVE_OPTION -> Optional.of(artworkChooser.getSelectedFiles());
            default -> Optional.empty();
        };
    }

    /**
     * Shows the export artwork dialog and returns the selected file as Optional.
     *
     * @return Optional containing selected file, or empty if cancelled
     */
    public Optional<File> showExportArtworkDialog() {
        artworkChooser.setDialogTitle(getString("export_artwork.dialog.title"));
        artworkChooser.setMultiSelectionEnabled(false);
        var prevFile = artworkChooser.getSelectedFile();
        updateFileChooserExtension(artworkChooser);
        var result = switch (artworkChooser.showSaveDialog(this)) {
            case JFileChooser.APPROVE_OPTION -> Optional.of(artworkChooser.getSelectedFile());
            default -> {
                artworkChooser.setSelectedFile(prevFile);
                yield Optional.empty();
            }
        };
        return result;
    }

    /**
     * Shows the open file dialog and returns selected files as Optional.
     *
     * @return Optional containing array of selected files, or empty if cancelled
     */
    public Optional<File[]> showOpenDialog() {
        openSaveChooser.setDialogTitle(getString("open.dialog.title"));
        openSaveChooser.setMultiSelectionEnabled(true);
        return switch (openSaveChooser.showOpenDialog(this)) {
            case JFileChooser.APPROVE_OPTION -> Optional.of(openSaveChooser.getSelectedFiles());
            default -> Optional.empty();
        };
    }

    /**
     * Shows the save as dialog and returns the selected file as Optional.
     *
     * @return Optional containing selected file, or empty if cancelled
     */
    public Optional<File> showSaveAsDialog() {
        openSaveChooser.setDialogTitle(getString("save_as.dialog.title"));
        openSaveChooser.setMultiSelectionEnabled(false);
        var prevFile = openSaveChooser.getSelectedFile();
        openSaveChooser.setSelectedFile(getSelectedTab().getFile());
        var result = switch (openSaveChooser.showSaveDialog(this)) {
            case JFileChooser.APPROVE_OPTION -> Optional.of(openSaveChooser.getSelectedFile());
            default -> {
                openSaveChooser.setSelectedFile(prevFile);
                yield Optional.empty();
            }
        };
        return result;
    }

    /**
     * Shows the import tags dialog and returns the selected file as Optional.
     *
     * @return Optional containing selected file, or empty if cancelled
     */
    public Optional<File> showImportTagsDialog() {
        importExportChooser.setDialogTitle(getString("import_tags.dialog.title"));
        return switch (importExportChooser.showOpenDialog(this)) {
            case JFileChooser.APPROVE_OPTION -> Optional.of(importExportChooser.getSelectedFile());
            default -> Optional.empty();
        };
    }

    /**
     * Shows the export tags dialog and returns the selected file as Optional.
     *
     * @return Optional containing selected file, or empty if cancelled
     */
    public Optional<File> showExportTagsDialog() {
        importExportChooser.setDialogTitle(getString("export_tags.dialog.title"));
        var prevFile = importExportChooser.getSelectedFile();
        updateFileChooserExtension(importExportChooser);
        var result = switch (importExportChooser.showSaveDialog(this)) {
            case JFileChooser.APPROVE_OPTION -> Optional.of(importExportChooser.getSelectedFile());
            default -> {
                importExportChooser.setSelectedFile(prevFile);
                yield Optional.empty();
            }
        };
        return result;
    }

    /**
     * Updates the file chooser's selected file extension based on the current filter.
     *
     * @param chooser the file chooser to update
     */
    private void updateFileChooserExtension(JFileChooser chooser) {
        var filter = chooser.getFileFilter();
        if (filter instanceof FileNameExtensionFilter fnef && fnef.getExtensions().length > 0) {
            var currentFile = chooser.getSelectedFile();
            if (currentFile != null) {
                var newFile = resolveFile(currentFile, fnef.getExtensions()[0]);
                chooser.setSelectedFile(newFile);
            }
        }
    }

    /**
     * Applies the value of a field to all open tabs using parallel streams.
     *
     * @param field the field component to copy from
     */
    public void applyToAll(Component field) {
        var data = getInput(field);
        tabs.parallelStream().forEach(tab -> {
            setInput(tab.getField(field.getName()), data);
            tab.setSaved(false);
        });
    }

    /**
     * Adds a tab to the application and updates undo/redo actions.
     *
     * @param tab the tab to add
     */
    public void addTab(Tab tab) {
        tabManager.addTab(tab.getFile().getName(), tab);
        tabManager.setTabComponentAt(tabManager.indexOfComponent(tab), tab.getClosePanel());
        tabs.add(tab);
        updateUndoRedoActions();
        tab.setUndoOn(true);
    }

    /**
     * Removes all tabs from the application and disables actions.
     */
    public void removeAllTabs() {
        tabs.clear();
        tabManager.removeAll();
        updateUndoRedoActions();
        setActionsEnabled(false);
    }

    /**
     * Removes a specific tab from the application and updates actions.
     *
     * @param tab the tab to remove
     */
    public void removeTab(Tab tab) {
        tabs.remove(tab);
        tabManager.remove(tab);
        updateUndoRedoActions();
        if (tabs.isEmpty()) {
            setActionsEnabled(false);
        }
    }

    /**
     * Updates the enabled state of undo and redo actions.
     */
    private void updateUndoRedoActions() {
        ((UndoAction) actions.get("undo")).update();
        ((RedoAction) actions.get("redo")).update();
    }

    /**
     * Returns all open tabs as an array.
     *
     * @return array of open tabs
     */
    public Tab[] getTabs() {
        return tabs.toArray(Tab[]::new);
    }

    /**
     * Adds editing listeners to a text component for edit actions and popup menu.
     *
     * @param component the text component
     */
    public void addListeners(JTextComponent component) {
        var copyAction = (CopyAction) actions.get("copy");
        var cutAction = (CutAction) actions.get("cut");
        var deleteAction = (DeleteAction) actions.get("delete");
        var pasteAction = (PasteAction) actions.get("paste");
        var selectAllAction = (SelectAllAction) actions.get("selectAll");
        component.addCaretListener(copyAction);
        component.addFocusListener(copyAction);
        component.addCaretListener(cutAction);
        component.addFocusListener(cutAction);
        component.addCaretListener(deleteAction);
        component.addFocusListener(pasteAction);
        component.addFocusListener(selectAllAction);
        component.addMouseListener(popupListener);
    }

    /**
     * Enables or disables editing actions based on application state.
     *
     * @param enabled true to enable actions, false to disable
     */
    public void setActionsEnabled(boolean enabled) {
        actions.values().forEach(action -> {
            if (!(action instanceof CopyAction || action instanceof CutAction || action instanceof DeleteAction || action instanceof PasteAction || action instanceof SelectAllAction)) {
                action.setEnabled(enabled);
            }
        });
        if (enabled) {
            ((ExportArtworkAction) actions.get("exportArtwork")).update();
            ((RemoveArtworkAction) actions.get("removeArtwork")).update();
        }
    }

    /**
     * Handles tab state changes and updates relevant actions.
     *
     * @param e the change event
     */
    @Override
    public void stateChanged(ChangeEvent e) {
        ((ExportArtworkAction) actions.get("exportArtwork")).update();
        ((RedoAction) actions.get("redo")).update();
        ((RemoveArtworkAction) actions.get("removeArtwork")).update();
        ((UndoAction) actions.get("undo")).update();
    }

    /**
     * Shows an error dialog with the given message and logs it.
     *
     * @param message error message
     */
    public void showError(String message) {
        LOGGER.log(Level.SEVERE, message);
        JOptionPane.showMessageDialog(this, message, getString("error.dialog.title"), JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Shows an error dialog, logs the exception, and writes it to a log file.
     *
     * @param message error message
     * @param e the exception to log
     */
    public void showError(String message, Exception e) {
        LOGGER.log(Level.SEVERE, message, e);
        showError(message);
        try {
            var logPath = Path.of("log.txt");
            var errorInfo = """
                    %s: %s
                    Stack trace:
                    %s
                    """.formatted(e.getClass().getSimpleName(), e.getMessage(), Arrays.stream(e.getStackTrace()).map(Object::toString).collect(Collectors.joining(System.lineSeparator())));
            Files.writeString(logPath, errorInfo);
        } catch (IOException ioException) {
            LOGGER.log(Level.WARNING, "Failed to write error log", ioException);
        }
    }

    /**
     * Sets the progress bar and label for file operations.
     *
     * @param file the file being processed, or null to clear progress
     * @param percent progress percentage (0-100)
     */
    public void setProgress(File file, int percent) {
        if (file = = null) {
            progressLabel.setText(" ");
            progressBar.setString(null);
            progressBar.setValue(0);
        } else {
            progressLabel.setText(MessageFormat.format(getString("progress_bar.label"), file.getName()));
            progressBar.setString(percent + "%");
            progressBar.setValue(percent);
        }
    }

    /**
     * Returns the artwork file chooser.
     *
     * @return artwork chooser
     */
    public JFileChooser getArtworkChooser() {
        return artworkChooser;
    }

    /**
     * Returns the import/export file chooser.
     *
     * @return import/export chooser
     */
    public JFileChooser getImportExportChooser() {
        return importExportChooser;
    }

    /**
     * Returns the undo action instance.
     *
     * @return undo action
     */
    public UndoAction getUndoAction() {
        return (UndoAction) actions.get("undo");
    }

    /**
     * Returns the redo action instance.
     *
     * @return redo action
     */
    public RedoAction getRedoAction() {
        return (RedoAction) actions.get("redo");
    }

    /**
     * Returns the export artwork action instance.
     *
     * @return export artwork action
     */
    public ExportArtworkAction getExportArtworkAction() {
        return (ExportArtworkAction) actions.get("exportArtwork");
    }

    /**
     * Returns the import artwork action instance.
     *
     * @return import artwork action
     */
    public ImportArtworkAction getImportArtworkAction() {
        return (ImportArtworkAction) actions.get("importArtwork");
    }

    /**
     * Returns the remove artwork action instance.
     *
     * @return remove artwork action
     */
    public RemoveArtworkAction getRemoveArtworkAction() {
        return (RemoveArtworkAction) actions.get("removeArtwork");
    }

    /**
     * Returns the save action instance.
     *
     * @return save action
     */
    public SaveAction getSaveAction() {
        return (SaveAction) actions.get("save");
    }

    /**
     * Returns the import tags action instance.
     *
     * @return import tags action
     */
    public ImportTagsAction getImportTagsAction() {
        return (ImportTagsAction) actions.get("importTags");
    }

    /**
     * Returns the currently selected tab.
     *
     * @return selected tab, or null if none
     */
    public Tab getSelectedTab() {
        return (Tab) tabManager.getSelectedComponent();
    }

    /**
     * Sets the selected tab in the tab manager and updates actions.
     *
     * @param tab the tab to select
     */
    public void setSelectedTab(Tab tab) {
        tabManager.setSelectedComponent(tab);
        updateUndoRedoActions();
    }

    /**
     * Handles window closing event, saving configuration and preferences.
     *
     * @param e the window event
     */
    @Override
    public void windowClosing(WindowEvent e) {
        var config = new TaggerConfig(getWidth(), getHeight(), getLocation().x, getLocation().y, getExtendedState() = = JFrame.MAXIMIZED_BOTH, artworkChooser.getCurrentDirectory().getAbsolutePath(), importExportChooser.getCurrentDirectory().getAbsolutePath(), openSaveChooser.getCurrentDirectory().getAbsolutePath());
        try {
            config.save();
            OPTIONS.flush();
        } catch (BackingStoreException ex) {
            showError(getString("error.preferences"), ex);
        }
    }

    @Override
    public void windowActivated(WindowEvent e) {
    }

    @Override
    public void windowClosed(WindowEvent e) {
    }

    @Override
    public void windowDeactivated(WindowEvent e) {
    }

    @Override
    public void windowDeiconified(WindowEvent e) {
    }

    @Override
    public void windowIconified(WindowEvent e) {
    }

    @Override
    public void windowOpened(WindowEvent e) {
    }

    /**
     * Configuration record for storing application window state and directory preferences.
     */
    public record TaggerConfig(int width, int height, int x, int y, boolean maximized, String lastOpenSaveDir,
                               String lastImportExportDir, String lastArtworkDir) {
        /**
         * Loads configuration from preferences with default values.
         *
         * @return loaded configuration
         */
        public static TaggerConfig load() {
            return new TaggerConfig(OPTIONS.getInt("width", 425), OPTIONS.getInt("height", 820), OPTIONS.getInt("x", 100), OPTIONS.getInt("y", 100), OPTIONS.getBoolean("maximized", false), OPTIONS.get("lastOpenSaveDir", System.getProperty("user.home")), OPTIONS.get("lastImportExportDir", System.getProperty("user.home")), OPTIONS.get("lastArtworkDir", System.getProperty("user.home")));
        }

        /**
         * Saves configuration to preferences.
         */
        public void save() {
            OPTIONS.putInt("width", width);
            OPTIONS.putInt("height", height);
            OPTIONS.putInt("x", x);
            OPTIONS.putInt("y", y);
            OPTIONS.putBoolean("maximized", maximized);
            OPTIONS.put("lastOpenSaveDir", lastOpenSaveDir);
            OPTIONS.put("lastImportExportDir", lastImportExportDir);
            OPTIONS.put("lastArtworkDir", lastArtworkDir);
        }
    }
}

/**
 * Extension class that permits further subclassing of Tagger for custom implementations.
 */
non - sealed class TaggerExtension extends Tagger {
}
