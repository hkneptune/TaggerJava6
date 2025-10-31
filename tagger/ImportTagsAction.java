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
import java.io.File;
import java.io.FileInputStream;
import java.text.MessageFormat;
import javax.swing.AbstractAction;
import javax.swing.JOptionPane;
import javax.swing.filechooser.FileFilter;
import javax.xml.parsers.DocumentBuilderFactory;

import net.iharder.dnd.FileDrop;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * Action for importing tag metadata from XML or XLS files into the current tab.
 * Supports drag-and-drop and file chooser workflows, with format auto-detection
 * based on file extension or chooser filter. Uses Apache POI for XLS and DOM for XML.
 */
class ImportTagsAction
        extends AbstractAction implements FileDrop.Listener {
    private final Tagger myTagger;

    /**
     * Constructs the import tags action, localizing label and mnemonic, and wiring
     * to the main application for dialog and tab access.
     *
     * @param tagger main application reference
     */
    ImportTagsAction(Tagger tagger) {
        super(Tagger.getString("import_tags.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("import_tags.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Handles the import action from the file chooser. Dispatches to XML or XLS
     * import routines based on filter or extension. Defaults to XML if extension is missing.
     *
     * @param e action event (unused)
     */
    public void actionPerformed(ActionEvent e) {
        File file = this.myTagger.showImportTagsDialog();
        if (file != null) {
            FileFilter filter = this.myTagger.getImportExportChooser().getFileFilter();
            if (filter == Tagger.TAG_ARCHIVE_FILTER) {
                String ext = Tagger.getExtension(file);
                if (ext == null) {
                    importXML(Tagger.resolveFile(file, "xml"));
                } else if (ext.equals("xls")) {
                    importXLS(file);
                } else {
                    importXML(file);
                }
            } else if (filter == Tagger.XML_FILTER) {
                importXML(Tagger.resolveFile(file, "xml"));
            } else if (filter == Tagger.XLS_FILTER) {
                importXLS(Tagger.resolveFile(file, "xls"));
            }
        }
    }

    /**
     * Handles drag-and-drop import. Prompts user for confirmation, then dispatches
     * to XML or XLS import based on file type.
     *
     * @param files array of dropped files
     */
    public void filesDropped(File[] files) {
        boolean xml = Tagger.XML_FILTER.accept(files[0]);
        boolean xls = Tagger.XLS_FILTER.accept(files[0]);
        if (!xml && !xls) {
            return;
        }
        String message = MessageFormat.format(Tagger.getString("warning.import_tags"), new Object[]{files[0].getName(), this.myTagger.getSelectedTab().getFile().getName()});
        if (JOptionPane.showConfirmDialog(this.myTagger, message, Tagger.getString("warning.dialog.title"), 0, 2) == 0)
            if (xml) {
                importXML(files[0]);
            } else if (xls) {
                importXLS(files[0]);
            }
    }

    /**
     * Imports tag data from an XLS spreadsheet. Each row is mapped to a metadata field
     * using the localized atom name. Uses Apache POI for parsing.
     *
     * @param file XLS file to import
     */
    private void importXLS(File file) {
        Tab tab = this.myTagger.getSelectedTab();
        try {
            FileInputStream fis = new FileInputStream(file);
            HSSFWorkbook wb = new HSSFWorkbook(fis);
            HSSFSheet sheet = wb.getSheetAt(0);
            for (int i = 0; i <= sheet.getLastRowNum(); i++) {
                HSSFRow row = sheet.getRow(i);
                if (row != null) {
                    Tagger.setInput(tab.getField(AtomicParsley.I18N.getKeyForValue(row.getCell((short) 0).getRichStringCellValue().getString())), row.getCell((short) 1).getRichStringCellValue().getString());
                }
            }
            fis.close();
        } catch (Exception e) {
            this.myTagger.showError(MessageFormat.format(Tagger.getString("error.import_tags"), new Object[]{file.getName(), tab.getFile().getName()}), e);
        }
    }

    /**
     * Imports tag data from an XML file. Each child element is mapped to a metadata field
     * using the tag name. Escapes are reversed to restore original values.
     *
     * @param file XML file to import
     */
    private void importXML(File file) {
        Tab tab = this.myTagger.getSelectedTab();
        try {
            NodeList tags = DocumentBuilderFactory.newInstance().newDocumentBuilder().parse(file).getDocumentElement().getChildNodes();
            for (int i = 0; i < tags.getLength(); i++) {
                if (tags.item(i).getNodeType() == 1) {
                    Element e = (Element) tags.item(i);
                    Tagger.setInput(tab.getField(AtomicParsley.I18N.getKeyForValue(e.getTagName())), e.getTextContent().replace("&lt;", " < ").replace("&gt;", " > ").replace("&amp;", "&"));
                }
            }
        } catch (Exception e) {
            this.myTagger.showError(MessageFormat.format(Tagger.getString("error.import_tags"), new Object[]{file.getName(), tab.getFile().getName()}), e);
        }
    }
}
