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
 * Swing action for redoing the last undone operation in the current tab.
 * Integrates with the tab's {@link UndoManager} and updates menu/toolbar state
 * and presentation name dynamically. Disabled when no redo is available.
 */
class RedoAction
        extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs the redo action, localizing label, accelerator, and mnemonic, and wiring
     * to the main application for tab and undo manager access. Initially disabled.
     *
     * @param tagger main application reference
     */
    RedoAction(Tagger tagger) {
        super(Tagger.getString("redo.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(89, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("redo.menu.mnemonic")));
        this.myTagger = tagger;
        setEnabled(false);
    }

    /**
     * Performs the redo operation using the current tab's undo manager, then updates
     * the enabled state and presentation name for both redo and undo actions.
     *
     * @param e action event (unused)
     */
    public void actionPerformed(ActionEvent e) {
        this.myTagger.getSelectedTab().getUndoManager().redo();
        update();
        this.myTagger.getUndoAction().update();
    }

    /**
     * Updates the enabled state and presentation name based on whether redo is available
     * in the current tab's undo manager. Falls back to default label if not available.
     */
    void update() {
        UndoManager undoManager;
        try {
            undoManager = this.myTagger.getSelectedTab().getUndoManager();
        } catch (NullPointerException e) {
            undoManager = null;
        }
        if (undoManager != null && undoManager.canRedo()) {
            setEnabled(true);
            putValue("Name", undoManager.getRedoPresentationName());
        } else {
            setEnabled(false);
            putValue("Name", Tagger.getString("redo.menu.label"));
        }
    }
}
