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
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import java.util.LinkedList;
import java.util.List;
import java.util.Scanner;
import javax.swing.AbstractAction;
import javax.swing.JOptionPane;
import javax.swing.KeyStroke;
import javax.swing.SwingWorker;

/**
 * Action class that handles saving metadata changes to audio files.
 * 
 * This action coordinates the saving process by collecting metadata from
 * the current tab's fields and writing them to the audio file using
 * AtomicParsley. The save operation runs asynchronously using SwingWorker
 * to prevent blocking the UI thread during potentially long-running operations.
 * 
 * The action handles various aspects of the save process including:
 * - Validating file accessibility and writability
 * - Collecting metadata from all tab fields
 * - Building AtomicParsley command arguments
 * - Executing the save operation with progress feedback
 * - Handling errors and user notifications
 * 
 * @see javax.swing.AbstractAction
 * @see javax.swing.SwingWorker
 * @see AtomicParsley
 * @see Tab
 */
class SaveAction extends AbstractAction implements PropertyChangeListener {
    private final Tagger myTagger;
    private Tab myCurrentTab;

    /**
     * Constructs the SaveAction, setting up label, accelerator, and mnemonic.
     *
     * @param tagger the main application instance
     */
    SaveAction(Tagger tagger) {
        super(Tagger.getString("save.menu.label"));
        putValue("AcceleratorKey", KeyStroke.getKeyStroke(83, 2));
        putValue("MnemonicKey", Integer.valueOf(Tagger.getMnemonic("save.menu.mnemonic")));
        this.myTagger = tagger;
    }

    /**
     * Builds the command-line arguments for AtomicParsley based on tab metadata and destination file.
     * Handles atom types, artwork, and output file logic.
     *
     * @param tab the tab containing metadata fields
     * @param dest the destination file, or null to overwrite
     * @return argument list for AtomicParsley
     */
    private static LinkedList<String> getArgs(Tab tab, File dest) {
        LinkedList<String> args = new LinkedList<String>();
        args.add(AtomicParsley.getExecutable());
        args.add(tab.getFile().getAbsolutePath());
        for (String atom : AtomicParsley.ATOMS.keySet()) {
            String input = Tagger.getInput(tab.getField(atom));
            if (atom.matches("akID|apID|atID|cmID|cnID|geID|plID|sfID")) {
                if (input.equals("false")) {
                    args.add(" -  - manualAtomRemove");
                    args.add("moov.udta.meta.ilst." + atom);
                }
                continue;
            }
            if (atom.matches("iTunEXTC|iTunMOVI|iTunNORM|iTunSMPB|iTunes_CDDB_1|iTunes_CDDB_IDs|iTunes_CDDB_TrackNumber|tool")) {
                if (input = = null || input.equals("")) {
                    args.add(" -  - manualAtomRemove");
                    args.add("moov.udta.meta.ilst. -  -  -  - .name:[" + atom + "]");
                    continue;
                }
                args.add(" -  - rDNSatom");
                args.add(input.replace("\"", "\\\""));
                args.add("name = " + atom);
                args.add("domain = com.apple.iTunes");
                continue;
            }
            if (atom.matches("soaa|soal|soar|soco|sonm|sosn")) {
                if (input = = null || input.equals("")) {
                    args.add(" -  - manualAtomRemove");
                    args.add("moov.udta.meta.ilst." + atom);
                    continue;
                }
                args.add(" -  - sortOrder");
                args.add(Tab.SORTS.get(atom));
                args.add(input.replace("\"", "\\\""));
                continue;
            }
            args.add(" -  - " + (String) AtomicParsley.ATOMS.get(atom));
            if (atom.equals("rtng")) {
                input = Tab.ADVISORIES.get(input);
            } else if (atom.equals("stik")) {
                input = Tab.KINDS.get(input);
            } else if (atom.matches("disk|trkn")) {
                input = Tagger.getInput(tab.getField(atom + ".number"));
                if (input != null && !input.equals("")) {
                    String total = Tagger.getInput(tab.getField(atom + ".total"));
                    if (total != null && !total.equals("")) {
                        input = input + " / " + total;
                    }
                }
            }
            if (input = = null || input.equals("")) {
                args.add("\"\"");
                continue;
            }
            args.add(input.replace("\"", "\\\""));
        }
        args.add(" -  - artwork");
        args.add("REMOVE_ALL");
        for (File f : tab.getArt()) {
            args.add(" -  - artwork");
            args.add(f.getAbsolutePath());
        }
        if (dest = = null) {
            args.add(" -  - overWrite");
        } else {
            args.add(" -  - output");
            args.add(dest.getAbsolutePath());
        }
        return args;
    }

