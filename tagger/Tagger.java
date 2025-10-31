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
 * Main application class for the TaggerJava6 metadata editor.
 * 
 * Tagger is a comprehensive audio file metadata editing application that allows users
 * to edit ID3 tags and other metadata information for MPEG-4 audio files. The application
 * provides a tabbed interface where each tab represents an open audio file, with various
 * metadata fields that can be edited and saved.
 * 
 * Key Features:
 * - Support for MPEG-4 audio formats (M4A, M4B, M4P, M4V, MP4)
 * - Artwork management (import, export, remove)
 * - Batch operations for multiple files
 * - Undo/Redo functionality for editing operations
 * - Localization support for multiple languages
 * - AtomicParsley integration for metadata manipulation
 * - Drag and drop file support
 * 
 * The application uses a tabbed interface with each tab containing metadata fields
 * for a specific audio file. Users can open multiple files simultaneously and
 * switch between them using the tab interface.
 * 
 * @see Tab
 * @see AtomicParsley
 * @see TaggerModern
 */
class Tagger extends JFrame implements ChangeListener, WindowListener {
    /** Application preferences storage */
    static final Preferences OPTIONS = Preferences.userNodeForPackage(Tagger.class);
    
    /** Current application locale based on user preferences */
    static final Locale LOCALE = new Locale(OPTIONS.get("language", "en"));
    
    /** Resource bundle for internationalization */
    static final ResourceBundle RESOURCE_BUNDLE = ResourceBundle.getBundle("tagger / i18n", LOCALE);
    
    /** File filter for JPEG image files */
    static final FileNameExtensionFilter JPEG_FILTER = new FileNameExtensionFilter(getString("filter.jpeg") + "( * .jpg; * .jpeg)", new String[]{"jpg", "jpeg"});
    
    /** File filter for MPEG-4 audio/video files */
    static final FileNameExtensionFilter MPEG4_FILTER = new FileNameExtensionFilter(getString("filter.mpeg - 4") + "( * .m4a; * .m4b; * .m4p; * .m4v; * .mp4)", new String[]{"m4a", "m4b", "m4p", "m4v", "mp4"});
    
    /** File filter for PNG image files */
    static final FileNameExtensionFilter PNG_FILTER = new FileNameExtensionFilter(getString("filter.png") + "( * .png)", new String[]{"png"});
    
    /** Combined file filter for all supported image formats */
    static final FileNameExtensionFilter IMAGE_FILTER = getSuperFilter("filter.images", new FileNameExtensionFilter[]{JPEG_FILTER, PNG_FILTER});
    
    /** File filter for XML files */
    static final FileNameExtensionFilter XML_FILTER = new FileNameExtensionFilter(getString("filter.xml") + "( * .xml)", new String[]{"xml"});
    
    /** File filter for Excel files */
    static final FileNameExtensionFilter XLS_FILTER = new FileNameExtensionFilter(getString("filter.xls") + "( * .xls)", new String[]{"xls"});
    
    /** Combined file filter for tag archive formats */
    static final FileNameExtensionFilter TAG_ARCHIVE_FILTER = getSuperFilter("filter.tag_archives", new FileNameExtensionFilter[]{XML_FILTER, XLS_FILTER});
    
    /** File filter for JavaScript files */
    static final FileNameExtensionFilter JS_FILTER = new FileNameExtensionFilter(null, new String[]{"js"});
    
    /** Application version identifier */
    private static final int VERSION = 20070429;

    static {
        Locale.setDefault(LOCALE);
    }

