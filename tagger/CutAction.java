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

class CutAction
        extends DefaultEditorKit.CutAction
        implements CaretListener, FocusListener {
        /**
         * Swing action providing localized Cut behavior for text components within the
         * application. The action dynamically enables/disables itself based on caret
         * selection and focus changes so menu/toolbar state always reflects whether a
         * cut is currently possible.
         * <p>
         * Enable Logic:
         * <ul>
         *   <li>Enabled only when the focused component is a {@link JTextComponent} that is editable and enabled.</li>
         *   <li>There must be a non-empty selection (caret dot != mark).</li>
         *   <li>Disabled when focus leaves text components (unless temporary focus change).</li>
         * </ul>
         * Keyboard shortcut and mnemonic are loaded from i18n resources via {@link Tagger#getString(String)} and
         * {@link Tagger#getMnemonic(String)} so they can be localized.
         */
    CutAction() {
        putValue("Name", Tagger.getString("cut.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(88, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("cut.menu.mnemonic")));
        setEnabled(false);
    }

        /**
         * Invoked when a {@link JTextComponent} gains focus. Triggers a synthetic caret
         * event to evaluate whether the action should be enabled (i.e., if a selection
         * exists). This mirrors how other selection-aware actions behave without
         * requiring external listeners.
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
         * Invoked when focus leaves a component. If the new focus target is not another
         * text component (and the event is not temporary) the action is disabled so it
         * no longer appears available.
         *
         * @param e the focus event
         */
    public void focusLost(FocusEvent e) {
        if (!e.isTemporary() && !(e.getOppositeComponent() instanceof JTextComponent)) setEnabled(false);
    }

        /**
         * Called whenever the caret changes (movement or selection adjustments). Enables
         * the action only when there is an actual selection (mark != dot) and the component
         * is editable and enabled.
         *
         * @param e caret update event with source component
         */
    public void caretUpdate(CaretEvent e) {
        JTextComponent c = (JTextComponent) e.getSource();
        setEnabled((c.isEditable() && c.isEnabled() && e.getMark() != e.getDot()));
    }
}