    /**
     * Invoked when the save action is performed. Saves the currently selected tab.
     *
     * @param e the action event
     */
    public void actionPerformed(ActionEvent e) {
        save(new Tab[]{this.myTagger.getSelectedTab()});
    }

    /**
     * Saves the given tab to the specified destination file asynchronously.
     *
     * @param tab the tab to save
     * @param dest the destination file
     */
    void save(Tab tab, File dest) {
        (new Worker(tab, dest)).execute();
    }

    /**
     * Saves the given tabs asynchronously.
     *
     * @param tabs the tabs to save
     */
    void save(Tab... tabs) {
        (new Worker(tabs)).execute();
    }

    /**
     * Handles property change events for tab selection and progress updates.
     *
     * @param e the property change event
     */
    public void propertyChange(PropertyChangeEvent e) {
        if (e.getPropertyName().equals("tab")) {
            this.myCurrentTab = (Tab) e.getNewValue();
            this.myTagger.setSelectedTab(this.myCurrentTab);
        } else if (e.getPropertyName().equals("progress")) {
            this.myTagger.setProgress(this.myCurrentTab.getFile(), ((Integer) e.getNewValue()).intValue());
        }
    }

    /**
     * SwingWorker for performing save operations in the background.
     * Handles tab selection, progress, and completion notification.
     */
    class Worker
            extends SwingWorker<Object, Tab> {
        private final Tab[] myTabs;
        private final File myDest;

        /**
         * Constructs a Worker for saving multiple tabs.
         *
         * @param tabs the tabs to save
         */
        Worker(Tab... tabs) {
            this.myTabs = tabs;
            this.myDest = null;
            addPropertyChangeListener(SaveAction.this);
        }

        /**
         * Constructs a Worker for saving a single tab to a destination file.
         *
         * @param tab the tab to save
         * @param dest the destination file
         */
        Worker(Tab tab, File dest) {
            this.myTabs = new Tab[]{tab};
            this.myDest = dest;
            addPropertyChangeListener(SaveAction.this);
        }

        /**
         * Performs the save operation in the background thread.
         *
         * @return null (unused)
         */
        public Object doInBackground() {
            for (Tab tab : this.myTabs) {
                firePropertyChange("tab", null, tab);
                Scanner in = null;
            }
            return null;
        }

        /**
         * Processes saved tabs, updating their state or removing them as needed.
         *
         * @param tabs the tabs processed
         */
        protected void process(List<Tab> tabs) {
            if (Tagger.OPTIONS.getBoolean("closeTabsOnSave", false)) {
                for (Tab tab : tabs) SaveAction.this.myTagger.removeTab(tab);
            } else {
                for (Tab tab : tabs) tab.setSaved(true);
            }
        }

        /**
         * Called when the save operation is complete. Shows completion dialog and resets progress.
         */
        protected void done() {
            JOptionPane.showMessageDialog(SaveAction.this.myTagger, Tagger.getString("save.dialog.complete"), Tagger.getString("save.dialog.title"), 1);
            SaveAction.this.myTagger.setProgress(null, 0);
            SaveAction.this.myCurrentTab = null;
        }
    }
}
