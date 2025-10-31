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
import java.text.MessageFormat;
import javax.imageio.ImageIO;
import javax.swing.AbstractAction;
import javax.swing.filechooser.FileFilter;

class ExportArtworkAction extends AbstractAction {
    private final Tagger myTagger;

    /**
     * Creates the artwork export action. Localizes label/mnemonic and starts disabled
     * until a tab with selectable artwork is present. Export format is determined by
     * the active file chooser filter or inferred from the target file extension.
     *
     * @param tagger main application reference used for dialogs and selection retrieval
     */
    ExportArtworkAction(Tagger tagger) {
        super(Tagger.getString("export_artwork.menu.label"));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("export_artwork.menu.mnemonic")));
        setEnabled(false);
        this.myTagger = tagger;
    }

    /**
     * Prompts the user for a destination file then exports the currently selected
     * artwork from the active tab to disk, choosing an image format based on the
     * chooser's active filter (generic image, JPEG-only, PNG-only) or the file's
     * extension. Defaults to JPEG when unspecified.
     *
     * Error cases (I/O or encoding issues) surface via a localized error dialog.
     *
     * @param e action event (unused except for Swing convention)
     */
    public void actionPerformed(ActionEvent e) {
        File file = this.myTagger.showExportArtworkDialog();
        if (file != null) {
            FileFilter filter = this.myTagger.getArtworkChooser().getFileFilter();
            if (filter == Tagger.IMAGE_FILTER) {
                String ext = Tagger.getExtension(file);
                if (ext == null) {
                    export(Tagger.resolveFile(file, "jpg"), "jpeg");
                } else if (ext.equals("png")) {
                    export(file, "png");
                } else {
                    export(file, "jpeg");
                }
            } else if (filter == Tagger.JPEG_FILTER) {
                export(Tagger.resolveFile(file, "jpg"), "jpeg");
            } else if (filter == Tagger.PNG_FILTER) {
                export(Tagger.resolveFile(file, "png"), "png");
            }
        }
    }

    /**
     * Updates enabled state based on whether there is a selected tab and that tab
     * has an artwork item selected.
     */
    void update() {
        setEnabled((this.myTagger.getSelectedTab() != null && this.myTagger.getSelectedTab().getSelectedArtwork() != null));
    }

    /**
     * Performs the physical write of the artwork image to disk using {@link ImageIO}.
     * Displays an error dialog if the write fails for any reason.
     *
     * @param file destination file (resolved extension may differ from original)
     * @param type ImageIO format name (e.g. "jpeg", "png")
     */
    private void export(File file, String type) {
        try {
            ImageIO.write(this.myTagger.getSelectedTab().getSelectedArtwork().getImage(), type, file);
        } catch (Exception e) {
            this.myTagger.showError(MessageFormat.format(Tagger.getString("error.export_artwork"), new Object[]{this.myTagger.getSelectedTab().getFile(), file}), e);
        }
    }
}
