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

/**
 * Action that closes the currently selected tab in the Tagger application.
 * <p>
 * Provides keyboard accelerator (Ctrl+W) and mnemonic integration and delegates
 * actual tab removal to {@link Tagger#removeTab(Tab)}.
 * </p>
 */
class CloseAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Constructs a new CloseAction bound to the supplied application instance.
     * Initializes localized label, accelerator and mnemonic values.
     *
     * @param tagger main application instance used for tab management
     */
    CloseAction(Tagger tagger) {
        super(Tagger.getString("close.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(87, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("close.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Closes the currently selected tab if any.
     * Delegates removal logic to the application which performs save prompts
     * and state updates as needed.
     *
     * @param e action event triggering the close
     */
    public void actionPerformed(ActionEvent e) {
        this.myTagger.removeTab(this.myTagger.getSelectedTab());
    }
}
