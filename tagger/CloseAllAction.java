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
 * Action that closes all open tabs in the Tagger application.
 * <p>
 * Delegates bulk removal to {@link Tagger#removeAllTabs()} which is responsible
 * for prompting for unsaved changes and updating application state. This action
 * is typically bound to a menu item and may be disabled when no tabs are open.
 * </p>
 */
class CloseAllAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs a new CloseAllAction bound to the given application instance.
     * Initializes localized label and mnemonic.
     *
     * @param tagger main application instance
     */
    CloseAllAction(Tagger tagger) {
        super(Tagger.getString("close_all.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("close_all.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Closes all open tabs by delegating to the application.
     *
     * @param e action event triggering the bulk close
     */
    public void actionPerformed(ActionEvent e) {
        this.myTagger.removeAllTabs();
    }
}
