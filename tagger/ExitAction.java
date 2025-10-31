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

class ExitAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Creates an action that initiates application shutdown. The action label and
     * mnemonic are localized via the {@link Tagger} resource lookup. On invocation
     * it delegates to {@link Tagger#windowClosing(java.awt.event.WindowEvent)} to
     * perform any clean-up (saving, releasing resources) before calling {@link System#exit(int)}.
     *
     * @param tagger root application reference used for coordinated shutdown
     */
    ExitAction(Tagger tagger) {
        super(Tagger.getString("exit.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("exit.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Performs the exit sequence: triggers window closing logic (which may prompt
     * for unsaved changes) and then terminates the JVM with status code 0.
     *
     * @param e swing action event (unused)
     */
    public void actionPerformed(ActionEvent e) {
        this.myTagger.windowClosing(null);
        System.exit(0);
    }
}