    private final CloseAction myCloseAction;
    private final CloseAllAction myCloseAllAction;
    private final CopyAction myCopyAction;
    private final CutAction myCutAction;
    private final DeleteAction myDeleteAction;
    private final ExportArtworkAction myExportArtworkAction;
    private final ExportTagsAction myExportTagsAction;
    private final ImportArtworkAction myImportArtworkAction;
    private final ImportTagsAction myImportTagsAction;
    private final OpenAction myOpenAction;
    private final PasteAction myPasteAction;
    private final RedoAction myRedoAction;
    private final RemoveArtworkAction myRemoveArtworkAction;
    private final SaveAction mySaveAction;
    private final SaveAllAction mySaveAllAction;
    private final SaveAsAction mySaveAsAction;
    private final SelectAllAction mySelectAllAction;
    private final UndoAction myUndoAction;
    private final JPopupMenu myEditPopup;
    private final JFileChooser myOpenSaveChooser;
    private final JFileChooser myImportExportChooser;
    private final JFileChooser myArtworkChooser;
    private final JProgressBar myProgressBar;
    private final JLabel myProgressLabel;
    private final XTabbedPane myTabManager;
    private final ArrayList<Tab> myTabs;
    private final MouseAdapter myPopupListener = new MouseAdapter() {
        public void mouseClicked(MouseEvent e) {
            if (e.isPopupTrigger()) Tagger.this.myEditPopup.show((Component) e.getSource(), e.getX() + 5, e.getY() + 5);
        }

        public void mouseReleased(MouseEvent e) {
            if (e.isPopupTrigger()) Tagger.this.myEditPopup.show((Component) e.getSource(), e.getX() + 5, e.getY() + 5);
        }
    };

