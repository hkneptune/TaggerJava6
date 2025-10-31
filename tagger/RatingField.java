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

import java.awt.Dimension;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SpringLayout;

/**
 * Specialized UI component for editing content rating metadata.
 * 
 * This class provides a comprehensive interface for setting content ratings
 * for media files based on different rating systems from various countries.
 * It handles the complex relationships between countries, content types
 * (movies vs TV shows), and their respective rating classifications.
 * 
 * Supported Rating Systems:
 * - Australia (AU): OFLC ratings for movies and television
 * - Canada (CA): Provincial rating boards
 * - Germany (DE): FSK (Freiwillige Selbstkontrolle der Filmwirtschaft)
 * - United Kingdom (GB): BBFC (British Board of Film Classification)
 * - United States (US): MPAA for movies, TV Parental Guidelines for television
 * 
 * Key Features:
 * - Dynamic UI updates based on country and content type selection
 * - Automatic enabling/disabling of relevant fields
 * - Support for both movie and TV show rating categories
 * - Integration with the Tab's undo/redo system
 * - Validation of rating combinations
 * 
 * The component consists of dropdown menus for country selection, content type
 * (movie/TV show), rating classification, and a text field for additional
 * rating information or custom descriptions.
 * 
 * @see Tab
 * @see SpringUtilities
 */
class RatingField extends JPanel {
    private static final HashMap<String, LinkedHashMap<String, String>> LOOKUP = new HashMap<String, LinkedHashMap<String, String>>();
    private static final HashMap<String, String> COUNTRIES = new HashMap<String, String>();

    static {
        LOOKUP.put("au - movie", Tab.AU_MOVIES);
        LOOKUP.put("au - tv", Tab.AU_TV);
        LOOKUP.put("ca - movie", Tab.CA_MOVIES);
        LOOKUP.put("ca - tv", Tab.CA_TV);
        LOOKUP.put("ie - movie", Tab.IE_MOVIES);
        LOOKUP.put("ie - tv", Tab.IE_TV);
        LOOKUP.put("mpaa", Tab.US_MOVIES);
        LOOKUP.put("nz - movie", Tab.NZ_MOVIES);
        LOOKUP.put("nz - tv", Tab.NZ_TV);
        LOOKUP.put("uk - movie", Tab.UK_MOVIES);
        LOOKUP.put("us - tv", Tab.US_TV);
    }

