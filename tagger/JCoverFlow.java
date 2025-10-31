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

import java.awt.Color;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;

import net.iharder.dnd.FileDrop;

/**
 * Scrollable cover flow component for displaying and managing artwork images.
 * Supports drag-and-drop addition, selection, and context menu actions for export
 * and removal. Each image is wrapped in a {@link CoverFlowPicture} and laid out
 * horizontally in a black-background panel. Integrates with Tagger actions for
 * artwork export and removal.
 */
class JCoverFlow
        extends JScrollPane implements FileDrop.Listener {
    private final Tagger myTagger;
    private final JPanel myPanel;
    private final JPopupMenu myPopup;
    private final ArrayList<CoverFlowPicture> myPictures;
    private CoverFlowPicture mySelectedPicture;
    private final MouseAdapter myPopupListener = new MouseAdapter() {
        public void mousePressed(MouseEvent e) {
            for (CoverFlowPicture cfp : JCoverFlow.this.myPictures) {
                cfp.setSelected(false);
            }
            JCoverFlow.this.mySelectedPicture = (CoverFlowPicture) e.getComponent();
            JCoverFlow.this.mySelectedPicture.setSelected(true);
            JCoverFlow.this.repaint();
            JCoverFlow.this.myTagger.getExportArtworkAction().update();
            JCoverFlow.this.myTagger.getRemoveArtworkAction().update();
        }

        public void mouseClicked(MouseEvent e) {
            if (e.isPopupTrigger()) JCoverFlow.this.myPopup.show(e.getComponent(), e.getX() + 5, e.getY() + 5);
        }

        public void mouseReleased(MouseEvent e) {
            if (e.isPopupTrigger()) JCoverFlow.this.myPopup.show(e.getComponent(), e.getX() + 5, e.getY() + 5);
        }
    };

    /**
     * Constructs the cover flow, wiring export/remove actions to the context menu,
     * setting up drag-and-drop, and initializing the image panel.
     *
     * @param tagger main application reference
     */
    JCoverFlow(Tagger tagger) {
        super(21, 30);
        this.myTagger = tagger;
        this.myPictures = new ArrayList<CoverFlowPicture>();
        this.myPanel = new JPanel();
        this.myPanel.setBackground(Color.BLACK);
        setViewportView(this.myPanel);
        this.myPopup = new JPopupMenu();
        this.myPopup.add(this.myTagger.getExportArtworkAction());
        this.myPopup.add(this.myTagger.getRemoveArtworkAction());
        new FileDrop(this, null, this);
    }

    /**
     * Returns the currently selected cover picture, or null if none is selected.
     *
     * @return selected {@link CoverFlowPicture} or null
     */
    CoverFlowPicture getSelectedPicture() {
        return this.mySelectedPicture;
    }

    /**
     * Adds a new image to the cover flow, wrapping it in a {@link CoverFlowPicture}
     * and registering mouse listeners for selection and context menu.
     *
     * @param image image file to add
     * @throws Exception if image loading fails
     */
    void add(File image) throws Exception {
        CoverFlowPicture cfp = new CoverFlowPicture(image, 350);
        this.myPanel.add(cfp);
        this.myPictures.add(cfp);
        cfp.addMouseListener(this.myPopupListener);
        invalidate();
        validate();
    }

    /**
     * Removes the specified cover picture from the flow and updates related actions.
     *
     * @param cfp cover picture to remove
     */
    void remove(CoverFlowPicture cfp) {
        this.myPictures.remove(cfp);
        this.myPanel.remove(cfp);
        repaint();
        this.mySelectedPicture = null;
        this.myTagger.getExportArtworkAction().update();
        this.myTagger.getRemoveArtworkAction().update();
    }

    /**
     * Handles drag-and-drop of image files, adding each accepted image to the flow.
     *
     * @param files array of dropped files
     */
    public void filesDropped(File[] files) {
        for (File file : files) {
            if (Tagger.IMAGE_FILTER.accept(file)) try {
                add(file);
            } catch (Exception e) {
            }
        }
    }
}
