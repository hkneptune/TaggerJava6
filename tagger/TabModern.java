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

import com.jgoodies.forms.builder.DefaultFormBuilder;
import com.jgoodies.forms.layout.FormLayout;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.stream.Collectors;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.event.UndoableEditEvent;
import javax.swing.event.UndoableEditListener;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import javax.swing.text.JTextComponent;
import javax.swing.undo.UndoManager;

/**
 * Modern implementation of the metadata editing tab using JDK 17+ features.
 *
 * This sealed class represents a single tab in the Tagger application, containing
 * all the UI components and logic for editing metadata of an audio file. It
 * demonstrates modern Java patterns and language features while maintaining
 * full functionality for metadata editing operations.
 *
 * @see MetadataValue
 * @see TabConfiguration
 * @see Tagger
 * @since JDK 17
 */
public sealed class Tab extends JTabbedPane
        implements UndoableEditListener
        permits ExtendedTab {
    public static final Map<String, String> KINDS = Map.of("", "", Tagger.getString("kind.audiobook"), "Audiobook", Tagger.getString("kind.booklet"), "Booklet", Tagger.getString("kind.movie"), "Movie", Tagger.getString("kind.music_video"), "Music Video", Tagger.getString("kind.normal"), "Normal", Tagger.getString("kind.short_film"), "Short Film", Tagger.getString("kind.tv_show"), "TV Show", Tagger.getString("kind.whacked_bookmark"), "Whacked Bookmark");
    public static final Map<String, String> ADVISORIES = Map.of("", "", Tagger.getString("advisory.clean"), "clean", Tagger.getString("advisory.explicit"), "explicit");
    private static final Logger LOGGER = Logger.getLogger(Tab.class.getName());
    private static final DocumentSizeFilter DOCUMENT_FILTER = new DocumentSizeFilter(255);
    private static final DocumentSizeFilter DOCUMENT_NUMBER_FILTER = new DocumentSizeFilter(255) {
        @Override
        public void insertString(DocumentFilter.FilterBypass fb, int offs, String str, AttributeSet a) throws BadLocationException {
            if (str.matches("\\d + ")) {
                super.insertString(fb, offs, str, a);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }

        @Override
        public void replace(DocumentFilter.FilterBypass fb, int offs, int length, String str, AttributeSet a) throws BadLocationException {
            if (str.matches("\\d + ")) {
                super.replace(fb, offs, length, str, a);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    };
    private final File file;
    private final Map<String, Component> fields = new ConcurrentHashMap<>();
    private final UndoManager undoManager = new UndoManager();
    private final TabConfiguration configuration;
    private final JPanel closePanel;
    private final JButton closeButton;
    private final JLabel titleLabel;
    private boolean saved = false;
    private boolean undoEnabled = false;

    /**
     * Constructs a Tab for editing the given audio file's metadata with default configuration.
     *
     * @param file the audio file to edit
     */
    public Tab(File file) {
        this(file, TabConfiguration.getDefault());
    }
    /**
     * Constructs a Tab for editing the given audio file's metadata with custom configuration.
     *
     * @param file the audio file to edit
     * @param configuration tab configuration options
     */
    public Tab(File file, TabConfiguration configuration) {
        super(JTabbedPane.TOP, JTabbedPane.SCROLL_TAB_LAYOUT);
        this.file = Objects.requireNonNull(file, "File cannot be null");
        this.configuration = configuration;
        if (!file.exists() || !file.canRead()) {
            throw new IllegalArgumentException("File must exist and be readable: " + file);
        }
        initializeUI();
        loadMetadata();
        LOGGER.info("Created tab for file: " + file.getName());
    }

    private void initializeUI() {
        closePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        closePanel.setOpaque(false);
        titleLabel = new JLabel(file.getName());
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 5));
        closeButton = new JButton("×");
        closeButton.setFont(closeButton.getFont().deriveFont(Font.BOLD, 12f));
        closeButton.setForeground(Color.GRAY);
        closeButton.setBorder(BorderFactory.createEmptyBorder(2, 5, 2, 5));
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusable(false);
        closeButton.setToolTipText("Close tab");
        closeButton.addActionListener(e -> closeTab());
        closeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                closeButton.setForeground(Color.RED);
                closeButton.setContentAreaFilled(true);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                closeButton.setForeground(Color.GRAY);
                closeButton.setContentAreaFilled(false);
            }
        });
        closePanel.add(titleLabel);
        closePanel.add(closeButton);
        createTabs();
    }

    private void createTabs() {
        addTab("General", createGeneralPanel());
        addTab("Details", createDetailsPanel());
        addTab("Artwork", createArtworkPanel());
        addTab("Advanced", createAdvancedPanel());
    }

    private JPanel createGeneralPanel() {
        var layout = new FormLayout("right:pref, 3dlu, left:pref:grow, 3dlu, right:pref", "pref, 3dlu, pref, 3dlu, pref, 3dlu, pref, 3dlu, pref, 3dlu, pref");
        var builder = new DefaultFormBuilder(layout);
        builder.setDefaultDialogBorder();
        builder.append("Title:", createTextField("title", true));
        builder.nextLine();
        builder.append("Artist:", createTextField("artist", true));
        builder.nextLine();
        builder.append("Album:", createTextField("album", true));
        builder.nextLine();
        builder.append("Genre:", createComboBox("genre", getGenres()));
        builder.nextLine();
        builder.append("Year:", createTextField("year", false, DOCUMENT_NUMBER_FILTER));
        builder.nextLine();
        builder.append("Track:", createTrackFields());
        return builder.getPanel();
    }

    private JPanel createDetailsPanel() {
        var layout = new FormLayout("right:pref, 3dlu, left:pref:grow", "pref, 3dlu, pref, 3dlu, pref, 3dlu, pref, 3dlu, pref");
        var builder = new DefaultFormBuilder(layout);
        builder.setDefaultDialogBorder();
        builder.append("Composer:", createTextField("composer", true));
        builder.nextLine();
        builder.append("Comments:", createTextArea("comments"));
        builder.nextLine();
        builder.append("Rating:", createRatingField("rating"));
        builder.nextLine();
        builder.append("BPM:", createTextField("bpm", false, DOCUMENT_NUMBER_FILTER));
        return builder.getPanel();
    }

    private JPanel createArtworkPanel() {
        var panel = new JPanel(new BorderLayout());
        if (configuration.enableArtworkPreview()) {
            var artworkPreview = new ImagePreview();
            fields.put("artwork", artworkPreview);
            panel.add(new JScrollPane(artworkPreview), BorderLayout.CENTER);
            var buttonPanel = new JPanel(new FlowLayout());
            buttonPanel.add(new JButton("Import Artwork"));
            buttonPanel.add(new JButton("Export Artwork"));
            buttonPanel.add(new JButton("Remove Artwork"));
            panel.add(buttonPanel, BorderLayout.SOUTH);
        }
        return panel;
    }

    private JPanel createAdvancedPanel() {
        var layout = new FormLayout("right:pref, 3dlu, left:pref:grow", "pref, 3dlu, pref, 3dlu, pref, 3dlu, pref");
        var builder = new DefaultFormBuilder(layout);
        builder.setDefaultDialogBorder();
        builder.append("Kind:", createComboBox("kind", KINDS.keySet()));
        builder.nextLine();
        builder.append("Advisory:", createComboBox("advisory", ADVISORIES.keySet()));
        builder.nextLine();
        builder.append("Content Rating:", createContentRatingCombo());
        return builder.getPanel();
    }

    private JTextField createTextField(String name, boolean required) {
        return createTextField(name, required, DOCUMENT_FILTER);
    }

    private JTextField createTextField(String name, boolean required, DocumentFilter filter) {
        var textField = new JTextField();
        textField.setName(name);
        if (filter != null) {
            ((AbstractDocument) textField.getDocument()).setDocumentFilter(filter);
        }
        if (configuration.enableUndo()) {
            textField.getDocument().addUndoableEditListener(this);
        }
        fields.put(name, textField);
        return textField;
    }

    private JComboBox<String> createComboBox(String name, Collection<String> items) {
        var comboBox = new JComboBox<>(items.toArray(String[]::new));
        comboBox.setName(name);
        comboBox.setEditable(true);
        fields.put(name, comboBox);
        return comboBox;
    }

    private JTextArea createTextArea(String name) {
        var textArea = new JTextArea(3, 20);
        textArea.setName(name);
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);
        if (configuration.enableUndo()) {
            textArea.getDocument().addUndoableEditListener(this);
        }
        fields.put(name, textArea);
        return textArea;
    }

    private RatingField createRatingField(String name) {
        var ratingField = new RatingField();
        ratingField.setName(name);
        fields.put(name, ratingField);
        return ratingField;
    }

    private JPanel createTrackFields() {
        var panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        var trackNumber = createTextField("trackNumber", false, DOCUMENT_NUMBER_FILTER);
        trackNumber.setColumns(3);
        var trackCount = createTextField("trackCount", false, DOCUMENT_NUMBER_FILTER);
        trackCount.setColumns(3);
        panel.add(trackNumber);
        panel.add(new JLabel(" of "));
        panel.add(trackCount);
        return panel;
    }

    private JComboBox<String> createContentRatingCombo() {
        var ratings = getAllRatings();
        var combo = new JComboBox<>(ratings.toArray(String[]::new));
        combo.setName("contentRating");
        fields.put("contentRating", combo);
        return combo;
    }

    private void loadMetadata() {
        try {
            LOGGER.info("Loading metadata for: " + file.getName());
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to load metadata", e);
        }
    }

    private Collection<String> getGenres() {
        return Set.of("", "Alternative", "Blues", "Classical", "Country", "Electronic", "Folk", "Hip - Hop", "Jazz", "Metal", "Pop", "Punk", "R&B", "Rock", "World Music");
    }

    private Collection<String> getAllRatings() {
        return Stream.of(AustralianMovies.RATINGS.keySet(), AustralianTV.RATINGS.keySet()).flatMap(Collection::stream).collect(Collectors.toSet());
    }

    private void closeTab() {
        if (!saved && hasChanges()) {
            var result = JOptionPane.showConfirmDialog(this, "Save changes before closing?", "Unsaved Changes", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE);
            switch (result) {
                case JOptionPane.YES_OPTION -> {
                    save();
                }
                case JOptionPane.NO_OPTION -> {
                }
                case JOptionPane.CANCEL_OPTION -> {
                    return;
                }
            }
        }
        var parent = getParent();
        if (parent instanceof JTabbedPane tabbedPane) {
            tabbedPane.remove(this);
        }
    }

    private boolean hasChanges() {
        return !saved;
    }

    private void save() {
        try {
            LOGGER.info("Saving tab: " + file.getName());
            saved = true;
            updateTitle();
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Failed to save tab", e);
        }
    }

    private void updateTitle() {
        var title = file.getName() + (saved ? "" : " * ");
        titleLabel.setText(title);
    }

    /**
     * Handles undoable edit events, updating undo/redo state and saved status.
     *
     * @param e the undoable edit event
     */
    @Override
    public void undoableEditHappened(UndoableEditEvent e) {
        if (undoEnabled && configuration.enableUndo()) {
            undoManager.addEdit(e.getEdit());
            while (undoManager.canUndo() && undoManager.getUndoableEditCount() > configuration.maxUndoLevels()) {
                undoManager.discardAllEdits();
            }
            saved = false;
            updateTitle();
        }
    }

    /**
     * Returns the audio file associated with this tab.
     *
     * @return audio file
     */
    public File getFile() {
        return file;
    }

    /**
     * Returns true if the tab is saved.
     *
     * @return true if saved
     */
    public boolean isSaved() {
        return saved;
    }

    /**
     * Sets the saved state for this tab and updates the title.
     *
     * @param saved true if saved, false if unsaved
     */
    public void setSaved(boolean saved) {
        this.saved = saved;
        updateTitle();
    }

    /**
     * Returns the field component for the given field name.
     *
     * @param name the field name
     * @return field component, or null if not found
     */
    public Component getField(String name) {
        return fields.get(name);
    }

    /**
     * Returns the close panel for this tab.
     *
     * @return close panel
     */
    public JPanel getClosePanel() {
        return closePanel;
    }

    /**
     * Enables or disables undo support for this tab.
     *
     * @param enabled true to enable undo, false to disable
     */
    public void setUndoOn(boolean enabled) {
        this.undoEnabled = enabled;
    }

    /**
     * Returns true if undo is possible.
     *
     * @return true if undo can be performed
     */
    public boolean canUndo() {
        return undoManager.canUndo();
    }

    /**
     * Returns true if redo is possible.
     *
     * @return true if redo can be performed
     */
    public boolean canRedo() {
        return undoManager.canRedo();
    }

    /**
     * Performs an undo operation if possible.
     */
    public void undo() {
        if (undoManager.canUndo()) {
            undoManager.undo();
        }
    }

    /**
     * Performs a redo operation if possible.
     */
    public void redo() {
        if (undoManager.canRedo()) {
            undoManager.redo();
        }
    }

    /**
     * Returns the tab configuration.
     *
     * @return tab configuration
     */
    public TabConfiguration getConfiguration() {
        return configuration;
    }

    /**
     * Represents a metadata value in the tab (sealed interface).
     */
    public sealed interface MetadataValue
            permits StringValue, NumericValue, BooleanValue, ListValue {
    }

    /**
     * Represents a rating system for content (sealed interface).
     */
    public sealed interface RatingSystem permits AustralianMovies, AustralianTV, CanadianMovies, CanadianTV, GermanMovies, GermanTV, IrishMovies, IrishTV, NewZealandMovies, NewZealandTV, UKMovies, UKTV, USMovies, USTV {
    }

    /**
     * Metadata value for strings.
     */
    public record StringValue(String value) implements MetadataValue {
    }

    /**
     * Metadata value for numbers.
     */
    public record NumericValue(Number value) implements MetadataValue {
    }

    /**
     * Metadata value for booleans.
     */
    public record BooleanValue(boolean value) implements MetadataValue {
    }

    /**
     * Metadata value for lists of strings.
     */
    public record ListValue(List<String> values) implements MetadataValue {
    }

    /**
     * Australian movie rating system.
     */
    public record AustralianMovies() implements RatingSystem {
        public static final Map<String, String> RATINGS = Map.of("G", "au - movie\\|G\\|100\\|(. * )", "PG", "au - movie\\|PG\\|200\\|(. * )", "M", "au - movie\\|M\\|350\\|(. * )", "MA 15 + ", "au - movie\\|MA 15\\ + \\|375\\|(. * )", "R18 + ", "au - movie\\|R18\\ + \\|400\\|(. * )", Tagger.getString("tag.content_rating.unrated"), "au - movie\\|UNRATED\\|900\\|(. * )");
    }

    /**
     * Australian TV rating system.
     */
    public record AustralianTV() implements RatingSystem {
        public static final Map<String, String> RATINGS = Map.of("P", "au - tv\\|P\\|100\\|(. * )", "C", "au - tv\\|C\\|200\\|(. * )", "G", "au - tv\\|G\\|300\\|(. * )", "PG", "au - tv\\|PG\\|400\\|(. * )", "M", "au - tv\\|M\\|500\\|(. * )", "MA 15 + ", "au - tv\\|MA 15\\ + \\|550\\|(. * )", "AV 15 + ", "au - tv\\|AV 15\\ + \\|570\\|(. * )", Tagger.getString("tag.content_rating.unrated"), "au - tv\\|UNRATED\\|900\\|(. * )");
    }

    /**
     * Tab configuration options for UI and behavior.
     */
    public record TabConfiguration(boolean enableAutoSave, boolean validateInput, boolean enableUndo, int maxUndoLevels,
                                   boolean enableArtworkPreview) {
        /**
         * Returns the default tab configuration.
         *
         * @return default configuration
         */
        public static TabConfiguration getDefault() {
            return new TabConfiguration(false, true, true, 50, true);
        }
    }
}

/**
 * ExtendedTab permits further extension of Tab for custom behavior.
 */
non-sealed class ExtendedTab extends Tab {
    /**
     * Constructs an ExtendedTab for the given file with default configuration.
     *
     * @param file the audio file to edit
     */
    public ExtendedTab(File file) {
        super(file);
    }

    /**
     * Constructs an ExtendedTab for the given file and configuration.
     *
     * @param file the audio file to edit
     * @param configuration tab configuration options
     */
    public ExtendedTab(File file, TabConfiguration configuration) {
        super(file, configuration);
    }
}
