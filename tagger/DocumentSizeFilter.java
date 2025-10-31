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
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

class DocumentSizeFilter extends DocumentFilter {
    private final int myMaxCharacters;

    /**
     * Constructs a filter that enforces a maximum character count on a text
     * document. Attempts to insert or replace text that would exceed the limit
     * are rejected and a system beep is emitted for user feedback.
     *
     * @param maxChars maximum allowed characters in the document
     */
    DocumentSizeFilter(int maxChars) {
        this.myMaxCharacters = maxChars;
    }

    /**
     * Intercepts insertion of new text. Delegates to the superclass only when
     * the resulting document length would not exceed {@code myMaxCharacters}.
     * Otherwise emits a beep to indicate the limit has been reached.
     *
     * @param fb   filter bypass allowing direct document modification
     * @param offs offset into the document where the insertion occurs
     * @param str  text being inserted (may be null per API contract; if null no change)
     * @param a    attribute set for the inserted content
     * @throws BadLocationException if the offset is invalid
     */
    public void insertString(DocumentFilter.FilterBypass fb, int offs, String str, AttributeSet a) throws BadLocationException {
        if (fb.getDocument().getLength() + str.length() <= this.myMaxCharacters) {
            super.insertString(fb, offs, str, a);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    /**
     * Intercepts replacement of existing text. Allows the operation only if the
     * new length after replacement would not exceed the configured maximum. Emits
     * a beep if the limit would be surpassed.
     *
     * @param fb     filter bypass allowing direct document modification
     * @param offs   starting offset of the replace operation
     * @param length number of characters to remove
     * @param str    replacement text (may be null meaning removal only)
     * @param a      attribute set applied to the replacement
     * @throws BadLocationException if the offset/length are invalid
     */
    public void replace(DocumentFilter.FilterBypass fb, int offs, int length, String str, AttributeSet a) throws BadLocationException {
        if (fb.getDocument().getLength() + str.length() - length <= this.myMaxCharacters) {
            super.replace(fb, offs, length, str, a);
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }
}