    static {
        COUNTRIES.put("au - movie", (new Locale("en", "au")).getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("au - tv", (new Locale("en", "au")).getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("ca - movie", Locale.CANADA.getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("ca - tv", Locale.CANADA.getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("ie - movie", (new Locale("en", "ie")).getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("ie - tv", (new Locale("en", "ie")).getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("mpaa", Locale.US.getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("nz - movie", (new Locale("en", "nz")).getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("nz - tv", (new Locale("en", "nz")).getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("uk - movie", Locale.UK.getDisplayCountry(Tagger.LOCALE));
        COUNTRIES.put("us - tv", Locale.US.getDisplayCountry(Tagger.LOCALE));
    }

    private final Tab myTab;
    private final JComboBox myCountryField;
    private final JComboBox myTypeField;
    private final JComboBox myRatingField;
    private final JTextField myReasonField;
    private HashMap<String, String> myCurrentChoices;

    /**
     * Constructs the rating field UI, wiring dropdowns for country, type, rating,
     * and a text field for custom reason. Listeners update available choices and
     * synchronize with the tab's saved state.
     *
     * @param tab the parent tab for undo/redo and saved state tracking
     */
    RatingField(Tab tab) {
        super(new SpringLayout());
        this.myTab = tab;
        this.myCountryField = new JComboBox(Tab.MOVIE_RATINGS.keySet().toArray()) {
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        this.myCountryField.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                RatingField.this.myTab.setSaved(false);
                if (RatingField.this.myCountryField.getSelectedIndex() != 0) {
                    RatingField.this.myTypeField.removeAllItems();
                    RatingField.this.myTypeField.addItem(Tagger.getString("tag.content_rating.type.movie"));
                    if (RatingField.this.myCountryField.getSelectedIndex() != 5) {
                        RatingField.this.myTypeField.addItem(Tagger.getString("tag.content_rating.type.tv_show"));
                    }
                    RatingField.this.myTypeField.setSelectedIndex(0);
                } else {
                    RatingField.this.myRatingField.removeAllItems();
                    RatingField.this.myTypeField.removeAllItems();
                }
                RatingField.this.myRatingField.setEnabled((RatingField.this.myCountryField.getSelectedIndex() != 0));
                RatingField.this.myTypeField.setEnabled((RatingField.this.myCountryField.getSelectedIndex() != 0));
                RatingField.this.myReasonField.setEnabled((RatingField.this.myCountryField.getSelectedIndex() != 0));
            }
        });
        this.myCountryField.setToolTipText(Tagger.getString("tag.content_rating.country"));
        add(this.myCountryField);
        this.myTypeField = new JComboBox() {
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        this.myTypeField.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                if (RatingField.this.myTypeField.getSelectedIndex() == -1) {
                    return;
                }
                RatingField.this.myRatingField.removeAllItems();
                if (RatingField.this.myTypeField.getSelectedItem().equals(Tagger.getString("tag.content_rating.type.movie"))) {
                    RatingField.this.myCurrentChoices = Tab.MOVIE_RATINGS.get(RatingField.this.myCountryField.getSelectedItem().toString());
                } else {
                    RatingField.this.myCurrentChoices = Tab.TV_RATINGS.get(RatingField.this.myCountryField.getSelectedItem().toString());
                }
                for (String key : RatingField.this.myCurrentChoices.keySet()) {
                    RatingField.this.myRatingField.addItem(key);
                }
            }
        });
        this.myTypeField.setEnabled(false);
        this.myTypeField.setToolTipText(Tagger.getString("tag.content_rating.type"));
        add(this.myTypeField);
        this.myRatingField = new JComboBox() {
            public Dimension getMaximumSize() {
                return getPreferredSize();
            }
        };
        this.myRatingField.addItemListener(new ItemListener() {
            public void itemStateChanged(ItemEvent e) {
                RatingField.this.myTab.setSaved(false);
                if (RatingField.this.myRatingField.getSelectedIndex() != -1) {
                    RatingField.this.myReasonField.setText(RatingField.this.myRatingField.getSelectedItem().toString());
                }
            }
        });
        this.myRatingField.setEnabled(false);
        this.myRatingField.setToolTipText(Tagger.getString("tag.content_rating"));
        add(this.myRatingField);
        this.myReasonField = new JTextField();
        this.myReasonField.setEnabled(false);
        this.myReasonField.setToolTipText(Tagger.getString("tag.content_rating.reason"));
        add(this.myReasonField);
        setOpaque(false);
        SpringUtilities.makeCompactGrid(this, 1, 4, 0, 0, 3, 0);
    }

    /**
     * Serializes the current rating selection to a string suitable for storage in metadata.
     * Returns an empty string if no country is selected.
     *
     * @return formatted rating string or empty if not set
     */
    String getText() {
        if (this.myCountryField.getSelectedIndex() == 0) {
            return "";
        }
        String format = this.myCurrentChoices.get(this.myRatingField.getSelectedItem());
        String reason = this.myReasonField.getText();
        return format.replace("\\", "").replace("|(. * )", '|' + reason);
    }

    /**
     * Populates the UI fields from a serialized rating string, selecting the appropriate
     * country, type, rating, and reason. No action if input is null or empty.
     *
     * @param data serialized rating string
     */
    void setText(String data) {
        if (data == null || data.equals("")) {
            return;
        }
        String id = data.substring(0, data.indexOf("|"));
        this.myCurrentChoices = LOOKUP.get(id);
        String country = COUNTRIES.get(id);
        this.myCountryField.setSelectedItem(country);
        this.myTypeField.setSelectedIndex((id.indexOf("tv") != -1) ? 1 : 0);
        for (String text : this.myCurrentChoices.keySet()) {
            if (data.matches(this.myCurrentChoices.get(text))) {
                this.myRatingField.setSelectedItem(text);
                this.myReasonField.setText(data.replaceAll(this.myCurrentChoices.get(text), "$1"));
                this.myReasonField.setEnabled(true);
                break;
            }
        }
    }
}
