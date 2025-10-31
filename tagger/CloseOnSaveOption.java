/*
 * TaggerJava6 - Audio File Metadata Editor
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

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JCheckBoxMenuItem;

/**
 * A menu item that allows the user to configure whether tabs should be
 * automatically closed after a successful save operation.
 * 
 * This class extends JCheckBoxMenuItem to provide a selectable option
 * in the application's menu. The state of this option is persisted in
 * the application's preferences.
 * 
 * @see javax.swing.JCheckBoxMenuItem
 * @see java.awt.event.ActionListener
 * @see Tagger#OPTIONS
 */
class CloseOnSaveOption extends JCheckBoxMenuItem implements ActionListener {
    
    /**
     * Constructs a new CloseOnSaveOption.
     * 
     * Initializes the menu item with localized text and a mnemonic key.
     * The initial selected state is loaded from the application's preferences.
     */
    CloseOnSaveOption() {
        super(Tagger.getString("close_on_save.menu.label"));
        setMnemonic(Tagger.getMnemonic("close_on_save.menu.mnemonic"));
        setSelected(Tagger.OPTIONS.getBoolean("closeTabsOnSave", false));
        addActionListener(this);
    }

    /**
     * Handles action events for this menu item.
     * 
     * When the user clicks the menu item, this method updates the
     * "closeTabsOnSave" preference with the new selected state.
     * 
     * @param e the action event
     */
    public void actionPerformed(ActionEvent e) {
        Tagger.OPTIONS.putBoolean("closeTabsOnSave", isSelected());
    }
}
