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
import java.awt.Graphics;
import java.beans.PropertyChangeEvent;
import java.beans.PropertyChangeListener;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JComponent;
import javax.swing.JFileChooser;

class ImagePreview
        extends JComponent implements PropertyChangeListener {
    ImageIcon thumbnail = null;
    File file = null;

    /**
     * Creates an image preview component registered with a {@link JFileChooser}.
     * It listens for selection changes and displays a scaled thumbnail (max width
     * 90px preserving aspect ratio) of the currently selected file if it is an
     * image. The component defers loading until visible to avoid unnecessary IO.
     *
     * @param fc file chooser whose selection changes drive preview updates
     */
    ImagePreview(JFileChooser fc) {
        setPreferredSize(new Dimension(100, 50));
        fc.addPropertyChangeListener(this);
    }

    /**
     * Loads the image from the currently selected file creating a thumbnail if
     * the width exceeds 90 pixels. Non-image files will result in an icon width
     * of 0 and are ignored.
     */
    public void loadImage() {
        if (this.file == null) {
            this.thumbnail = null;
            return;
        }
        ImageIcon tmpIcon = new ImageIcon(this.file.getPath());
        if (tmpIcon != null) {
            if (tmpIcon.getIconWidth() > 90) {
                this.thumbnail = new ImageIcon(tmpIcon.getImage().getScaledInstance(90, -1, 1));
            } else {
                this.thumbnail = tmpIcon;
            }
        }
    }

    /**
     * Handles property change events from the associated {@link JFileChooser}.
     * Responds to directory and file selection changes by updating the preview image.
     * If the directory changes, clears the file and thumbnail. If the selected file changes,
     * updates the file reference and triggers a reload. Only loads the image if the component
     * is currently showing to avoid unnecessary IO.
     *
     * @param e property change event from the file chooser
     */
    public void propertyChange(PropertyChangeEvent e) {
        boolean update = false;
        String prop = e.getPropertyName();
        if ("directoryChanged".equals(prop)) {
            this.file = null;
            update = true;
        } else if ("SelectedFileChangedProperty".equals(prop)) {
            this.file = (File) e.getNewValue();
            update = true;
        }
        if (update) {
            this.thumbnail = null;
            if (isShowing()) {
                loadImage();
                repaint();
            }
        }
    }

    /**
     * Paints the current thumbnail centered within the component bounds. If the
     * thumbnail has not yet been generated attempts a lazy load. Margins enforced
     * (minimum x of 5, y of 0).
     *
     * @param g graphics context used for painting
     */
    protected void paintComponent(Graphics g) {
        if (this.thumbnail == null) {
            loadImage();
        }
        if (this.thumbnail != null) {
            int x = getWidth() / 2 - this.thumbnail.getIconWidth() / 2;
            int y = getHeight() / 2 - this.thumbnail.getIconHeight() / 2;
            if (y < 0) {
                y = 0;
            }
            if (x < 5) {
                x = 5;
            }
            this.thumbnail.paintIcon(this, g, x, y);
        }
    }
}
