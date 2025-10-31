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
import java.io.File;
import java.text.MessageFormat;
import javax.swing.AbstractAction;

/**
 * Action class that handles importing artwork into an audio file.
 * 
 * This action allows users to select one or more image files (JPEG, PNG)
 * and add them as artwork to the currently selected audio file tab. It
 * integrates with the main Tagger application to display a file chooser
 * and manages the process of adding the selected artwork to the tab.
 * 
 * Key Features:
 * - Opens a file chooser for selecting image files
 * - Supports multi-selection for importing multiple artworks at once
 * - Handles exceptions during the import process and displays user-friendly
 *   error messages
 * - Updates the tab's artwork display after successful import
 * 
 * @see javax.swing.AbstractAction
 * @see Tagger#showImportArtworkDialog()
 * @see Tab#addArtwork(File)
 */
class ImportArtworkAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs a new ImportArtworkAction with the specified Tagger instance.
     * 
     * Initializes the action with localized text and a mnemonic key.
     * 
     * @param tagger the main Tagger application instance
     */
    ImportArtworkAction(Tagger tagger) {
        super(Tagger.getString("import_artwork.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("import_artwork.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Performs the artwork import operation.
     * 
     * This method is invoked when the user triggers the action. It displays
     * the import artwork dialog, iterates through the selected image files,
     * and adds each one to the currently active tab. If an error occurs
     * during the import of any file, it displays an error message to the user.
     * 
     * @param e the action event that triggered this import operation
     */
    public void actionPerformed(ActionEvent e) {
        File[] files = this.myTagger.showImportArtworkDialog();
        if (files != null) for (File file : files) {
            try {
                this.myTagger.getSelectedTab().addArtwork(file);
            } catch (Exception ex) {
                this.myTagger.showError(MessageFormat.format(Tagger.getString("error.import_artwork"), new Object[]{file, this.myTagger.getSelectedTab().getFile()}), ex);
            }
        }
    }
}
