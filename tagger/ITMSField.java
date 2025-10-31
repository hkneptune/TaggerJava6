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

import javax.swing.JCheckBox;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SpringLayout;

/**
 * Composite field for iTunes Metadata Service (ITMS) data combining a read-only
 * text display with a checkbox indicating whether the field is populated. Used
 * in the metadata editor for displaying and tracking ITMS metadata atom values.
 */
class ITMSField extends JPanel {
    private final JTextField myField;
    private final JCheckBox myCheckBox;

    /**
     * Constructs an ITMS field with a read-only text input paired with a disabled
     * checkbox in a horizontal spring layout. The text field is wired to the main
     * {@link Tagger} listeners for coordinated event handling.
     *
     * @param tagger application reference for wiring listeners
     */
    ITMSField(Tagger tagger) {
        super(new SpringLayout());
        this.myField = new JTextField();
        this.myField.setEditable(false);
        add(this.myField);
        this.myCheckBox = new JCheckBox();
        this.myCheckBox.setEnabled(false);
        this.myCheckBox.setOpaque(false);
        add(this.myCheckBox);
        tagger.addListeners(this.myField);
        setOpaque(false);
        SpringUtilities.makeCompactGrid(this, 1, 2, 0, 0, 3, 0);
    }

    /**
     * Returns the underlying text field component.
     *
     * @return the {@link JTextField} used for display
     */
    JTextField getField() {
        return this.myField;
    }

    /**
     * Sets the text content and enables the checkbox to indicate the field is populated.
     *
     * @param text value to display
     */
    void setText(String text) {
        this.myField.setText(text);
        this.myCheckBox.setSelected(true);
        this.myCheckBox.setEnabled(true);
    }

    /**
     * Checks whether the associated checkbox is selected (i.e., the field contains data).
     *
     * @return true if selected, false otherwise
     */
    boolean isSelected() {
        return this.myCheckBox.isSelected();
    }
}
