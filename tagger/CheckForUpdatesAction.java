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
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.URL;
import javax.swing.AbstractAction;
import javax.swing.JOptionPane;

/**
 * Action that checks a remote endpoint for newer application versions.
 * <p>
 * Performs a simple HTTP GET to retrieve the latest published version number
 * and compares it to the currently running version. User feedback is provided
 * via an informational dialog. Errors are routed through the application's
 * central error handling mechanism.
 * </p>
 */
class CheckForUpdatesAction extends AbstractAction {
    /** Remote endpoint returning latest version as a plain integer on first line. */
    private static final String UPDATE_URL = "https://example.com/tagger/latest-version.txt"; // Placeholder URL
    private final Tagger myTagger;

    /**
     * Constructs a new update checking action bound to the application frame.
     *
     * @param tagger main application instance for dialog parenting and error handling
     */
    CheckForUpdatesAction(Tagger tagger) {
        super(Tagger.getString("check_for_updates.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("check_for_updates.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Performs the update check by fetching the latest version number.
     * <p>
     * If the remote version is greater than the current version a message
     * indicating availability of updates is shown; otherwise a no-updates
     * message is displayed. Network or parsing errors are reported through
     * {@link Tagger#showError(String, Exception)}.
     * </p>
     *
     * @param e action event triggering the check
     */
    public void actionPerformed(ActionEvent e) {
        try (BufferedReader br = new BufferedReader(new InputStreamReader(new URL(UPDATE_URL).openStream()))) {
            String firstLine = br.readLine();
            int latest = Integer.parseInt(firstLine.trim());
            String message = latest > Tagger.getVersion()
                    ? Tagger.getString("check_for_updates.dialog.updatesAvailable")
                    : Tagger.getString("check_for_updates.dialog.noUpdatesAvailable");
            JOptionPane.showMessageDialog(this.myTagger, message, Tagger.getString("check_for_updates.dialog.title"), JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            this.myTagger.showError(Tagger.getString("error.check_for_updates"), ex);
        }
    }
}
