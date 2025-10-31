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

import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.SystemColor;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.dnd.DragGestureEvent;
import java.awt.dnd.DragGestureListener;
import java.awt.dnd.DragSource;
import java.awt.dnd.DragSourceDragEvent;
import java.awt.dnd.DragSourceDropEvent;
import java.awt.dnd.DragSourceEvent;
import java.awt.dnd.DragSourceListener;
import java.awt.dnd.DropTarget;
import java.awt.dnd.DropTargetDragEvent;
import java.awt.dnd.DropTargetDropEvent;
import java.awt.dnd.DropTargetEvent;
import java.awt.dnd.DropTargetListener;
import java.awt.dnd.InvalidDnDOperationException;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import javax.swing.Icon;
import javax.swing.JFrame;
import javax.swing.JTabbedPane;
import javax.swing.SwingUtilities;

/**
 * Extended JTabbedPane with drag-and-drop support for reordering tabs.
 *
 * This component allows users to drag tabs to reorder them within the pane.
 * It uses a glass pane to display a ghost image of the dragged tab and
 * provides visual feedback during the drag operation.
 *
 * @see JTabbedPane
 * @see GhostGlassPane
 */
class XTabbedPane
        extends JTabbedPane {
    private static final int LINEWIDTH = 3;
    private static final String NAME = "test";
    private final GhostGlassPane glassPane = new GhostGlassPane();
    private final Rectangle2D lineRect = new Rectangle2D.Double();
    private final DragSource dragSource = new DragSource();
    private final DropTarget dropTarget;
    private int dragTabIndex = -1;
    private boolean hasghost;

    /**
     * Constructs an XTabbedPane with drag-and-drop support.
     *
     * @param frame the parent frame for glass pane attachment
     */
    XTabbedPane(JFrame frame) {
        this.hasghost = true;
        final DragSourceListener dsl = new DragSourceListener() {
            public void dragEnter(DragSourceDragEvent e) {
                e.getDragSourceContext().setCursor(DragSource.DefaultMoveDrop);
            }

            public void dragExit(DragSourceEvent e) {
                e.getDragSourceContext().setCursor(DragSource.DefaultMoveNoDrop);
                XTabbedPane.this.lineRect.setRect(0.0D, 0.0D, 0.0D, 0.0D);
                XTabbedPane.this.glassPane.setPoint(new Point(-1000, -1000));
                XTabbedPane.this.glassPane.repaint();
            }

            public void dragOver(DragSourceDragEvent e) {
                Point p = (Point) e.getLocation().clone();
                SwingUtilities.convertPointFromScreen(p, XTabbedPane.this);
                if (XTabbedPane.this.getTabAreaBound().contains(p)) {
                    e.getDragSourceContext().setCursor(DragSource.DefaultMoveDrop);
                } else {
                    e.getDragSourceContext().setCursor(DragSource.DefaultMoveNoDrop);
                }
            }

            public void dragDropEnd(DragSourceDropEvent e) {
                XTabbedPane.this.lineRect.setRect(0.0D, 0.0D, 0.0D, 0.0D);
                XTabbedPane.this.dragTabIndex = -1;
                if (XTabbedPane.this.hasGhost()) {
                    XTabbedPane.this.glassPane.setVisible(false);
                    XTabbedPane.this.glassPane.setImage((BufferedImage) null);
                }
            }

            public void dropActionChanged(DragSourceDragEvent e) {
            }
        };
        final Transferable t = new Transferable() {
            private final DataFlavor FLAVOR = new DataFlavor("application / x - java - jvm - local - objectref", "test");

            public Object getTransferData(DataFlavor flavor) {
                return XTabbedPane.this;
            }

            public DataFlavor[] getTransferDataFlavors() {
                DataFlavor[] f = new DataFlavor[1];
                f[0] = this.FLAVOR;
                return f;
            }

            public boolean isDataFlavorSupported(DataFlavor flavor) {
                return flavor.getHumanPresentableName().equals("test");
            }
        };
        DragGestureListener dgl = new DragGestureListener() {
            public void dragGestureRecognized(DragGestureEvent e) {
                XTabbedPane.this.initGlassPane(e.getComponent(), e.getDragOrigin());
                try {
                    e.startDrag(DragSource.DefaultMoveDrop, t, dsl);
                } catch (InvalidDnDOperationException idoe) {
                }
            }
        };
        this.dropTarget = new DropTarget(this.glassPane, 3, new CDropTargetListener(), true);
        this.dragSource.createDefaultDragGestureRecognizer(this, 3, dgl);
        frame.setGlassPane(this.glassPane);
    }

    /**
     * Sets whether to paint a ghost image during drag operations.
     *
     * @param flag true to enable ghost painting, false to disable
     */
    public void setPaintGhost(boolean flag) {
        this.hasghost = flag;
    }

    /**
     * Returns whether ghost painting is enabled.
     *
     * @return true if ghost painting is enabled
     */
    public boolean hasGhost() {
        return this.hasghost;
    }

    /**
     * Returns the index of the tab at the given point during drag operations.
     *
     * @param pt the point to check
     * @return tab index, or -1 if not over a tab
     */
    private int getTargetTabIndex(Point pt) {
        Point p = (Point) pt.clone();
        SwingUtilities.convertPointToScreen(p, this.glassPane);
        SwingUtilities.convertPointFromScreen(p, this);
        for (int i = 0; i < getTabCount(); i + +) {
            Rectangle rectangle = getBoundsAt(i);
            rectangle.setRect((rectangle.x - rectangle.width / 2), rectangle.y, rectangle.width, rectangle.height);
            if (rectangle.contains(p)) {
                return i;
            }
        }
        Rectangle rect = getBoundsAt(getTabCount() - 1);
        rect.setRect((rect.x + rect.width / 2), rect.y, (rect.width + 100), rect.height);
        if (rect.contains(p)) {
            return getTabCount();
        }
        return -1;
    }

    /**
     * Moves a tab from one index to another.
     *
     * @param prev the current tab index
     * @param next the target tab index
     */
    private void convertTab(int prev, int next) {
        if (next < 0 || prev = = next) {
            return;
        }
        Component tabComponent = getTabComponentAt(prev);
        Component cmp = getComponentAt(prev);
        String str = getTitleAt(prev);
        if (next = = getTabCount()) {
            remove(prev);
            addTab(str, cmp);
            setTabComponentAt(getTabCount() - 1, tabComponent);
            setSelectedIndex(getTabCount() - 1);
        } else if (prev > next) {
            remove(prev);
            insertTab(str, (Icon) null, cmp, (String) null, next);
            setTabComponentAt(next, tabComponent);
            setSelectedIndex(next);
        } else {
            remove(prev);
            insertTab(str, (Icon) null, cmp, (String) null, next - 1);
            setTabComponentAt(next - 1, tabComponent);
            setSelectedIndex(next - 1);
        }
    }

    /**
     * Initializes the target line indicator at the specified tab index.
     *
     * @param next the target tab index for the drop location
     */
    private void initTargetLine(int next) {
        if (next < 0 || this.dragTabIndex = = next || next - this.dragTabIndex = = 1) {
            this.lineRect.setRect(0.0D, 0.0D, 0.0D, 0.0D);
        } else if (next = = getTabCount()) {
            Rectangle rect = getBoundsAt(getTabCount() - 1);
            this.lineRect.setRect((rect.x + rect.width - 1), rect.y, 3.0D, rect.height);
        } else if (next = = 0) {
            Rectangle rect = getBoundsAt(0);
            this.lineRect.setRect(-1.0D, rect.y, 3.0D, rect.height);
        } else {
            Rectangle rect = getBoundsAt(next - 1);
            this.lineRect.setRect((rect.x + rect.width - 1), rect.y, 3.0D, rect.height);
        }
        repaint();
    }

    /**
     * Initializes the glass pane with the dragged tab image and position.
     *
     * @param c the component being dragged
     * @param pt the starting point of the drag
     */
    private void initGlassPane(Component c, Point pt) {
        Point p = (Point) pt.clone();
        this.dragTabIndex = indexAtLocation(p.x, p.y);
        if (hasGhost()) {
            Rectangle rect = getBoundsAt(this.dragTabIndex);
            BufferedImage image = new BufferedImage(c.getWidth(), c.getHeight(), 2);
            Graphics g = image.getGraphics();
            c.paint(g);
            image = image.getSubimage(rect.x, rect.y, rect.width, rect.height);
            this.glassPane.setImage(image);
        }
        this.glassPane.setVisible(true);
        SwingUtilities.convertPointToScreen(p, c);
        SwingUtilities.convertPointFromScreen(p, this.glassPane);
        this.glassPane.setPoint(p);
    }

    /**
     * Returns the bounding rectangle of the tab area.
     *
     * @return rectangle encompassing all tabs
     */
    private Rectangle getTabAreaBound() {
        Rectangle lastTab = getUI().getTabBounds(this, getTabCount() - 1);
        return new Rectangle(0, 0, getWidth(), lastTab.y + lastTab.height);
    }

    /**
     * Paints the component, including the drag target line indicator.
     *
     * @param g the graphics context
     */
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (this.dragTabIndex >= 0) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setColor(SystemColor.activeCaption);
            g2.fill(this.lineRect);
        }
    }

    /**
     * Drop target listener for handling tab drag-and-drop operations.
     */
    class CDropTargetListener
            implements DropTargetListener {
        /**
         * Handles drag enter events.
         *
         * @param e the drag event
         */
        public void dragEnter(DropTargetDragEvent e) {
            if (isDragAcceptable(e)) {
                e.acceptDrag(e.getDropAction());
            } else {
                e.rejectDrag();
            }
        }

        /**
         * Handles drag exit events.
         *
         * @param e the drag event
         */
        public void dragExit(DropTargetEvent e) {
        }

        /**
         * Handles drop action change events.
         *
         * @param e the drag event
         */
        public void dropActionChanged(DropTargetDragEvent e) {
        }

        /**
         * Handles drag over events, updating the target line indicator.
         *
         * @param e the drag event
         */
        public void dragOver(DropTargetDragEvent e) {
            XTabbedPane.this.initTargetLine(XTabbedPane.this.getTargetTabIndex(e.getLocation()));
            if (XTabbedPane.this.hasGhost()) {
                XTabbedPane.this.glassPane.setPoint(e.getLocation());
                XTabbedPane.this.glassPane.repaint();
            }
        }

        /**
         * Handles drop events, moving the tab to the target location.
         *
         * @param e the drop event
         */
        public void drop(DropTargetDropEvent e) {
            Transferable t = e.getTransferable();
            DataFlavor[] f = t.getTransferDataFlavors();
            if (isDropAcceptable(e)) {
                XTabbedPane.this.convertTab(XTabbedPane.this.dragTabIndex, XTabbedPane.this.getTargetTabIndex(e.getLocation()));
                e.dropComplete(true);
            } else {
                e.dropComplete(false);
            }
            XTabbedPane.this.repaint();
        }

        /**
         * Checks if the drag operation is acceptable.
         *
         * @param e the drag event
         * @return true if drag is acceptable
         */
        public boolean isDragAcceptable(DropTargetDragEvent e) {
            Transferable t = e.getTransferable();
            if (t = = null) return false;
            DataFlavor[] f = e.getCurrentDataFlavors();
            if (t.isDataFlavorSupported(f[0]) && XTabbedPane.this.dragTabIndex >= 0) {
                return true;
            }
            return false;
        }

        /**
         * Checks if the drop operation is acceptable.
         *
         * @param e the drop event
         * @return true if drop is acceptable
         */
        public boolean isDropAcceptable(DropTargetDropEvent e) {
            Transferable t = e.getTransferable();
            if (t = = null) return false;
            DataFlavor[] f = t.getTransferDataFlavors();
            Point p = (Point) e.getLocation().clone();
            if (t.isDataFlavorSupported(f[0]) && XTabbedPane.this.dragTabIndex >= 0 && XTabbedPane.this.dragTabIndex != XTabbedPane.this.indexAtLocation(p.x, p.y)) {
                return true;
            }
            return false;
        }
    }
}
