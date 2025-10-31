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

/**
 * Swing action for removing the currently selected artwork from the active tab.
 * Disabled when no artwork is selected. Integrates with the tab's artwork management.
 */
class RemoveArtworkAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs the remove artwork action, localizing label and mnemonic, and wiring
     * to the main application for tab and artwork access. Initially disabled.
     *
     * @param tagger main application reference
     */
    RemoveArtworkAction(Tagger tagger) {
        super(Tagger.getString("remove_artwork.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("remove_artwork.menu.mnemonic")));
        setEnabled(false);
        this.myTagger = tagger;
    }

    /**
     * Updates the enabled state based on whether there is a selected tab and artwork item.
     */
    void update() {
        setEnabled((this.myTagger.getSelectedTab() != null && this.myTagger.getSelectedTab().getSelectedArtwork() != null));
    }

    /**
     * Removes the currently selected artwork from the active tab.
     *
     * @param e action event (unused)
     */
    public void actionPerformed(ActionEvent e) {
        this.myTagger.getSelectedTab().removeArtwork(this.myTagger.getSelectedTab().getSelectedArtwork());
    }
}
