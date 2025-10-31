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

import java.awt.Desktop;
import java.awt.event.ActionEvent;
import java.net.URI;
import javax.swing.AbstractAction;

class GoToSiteAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Creates an action that opens the project's website (or support page) in the
     * user's default browser. Localizes label and mnemonic via {@link Tagger}.
     *
     * @param tagger application reference for error dialog display
     */
    GoToSiteAction(Tagger tagger) {
        super(Tagger.getString("visit_site.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("visit_site.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Attempts to open the configured project URL using {@link Desktop#browse(URI)}.
     * Any exception (missing desktop support, malformed URI, security restriction)
     * is reported in a localized error dialog.
     *
     * NOTE: Replace the placeholder URL with the actual project site.
     *
     * @param e action event (unused)
     */
    public void actionPerformed(ActionEvent e) {
        try {
            Desktop.getDesktop().browse(new URI("https://example.com/tagger"));
        } catch (Exception ex) {
            this.myTagger.showError(Tagger.getString("error.visit_site"), ex);
        }
    }
}
