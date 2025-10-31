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
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GraphicsConfiguration;
import java.awt.GraphicsEnvironment;
import javax.swing.JLabel;

/**
 * Represents a single artwork image (cover) inside a rudimentary Cover Flow style
 * component. The class loads the original image, generates a vertical reflection
 * (fading out via a gradient) and stores the combined buffered image for fast
 * painting. When marked as selected it draws a blue focus rectangle around the
 * top (non‑reflection) portion.
 * <p>
 * Life cycle:
 * <ol>
 *   <li>Construct with a file and desired width.</li>
 *   <li>Image is read and a reflection is synthesized.</li>
 *   <li>The preferred size is adjusted to account for the reflection (1.5x height).</li>
 *   <li>{@link #paint(Graphics)} draws the composed image with optional selection border.</li>
 * </ol>
 * Transparency is controlled through an {@link AlphaComposite}. Currently a fully
 * opaque composite is used but this allows future fade animations.
 * <p>
 * Threading: All image creation occurs in the EDT if constructed there. For large
 * images consider constructing off the EDT and then adding to the UI.
 * <p>
 * Error Handling: The constructor and setup routine can throw checked exceptions
 * coming from {@link ImageIO#read(File)}. Callers should surface these to the user
 * (e.g. dialog) or log appropriately.
 */
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import java.awt.image.ImageObserver;
import java.io.File;
import javax.imageio.ImageIO;
import javax.swing.JLabel;
    /**
     * Creates a {@code CoverFlowPicture} for the given image file. The width provided
     * determines the scaled width of the displayed image; height is scaled proportionally
     * and extended by 50% to accommodate the reflection.
     *
     * @param file  the image file to load; must point to a readable image format supported by {@link ImageIO}
     * @param width the desired display width (reflection will use same width)
     * @throws Exception if reading or processing the image fails
     */

public class CoverFlowPicture
        extends JLabel {
    private final File myFile;
    private final BufferedImage myOriginalImage;
    private boolean myIsSelected;
    /**
     * Returns the underlying file that supplies this image.
     *
     * @return the image {@link File}
     */
    private BufferedImage myBufferedImage = null;
    private AlphaComposite myAlphaComposite = AlphaComposite.getInstance(3, 1.0F);

    CoverFlowPicture(File file, int width) throws Exception {
    /**
     * Returns the original (non-reflected) buffered image that was loaded from disk.
     *
     * @return the original {@link BufferedImage}
     */
        this.myFile = file;
        this.myOriginalImage = setupImage();
        setPreferredSize(new Dimension(width, this.myOriginalImage.getHeight(null) * width / this.myOriginalImage.getWidth(null)));
    }
    /**
     * Loads the image from disk, creates a reflection beneath it using an inverted
     * transform and a gradient fade, then composes the two into a single buffered
     * image for efficient repainting.
     *
     * @return the original (top) portion image
     * @throws Exception if the file cannot be read or the reflection creation fails
     */

    File getFile() {
        return this.myFile;
    }

    BufferedImage getImage() {
        return this.myOriginalImage;
    }

    private BufferedImage setupImage() throws Exception {
        BufferedImage image = ImageIO.read(this.myFile);
        GraphicsConfiguration configuration = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice().getDefaultConfiguration();
        BufferedImage originalImage = configuration.createCompatibleImage(image.getWidth(null), (int) (image.getHeight(null) * 1.5D), 3);
        Graphics2D g = originalImage.createGraphics();
        g.drawImage(image, 0, 0, (ImageObserver) null);
        g.dispose();
        BufferedImage reflection = configuration.createCompatibleImage(image.getWidth(null), image.getHeight(null), 3);
        g = reflection.createGraphics();
        int drawHeight = image.getHeight(null);
        AffineTransform tranform = AffineTransform.getScaleInstance(1.0D, -1.0D);
        tranform.translate(0.0D, -drawHeight);
        AffineTransform oldTransform = g.getTransform();
        g.setTransform(tranform);
        g.drawImage(image, 0, 0, image.getWidth(null), drawHeight, 0, 0, image.getWidth(null), image.getHeight(null), null);
        g.setTransform(oldTransform);
        GradientPaint painter = new GradientPaint(0.0F, 0.0F, new Color(0.0F, 0.0F, 0.0F, 0.5F), 0.0F, drawHeight / 2.0F, new Color(0.0F, 0.0F, 0.0F, 1.0F));
        g.setComposite(AlphaComposite.DstOut);
        g.setPaint(painter);
        g.fill(new Rectangle2D.Double(0.0D, 0.0D, image.getWidth(null), drawHeight));
        g.dispose();
        g = originalImage.createGraphics();
        g.drawImage(reflection, 0, drawHeight, (ImageObserver) null);
        g.dispose();
        this.myBufferedImage = originalImage;
        setPreferredSize(new Dimension(image.getWidth(null), image.getHeight(null)));
        return image;
    }

    /**
     * Returns the preferred size of this component. Height is expanded by 50%
     * to include the reflection portion beneath the original image.
     *
     * @return the preferred {@link Dimension}
     */
    public Dimension getPreferredSize() {
        Dimension d = super.getPreferredSize();
        d.height = (int) (d.height * 1.5D);
        return d;
    }

    /**
     * Marks this picture as selected (or not). When selected a blue rectangle
     * is painted around the top image area (reflection excluded).
     *
     * @param selected true to show selection border; false to hide it
     */
    void setSelected(boolean selected) {
        this.myIsSelected = selected;
    }

    /**
     * Paints the combined image (original + reflection) applying anti-aliasing
     * and bilinear interpolation for quality. If selected, draws a highlighted
     * border around the top image portion only. Skips painting if the component
     * lies completely off-screen (simple early-out optimization).
     *
     * @param graphics the graphics context provided by Swing
     */
    public void paint(Graphics graphics) {
        if (getX() + getWidth() < 0 && getY() + getHeight() < 0) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics;
        Image image = this.myBufferedImage;
        int drawHeight = (int) (getHeight() / 1.5D);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        Composite oldAc = g.getComposite();
        g.setComposite(this.myAlphaComposite);
        g.drawImage(image, 0, 0, getWidth(), getHeight(), 0, 0, image.getWidth(null), image.getHeight(null), null);
        g.setComposite(oldAc);
        if (this.myIsSelected) {
            g.setColor(Color.BLUE);
            g.setStroke(new BasicStroke(4.0F));
            g.drawRect(0, 0, getWidth(), (int) (getHeight() / 1.5D));
        }
    }
}
