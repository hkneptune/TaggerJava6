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
import java.util.List;
import java.util.Scanner;
import javax.swing.AbstractAction;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;

import net.iharder.dnd.FileDrop;

/**
 * Action for opening audio files in the editor, supporting both file chooser and drag-and-drop.
 * Handles asynchronous loading and artwork extraction using SwingWorker. Integrates with Tab management.
 */
class OpenAction
        extends AbstractAction
        implements FileDrop.Listener {
    private static int FILE_COUNT = 0;
    private final Tagger myTagger;

    /**
     * Constructs the open action, localizing label, accelerator, and mnemonic, and wiring
     * to the main application for dialog and tab access.
     *
     * @param tagger main application reference
     */
    OpenAction(Tagger tagger) {
        super(Tagger.getString("open.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(79, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("open.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Handles the open action from the file chooser. Dispatches to open routine for selected files.
     *
     * @param e action event (unused)
     */
    public void actionPerformed(ActionEvent e) {
        File[] files = this.myTagger.showOpenDialog();
        if (files != null) open(files);
    }

    /**
     * Extracts artwork from the given tab's file using AtomicParsley, saving images to a temp directory.
     * Runs asynchronously and adds extracted artwork to the tab.
     *
     * @param tab tab whose file to extract artwork from
     */
    private void extractArt(final Tab tab) {
        final File temp = new File("temp / " + FILE_COUNT);
        temp.mkdirs();
        temp.deleteOnExit();
        SwingWorker<Object, Object> worker = new SwingWorker<Object, Object>() {
            public Object doInBackground() {
                File file = tab.getFile();
                try {
                    AtomicParsley.execute(new String[]{AtomicParsley.getExecutable(), file.getAbsolutePath(), " -  - extractPixToPath", this.val$temp.getAbsolutePath() + " / " + file.getName()}).waitFor();
                    OpenAction.FILE_COUNT++;
                } catch (Exception e) {
                }
                return null;
            }

            protected void done() {
                for (File file : temp.listFiles()) {
                    try {
                        tab.addArtwork(file);
                        file.deleteOnExit();
                    } catch (Exception e) {
                    }
                }
            }
        };
        worker.execute();
    }

    /**
     * Opens the given files asynchronously, creating tabs for each and enabling actions.
     *
     * @param files array of files to open
     */
    private void open(File... files) {
        SwingWorker<Object, Tab> worker = new SwingWorker<Object, Tab>() {
            public Object doInBackground() {
                for (File file : files) {
                    if (file != null) {
                        Scanner in2;
                        Tab tab = new Tab(OpenAction.this.myTagger, file);
                        Scanner in1 = null;
                    }
                }
                return null;
            }

            protected void process(List<Tab> tabs) {
                for (Tab tab : tabs) {
                    OpenAction.this.myTagger.addTab(tab);
                    tab.setSaved(true);
                }
                OpenAction.this.myTagger.setActionsEnabled(true);
            }
        };
        worker.execute();
    }

    /**
     * Handles drag-and-drop of files, filtering for MPEG4 files and opening them.
     *
     * @param files array of dropped files
     */
    public void filesDropped(File[] files) {
        for (int i = 0; i < files.length; i++) {
            if (!Tagger.MPEG4_FILTER.accept(files[i])) {
                files[i] = null;
            }
        }
        open(files);
    }
}
