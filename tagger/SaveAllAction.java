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
import javax.swing.AbstractAction;

/**
 * Action class for saving all open tabs in the application.
 *
 * This action delegates to the main SaveAction to persist metadata changes
 * for every open tab. Typically triggered by a menu item or keyboard shortcut.
 *
 * @see SaveAction
 * @see Tab
 */
class SaveAllAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs the SaveAllAction, setting up label and mnemonic.
     *
     * @param tagger the main application instance
     */
    SaveAllAction(Tagger tagger) {
        super(Tagger.getString("save_all.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("save_all.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Invoked when the save all action is performed. Saves all open tabs.
     *
     * @param e the action event
     */
    public void actionPerformed(ActionEvent e) {
        this.myTagger.getSaveAction().save(this.myTagger.getTabs());
    }
}
