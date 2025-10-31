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
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Locale;
import javax.swing.ButtonGroup;
import javax.swing.ButtonModel;
import javax.swing.JMenu;
import javax.swing.JRadioButtonMenuItem;

/**
 * Menu for selecting application language (English or German). Uses radio button
 * menu items and persists the selection in application options. The menu is localized
 * and updates the language setting in {@link Tagger.OPTIONS} when changed.
 */
class LanguageOption extends JMenu implements ActionListener {
    private final ButtonGroup myGroup;
    private final HashMap<ButtonModel, String> myModels;

    /**
     * Constructs the language selection menu, adding English and German options as
     * radio buttons. The initial selection is based on the current locale. Selection
     * changes are handled via action listener and persisted in options.
     */
    LanguageOption() {
        super(Tagger.getString("language.menu.label"));
        setMnemonic(Tagger.getMnemonic("language.menu.mnemonic"));
        this.myGroup = new ButtonGroup();
        this.myModels = new HashMap<ButtonModel, String>(3);
        JRadioButtonMenuItem myEnglishItem = new JRadioButtonMenuItem(Locale.ENGLISH.getDisplayName(Tagger.LOCALE));
        myEnglishItem.addActionListener(this);
        this.myGroup.add(myEnglishItem);
        this.myModels.put(myEnglishItem.getModel(), "en");
        add(myEnglishItem);
        JRadioButtonMenuItem myGermanItem = new JRadioButtonMenuItem(Locale.GERMAN.getDisplayName(Tagger.LOCALE));
        myGermanItem.addActionListener(this);
        this.myGroup.add(myGermanItem);
        this.myModels.put(myGermanItem.getModel(), "de");
        add(myGermanItem);
        this.myGroup.setSelected(myEnglishItem.getModel(), Tagger.LOCALE.getLanguage().equals("en"));
        this.myGroup.setSelected(myGermanItem.getModel(), Tagger.LOCALE.getLanguage().equals("de"));
    }

    /**
     * Handles language selection changes, updating the application options store
     * with the selected language code.
     *
     * @param e action event from menu item selection
     */
    public void actionPerformed(ActionEvent e) {
        Tagger.OPTIONS.put("language", this.myModels.get(this.myGroup.getSelection()));
    }
}
