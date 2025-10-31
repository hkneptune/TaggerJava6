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

import java.awt.Dimension;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.io.StringReader;
import java.io.StringWriter;
import javax.swing.BoxLayout;
import javax.swing.DefaultCellEditor;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

/**
 * UI component for editing cast and crew information encoded in the iTunes
 * proprietary {@code iTunMOVI} atom. Provides a table interface where each
 * row contains a person's name and their role (Actor, Director, Producer).
 * <p>
 * The component supports adding, removing and editing entries via keyboard
 * and button interactions. Data can be serialized to / from the XML plist
 * structure expected by AtomicParsley for the {@code iTunMOVI} atom.
 * </p>
 */
class CastField extends JPanel implements ActionListener, KeyListener {
    private static final String[] ROLES = new String[]{Tagger.getString("role.actor"), Tagger.getString("role.director"), Tagger.getString("role.producer")};
    private static final String[] COLUMNS = new String[]{Tagger.getString("tag.cast.name"), Tagger.getString("tag.cast.role")};
    private final DefaultTableModel myModel;
    private final TableSorter mySorter;
    private final JButton myButton;
    private final JTable myTable;
    private final Tab myTab;

    /**
     * Constructs a CastField bound to a {@link Tab} for change tracking.
     * Initializes the table model, sorter and editing facilities.
     *
     * @param tab parent tab whose saved state is updated when edits occur
     */
    CastField(Tab tab) {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        this.myTab = tab;
        this.myModel = new DefaultTableModel(COLUMNS, 0);
        this.mySorter = new TableSorter(this.myModel);
        this.myTable = new JTable(this.mySorter);
        this.myTable.addKeyListener(this);
        this.myTable.getColumnModel().getColumn(1).setCellEditor(new DefaultCellEditor(new JComboBox<>(ROLES)));
        this.myTable.setCellSelectionEnabled(true);
        this.myTable.setPreferredScrollableViewportSize(new Dimension(this.myTable.getPreferredScrollableViewportSize().width, this.myTable.getRowHeight() * 10));
        add(new JScrollPane(this.myTable));
        this.mySorter.setTableHeader(this.myTable.getTableHeader());
        this.myButton = new JButton(Tagger.getString("tag.cast.add_member"));
        this.myButton.addActionListener(this);
        this.myButton.setAlignmentX(0.5F);
        add(this.myButton);
        setOpaque(false);
    }

    /**
     * Adds a new empty cast row and begins editing the name cell.
     * Marks the parent tab as unsaved.
     *
     * @param e action event from the add button
     */
    public void actionPerformed(ActionEvent e) {
        this.myModel.addRow(new String[]{"", ROLES[0]});
        int viewIndex = this.mySorter.viewIndex(this.myModel.getRowCount() - 1);
        this.myTable.scrollRectToVisible(this.myTable.getCellRect(viewIndex, 0, false));
        this.myTable.editCellAt(viewIndex, 0);
        if (this.myTable.getEditorComponent() != null) {
            this.myTable.getEditorComponent().requestFocusInWindow();
        }
        this.myTab.setSaved(false);
    }

    /**
     * Handles deletion of selected rows when Delete or Backspace keys are pressed.
     * Updates the saved state accordingly.
     *
     * @param e key event
     */
    public void keyPressed(KeyEvent e) {
        if ((e.getKeyCode() == KeyEvent.VK_DELETE || e.getKeyCode() == KeyEvent.VK_BACK_SPACE) && this.myTable.getSelectedRowCount() > 0) {
            int[] rows = this.myTable.getSelectedRows();
            for (int i = 0; i < rows.length; i++) {
                this.myModel.removeRow(this.mySorter.modelIndex(rows[i] - i));
            }
            this.myTab.setSaved(false);
        }
    }

    /** No-op (unused). */
    public void keyTyped(KeyEvent e) { }
    /** No-op (unused). */
    public void keyReleased(KeyEvent e) { }

