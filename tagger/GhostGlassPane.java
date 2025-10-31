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

import java.awt.AlphaComposite;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import javax.swing.JPanel;

class GhostGlassPane
        extends JPanel {
    private final AlphaComposite composite;
    private Point location = new Point(0, 0);
    private BufferedImage dragged = null;

    /**
     * Constructs a translucent glass pane used to render a "ghost" image while
     * dragging (e.g., drag-and-drop of artwork or table rows). The pane is non-opaque
     * and uses a fixed 50% alpha composite for rendering the dragged image centered
     * at the current pointer location.
     */
    public GhostGlassPane() {
        setOpaque(false);
        this.composite = AlphaComposite.getInstance(3, 0.5F);
    }

    /**
     * Sets the buffered image to be rendered as the ghost. Passing {@code null}
     * effectively clears the drag visual.
     *
     * @param dragged image to display, or null to clear
     */
    public void setImage(BufferedImage dragged) {
        this.dragged = dragged;
    }

    /**
     * Updates the location (typically mouse cursor position) used for centering the
     * ghost image during painting.
     *
     * @param location new screen-relative point within the glass pane
     */
    public void setPoint(Point location) {
        this.location = location;
    }

    /**
     * Paints the ghost image at the stored location using the configured alpha
     * composite. The image is centered by subtracting half its width/height. If no
     * image is set, nothing is rendered.
     *
     * @param g graphics context supplied by Swing
     */
    public void paintComponent(Graphics g) {
        if (this.dragged == null) return;
        Graphics2D g2 = (Graphics2D) g;
        g2.setComposite(this.composite);
        double xx = this.location.getX() - (this.dragged.getWidth(this) / 2);
        double yy = this.location.getY() - (this.dragged.getHeight(this) / 2);
        g2.drawImage(this.dragged, (int) xx, (int) yy, (ImageObserver) null);
    }
}
