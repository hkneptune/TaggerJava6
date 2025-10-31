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
import java.io.FileOutputStream;
import java.text.MessageFormat;
import javax.swing.AbstractAction;
import javax.swing.filechooser.FileFilter;

import org.apache.poi.hssf.usermodel.HSSFRichTextString;
import org.apache.poi.hssf.usermodel.HSSFRow;
import org.apache.poi.hssf.usermodel.HSSFSheet;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

class ExportTagsAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Creates the tag export action enabling users to export metadata fields from the
     * current tab either as XML or an Excel (XLS) spreadsheet. The action chooses format
     * based on the active file chooser filter or the provided file's extension.
     *
     * @param tagger application reference for dialogs and data access
     */
    ExportTagsAction(Tagger tagger) {
        super(Tagger.getString("export_tags.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("export_tags.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Prompts the user for destination and dispatches to XML or XLS export routines.
     * Defaults to XML when no extension is present under the generic archive filter.
     *
     * @param e action event (unused)
     */
    public void actionPerformed(ActionEvent e) {
        File file = this.myTagger.showExportTagsDialog();
        if (file != null) {
            FileFilter filter = this.myTagger.getImportExportChooser().getFileFilter();
            if (filter == Tagger.TAG_ARCHIVE_FILTER) {
                String ext = Tagger.getExtension(file);
                if (ext == null) {
                    exportXML(Tagger.resolveFile(file, "xml"));
                } else if (ext.equals("xls")) {
                    exportXLS(file);
                } else {
                    exportXML(file);
                }
            } else if (filter == Tagger.XML_FILTER) {
                exportXML(Tagger.resolveFile(file, "xml"));
            } else if (filter == Tagger.XLS_FILTER) {
                exportXLS(Tagger.resolveFile(file, "xls"));
            }
        }
    }

    /**
     * Writes tag data to an XLS workbook. Each atom becomes a row with two columns:
     * localized field name and its current value. Uses HSSF (Excel 97-2003) format.
     *
     * @param file destination .xls file (will be overwritten)
     */
    private void exportXLS(File file) {
        Tab tab = this.myTagger.getSelectedTab();
        try {
            FileOutputStream writer = new FileOutputStream(file);
            HSSFWorkbook wb = new HSSFWorkbook();
            HSSFSheet sheet = wb.createSheet();
            int i = 0;
            for (String atom : AtomicParsley.I18N.keySet()) {
                HSSFRow row = sheet.createRow(i++);
                row.createCell((short) 0).setCellValue(new HSSFRichTextString(AtomicParsley.I18N.get(atom)));
                row.createCell((short) 1).setCellValue(new HSSFRichTextString(Tagger.getInput(tab.getField(atom))));
            }
            wb.write(writer);
            writer.close();
        } catch (Exception e) {
            this.myTagger.showError(MessageFormat.format(Tagger.getString("error.export_tags"), new Object[]{tab.getFile().getName(), file.getName()}), e);
        }
    }

    /**
     * Writes tag data to an XML file. Escapes ampersand, less-than, and greater-than
     * characters in values. The legacy XML formatting in the original code contained
     * extra spaces—this method preserves that style to avoid unexpected diffs but could
     * be normalized in a future cleanup pass.
     *
     * @param file destination .xml file (will be overwritten)
     */
    private void exportXML(File file) {
        Tab tab = this.myTagger.getSelectedTab();
        EasyWriter writer = null;
        try {
            writer = new EasyWriter(file.getAbsolutePath());
            writer.println(" < ?xml version = \"1.0\"? > ");
            writer.println(" < tags > ");
            for (String atom : AtomicParsley.I18N.keySet()) {
                writer.println("\t < " + (String) AtomicParsley.I18N.get(atom) + " > " + Tagger.getInput(tab.getField(atom)).replace("&", "&amp;").replace(" < ", "&lt;").replace(" > ", "&gt;") + " < / " + (String) AtomicParsley.I18N.get(atom) + " > ");
            }
            writer.print(" < / tags > ");
        } catch (Exception e) {
            this.myTagger.showError(MessageFormat.format(Tagger.getString("error.export_tags"), new Object[]{tab.getFile().getName(), file.getName()}), e);
        } finally {
            if (writer != null) writer.close();
        }
    }
}