    /**
     * Serializes the current cast data to an XML plist string suitable for
     * storage in the {@code iTunMOVI} atom.
     *
     * @return XML string, empty string if no rows, or {@code null} on error
     */
    String getText() {
        if (this.myTable.getRowCount() == 0) {
            return "";
        }
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
            doc.setXmlStandalone(true);
            Element plist = doc.createElement("plist");
            plist.setAttribute("version", "1.0");
            doc.appendChild(plist);
            Element dict = doc.createElement("dict");
            plist.appendChild(dict);

            Element castKey = doc.createElement("key");
            castKey.setTextContent("cast");
            Element castArray = doc.createElement("array");
            Element directorsKey = doc.createElement("key");
            directorsKey.setTextContent("directors");
            Element directorsArray = doc.createElement("array");
            Element producersKey = doc.createElement("key");
            producersKey.setTextContent("producers");
            Element producersArray = doc.createElement("array");

            int cast = 0, directors = 0, producers = 0;
            for (int i = 0; i < this.myModel.getRowCount(); i++) {
                Element iDict = doc.createElement("dict");
                Element iKey = doc.createElement("key");
                iKey.setTextContent("name");
                iDict.appendChild(iKey);
                Element iString = doc.createElement("string");
                iString.setTextContent((String) this.myModel.getValueAt(i, 0));
                iDict.appendChild(iString);
                String role = (String) this.myModel.getValueAt(i, 1);
                if (role.equals(ROLES[0])) {
                    castArray.appendChild(iDict); cast++;
                } else if (role.equals(ROLES[1])) {
                    directorsArray.appendChild(iDict); directors++;
                } else if (role.equals(ROLES[2])) {
                    producersArray.appendChild(iDict); producers++;
                }
            }
            if (cast > 0) { dict.appendChild(castKey); dict.appendChild(castArray); }
            if (directors > 0) { dict.appendChild(directorsKey); dict.appendChild(directorsArray); }
            if (producers > 0) { dict.appendChild(producersKey); dict.appendChild(producersArray); }

            Transformer transformer = TransformerFactory.newInstance().newTransformer();
            transformer.setOutputProperty(OutputKeys.INDENT, "yes");
            transformer.setOutputProperty(OutputKeys.METHOD, "xml");
            StreamResult result = new StreamResult(new StringWriter());
            transformer.transform(new DOMSource(doc), result);
            return result.getWriter().toString();
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * Loads cast data from a plist XML string produced by {@link #getText()}.
     * Existing rows are cleared before import.
     *
     * @param data XML plist or null/empty to clear
     */
    void setText(String data) {
        this.myModel.setRowCount(0);
        if (data == null || data.isEmpty()) {
            return;
        }
        try {
            Document doc = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(new InputSource(new StringReader(data)));
            Element rootDict = (Element) doc.getDocumentElement().getElementsByTagName("dict").item(0);
            if (rootDict == null) {
                return;
            }
            NodeList keys = rootDict.getElementsByTagName("key");
            NodeList arrays = rootDict.getElementsByTagName("array");
            int arrayIndex = 0;
            for (int i = 0; i < keys.getLength(); i++) {
                if (!keys.item(i).getParentNode().equals(rootDict)) {
                    continue;
                }
                String roleText = ((Element) keys.item(i)).getTextContent();
                int role;
                if (roleText.equals("cast")) {
                    role = 0;
                } else if (roleText.equals("directors")) {
                    role = 1;
                } else if (roleText.equals("producers")) {
                    role = 2;
                } else {
                    continue;
                }
                NodeList personDicts = ((Element) arrays.item(arrayIndex++)).getElementsByTagName("dict");
                for (int j = 0; j < personDicts.getLength(); j++) {
                    Element personDict = (Element) personDicts.item(j);
                    NodeList strings = personDict.getElementsByTagName("string");
                    if (strings.getLength() > 0) {
                        String name = strings.item(0).getTextContent();
                        this.myModel.addRow(new String[]{name, ROLES[role]});
                    }
                }
            }
        } catch (Exception ignored) {
            // swallow malformed input
        }
    }
}
