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
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.KeyStroke;
import javax.swing.text.JTextComponent;
import javax.swing.text.TextAction;

/**
 * Action class for selecting all text in a text component.
 *
 * This action is typically bound to Ctrl+A and enables/disables itself
 * based on focus events. It extends TextAction for integration with
 * Swing text components and implements FocusListener for focus management.
 *
 * @see javax.swing.text.TextAction
 * @see javax.swing.text.JTextComponent
 */
class SelectAllAction extends TextAction implements FocusListener {
    /**
     * Constructs the SelectAllAction, setting up label, accelerator, and mnemonic.
     * Initially disabled until a text component gains focus.
     */
    SelectAllAction() {
        super(Tagger.getString("select_all.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(65, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("select_all.menu.mnemonic")));
        setEnabled(false);
    }

    /**
     * Invoked when the select all action is performed. Selects all text in the focused component.
     *
     * @param e the action event
     */
    public void actionPerformed(ActionEvent e) {
        JTextComponent c = getTextComponent(e);
        if (c != null) getTextComponent(e).selectAll();
    }

    /**
     * Enables the action when a text component gains focus.
     *
     * @param e the focus event
     */
    public void focusGained(FocusEvent e) {
        setEnabled(true);
    }

    /**
     * Updates enabled state when focus is lost, depending on the opposite component.
     *
     * @param e the focus event
     */
    public void focusLost(FocusEvent e) {
        setEnabled((e.isTemporary() || e.getOppositeComponent() instanceof JTextComponent));
    }
}
