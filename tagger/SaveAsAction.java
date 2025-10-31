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
import javax.swing.AbstractAction;

/**
 * Action class for saving the current tab's metadata to a user-specified file.
 *
 * This action presents a file dialog to the user, allowing them to choose
 * a destination for saving the audio file with updated metadata. It then
 * delegates to SaveAction to perform the actual save operation.
 *
 * @see SaveAction
 * @see Tab
 */
class SaveAsAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs the SaveAsAction, setting up label and mnemonic.
     *
     * @param tagger the main application instance
     */
    SaveAsAction(Tagger tagger) {
        super(Tagger.getString("save_as.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("save_as.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Invoked when the save as action is performed. Prompts for a file and saves the current tab.
     *
     * @param e the action event
     */
    public void actionPerformed(ActionEvent e) {
        File file = this.myTagger.showSaveAsDialog();
        if (file != null) {
            Tab tab = this.myTagger.getSelectedTab();
            file = Tagger.resolveFile(file, Tagger.getExtension(tab.getFile()));
            this.myTagger.getSaveAction().save(tab, file);
        }
    }
}
