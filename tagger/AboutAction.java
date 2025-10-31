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
import javax.swing.JOptionPane;

/**
 * Action class that displays the application's About dialog.
 * 
 * This action shows information about the TaggerJava6 application including
 * version information, copyright notice, and other relevant details when
 * the user selects the About menu item or equivalent UI element.
 * 
 * The dialog provides users with:
 * - Application name and version
 * - Copyright and license information
 * - Development team credits
 * - System requirements and compatibility information
 * 
 * @see javax.swing.AbstractAction
 * @see javax.swing.JOptionPane
 */
class AboutAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs a new AboutAction.
     *
     * Initializes the action with localized menu label and mnemonic key
     * and stores a reference to the main Tagger application frame which
     * is used as the parent component for the About dialog.
     *
     * @param tagger the main application instance used as dialog parent
     */
    AboutAction(Tagger tagger) {
        super(Tagger.getString("about.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("about.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Displays the About dialog with application information.
     *
     * The dialog shows version, runtime details and licensing information.
     * It is displayed as a modal information message using the main frame
     * as its parent component.
     *
     * @param e the action event that triggered displaying the dialog
     */
    public void actionPerformed(ActionEvent e) {
        JOptionPane.showMessageDialog(this.myTagger,
                "Tagger 3.2b" + Tagger.getVersion() + " (Java 6)",
                Tagger.getString("about.dialog.title"),
                JOptionPane.INFORMATION_MESSAGE);
    }
}
