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

import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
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
 * Represents a tab in the editor for a single audio file's metadata.
 *
 * Handles field layout, artwork management, undo/redo, and integration with the main application.
 * Provides accessors for fields, artwork, and file, and manages UI components for editing metadata.
 *
 * @see JTabbedPane
 * @see UndoManager
 * @see JCoverFlow
 */
class Tab extends JTabbedPane implements UndoableEditListener {
    static final BidiLinkedHashMap<String, String> KINDS = new BidiLinkedHashMap<String, String>(9);
    static final BidiLinkedHashMap<String, String> ADVISORIES = new BidiLinkedHashMap<String, String>(3);
    static final LinkedHashMap<String, String> AU_MOVIES = new LinkedHashMap<String, String>(6);
    static final LinkedHashMap<String, String> AU_TV = new LinkedHashMap<String, String>(8);
    static final LinkedHashMap<String, String> CA_MOVIES = new LinkedHashMap<String, String>(6);
    static final LinkedHashMap<String, String> CA_TV = new LinkedHashMap<String, String>(7);
    static final LinkedHashMap<String, String> IE_MOVIES = new LinkedHashMap<String, String>(7);
    static final LinkedHashMap<String, String> IE_TV = new LinkedHashMap<String, String>(6);
    static final LinkedHashMap<String, String> NZ_MOVIES = new LinkedHashMap<String, String>(9);
    static final LinkedHashMap<String, String> NZ_TV = new LinkedHashMap<String, String>(4);
    static final LinkedHashMap<String, String> UK_MOVIES = new LinkedHashMap<String, String>(9);
    static final LinkedHashMap<String, String> US_MOVIES = new LinkedHashMap<String, String>(6);
    static final LinkedHashMap<String, String> US_TV = new LinkedHashMap<String, String>(7);
    static final LinkedHashMap<String, HashMap<String, String>> MOVIE_RATINGS = new LinkedHashMap<String, HashMap<String, String>>(7);
    static final HashMap<String, HashMap<String, String>> TV_RATINGS = new HashMap<String, HashMap<String, String>>(5);
    static final HashMap<String, String> SORTS = new HashMap<String, String>(6);
    private static final DocumentSizeFilter DOCUMENT_FILTER = new DocumentSizeFilter(255);
    private static final DocumentSizeFilter DOCUMENT_NUMBER_FILTER = new DocumentSizeFilter(255) {
        public void insertString(DocumentFilter.FilterBypass fb, int offs, String str, AttributeSet a) throws BadLocationException {
            if (str.matches("[0 - 9] + ")) {
                super.insertString(fb, offs, str, a);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }

        public void replace(DocumentFilter.FilterBypass fb, int offs, int length, String str, AttributeSet a) throws BadLocationException {
            if (str.matches("[0 - 9] + ")) {
                super.replace(fb, offs, length, str, a);
            } else {
                Toolkit.getDefaultToolkit().beep();
            }
        }
    };

    static {
        KINDS.put("", "");
        KINDS.put(Tagger.getString("kind.audiobook"), "Audiobook");
        KINDS.put(Tagger.getString("kind.booklet"), "Booklet");
        KINDS.put(Tagger.getString("kind.movie"), "Movie");
        KINDS.put(Tagger.getString("kind.music_video"), "Music Video");
        KINDS.put(Tagger.getString("kind.normal"), "Normal");
        KINDS.put(Tagger.getString("kind.short_film"), "Short Film");
        KINDS.put(Tagger.getString("kind.tv_show"), "TV Show");
        KINDS.put(Tagger.getString("kind.whacked_bookmark"), "Whacked Bookmark");
    }

    static {
        ADVISORIES.put("", "");
        ADVISORIES.put(Tagger.getString("advisory.clean"), "clean");
        ADVISORIES.put(Tagger.getString("advisory.explicit"), "explicit");
    }

    static {
        AU_MOVIES.put("G", "au - movie\\|G\\|100\\|(. * )");
        AU_MOVIES.put("PG", "au - movie\\|PG\\|200\\|(. * )");
        AU_MOVIES.put("M", "au - movie\\|M\\|350\\|(. * )");
        AU_MOVIES.put("MA 15 + ", "au - movie\\|MA 15\\ + \\|375\\|(. * )");
        AU_MOVIES.put("R18 + ", "au - movie\\|R18\\ + \\|400\\|(. * )");
        AU_MOVIES.put(Tagger.getString("tag.content_rating.unrated"), "au - movie\\|UNRATED\\|900\\|(. * )");
    }

    static {
        AU_TV.put("P", "au - tv\\|P\\|100\\|(. * )");
        AU_TV.put("C", "au - tv\\|C\\|200\\|(. * )");
        AU_TV.put("G", "au - tv\\|G\\|300\\|(. * )");
        AU_TV.put("PG", "au - tv\\|PG\\|400\\|(. * )");
        AU_TV.put("M", "au - tv\\|M\\|500\\|(. * )");
        AU_TV.put("MA 15 + ", "au - tv\\|MA 15\\ + \\|550\\|(. * )");
        AU_TV.put("AV 15 + ", "au - tv\\|AV 15\\ + \\|570\\|(. * )");
        AU_TV.put(Tagger.getString("tag.content_rating.unrated"), "au - tv\\|UNRATED\\|900\\|(. * )");
    }

    static {
        CA_MOVIES.put("G", "ca - movie\\|G\\|100\\|(. * )");
        CA_MOVIES.put("PG", "ca - movie\\|PG\\|200\\|(. * )");
        CA_MOVIES.put("14", "ca - movie\\|14\\|325\\|(. * )");
        CA_MOVIES.put("18", "ca - movie\\|18\\|400\\|(. * )");
        CA_MOVIES.put("R", "ca - movie\\|R\\|500\\|(. * )");
        CA_MOVIES.put(Tagger.getString("tag.content_rating.unrated"), "ca - movie\\|UNRATED\\|900\\|(. * )");
    }

    static {
        CA_TV.put("C", "ca - tv\\|C\\|100\\|(. * )");
        CA_TV.put("C8", "ca - tv\\|C8\\|200\\|(. * )");
        CA_TV.put("G", "ca - tv\\|G\\|300\\|(. * )");
        CA_TV.put("PG", "ca - tv\\|PG\\|400\\|(. * )");
        CA_TV.put("14 + ", "ca - tv\\|14\\ + \\|500\\|(. * )");
        CA_TV.put("18 + ", "ca - tv\\|18\\ + \\|600\\|(. * )");
        CA_TV.put(Tagger.getString("tag.content_rating.unrated"), "ca - tv\\|UNRATED\\|900\\|(. * )");
    }

    static {
        IE_MOVIES.put("G", "ie - movie\\|G\\|100\\|(. * )");
        IE_MOVIES.put("PG", "ie - movie\\|PG\\|200\\|(. * )");
        IE_MOVIES.put("12", "ie - movie\\|12\\|300\\|(. * )");
        IE_MOVIES.put("15", "ie - movie\\|15\\|350\\|(. * )");
        IE_MOVIES.put("16", "ie - movie\\|16\\|375\\|(. * )");
        IE_MOVIES.put("18", "ie - movie\\|18\\|400\\|(. * )");
        IE_MOVIES.put(Tagger.getString("tag.content_rating.unrated"), "ie - movie\\|UNRATED\\|900\\|(. * )");
    }

    static {
        IE_TV.put("GA", "ie - tv\\|GA\\|100\\|(. * )");
        IE_TV.put("Ch", "ie - tv\\|Ch\\|200\\|(. * )");
        IE_TV.put("YA", "ie - tv\\|YA\\|400\\|(. * )");
        IE_TV.put("PS", "ie - tv\\|PS\\|500\\|(. * )");
        IE_TV.put("MA", "ie - tv\\|MA\\|600\\|(. * )");
        IE_TV.put(Tagger.getString("tag.content_rating.unrated"), "ie - tv\\|UNRATED\\|900\\|(. * )");
    }

    static {
        NZ_MOVIES.put("G", "nz - movie\\|G\\|100\\|(. * )");
        NZ_MOVIES.put("PG", "nz - movie\\|PG\\|200\\|(. * )");
        NZ_MOVIES.put("M", "nz - movie\\|M\\|300\\|(. * )");
        NZ_MOVIES.put("R13", "nz - movie\\|R13\\|325\\|(. * )");
        NZ_MOVIES.put("R15", "nz - movie\\|R15\\|350\\|(. * )");
        NZ_MOVIES.put("R16", "nz - movie\\|R16\\|375\\|(. * )");
        NZ_MOVIES.put("R18", "nz - movie\\|R18\\|400\\|(. * )");
        NZ_MOVIES.put("R", "nz - movie\\|R\\|500\\|(. * )");
        NZ_MOVIES.put(Tagger.getString("tag.content_rating.unrated"), "nz - movie\\|UNRATED\\|900\\|(. * )");
    }

    static {
        NZ_TV.put("G", "nz - tv\\|G|200\\|(. * )");
        NZ_TV.put("PGR", "nz - tv\\|PGR\\|400\\|(. * )");
        NZ_TV.put("AO", "nz - tv\\|AO\\|600\\|(. * )");
        NZ_TV.put(Tagger.getString("tag.content_rating.unrated"), "nz - tv\\|UNRATED\\|900\\|(. * )");
    }

    static {
        UK_MOVIES.put("U", "uk - movie\\|U\\|100\\|(. * )");
        UK_MOVIES.put("Uc", "uk - movie\\|Uc\\|150\\|(. * )");
        UK_MOVIES.put("PG", "uk - movie\\|PG\\|200\\|(. * )");
        UK_MOVIES.put("12", "uk - movie\\|12\\|300\\|(. * )");
        UK_MOVIES.put("12a", "uk - movie\\|12a\\|325\\|(. * )");
        UK_MOVIES.put("15", "uk - movie\\|15\\|350\\|(. * )");
        UK_MOVIES.put("18", "uk - movie\\|18\\|400\\|(. * )");
        UK_MOVIES.put("E", "uk - movie\\|E\\|600\\|(. * )");
        UK_MOVIES.put(Tagger.getString("tag.content_rating.unrated"), "uk - movie\\|UNRATED\\|900|(. * )");
    }

    static {
        US_MOVIES.put("G", "mpaa\\|G\\|100\\|(. * )");
        US_MOVIES.put("PG", "mpaa\\|PG\\|200\\|(. * )");
        US_MOVIES.put("PG - 13", "mpaa\\|PG - 13\\|300\\|(. * )");
        US_MOVIES.put("R", "mpaa\\|R\\|400\\|(. * )");
        US_MOVIES.put("NC - 17", "mpaa\\|NC - 17\\|500\\|(. * )");
        US_MOVIES.put(Tagger.getString("tag.content_rating.unrated"), "mpaa\\|UNRATED\\|900\\|(. * )");
    }

    static {
        US_TV.put("TV - Y7", "us - tv\\|TV - Y7\\|100\\|(. * )");
        US_TV.put("TV - Y", "us - tv\\|TV - Y\\|200\\|(. * )");
        US_TV.put("TV - G", "us - tv\\|TV - G\\|300\\|(. * )");
        US_TV.put("TV - PG", "us - tv\\|TV - PG\\|400\\|(. * )");
        US_TV.put("TV - 14", "us - tv\\|TV - 14\\|500\\|(. * )");
        US_TV.put("TV - MA", "us - tv\\|TV - MA\\|600\\|(. * )");
        US_TV.put(Tagger.getString("tag.content_rating.unrated"), "us - tv\\|UNRATED\\|900\\|(. * )");
    }

    static {
        MOVIE_RATINGS.put("", null);
        MOVIE_RATINGS.put((new Locale("en", "au")).getDisplayCountry(Tagger.LOCALE), AU_MOVIES);
        MOVIE_RATINGS.put(Locale.CANADA.getDisplayCountry(Tagger.LOCALE), CA_MOVIES);
        MOVIE_RATINGS.put((new Locale("en", "ie")).getDisplayCountry(Tagger.LOCALE), IE_MOVIES);
        MOVIE_RATINGS.put((new Locale("en", "nz")).getDisplayCountry(Tagger.LOCALE), NZ_MOVIES);
        MOVIE_RATINGS.put(Locale.UK.getDisplayCountry(Tagger.LOCALE), UK_MOVIES);
        MOVIE_RATINGS.put(Locale.US.getDisplayCountry(Tagger.LOCALE), US_MOVIES);
    }

    static {
        TV_RATINGS.put((new Locale("en", "au")).getDisplayCountry(Tagger.LOCALE), AU_TV);
        TV_RATINGS.put(Locale.CANADA.getDisplayCountry(Tagger.LOCALE), CA_TV);
        TV_RATINGS.put((new Locale("en", "ie")).getDisplayCountry(Tagger.LOCALE), IE_TV);
        TV_RATINGS.put((new Locale("en", "nz")).getDisplayCountry(Tagger.LOCALE), NZ_TV);
        TV_RATINGS.put(Locale.US.getDisplayCountry(Tagger.LOCALE), US_TV);
    }

    static {
        SORTS.put("soaa", "albumartist");
        SORTS.put("soal", "album");
        SORTS.put("soar", "artist");
        SORTS.put("soco", "composer");
        SORTS.put("sonm", "name");
        SORTS.put("sosn", "show");
    }

    private final MouseAdapter myLabelListener;
    private final ClosePanel myClosePanel;
    private final HashMap<String, JComponent> myFields;
    private final File myFile;
    private final JCoverFlow myArtPanel;
    private final ArrayList<File> myArt;
    private final UndoManager myUndoManager;
    private final Tagger myTagger;
    private boolean myUndoOn;

    /**
     * Constructs a Tab for editing the given audio file's metadata.
     * Initializes all fields, artwork panel, listeners, and UI layout.
     *
     * @param tagger the main application instance
     * @param file the audio file to edit
     */
    Tab(Tagger tagger, File file) {
        this.myTagger = tagger;
        this.myFile = file;
        this.myUndoOn = false;
        this.myClosePanel = new ClosePanel();
        this.myFields = new HashMap<String, JComponent>(56);
        this.myUndoManager = new UndoManager();
        this.myLabelListener = new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                if (e.isControlDown()) {
                    boolean saved = Tab.this.myClosePanel.myLabel.getText().equals(Tab.this.myFile.getName());
                    Tab.this.myTagger.applyToAll(((JLabel) e.getSource()).getLabelFor());
                    Tab.this.setSaved(saved);
                }
            }
        };
        JComponent genre = new JTextField();
        this.myFields.put("©ART", new JTextField());
        this.myFields.put("©alb", new JTextField());
        this.myFields.put("©cmt", new JTextArea());
        this.myFields.put("©day", new JTextField());
        this.myFields.put("©gen", genre);
        this.myFields.put("©grp", new JTextField());
        this.myFields.put("©lyr", new JTextArea());
        this.myFields.put("©nam", new JTextField());
        this.myFields.put("©too", new JTextField());
        this.myFields.put("©wrt", new JTextField());
        this.myFields.put("aART", new JTextField());
        this.myFields.put("akID", new ITMSField(this.myTagger));
        this.myFields.put("apID", new ITMSField(this.myTagger));
        this.myFields.put("atID", new ITMSField(this.myTagger));
        this.myFields.put("catg", new JTextField());
        this.myFields.put("cmID", new ITMSField(this.myTagger));
        this.myFields.put("cnID", new ITMSField(this.myTagger));
        this.myFields.put("cpil", new JCheckBox(Tagger.getString("tag.compilation")));
        this.myFields.put("cprt", new JTextField());
        this.myFields.put("desc", new JTextArea());
        this.myFields.put("disk.number", new JTextField(3));
        this.myFields.put("disk.total", new JTextField(3));
        this.myFields.put("egid", new JTextField());
        this.myFields.put("geID", new ITMSField(this.myTagger));
        this.myFields.put("gnre", genre);
        this.myFields.put("iTunEXTC", new RatingField(this));
        this.myFields.put("iTunMOVI", new CastField(this));
        this.myFields.put("iTunNORM", new JTextField());
        this.myFields.put("iTunSMPB", new JTextField());
        this.myFields.put("iTunes_CDDB_1", new JTextField());
        this.myFields.put("iTunes_CDDB_IDs", new JTextField());
        this.myFields.put("iTunes_CDDB_TrackNumber", new JTextField());
        this.myFields.put("keyw", new JTextField());
        this.myFields.put("pcst", new JCheckBox(Tagger.getString("tag.podcast")));
        this.myFields.put("pgap", new JCheckBox(Tagger.getString("tag.gapless")));
        this.myFields.put("plID", new ITMSField(this.myTagger));
        this.myFields.put("purd", new JTextField());
        this.myFields.put("purl", new JTextField());
        this.myFields.put("rtng", new JComboBox(ADVISORIES.keySet().toArray()));
        this.myFields.put("sfID", new ITMSField(this.myTagger));
        this.myFields.put("soaa", new JTextField());
        this.myFields.put("soal", new JTextField());
        this.myFields.put("soar", new JTextField());
        this.myFields.put("soco", new JTextField());
        this.myFields.put("sonm", new JTextField());
        this.myFields.put("sosn", new JTextField());
        this.myFields.put("stik", new JComboBox(KINDS.keySet().toArray()));
        this.myFields.put("tmpo", new JTextField());
        this.myFields.put("tool", new JTextField());
        this.myFields.put("trkn.number", new JTextField(3));
        this.myFields.put("trkn.total", new JTextField(3));
        this.myFields.put("tven", new JTextField());
        this.myFields.put("tves", new JTextField(3));
        this.myFields.put("tvnn", new JTextField());
        this.myFields.put("tvsh", new JTextField());
        this.myFields.put("tvsn", new JTextField(3));
        for (String atom : this.myFields.keySet()) {
            JComponent f = this.myFields.get(atom);
            f.setName(atom);
            if (f instanceof JTextComponent) {
                JTextComponent field = (JTextComponent) f;
                this.myTagger.addListeners(field);
                AbstractDocument ad = (AbstractDocument) field.getDocument();
                ad.addUndoableEditListener(this);
                if (!f.getName().equals("©lyr")) {
                    field.setToolTipText(Tagger.getString("tag.character_limit"));
                    ad.setDocumentFilter(DOCUMENT_FILTER);
                }
            }
        }
        wire(this.myFields.get("tmpo"));
        wire(this.myFields.get("disk.number"));
        wire(this.myFields.get("disk.total"));
        wire(this.myFields.get("trkn.number"));
        wire(this.myFields.get("trkn.total"));
        wire(this.myFields.get("tves"));
        wire(this.myFields.get("tvsn"));
        FormLayout generalLayout = new FormLayout("r:p, 3dlu, p:g, 3dlu, r:p, 3dlu, p, 3dlu, p, 3dlu, p", "");
        generalLayout.setColumnGroups(new int[][]{{7, 11}});
        DefaultFormBuilder generalBuilder = new DefaultFormBuilder(generalLayout, Tagger.RESOURCE_BUNDLE);
        generalBuilder.setDefaultDialogBorder();
        generalBuilder.appendI15d("tag.name", this.myFields.get("©nam"), 9);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.artist", this.myFields.get("©ART"), 9);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.album_artist", this.myFields.get("aART"), 9);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.album", this.myFields.get("©alb"), 9);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.release_date", this.myFields.get("©day"));
        generalBuilder.appendI15d("tag.track.number", this.myFields.get("trkn.number"));
        generalBuilder.appendI15d("tag.track.total", this.myFields.get("trkn.total"));
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.purchase_date", this.myFields.get("purd"));
        generalBuilder.appendI15d("tag.disc.number", this.myFields.get("disk.number"));
        generalBuilder.appendI15d("tag.disc.total", this.myFields.get("disk.total"));
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.grouping", this.myFields.get("©grp"));
        generalBuilder.appendI15d("tag.bpm", this.myFields.get("tmpo"), 5);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.composer", this.myFields.get("©wrt"), 9);
        generalBuilder.nextLine();
        JTextField tven = (JTextField) this.myFields.get("tven");
        JTextArea lyrics = (JTextArea) this.myFields.get("©lyr");
        lyrics.setFont(tven.getFont());
        lyrics.setLineWrap(true);
        lyrics.setMargin(tven.getMargin());
        lyrics.setRows(3);
        lyrics.setWrapStyleWord(true);
        generalBuilder.appendI15d("tag.lyrics", new JScrollPane(lyrics), 9).setLabelFor(lyrics);
        generalBuilder.nextLine();
        JTextArea comments = (JTextArea) this.myFields.get("©cmt");
        comments.setFont(tven.getFont());
        comments.setLineWrap(true);
        comments.setMargin(tven.getMargin());
        comments.setRows(3);
        comments.setWrapStyleWord(true);
        generalBuilder.appendI15d("tag.comments", new JScrollPane(comments), 9).setLabelFor(comments);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.kind", this.myFields.get("stik"));
        generalBuilder.appendI15d("tag.advisory", this.myFields.get("rtng"), 5);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.copyright", this.myFields.get("cprt"), 9);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.encoding_tool", this.myFields.get("©too"), 9);
        generalBuilder.nextLine();
        generalBuilder.appendI15d("tag.genre", this.myFields.get("©gen"));
        JCheckBox gapless = (JCheckBox) this.myFields.get("pgap");
        gapless.setOpaque(false);
        generalBuilder.append(gapless);
        JCheckBox compilation = (JCheckBox) this.myFields.get("cpil");
        compilation.setOpaque(false);
        generalBuilder.append(compilation, 5);
        generalBuilder.getPanel().setOpaque(false);
        addTab(Tagger.getString("section.general"), generalBuilder.getPanel());
        DefaultFormBuilder videoBuilder = new DefaultFormBuilder(new FormLayout("r:p, 3dlu, p:g, 3dlu, r:p, 3dlu, p", ""), Tagger.RESOURCE_BUNDLE);
        videoBuilder.setDefaultDialogBorder();
        videoBuilder.appendI15d("tag.show", this.myFields.get("tvsh"), 5);
        videoBuilder.nextLine();
        videoBuilder.appendI15d("tag.network", this.myFields.get("tvnn"));
        videoBuilder.appendI15d("tag.season", this.myFields.get("tvsn"));
        videoBuilder.nextLine();
        videoBuilder.appendI15d("tag.episode_id", tven);
        videoBuilder.appendI15d("tag.episode", this.myFields.get("tves"));
        videoBuilder.nextLine();
        videoBuilder.appendI15d("tag.content_rating", this.myFields.get("iTunEXTC"), 5);
        videoBuilder.nextLine();
        JTextArea description = (JTextArea) this.myFields.get("desc");
        description.setFont(tven.getFont());
        description.setLineWrap(true);
        description.setMargin(tven.getMargin());
        description.setRows(3);
        description.setWrapStyleWord(true);
        videoBuilder.appendI15d("tag.description", new JScrollPane(description), 5).setLabelFor(description);
        videoBuilder.nextLine();
        videoBuilder.appendI15d("tag.cast", this.myFields.get("iTunMOVI"), 5);
        videoBuilder.getPanel().setOpaque(false);
        addTab(Tagger.getString("section.video"), videoBuilder.getPanel());
        DefaultFormBuilder podcastBuilder = new DefaultFormBuilder(new FormLayout("r:p, 3dlu, p:g", ""), Tagger.RESOURCE_BUNDLE);
        podcastBuilder.setDefaultDialogBorder();
        JCheckBox podcast = (JCheckBox) this.myFields.get("pcst");
        podcast.setOpaque(false);
        podcastBuilder.append(podcast);
        podcastBuilder.nextLine();
        podcastBuilder.appendI15d("tag.podcast_url", this.myFields.get("purl"));
        podcastBuilder.nextLine();
        podcastBuilder.appendI15d("tag.podcast_guid", this.myFields.get("egid"));
        podcastBuilder.nextLine();
        podcastBuilder.appendI15d("tag.category", this.myFields.get("catg"));
        podcastBuilder.nextLine();
        podcastBuilder.appendI15d("tag.keywords", this.myFields.get("keyw"));
        podcastBuilder.getPanel().setOpaque(false);
        addTab(Tagger.getString("section.podcast"), podcastBuilder.getPanel());
        DefaultFormBuilder sortingBuilder = new DefaultFormBuilder(new FormLayout("r:p, 3dlu, p:g", ""), Tagger.RESOURCE_BUNDLE);
        sortingBuilder.setDefaultDialogBorder();
        sortingBuilder.appendI15d("tag.sort_name", this.myFields.get("sonm"));
        sortingBuilder.nextLine();
        sortingBuilder.appendI15d("tag.sort_artist", this.myFields.get("soar"));
        sortingBuilder.nextLine();
        sortingBuilder.appendI15d("tag.sort_album_artist", this.myFields.get("soaa"));
        sortingBuilder.nextLine();
        sortingBuilder.appendI15d("tag.sort_album", this.myFields.get("soal"));
        sortingBuilder.nextLine();
        sortingBuilder.appendI15d("tag.sort_composer", this.myFields.get("soco"));
        sortingBuilder.nextLine();
        sortingBuilder.appendI15d("tag.sort_show", this.myFields.get("sosn"));
        sortingBuilder.getPanel().setOpaque(false);
        addTab(Tagger.getString("section.sorting"), sortingBuilder.getPanel());
        DefaultFormBuilder itmsBuilder = new DefaultFormBuilder(new FormLayout("r:p, 3dlu, p:g", ""), Tagger.RESOURCE_BUNDLE);
        itmsBuilder.setDefaultDialogBorder();
        itmsBuilder.append("akID", this.myFields.get("akID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("apID", this.myFields.get("apID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("atID", this.myFields.get("atID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("cmID", this.myFields.get("cmID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("cnID", this.myFields.get("cnID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("geID", this.myFields.get("geID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("plID", this.myFields.get("plID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("sfID", this.myFields.get("sfID"));
        itmsBuilder.nextLine();
        itmsBuilder.append("iTunNORM", this.myFields.get("iTunNORM"));
        itmsBuilder.nextLine();
        itmsBuilder.append("iTunSMPB", this.myFields.get("iTunSMPB"));
        itmsBuilder.nextLine();
        itmsBuilder.append("iTunes_CDDB_1", this.myFields.get("iTunes_CDDB_1"));
        itmsBuilder.nextLine();
        itmsBuilder.append("iTunes_CDDB_IDs", this.myFields.get("iTunes_CDDB_IDs"));
        itmsBuilder.nextLine();
        itmsBuilder.append("iTunes_CDDB_TrackNumber", this.myFields.get("iTunes_CDDB_TrackNumber"));
        itmsBuilder.nextLine();
        itmsBuilder.append("tool", this.myFields.get("tool"));
        itmsBuilder.getPanel().setOpaque(false);
        addTab(Tagger.getString("section.itms"), itmsBuilder.getPanel());
        this.myArt = new ArrayList<File>();
        JPanel myArtTab = new JPanel();
        myArtTab.setLayout(new BoxLayout(myArtTab, 1));
        myArtTab.setOpaque(false);
        this.myArtPanel = new JCoverFlow(this.myTagger);
        this.myArtPanel.setPreferredSize(new Dimension((this.myArtPanel.getPreferredSize()).width, 300));
        myArtTab.add(this.myArtPanel);
        addTab(Tagger.getString("section.artwork"), myArtTab);
        for (Component c : generalBuilder.getPanel().getComponents()) {
            if (c instanceof JLabel) {
                c.addMouseListener(this.myLabelListener);
                ((JLabel) c).setToolTipText(Tagger.getString("copy_to_all.tooltip"));
            }
        }
        for (Component c : videoBuilder.getPanel().getComponents()) {
            if (c instanceof JLabel) {
                c.addMouseListener(this.myLabelListener);
                ((JLabel) c).setToolTipText(Tagger.getString("copy_to_all.tooltip"));
            }
        }
        for (Component c : podcastBuilder.getPanel().getComponents()) {
            if (c instanceof JLabel) {
                c.addMouseListener(this.myLabelListener);
                ((JLabel) c).setToolTipText(Tagger.getString("copy_to_all.tooltip"));
            }
        }
        for (Component c : sortingBuilder.getPanel().getComponents()) {
            if (c instanceof JLabel) {
                c.addMouseListener(this.myLabelListener);
                ((JLabel) c).setToolTipText(Tagger.getString("copy_to_all.tooltip"));
            }
        }
        setOpaque(false);
        new FileDrop(this, null, this.myTagger.getImportTagsAction());
    }

    /**
     * Returns the list of artwork files associated with this tab.
     *
     * @return artwork file list
     */
    ArrayList<File> getArt() {
        return this.myArt;
    }

    /**
     * Returns the currently selected artwork picture.
     *
     * @return selected artwork, or null if none
     */
    CoverFlowPicture getSelectedArtwork() {
        return this.myArtPanel.getSelectedPicture();
    }

    /**
     * Adds an artwork file to the tab and updates the artwork panel.
     *
     * @param file artwork file to add
     * @throws Exception if artwork cannot be added
     */
    void addArtwork(File file) throws Exception {
        this.myArt.add(file);
        this.myArtPanel.add(file);
    }

    /**
     * Returns the number of artwork items in this tab.
     *
     * @return artwork count
     */
    int getArtworkCount() {
        return this.myArt.size();
    }

    /**
     * Removes the specified artwork from the tab and panel.
     *
     * @param cfp the artwork picture to remove
     */
    void removeArtwork(CoverFlowPicture cfp) {
        this.myArt.remove(cfp.getFile());
        this.myArtPanel.remove(cfp);
    }

    /**
     * Sets the saved state for this tab, updating the close panel label.
     *
     * @param saved true if saved, false if unsaved
     */
    void setSaved(boolean saved) {
        this.myClosePanel.myLabel.setText(this.myFile.getName() + (saved ? "" : " * "));
    }

    /**
     * Applies the document number filter to the given component.
     *
     * @param c the component to wire
     */
    private void wire(JComponent c) {
        ((AbstractDocument) ((JTextField) c).getDocument()).setDocumentFilter(DOCUMENT_NUMBER_FILTER);
    }

    /**
     * Enables or disables undo support for this tab.
     *
     * @param on true to enable undo, false to disable
     */
    void setUndoOn(boolean on) {
        this.myUndoOn = on;
    }

    /**
     * Handles undoable edit events, updating undo/redo actions if enabled.
     *
     * @param e the undoable edit event
     */
    public void undoableEditHappened(UndoableEditEvent e) {
        if (this.myUndoOn) {
            this.myUndoManager.addEdit(e.getEdit());
            this.myTagger.getUndoAction().update();
            this.myTagger.getRedoAction().update();
        }
    }

    /**
     * Returns the undo manager for this tab.
     *
     * @return undo manager
     */
    UndoManager getUndoManager() {
        return this.myUndoManager;
    }

    /**
     * Returns all field components in this tab.
     *
     * @return array of field components
     */
    JComponent[] getFields() {
        return (JComponent[]) this.myFields.values().toArray((Object[]) new JComponent[this.myFields.size()]);
    }

    /**
     * Returns the field component for the given field name.
     *
     * @param field the field name
     * @return field component, or null if not found
     */
    JComponent getField(String field) {
        return this.myFields.get(field);
    }

    /**
     * Returns the close panel for this tab.
     *
     * @return close panel
     */
    ClosePanel getClosePanel() {
        return this.myClosePanel;
    }

    /**
     * Returns the audio file associated with this tab.
     *
     * @return audio file
     */
    File getFile() {
        return this.myFile;
    }

    /**
     * Panel for closing the tab, with label and close button.
     * Handles close button action and label display.
     */
    class ClosePanel
            extends JPanel implements ActionListener {
        private final JLabel myLabel;

        /**
         * Constructs the ClosePanel with label and close button.
         * Sets up listeners and UI layout.
         */
        ClosePanel() {
            super(new FlowLayout(0, 3, 3));
            setOpaque(false);
            JButton myButton = new JButton(Tagger.getImage("close - normal.png"));
            myButton.addActionListener(this);
            myButton.setBorder((Border) null);
            myButton.setContentAreaFilled(false);
            myButton.setFocusPainted(false);
            myButton.setOpaque(false);
            myButton.setPressedIcon(Tagger.getImage("close - pressed.png"));
            myButton.setRolloverIcon(Tagger.getImage("close - hover.png"));
            myButton.setToolTipText(Tagger.getString("close.menu.label"));
            this.myLabel = new JLabel(Tab.this.myFile.getName());
            this.myLabel.setOpaque(false);
            add(this.myLabel);
            add(myButton);
        }

        /**
         * Handles the close button action, removing the tab from the application.
         *
         * @param e the action event
         */
        public void actionPerformed(ActionEvent e) {
            Tab.this.myTagger.removeTab(Tab.this);
        }
    }
}
