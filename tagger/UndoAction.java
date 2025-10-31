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
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.undo.UndoManager;

/**
 * Action class that handles undo operations for text editing components.
 * 
 * This action integrates with the Swing undo/redo framework to provide
 * undo functionality for metadata editing operations. It works with the
 * UndoManager associated with each tab to reverse the last performed action.
 * 
 * The action is automatically enabled/disabled based on whether undo
 * operations are available in the current tab's undo manager.
 * 
 * @see javax.swing.AbstractAction
 * @see javax.swing.undo.UndoManager
 * @see RedoAction
 */
class UndoAction extends AbstractAction {
    /** Reference to the main Tagger application instance */
    private final Tagger myTagger;

    /**
     * Constructs a new UndoAction with the specified Tagger instance.
     * 
     * Initializes the action with localized text, keyboard shortcut (Ctrl+Z),
     * and mnemonic key. The action starts in disabled state until undo
     * operations become available.
     * 
     * @param tagger the main Tagger application instance
     */
    UndoAction(Tagger tagger) {
        super(Tagger.getString("undo.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(90, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("undo.menu.mnemonic")));
        this.myTagger = tagger;
        setEnabled(false);
    }

    /**
     * Performs the undo operation on the currently selected tab.
     * 
     * This method retrieves the UndoManager from the currently selected tab
     * and performs an undo operation. After the undo, it updates the enabled
     * state of both this action and the corresponding redo action.
     * 
     * @param e the action event that triggered this undo operation
     */
    public void actionPerformed(ActionEvent e) {
        this.myTagger.getSelectedTab().getUndoManager().undo();
        update();
        this.myTagger.getRedoAction().update();
    }

    /**
     * Updates the enabled state of this action based on undo availability.
     * 
     * Checks if the current tab has an UndoManager with undoable operations.
     * The action is enabled only when undo operations are available.
     */
    void update() {
        UndoManager undoManager;
        try {
            undoManager = this.myTagger.getSelectedTab().getUndoManager();
        } catch (NullPointerException e) {
            undoManager = null;
        }

        if (undoManager != null && undoManager.canUndo()) {
            setEnabled(true);
            putValue("Name", undoManager.getUndoPresentationName());
            this.myTagger.getSelectedTab().setSaved(false);
        } else {
            setEnabled(false);
            putValue("Name", Tagger.getString("undo.menu.label"));
        }
    }
}
