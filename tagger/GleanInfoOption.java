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

class GleanInfoOption extends JCheckBoxMenuItem implements ActionListener {
    /**
     * Constructs a checkbox menu item that toggles whether the application should
     * automatically glean (derive) track information (e.g., artist/title) from file
     * names upon opening. The initial selection state is loaded from persistent
     * options using key {@code "gleanName"} with a default of {@code true} if absent.
     */
    GleanInfoOption() {
        super(Tagger.getString("glean_info.menu.label"));
        setMnemonic(Tagger.getMnemonic("glean_info.menu.mnemonic"));
        setSelected(Tagger.OPTIONS.getBoolean("gleanName", true));
        addActionListener(this);
    }

    /**
     * Persists the current selection state to the application options store so the
     * glean setting is remembered across sessions.
     *
     * @param e action event fired by Swing (unused)
     */
    public void actionPerformed(ActionEvent e) {
        Tagger.OPTIONS.putBoolean("gleanName", isSelected());
    }
}
