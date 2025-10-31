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

import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.FlavorEvent;
import java.awt.datatransfer.FlavorListener;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import javax.swing.KeyStroke;
import javax.swing.text.DefaultEditorKit;
import javax.swing.text.JTextComponent;

/**
 * Action class that handles paste operations for text components.
 * 
 * This action extends the default Swing paste action to provide enhanced
 * control over when the paste operation is enabled. It listens to focus
 * and clipboard flavor changes to enable the action only when there is
 * pasteable content on the clipboard and a text component is focused.
 * 
 * Key Features:
 * - Enables/disables based on clipboard content and focus state
 * - Integrates with the system clipboard to monitor content changes
 * - Provides standard paste keyboard shortcut (Ctrl+V)
 * 
 * @see javax.swing.text.DefaultEditorKit.PasteAction
 * @see java.awt.event.FocusListener
 * @see java.awt.datatransfer.FlavorListener
 */
class PasteAction
        extends DefaultEditorKit.PasteAction
        implements FocusListener, FlavorListener {

    /**
     * Constructs a new PasteAction.
     * 
     * Initializes the action with localized text, keyboard shortcut, and a
     * mnemonic key. It also registers a listener to the system clipboard
     * to be notified of content changes. The action is initially disabled.
     */
    PasteAction() {
        putValue("Name", Tagger.getString("paste.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(86, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("paste.menu.mnemonic")));
        setEnabled(false);
        Toolkit.getDefaultToolkit().getSystemClipboard().addFlavorListener(this);
    }

    /**
     * Handles the focus gained event for a text component.
     * 
     * When a text component gains focus, this method checks if it is editable
     * and enabled. If so, it triggers a check of the clipboard content to
     * determine if the paste action should be enabled.
     * 
     * @param e the focus event
     */
    public void focusGained(FocusEvent e) {
        JTextComponent c = (JTextComponent) e.getComponent();
        if (c.isEditable() && c.isEnabled()) flavorsChanged((FlavorEvent) null);
    }

    /**
     * Handles changes in the available clipboard data flavors.
     * 
     * This method is called when the content of the system clipboard changes.
     * It checks if there is text content available to be pasted and enables
     * or disables the action accordingly.
     * 
     * @param e the flavor event (can be null if called manually)
     */
    public void flavorsChanged(FlavorEvent e) {
        Clipboard c = Toolkit.getDefaultToolkit().getSystemClipboard();
        try {
            setEnabled((c.getData(DataFlavor.selectBestTextFlavor(c.getAvailableDataFlavors())) != null));
        }
        catch (Exception ex) {
            setEnabled(false);
        }
    }

    /**
     * Handles the focus lost event for a text component.
     * 
     * When the text component loses focus, the paste action is disabled.
     * 
     * @param e the focus event
     */
    public void focusLost(FocusEvent e) {
        setEnabled(false);
    }
}