    /**
     * Constructs the Tagger application, initializing UI, actions, menus, and file choosers.
     * Sets up the main window, menu bar, tabbed pane, and all editing actions.
     */
    private Tagger() {
        super("Tagger");
        setSize(OPTIONS.getInt("width", 425), OPTIONS.getInt("height", 820));
        setLocation(OPTIONS.getInt("x", (getLocation()).x), OPTIONS.getInt("y", (getLocation()).y));
        if (OPTIONS.getBoolean("maximized", false)) {
            setExtendedState(6);
        }
        setIconImage(getImage("icon.png").getImage());
        setDefaultCloseOperation(3);
        setDefaultLookAndFeelDecorated(true);
        addWindowListener(this);
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
        }
        this.myCloseAction = new CloseAction(this);
        this.myCloseAllAction = new CloseAllAction(this);
        this.myCopyAction = new CopyAction();
        this.myCutAction = new CutAction();
        this.myDeleteAction = new DeleteAction();
        this.myExportArtworkAction = new ExportArtworkAction(this);
        this.myExportTagsAction = new ExportTagsAction(this);
        this.myImportArtworkAction = new ImportArtworkAction(this);
        this.myImportTagsAction = new ImportTagsAction(this);
        this.myOpenAction = new OpenAction(this);
        this.myPasteAction = new PasteAction();
        this.myRedoAction = new RedoAction(this);
        this.myRemoveArtworkAction = new RemoveArtworkAction(this);
        this.mySaveAction = new SaveAction(this);
        this.mySaveAllAction = new SaveAllAction(this);
        this.mySaveAsAction = new SaveAsAction(this);
        this.mySelectAllAction = new SelectAllAction();
        this.myUndoAction = new UndoAction(this);
        this.myOpenSaveChooser = new JFileChooser(OPTIONS.get("lastOpenSaveDir", null));
        this.myOpenSaveChooser.setAcceptAllFileFilterUsed(false);
        this.myOpenSaveChooser.setFileFilter(MPEG4_FILTER);
        this.myImportExportChooser = new JFileChooser(OPTIONS.get("lastImportExportDir", null));
        this.myImportExportChooser.setAcceptAllFileFilterUsed(false);
        this.myImportExportChooser.addChoosableFileFilter(TAG_ARCHIVE_FILTER);
        this.myImportExportChooser.addChoosableFileFilter(XLS_FILTER);
        this.myImportExportChooser.addChoosableFileFilter(XML_FILTER);
        this.myImportExportChooser.setFileFilter(TAG_ARCHIVE_FILTER);
        this.myImportExportChooser.setMultiSelectionEnabled(false);
        this.myImportExportChooser.addPropertyChangeListener("fileFilterChanged", new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent e) {
                FileNameExtensionFilter filter = (FileNameExtensionFilter) Tagger.this.myImportExportChooser.getFileFilter();
                File suggest = new File(Tagger.this.myImportExportChooser.getCurrentDirectory().getAbsolutePath() + " / " + Tagger.this.getSelectedTab().getFile().getName() + "." + filter.getExtensions()[0]);
                Tagger.this.myImportExportChooser.setSelectedFile(suggest);
            }
        });
        this.myArtworkChooser = new JFileChooser(OPTIONS.get("lastArtworkDir", null));
        this.myArtworkChooser.setAcceptAllFileFilterUsed(false);
        this.myArtworkChooser.addChoosableFileFilter(IMAGE_FILTER);
        this.myArtworkChooser.addChoosableFileFilter(PNG_FILTER);
        this.myArtworkChooser.addChoosableFileFilter(JPEG_FILTER);
        this.myArtworkChooser.setFileFilter(IMAGE_FILTER);
        this.myArtworkChooser.setAccessory(new ImagePreview(this.myArtworkChooser));
        this.myArtworkChooser.addPropertyChangeListener("fileFilterChanged", new PropertyChangeListener() {
            public void propertyChange(PropertyChangeEvent e) {
                FileNameExtensionFilter filter = (FileNameExtensionFilter) Tagger.this.myArtworkChooser.getFileFilter();
                File suggest = new File(Tagger.this.myArtworkChooser.getCurrentDirectory().getAbsolutePath() + " / " + Tagger.this.getSelectedTab().getFile().getName() + "." + filter.getExtensions()[0]);
                Tagger.this.myArtworkChooser.setSelectedFile(suggest);
            }
        });
        JMenuBar menuBar = new JMenuBar();
        setJMenuBar(menuBar);
        JMenu fileMenu = new JMenu(getString("file.menu.label"));
        fileMenu.setMnemonic(getMnemonic("file.menu.mnemonic"));
        menuBar.add(fileMenu);
        fileMenu.add(this.myOpenAction);
        fileMenu.add(this.myCloseAction);
        fileMenu.add(this.myCloseAllAction);
        fileMenu.addSeparator();
        fileMenu.add(this.mySaveAction);
        fileMenu.add(this.mySaveAsAction);
        fileMenu.add(this.mySaveAllAction);
        fileMenu.addSeparator();
        fileMenu.add(this.myImportTagsAction);
        fileMenu.add(this.myExportTagsAction);
        fileMenu.addSeparator();
        fileMenu.add(new ExitAction(this));
        JMenu editMenu = new JMenu(getString("edit.menu.label"));
        editMenu.setMnemonic(getMnemonic("edit.menu.mnemonic"));
        menuBar.add(editMenu);
        editMenu.add(this.myUndoAction);
        editMenu.add(this.myRedoAction);
        editMenu.addSeparator();
        editMenu.add(this.myCutAction);
        editMenu.add(this.myCopyAction);
        editMenu.add(this.myPasteAction);
        editMenu.add(this.myDeleteAction);
        editMenu.addSeparator();
        editMenu.add(this.mySelectAllAction);
        this.myEditPopup = new JPopupMenu();
        this.myEditPopup.add(this.myUndoAction);
        this.myEditPopup.add(this.myRedoAction);
        this.myEditPopup.addSeparator();
        this.myEditPopup.add(this.myCutAction);
        this.myEditPopup.add(this.myCopyAction);
        this.myEditPopup.add(this.myPasteAction);
        this.myEditPopup.add(this.myDeleteAction);
        this.myEditPopup.addSeparator();
        this.myEditPopup.add(this.mySelectAllAction);
        JMenu artworkMenu = new JMenu(getString("artwork.menu.label"));
        artworkMenu.setMnemonic(getMnemonic("artwork.menu.mnemonic"));
        menuBar.add(artworkMenu);
        artworkMenu.add(this.myImportArtworkAction);
        artworkMenu.add(this.myExportArtworkAction);
        artworkMenu.add(this.myRemoveArtworkAction);
        JMenu optionsMenu = new JMenu(getString("options.menu.label"));
        optionsMenu.setMnemonic(getMnemonic("options.menu.mnemonic"));
        menuBar.add(optionsMenu);
        optionsMenu.add(new CloseOnSaveOption());
        optionsMenu.add(new GleanInfoOption());
        optionsMenu.add(new LanguageOption());
        JMenu helpMenu = new JMenu(getString("help.menu.label"));
        helpMenu.setMnemonic(getMnemonic("help.menu.mnemonic"));
        menuBar.add(helpMenu);
        if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
            helpMenu.add(new GoToSiteAction(this));
        }
        helpMenu.add(new CheckForUpdatesAction(this));
        helpMenu.addSeparator();
        helpMenu.add(new AboutAction(this));
        JPanel main = new JPanel(new BorderLayout());
        new FileDrop(main, null, this.myOpenAction);
        add(main);
        this.myTabs = new ArrayList<Tab>();
        this.myTabManager = new XTabbedPane(this);
        this.myTabManager.addChangeListener(this);
        main.add(this.myTabManager, "Center");
        JPanel progressPanel = new JPanel(new BorderLayout());
        main.add(progressPanel, "South");
        this.myProgressBar = new JProgressBar(0, 100);
        this.myProgressBar.setStringPainted(true);
        progressPanel.add(this.myProgressBar, "East");
        this.myProgressLabel = new JLabel();
        progressPanel.add(this.myProgressLabel, "West");
        setActionsEnabled(false);
    }

    /**
     * Returns a combined file filter for multiple formats.
     *
     * @param key resource key for label
     * @param filters array of file filters to combine
     * @return combined file filter with all extensions
     */
    private static FileNameExtensionFilter getSuperFilter(String key, FileNameExtensionFilter... filters) {
        ArrayList<String> exts = new ArrayList<String>();
        String label = "(";
        for (FileNameExtensionFilter fnef : filters) {
            List<String> extensions = Arrays.asList(fnef.getExtensions());
            exts.addAll(extensions);
            for (String e : extensions) {
                label = label + " * ." + e + "; ";
            }
        }
        return new FileNameExtensionFilter(getString(key) + label.substring(0, label.length() - 2) + ")", exts.<String>toArray(new String[exts.size()]));
    }

    /**
     * Resolves a file to ensure it has the correct extension.
     *
     * @param file the file to resolve
     * @param ext the extension to ensure
     * @return resolved file with proper extension
     */
    static File resolveFile(File file, String ext) {
        if (file.getName().matches("\"(. + )\\.(. + )\"")) return new File(file.getAbsolutePath().replace("\"", ""));
        if (getExtension(file) = = null) {
            return new File(file.getAbsolutePath() + "." + ext);
        }
        return file;
    }

    /**
     * Returns the extension of a file.
     *
     * @param file the file
     * @return file extension, or null if none
     */
    static String getExtension(File file) {
        String ext = null;
        String s = file.getName();
        int i = s.lastIndexOf('.');
        if (i > 0 && i < s.length() - 1) {
            ext = s.substring(i + 1).toLowerCase();
        }
        return ext;
    }

    /**
     * Loads an image resource as an ImageIcon.
     *
     * @param filename image filename in resources
     * @return ImageIcon for the resource
     */
    static ImageIcon getImage(String filename) {
        return new ImageIcon(Tagger.class.getResource("images / " + filename));
    }

    /**
     * Gets the input value from a UI component.
     *
     * @param input the component
     * @return input value as string, or null if not supported
     */
    static String getInput(Component input) {
        if (input = = null) return null;
        if (input instanceof JTextComponent) return ((JTextComponent) input).getText();
        if (input instanceof ITMSField) return ((ITMSField) input).isSelected() + "";
        if (input instanceof JComboBox) return ((JComboBox) input).getSelectedItem().toString();
        if (input instanceof JCheckBox) return ((JCheckBox) input).isSelected() + "";
        if (input instanceof RatingField) return ((RatingField) input).getText();
        if (input instanceof CastField) {
            return ((CastField) input).getText();
        }
        return null;
    }

    /**
     * Gets a localized string from the resource bundle.
     *
     * @param key resource key
     * @return localized string
     */
    static String getString(String key) {
        return RESOURCE_BUNDLE.getString(key);
    }

    /**
     * Sets the value of a UI component.
     *
     * @param input the component
     * @param value the value to set
     */
    static void setInput(Component input, String value) {
        if (input = = null) return;
        if (input instanceof JTextComponent) {
            ((JTextComponent) input).setText(value);
        } else if (input instanceof ITMSField) {
            ((ITMSField) input).setText(value);
        } else if (input instanceof JComboBox) {
            ((JComboBox) input).setSelectedItem(value);
        } else if (input instanceof JCheckBox) {
            ((JCheckBox) input).setSelected(value.equals("true"));
        } else if (input instanceof RatingField) {
            ((RatingField) input).setText(value);
        } else if (input instanceof CastField) {
            ((CastField) input).setText(value);
        }
    }

    /**
     * Returns the application version identifier.
     *
     * @return version number
     */
    static int getVersion() {
        return 20070429;
    }

    /**
     * Gets the mnemonic key code for a menu item from resource bundle.
     *
     * @param key resource key
     * @return key code, or -1 if not found
     */
    static int getMnemonic(String key) {
        try {
            return KeyEvent.class.getField("VK_" + getString(key)).getInt(null);
        } catch (Exception e) {
            return -1;
        }
    }

    /**
     * Main entry point for the application. Launches the UI on the event dispatch thread.
     *
     * @param args command-line arguments (unused)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                (new Tagger()).setVisible(true);
            }
        });
    }

    /**
     * Shows the import artwork dialog and returns selected files.
     *
     * @return array of selected artwork files, or null if cancelled
     */
    File[] showImportArtworkDialog() {
        this.myArtworkChooser.setDialogTitle(getString("import_artwork.dialog.title"));
        this.myArtworkChooser.setMultiSelectionEnabled(true);
        if (this.myArtworkChooser.showOpenDialog(this) = = 0) {
            return this.myArtworkChooser.getSelectedFiles();
        }
        return null;
    }

    /**
     * Shows the export artwork dialog and returns the selected file.
     *
     * @return selected file, or null if cancelled
     */
    File showExportArtworkDialog() {
        this.myArtworkChooser.setDialogTitle("export_artwork.dialog.title");
        this.myArtworkChooser.setMultiSelectionEnabled(false);
        File prevFile = this.myArtworkChooser.getSelectedFile();
        this.myArtworkChooser.getPropertyChangeListeners("fileFilterChanged")[0].propertyChange(null);
        if (this.myArtworkChooser.showSaveDialog(this) = = 0) {
            return this.myArtworkChooser.getSelectedFile();
        }
        this.myArtworkChooser.setSelectedFile(prevFile);
        return null;
    }

    /**
     * Shows the open file dialog and returns selected files.
     *
     * @return array of selected files, or null if cancelled
     */
    File[] showOpenDialog() {
        this.myOpenSaveChooser.setDialogTitle(getString("open.dialog.title"));
        this.myOpenSaveChooser.setMultiSelectionEnabled(true);
        if (this.myOpenSaveChooser.showOpenDialog(this) = = 0) {
            return this.myOpenSaveChooser.getSelectedFiles();
        }
        return null;
    }

    /**
     * Shows the save as dialog and returns the selected file.
     *
     * @return selected file, or null if cancelled
     */
    File showSaveAsDialog() {
        this.myOpenSaveChooser.setDialogTitle(getString("save_as.dialog.title"));
        this.myOpenSaveChooser.setMultiSelectionEnabled(false);
        File prevFile = this.myOpenSaveChooser.getSelectedFile();
        this.myOpenSaveChooser.setSelectedFile(getSelectedTab().getFile());
        if (this.myOpenSaveChooser.showSaveDialog(this) = = 0) {
            return this.myOpenSaveChooser.getSelectedFile();
        }
        this.myOpenSaveChooser.setSelectedFile(prevFile);
        return null;
    }

    /**
     * Shows the import tags dialog and returns the selected file.
     *
     * @return selected file, or null if cancelled
     */
    File showImportTagsDialog() {
        this.myImportExportChooser.setDialogTitle(getString("import_tags.dialog.title"));
        if (this.myImportExportChooser.showOpenDialog(this) = = 0) {
            return this.myImportExportChooser.getSelectedFile();
        }
        return null;
    }

    /**
     * Shows the export tags dialog and returns the selected file.
     *
     * @return selected file, or null if cancelled
     */
    File showExportTagsDialog() {
        this.myImportExportChooser.setDialogTitle(getString("export_tags.dialog.title"));
        File prevFile = this.myImportExportChooser.getSelectedFile();
        this.myImportExportChooser.getPropertyChangeListeners("fileFilterChanged")[0].propertyChange(null);
        if (this.myImportExportChooser.showSaveDialog(this) = = 0) {
            return this.myImportExportChooser.getSelectedFile();
        }
        this.myImportExportChooser.setSelectedFile(prevFile);
        return null;
    }

    /**
     * Applies the value of a field to all open tabs.
     *
     * @param field the field component to copy from
     */
    void applyToAll(Component field) {
        String data = getInput(field);
        for (Tab tab : this.myTabs) {
            setInput(tab.getField(field.getName()), data);
            tab.setSaved(false);
        }
    }

    /**
     * Adds a tab to the application and updates undo/redo actions.
     *
     * @param tab the tab to add
     */
    void addTab(Tab tab) {
        this.myTabManager.addTab(tab.getFile().getName(), tab);
        this.myTabManager.setTabComponentAt(this.myTabManager.indexOfComponent(tab), tab.getClosePanel());
        this.myTabs.add(tab);
        this.myUndoAction.update();
        this.myRedoAction.update();
        tab.setUndoOn(true);
    }

    /**
     * Removes all tabs from the application and disables actions.
     */
    void removeAllTabs() {
        this.myTabs.clear();
        this.myTabManager.removeAll();
        this.myUndoAction.update();
        this.myRedoAction.update();
        setActionsEnabled(false);
    }

    /**
     * Removes a specific tab from the application and updates actions.
     *
     * @param tab the tab to remove
     */
    void removeTab(Tab tab) {
        this.myTabs.remove(tab);
        this.myTabManager.remove(tab);
        this.myUndoAction.update();
        this.myRedoAction.update();
        if (this.myTabs.size() = = 0) setActionsEnabled(false);
    }

    /**
     * Returns all open tabs as an array.
     *
     * @return array of open tabs
     */
    Tab[] getTabs() {
        return this.myTabs.<Tab>toArray(new Tab[this.myTabs.size()]);
    }

    /**
     * Adds editing listeners to a text component for edit actions and popup menu.
     *
     * @param c the text component
     */
    void addListeners(JTextComponent c) {
        c.addCaretListener(this.myCopyAction);
        c.addFocusListener(this.myCopyAction);
        c.addCaretListener(this.myCutAction);
        c.addFocusListener(this.myCutAction);
        c.addCaretListener(this.myDeleteAction);
        c.addFocusListener(this.myPasteAction);
        c.addFocusListener(this.mySelectAllAction);
        c.addMouseListener(this.myPopupListener);
    }

    /**
     * Enables or disables editing actions based on application state.
     *
     * @param enabled true to enable actions, false to disable
     */
    void setActionsEnabled(boolean enabled) {
        this.myCloseAction.setEnabled(enabled);
        this.myCloseAllAction.setEnabled(enabled);
        this.myImportArtworkAction.setEnabled(enabled);
        this.myExportArtworkAction.setEnabled(enabled);
        this.myRemoveArtworkAction.setEnabled(enabled);
        this.myExportTagsAction.setEnabled(enabled);
        this.myImportTagsAction.setEnabled(enabled);
        this.mySaveAction.setEnabled(enabled);
        this.mySaveAllAction.setEnabled(enabled);
        this.mySaveAsAction.setEnabled(enabled);
        this.myExportArtworkAction.update();
        this.myRemoveArtworkAction.update();
    }

    /**
     * Handles tab state changes and updates relevant actions.
     *
     * @param e the change event
     */
    public void stateChanged(ChangeEvent e) {
        this.myExportArtworkAction.update();
        this.myRedoAction.update();
        this.myRemoveArtworkAction.update();
        this.myUndoAction.update();
    }

    /**
     * Shows an error dialog with the given message.
     *
     * @param message error message
     */
    void showError(String message) {
        JOptionPane.showMessageDialog(this, message, getString("error.dialog.title"), 0);
    }

    /**
     * Shows an error dialog and logs the exception to a file.
     *
     * @param message error message
     * @param e the exception to log
     */
    void showError(String message, Exception e) {
        showError(message);
        EasyWriter w = null;
        try {
            w = new EasyWriter((new File("log.txt")).getAbsolutePath());
            w.println(e.toString());
            for (StackTraceElement ste : e.getStackTrace()) w.println(ste);
        } catch (Exception ex) {
        } finally {
            if (w != null) w.close();
        }
    }

    /**
     * Sets the progress bar and label for file operations.
     *
     * @param file the file being processed, or null to clear progress
     * @param percent progress percentage (0-100)
     */
    void setProgress(File file, int percent) {
        if (file = = null) {
            this.myProgressLabel.setText(" ");
            this.myProgressBar.setString(null);
            this.myProgressBar.setValue(0);
        } else {
            this.myProgressLabel.setText(MessageFormat.format(getString("progress_bar.label"), new Object[]{file.getName()}));
            this.myProgressBar.setString(percent + "%");
            this.myProgressBar.setValue(percent);
        }
    }

    /**
     * Returns the artwork file chooser.
     *
     * @return artwork chooser
     */
    JFileChooser getArtworkChooser() {
        return this.myArtworkChooser;
    }

    /**
     * Returns the undo action instance.
     *
     * @return undo action
     */
    UndoAction getUndoAction() {
        return this.myUndoAction;
    }

    /**
     * Returns the redo action instance.
     *
     * @return redo action
     */
    RedoAction getRedoAction() {
        return this.myRedoAction;
    }

    /**
     * Returns the export artwork action instance.
     *
     * @return export artwork action
     */
    ExportArtworkAction getExportArtworkAction() {
        return this.myExportArtworkAction;
    }

    /**
     * Returns the import artwork action instance.
     *
     * @return import artwork action
     */
    ImportArtworkAction getImportArtworkAction() {
        return this.myImportArtworkAction;
    }

    /**
     * Returns the remove artwork action instance.
     *
     * @return remove artwork action
     */
    RemoveArtworkAction getRemoveArtworkAction() {
        return this.myRemoveArtworkAction;
    }

    /**
     * Returns the save action instance.
     *
     * @return save action
     */
    SaveAction getSaveAction() {
        return this.mySaveAction;
    }

    /**
     * Returns the currently selected tab.
     *
     * @return selected tab, or null if none
     */
    Tab getSelectedTab() {
        return (Tab) this.myTabManager.getSelectedComponent();
    }

    /**
     * Sets the selected tab in the tab manager and updates actions.
     *
     * @param tab the tab to select
     */
    void setSelectedTab(Tab tab) {
        this.myTabManager.setSelectedComponent(tab);
        this.myUndoAction.update();
        this.myRedoAction.update();
    }

    /**
     * Handles window closing event, saving preferences and state.
     *
     * @param e the window event
     */
    public void windowClosing(WindowEvent e) {
        OPTIONS.put("lastArtworkDir", this.myArtworkChooser.getCurrentDirectory().getAbsolutePath());
        OPTIONS.put("lastImportExportDir", this.myImportExportChooser.getCurrentDirectory().getAbsolutePath());
        OPTIONS.put("lastOpenSaveDir", this.myOpenSaveChooser.getCurrentDirectory().getAbsolutePath());
        OPTIONS.putBoolean("maximized", (getExtendedState() = = 6));
        OPTIONS.putInt("width", getWidth());
        OPTIONS.putInt("height", getHeight());
        OPTIONS.putInt("x", (getLocation()).x);
        OPTIONS.putInt("y", (getLocation()).y);
        try {
            OPTIONS.flush();
        } catch (Exception ex) {
            showError(getString("error.preferences"), ex);
        }
    }

    public void windowActivated(WindowEvent e) {
    }

    public void windowClosed(WindowEvent e) {
    }

    public void windowDeactivated(WindowEvent e) {
    }

    public void windowDeiconified(WindowEvent e) {
    }

    public void windowIconified(WindowEvent e) {
    }

    public void windowOpened(WindowEvent e) {
    }

    /**
     * Returns the import/export file chooser.
     *
     * @return import/export chooser
     */
    JFileChooser getImportExportChooser() {
        return this.myImportExportChooser;
    }

    /**
     * Returns the import tags action instance.
     *
     * @return import tags action
     */
    ImportTagsAction getImportTagsAction() {
        return this.myImportTagsAction;
    }
}
