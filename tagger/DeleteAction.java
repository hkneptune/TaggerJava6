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
import javax.swing.KeyStroke;
import javax.swing.event.CaretEvent;
import javax.swing.event.CaretListener;
import javax.swing.text.JTextComponent;
import javax.swing.text.TextAction;

/**
 * Localized delete action for text components. Provides keyboard accelerator and
 * mnemonic sourced from i18n resources and manages its enabled state based on
 * caret position and selection. Enabled when:
 * <ul>
 *   <li>The component is editable and enabled;</li>
 *   <li>There is a non-empty selection (delete will remove selection); or</li>
 *   <li>The caret is not positioned at the very end of the document (text can be deleted forward).</li>
 * </ul>
 * When performed, it delegates to the component's existing Delete keystroke action
 * (VK_DELETE) ensuring consistent behavior with default Swing key bindings.
 */
class DeleteAction extends TextAction implements CaretListener {

    /**
     * Constructs the delete action, wiring localized label, accelerator (Delete key),
     * and mnemonic. Initially disabled until a caret evaluation occurs.
     */
    DeleteAction() {
        super(Tagger.getString("delete.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(127, 0));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("delete.menu.mnemonic")));
        setEnabled(false);
    }

    /**
     * Executes the delete operation by invoking the text component's bound Delete
     * action. This preserves any overridden behavior in custom text components while
     * still allowing centralized enable logic here.
     *
     * @param e the action event (source should allow resolving a {@link JTextComponent})
     */
    public void actionPerformed(ActionEvent e) {
        JTextComponent c = getTextComponent(e);
        if (c != null) {
            c.getActionForKeyStroke(KeyStroke.getKeyStroke(127, 0)).actionPerformed(null);
        }
    }

    /**
     * Updates the enabled state whenever the caret moves or selection changes. Enabled
     * if there is a selection OR the caret is not at the final character index.
     *
     * @param e caret event containing current dot/mark positions
     */
    public void caretUpdate(CaretEvent e) {
        JTextComponent c = (JTextComponent) e.getSource();
        setEnabled((c.isEditable() && c.isEnabled() && (e.getDot() != e.getMark() || e.getDot() < c.getText().length() - 1)));
    }
}
