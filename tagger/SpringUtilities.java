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
import java.awt.Container;
import javax.swing.Spring;
import javax.swing.SpringLayout;

/**
 * Utility class for working with SpringLayout in Swing components.
 * 
 * This class provides helper methods for creating grid-based layouts using
 * SpringLayout. SpringLayout is a flexible layout manager that allows precise
 * control over component positioning and sizing through the use of springs
 * and constraints.
 * 
 * The utilities in this class simplify common SpringLayout tasks such as:
 * - Creating uniform grids of components
 * - Applying consistent padding and spacing
 * - Debugging component sizes during layout development
 * 
 * These methods are particularly useful for creating forms and dialog boxes
 * where precise alignment and spacing are important for a professional
 * appearance.
 * 
 * @see javax.swing.SpringLayout
 * @see javax.swing.Spring
 */
public class SpringUtilities {
    
    /**
     * Prints the size information for a component to the console.
     * 
     * This debugging utility method prints the minimum, preferred, and maximum
     * sizes of a component. This is useful during layout development to understand
     * how components are sizing themselves and to diagnose layout issues.
     * 
     * @param c the component whose sizes should be printed
     */
    public static void printSizes(Component c) {
        System.out.println("minimumSize = " + c.getMinimumSize());
        System.out.println("preferredSize = " + c.getPreferredSize());
        System.out.println("maximumSize = " + c.getMaximumSize());
    }

    /**
     * Creates a grid layout using SpringLayout constraints.
     * 
     * Arranges components in the specified container in a grid pattern with
     * uniform spacing and padding. All components in each row will have the
     * same height, and all components in each column will have the same width.
     * 
     * @param parent the container using SpringLayout that contains the components to arrange
     * @param rows the number of rows in the grid
     * @param cols the number of columns in the grid
     * @param initialX the initial horizontal offset from the container's left edge
     * @param initialY the initial vertical offset from the container's top edge
     * @param xPad the horizontal padding between components
     * @param yPad the vertical padding between components
     * @throws ClassCastException if the parent container is not using SpringLayout
     */
    public static void makeGrid(Container parent, int rows, int cols, int initialX, int initialY, int xPad, int yPad) {
        SpringLayout layout;
        try {
            layout = (SpringLayout) parent.getLayout();
        } catch (ClassCastException exc) {
            System.err.println("The first argument to makeGrid must use SpringLayout.");
            return;
        }
        Spring xPadSpring = Spring.constant(xPad);
        Spring yPadSpring = Spring.constant(yPad);
        Spring initialXSpring = Spring.constant(initialX);
        Spring initialYSpring = Spring.constant(initialY);
        int max = rows * cols;
        Spring maxWidthSpring = layout.getConstraints(parent.getComponent(0)).getWidth();
        Spring maxHeightSpring = layout.getConstraints(parent.getComponent(0)).getWidth();
        int i;
        for (i = 1; i < max; i + +) {
            SpringLayout.Constraints cons = layout.getConstraints(parent.getComponent(i));
            maxWidthSpring = Spring.max(maxWidthSpring, cons.getWidth());
            maxHeightSpring = Spring.max(maxHeightSpring, cons.getHeight());
        }
        for (i = 0; i < max; i + +) {
            SpringLayout.Constraints cons = layout.getConstraints(parent.getComponent(i));
            cons.setWidth(maxWidthSpring);
            cons.setHeight(maxHeightSpring);
        }
        SpringLayout.Constraints lastCons = null;
        SpringLayout.Constraints lastRowCons = null;
        for (int j = 0; j < max; j + +) {
            SpringLayout.Constraints cons = layout.getConstraints(parent.getComponent(j));
            if (j % cols = = 0) {
                lastRowCons = lastCons;
                cons.setX(initialXSpring);
            } else {
                cons.setX(Spring.sum(lastCons.getConstraint("East"), xPadSpring));
            }
            if (j / cols = = 0) {
                cons.setY(initialYSpring);
            } else {
                cons.setY(Spring.sum(lastRowCons.getConstraint("South"), yPadSpring));
            }
            lastCons = cons;
        }
        SpringLayout.Constraints pCons = layout.getConstraints(parent);
        pCons.setConstraint("South", Spring.sum(Spring.constant(yPad), lastCons.getConstraint("South")));
        pCons.setConstraint("East", Spring.sum(Spring.constant(xPad), lastCons.getConstraint("East")));
    }

    /**
     * Returns the SpringLayout.Constraints for a specific cell in the grid.
     *
     * @param row the row index
     * @param col the column index
     * @param parent the container
     * @param cols total number of columns
     * @return the constraints for the cell
     */
    private static SpringLayout.Constraints getConstraintsForCell(int row, int col, Container parent, int cols) {
        SpringLayout layout = (SpringLayout) parent.getLayout();
        Component c = parent.getComponent(row * cols + col);
        return layout.getConstraints(c);
    }

    /**
     * Arranges components in a compact grid using SpringLayout, minimizing unused space.
     * Each column and row is sized to the largest preferred size of its components.
     *
     * @param parent the container using SpringLayout
     * @param rows number of rows
     * @param cols number of columns
     * @param initialX initial horizontal offset
     * @param initialY initial vertical offset
     * @param xPad horizontal padding between cells
     * @param yPad vertical padding between cells
     * @throws ClassCastException if parent does not use SpringLayout
     */
    public static void makeCompactGrid(Container parent, int rows, int cols, int initialX, int initialY, int xPad, int yPad) {
        SpringLayout layout;
        try {
            layout = (SpringLayout) parent.getLayout();
        } catch (ClassCastException exc) {
            System.err.println("The first argument to makeCompactGrid must use SpringLayout.");
            return;
        }
        Spring x = Spring.constant(initialX);
        for (int c = 0; c < cols; c + +) {
            Spring width = Spring.constant(0);
            int i;
            for (i = 0; i < rows; i + +) {
                width = Spring.max(width, getConstraintsForCell(i, c, parent, cols).getWidth());
            }
            for (i = 0; i < rows; i + +) {
                SpringLayout.Constraints constraints = getConstraintsForCell(i, c, parent, cols);
                constraints.setX(x);
                constraints.setWidth(width);
            }
            if (c = = cols - 1) {
                x = Spring.sum(x, width);
            } else {
                x = Spring.sum(x, Spring.sum(width, Spring.constant(xPad)));
            }
        }
        Spring y = Spring.constant(initialY);
        for (int r = 0; r < rows; r + +) {
            Spring height = Spring.constant(0);
            int i;
            for (i = 0; i < cols; i + +) {
                height = Spring.max(height, getConstraintsForCell(r, i, parent, cols).getHeight());
            }
            for (i = 0; i < cols; i + +) {
                SpringLayout.Constraints constraints = getConstraintsForCell(r, i, parent, cols);
                constraints.setY(y);
                constraints.setHeight(height);
            }
            y = Spring.sum(y, Spring.sum(height, Spring.constant(yPad)));
        }
        SpringLayout.Constraints pCons = layout.getConstraints(parent);
        pCons.setConstraint("South", y);
        pCons.setConstraint("East", x);
    }
}
