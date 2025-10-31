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
import java.awt.Component;
import java.awt.Graphics;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import javax.swing.Icon;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.event.TableModelEvent;
import javax.swing.event.TableModelListener;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumnModel;
import javax.swing.table.TableModel;

/**
 * TableSorter provides sorting functionality for JTable models.
 *
 * Supports multi-column sorting, custom comparators, and interactive header sorting.
 * Integrates with JTableHeader and TableModel, and provides icons for sort direction.
 *
 * @see AbstractTableModel
 * @see JTableHeader
 * @see TableModel
 */
public class TableSorter
        extends AbstractTableModel {
    public static final int DESCENDING = -1;
    public static final int NOT_SORTED = 0;
    public static final int ASCENDING = 1;
    public static final Comparator COMPARABLE_COMAPRATOR = new Comparator() {
        public int compare(Object o1, Object o2) {
            return ((Comparable<Object>) o1).compareTo(o2);
        }
    };
    public static final Comparator LEXICAL_COMPARATOR = new Comparator() {
        public int compare(Object o1, Object o2) {
            return o1.toString().compareTo(o2.toString());
        }
    };
    private static Directive EMPTY_DIRECTIVE = new Directive(-1, 0);
    protected TableModel tableModel;
    private Row[] viewToModel;
    private int[] modelToView;
    private JTableHeader tableHeader;
    private MouseListener mouseListener;
    private TableModelListener tableModelListener;
    private Map<Class, Comparator> columnComparators = (Map) new HashMap<Class<?>, Comparator>();
    private List<Directive> sortingColumns = new ArrayList<Directive>();

    /**
     * Default constructor. Initializes listeners and sorting state.
     */
    public TableSorter() {
        this.mouseListener = new MouseHandler();
        this.tableModelListener = new TableModelHandler();
    }

    /**
     * Constructs a TableSorter for the given TableModel.
     *
     * @param tableModel the model to sort
     */
    public TableSorter(TableModel tableModel) {
        this();
        setTableModel(tableModel);
    }

    /**
     * Constructs a TableSorter for the given TableModel and JTableHeader.
     *
     * @param tableModel the model to sort
     * @param tableHeader the table header for sorting UI
     */
    public TableSorter(TableModel tableModel, JTableHeader tableHeader) {
        this();
        setTableHeader(tableHeader);
        setTableModel(tableModel);
    }

    private void clearSortingState() {
        this.viewToModel = null;
        this.modelToView = null;
    }

    /**
     * Returns the underlying TableModel.
     *
     * @return the TableModel
     */
    public TableModel getTableModel() {
        return this.tableModel;
    }

    /**
     * Sets the TableModel to be sorted and attaches listeners.
     *
     * @param tableModel the TableModel to set
     */
    public void setTableModel(TableModel tableModel) {
        if (this.tableModel != null) {
            this.tableModel.removeTableModelListener(this.tableModelListener);
        }
        this.tableModel = tableModel;
        if (this.tableModel != null) {
            this.tableModel.addTableModelListener(this.tableModelListener);
        }
        clearSortingState();
        fireTableStructureChanged();
    }

    /**
     * Returns the JTableHeader used for sorting UI.
     *
     * @return the JTableHeader
     */
    public JTableHeader getTableHeader() {
        return this.tableHeader;
    }

    /**
     * Sets the JTableHeader and installs mouse listeners for sorting.
     *
     * @param tableHeader the JTableHeader to set
     */
    public void setTableHeader(JTableHeader tableHeader) {
        if (this.tableHeader != null) {
            this.tableHeader.removeMouseListener(this.mouseListener);
            TableCellRenderer defaultRenderer = this.tableHeader.getDefaultRenderer();
            if (defaultRenderer instanceof SortableHeaderRenderer) {
                this.tableHeader.setDefaultRenderer(((SortableHeaderRenderer) defaultRenderer).tableCellRenderer);
            }
        }
        this.tableHeader = tableHeader;
        if (this.tableHeader != null) {
            this.tableHeader.addMouseListener(this.mouseListener);
            this.tableHeader.setDefaultRenderer(new SortableHeaderRenderer(this.tableHeader.getDefaultRenderer()));
        }
    }

    /**
     * Returns true if any columns are currently sorted.
     *
     * @return true if sorting is active
     */
    public boolean isSorting() {
        return (this.sortingColumns.size() != 0);
    }

    /**
     * Returns the sorting status for the given column.
     *
     * @param column the column index
     * @return sorting status (ASCENDING, DESCENDING, NOT_SORTED)
     */
    private Directive getDirective(int column) {
        for (int i = 0; i < this.sortingColumns.size(); i + +) {
            Directive directive = this.sortingColumns.get(i);
            if (directive.column = = column) {
                return directive;
            }
        }
        return EMPTY_DIRECTIVE;
    }

    /**
     * Returns the sorting status for the given column.
     *
     * @param column the column index
     * @return sorting status (ASCENDING, DESCENDING, NOT_SORTED)
     */
    public int getSortingStatus(int column) {
        return (getDirective(column)).direction;
    }

    private void sortingStatusChanged() {
        clearSortingState();
        fireTableDataChanged();
        if (this.tableHeader != null) {
            this.tableHeader.repaint();
        }
    }

    /**
     * Sets the sorting status for the given column.
     *
     * @param column the column index
     * @param status sorting status
     */
    public void setSortingStatus(int column, int status) {
        Directive directive = getDirective(column);
        if (directive != EMPTY_DIRECTIVE) {
            this.sortingColumns.remove(directive);
        }
        if (status != 0) {
            this.sortingColumns.add(new Directive(column, status));
        }
        sortingStatusChanged();
    }

    protected Icon getHeaderRendererIcon(int column, int size) {
        Directive directive = getDirective(column);
        if (directive = = EMPTY_DIRECTIVE) {
            return null;
        }
        return new Arrow((directive.direction = = -1), size, this.sortingColumns.indexOf(directive));
    }

    private void cancelSorting() {
        this.sortingColumns.clear();
        sortingStatusChanged();
    }

    /**
     * Sets a custom comparator for the given column type.
     *
     * @param type the column class
     * @param comparator the comparator to use
     */
    public void setColumnComparator(Class type, Comparator comparator) {
        if (comparator = = null) {
            this.columnComparators.remove(type);
        } else {
            this.columnComparators.put(type, comparator);
        }
    }

    protected Comparator getComparator(int column) {
        Class<?> columnType = this.tableModel.getColumnClass(column);
        Comparator comparator = this.columnComparators.get(columnType);
        if (comparator != null) {
            return comparator;
        }
        if (Comparable.class.isAssignableFrom(columnType)) {
            return COMPARABLE_COMAPRATOR;
        }
        return LEXICAL_COMPARATOR;
    }

    private Row[] getViewToModel() {
        if (this.viewToModel = = null) {
            int tableModelRowCount = this.tableModel.getRowCount();
            this.viewToModel = new Row[tableModelRowCount];
            for (int row = 0; row < tableModelRowCount; row + +) {
                this.viewToModel[row] = new Row(row);
            }
            if (isSorting()) {
                Arrays.sort((Object[]) this.viewToModel);
            }
        }
        return this.viewToModel;
    }

    /**
     * Returns the model index for the given view index.
     *
     * @param viewIndex the view index
     * @return the corresponding model index
     */
    public int modelIndex(int viewIndex) {
        return (getViewToModel()[viewIndex]).modelIndex;
    }

    /**
     * Returns the view index for the given model index.
     *
     * @param modelIndex the model index
     * @return the corresponding view index
     */
    public int viewIndex(int modelIndex) {
        return getModelToView()[modelIndex];
    }

    private int[] getModelToView() {
        if (this.modelToView = = null) {
            int n = (getViewToModel()).length;
            this.modelToView = new int[n];
            for (int i = 0; i < n; i + +) {
                this.modelToView[modelIndex(i)] = i;
            }
        }
        return this.modelToView;
    }

    /**
     * Returns the row count of the sorted table.
     *
     * @return row count
     */
    public int getRowCount() {
        return (this.tableModel = = null) ? 0 : this.tableModel.getRowCount();
    }

    /**
     * Returns the column count of the sorted table.
     *
     * @return column count
     */
    public int getColumnCount() {
        return (this.tableModel = = null) ? 0 : this.tableModel.getColumnCount();
    }

    /**
     * Returns the column name for the given index.
     *
     * @param column the column index
     * @return column name
     */
    public String getColumnName(int column) {
        return this.tableModel.getColumnName(column);
    }

    /**
     * Returns the column class for the given index.
     *
     * @param column the column index
     * @return column class
     */
    public Class getColumnClass(int column) {
        return this.tableModel.getColumnClass(column);
    }

    /**
     * Returns true if the cell is editable.
     *
     * @param row the row index
     * @param column the column index
     * @return true if editable
     */
    public boolean isCellEditable(int row, int column) {
        return this.tableModel.isCellEditable(modelIndex(row), column);
    }

    /**
     * Returns the value at the given cell.
     *
     * @param row the row index
     * @param column the column index
     * @return cell value
     */
    public Object getValueAt(int row, int column) {
        return this.tableModel.getValueAt(modelIndex(row), column);
    }

    /**
     * Sets the value at the given cell.
     *
     * @param aValue the value to set
     * @param row the row index
     * @param column the column index
     */
    public void setValueAt(Object aValue, int row, int column) {
        this.tableModel.setValueAt(aValue, modelIndex(row), column);
    }

    /**
     * Arrow icon for indicating sort direction in table headers.
     */
    private static class Arrow implements Icon {
        private boolean descending;
        private int size;
        private int priority;

        public Arrow(boolean descending, int size, int priority) {
            this.descending = descending;
            this.size = size;
            this.priority = priority;
        }

        public void paintIcon(Component c, Graphics g, int x, int y) {
            Color color = (c = = null) ? Color.GRAY : c.getBackground();
            int dx = (int) ((this.size / 2) * Math.pow(0.8D, this.priority));
            int dy = this.descending ? dx : -dx;
            y = y + 5 * this.size / 6 + (this.descending ? -dy : 0);
            int shift = this.descending ? 1 : -1;
            g.translate(x, y);
            g.setColor(color.darker());
            g.drawLine(dx / 2, dy, 0, 0);
            g.drawLine(dx / 2, dy + shift, 0, shift);
            g.setColor(color.brighter());
            g.drawLine(dx / 2, dy, dx, 0);
            g.drawLine(dx / 2, dy + shift, dx, shift);
            if (this.descending) {
                g.setColor(color.darker().darker());
            } else {
                g.setColor(color.brighter().brighter());
            }
            g.drawLine(dx, 0, 0, 0);
            g.setColor(color);
            g.translate(-x, -y);
        }

        public int getIconWidth() {
            return this.size;
        }

        public int getIconHeight() {
            return this.size;
        }
    }

    /**
     * Directive for sorting a column in a specific direction.
     */
    private static class Directive {
        private int column;
        private int direction;

        public Directive(int column, int direction) {
            this.column = column;
            this.direction = direction;
        }
    }

    /**
     * Row wrapper for sorting and mapping model/view indices.
     */
    private class Row
            implements Comparable {
        private int modelIndex;

        public Row(int index) {
            this.modelIndex = index;
        }

        public int compareTo(Object o) {
            int row1 = this.modelIndex;
            int row2 = ((Row) o).modelIndex;
            for (Iterator<TableSorter.Directive> it = TableSorter.this.sortingColumns.iterator(); it.hasNext(); ) {
                TableSorter.Directive directive = it.next();
                int column = directive.column;
                Object o1 = TableSorter.this.tableModel.getValueAt(row1, column);
                Object o2 = TableSorter.this.tableModel.getValueAt(row2, column);
                int comparison = 0;
                if (o1 = = null && o2 = = null) {
                    comparison = 0;
                } else if (o1 = = null) {
                    comparison = -1;
                } else if (o2 = = null) {
                    comparison = 1;
                } else {
                    comparison = TableSorter.this.getComparator(column).compare(o1, o2);
                }
                if (comparison != 0) {
                    return (directive.direction = = -1) ? -comparison : comparison;
                }
            }
            return 0;
        }
    }

    /**
     * TableModelListener for handling model changes and updating sorting state.
     */
    private class TableModelHandler implements TableModelListener {
        private TableModelHandler() {
        }

        public void tableChanged(TableModelEvent e) {
            if (!TableSorter.this.isSorting()) {
                TableSorter.this.clearSortingState();
                TableSorter.this.fireTableChanged(e);
                return;
            }
            if (e.getFirstRow() = = -1) {
                TableSorter.this.cancelSorting();
                TableSorter.this.fireTableChanged(e);
                return;
            }
            int column = e.getColumn();
            if (e.getFirstRow() = = e.getLastRow() && column != -1 && TableSorter.this.getSortingStatus(column) = = 0 && TableSorter.this.modelToView != null) {
                int viewIndex = TableSorter.this.getModelToView()[e.getFirstRow()];
                TableSorter.this.fireTableChanged(new TableModelEvent(TableSorter.this, viewIndex, viewIndex, column, e.getType()));
                return;
            }
            TableSorter.this.clearSortingState();
            TableSorter.this.fireTableDataChanged();
        }
    }

    /**
     * MouseAdapter for handling header clicks and updating sort order.
     */
    private class MouseHandler extends MouseAdapter {
        private MouseHandler() {
        }

        public void mouseClicked(MouseEvent e) {
            JTableHeader h = (JTableHeader) e.getSource();
            TableColumnModel columnModel = h.getColumnModel();
            int viewColumn = columnModel.getColumnIndexAtX(e.getX());
            int column = columnModel.getColumn(viewColumn).getModelIndex();
            if (column != -1) {
                int status = TableSorter.this.getSortingStatus(column);
                if (!e.isControlDown()) {
                    TableSorter.this.cancelSorting();
                }
                status + = e.isShiftDown() ? -1 : 1;
                status = (status + 4) % 3 - 1;
                TableSorter.this.setSortingStatus(column, status);
            }
        }
    }

    /**
     * TableCellRenderer for rendering sortable table headers with sort icons.
     */
    private class SortableHeaderRenderer implements TableCellRenderer {
        private TableCellRenderer tableCellRenderer;

        public SortableHeaderRenderer(TableCellRenderer tableCellRenderer) {
            this.tableCellRenderer = tableCellRenderer;
        }

        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = this.tableCellRenderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            if (c instanceof JLabel) {
                JLabel l = (JLabel) c;
                l.setHorizontalTextPosition(2);
                int modelColumn = table.convertColumnIndexToModel(column);
                l.setIcon(TableSorter.this.getHeaderRendererIcon(modelColumn, l.getFont().getSize()));
            }
            return c;
        }
    }
}
