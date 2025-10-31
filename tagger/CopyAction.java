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

import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.KeyStroke;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.text.DefaultEditorKit;
import javax.swing.text.JTextComponent;

/**
 * Action class that handles copy operations for text components.
 * 
 * This action extends the default Swing copy action to provide enhanced
 * control over when the copy operation is enabled. It listens to caret
 * and focus events to enable the action only when text is selected in a
 * focused text component.
 * 
 * Key Features:
 * - Enables/disables based on text selection and focus state
 * - Provides standard copy keyboard shortcut (Ctrl+C)
 * 
 * @see javax.swing.text.DefaultEditorKit.CopyAction
 * @see javax.swing.event.CaretListener
 * @see java.awt.event.FocusListener
 */
class CopyAction extends DefaultEditorKit.CopyAction implements CaretListener, FocusListener {
    
    /**
     * Constructs a new CopyAction.
     * 
     * Initializes the action with localized text, keyboard shortcut, and a
     * mnemonic key. The action is initially disabled.
     */
    CopyAction() {
        putValue("Name", Tagger.getString("copy.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(67, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("copy.menu.mnemonic")));
        setEnabled(false);
    }

    /**
     * Handles the focus gained event for a text component.
     * 
     * When a text component gains focus, this method enables the copy action.
     * 
     * @param e the focus event
     */
    public void focusGained(FocusEvent e) {
        final JTextComponent c = (JTextComponent) e.getSource();
        caretUpdate(new CaretEvent(c) {
            public int getDot() {
                return c.getCaret().getDot();
            }

            public int getMark() {
                return c.getCaret().getMark();
            }
        });
    }

    /**
     * Handles the focus lost event for a text component.
     * 
     * When the text component loses focus, this method disables the copy action
     * unless the focus loss is temporary or the focus is moving to another
     * text component.
     * 
     * @param e the focus event
     */
    public void focusLost(FocusEvent e) {
        if (!e.isTemporary() && !(e.getOppositeComponent() instanceof JTextComponent)) setEnabled(false);
    }

    /**
     * Handles caret update events in a text component.
     * 
     * This method is called when the text selection (caret position) changes.
     * It enables the copy action only if there is a text selection (i.e., the
     * mark and dot of the caret are different).
     * 
     * @param e the caret event
     */
    public void caretUpdate(CaretEvent e) {
        setEnabled((e.getMark() != e.getDot()));
    }
}
