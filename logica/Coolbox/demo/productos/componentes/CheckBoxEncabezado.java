package Coolbox.demo.productos.componentes;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.util.UIScale;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Rectangle2D;
import javax.swing.JCheckBox;
import javax.swing.JComponent;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.event.TableModelEvent;
import javax.swing.table.TableCellRenderer;


public class CheckBoxEncabezado extends JCheckBox implements TableCellRenderer {

    private final JTable tabla;
    private final int columna;
    private final TableCellRenderer oldCellRenderer;

    public CheckBoxEncabezado(JTable tabla, int columna) {
        this.tabla = tabla;
        this.columna = columna;
         this.oldCellRenderer = tabla.getTableHeader().getDefaultRenderer();
        init();
    }

    private void init() {
        putClientProperty(FlatClientProperties.STYLE, ""
                         + "background:null;");
        setHorizontalAlignment(SwingConstants.CENTER);

        tabla.getTableHeader().addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent me) {
                if (SwingUtilities.isLeftMouseButton(me)) {
                    int col = tabla.columnAtPoint(me.getPoint());
                    if (col == columna) {
                        putClientProperty(FlatClientProperties.SELECTED_STATE, null);
                        setSelected(!isSelected());
                        selectedTableRow(isSelected());
                    }
                }
            }
        });

        tabla.getModel().addTableModelListener((tme) -> {
            if (tme.getColumn() == columna || tme.getType() == TableModelEvent.DELETE) {
                checkRow();
            }
        });
    }

    private void checkRow() {
        boolean initValue = tabla.getRowCount() == 0 ? false : (boolean) tabla.getValueAt(0, columna);
        for (int i = 1; i < tabla.getRowCount(); i++) {
            boolean v = (boolean) tabla.getValueAt(i, columna);
            if (initValue != v) {
                putClientProperty(FlatClientProperties.SELECTED_STATE, FlatClientProperties.SELECTED_STATE_INDETERMINATE);
                tabla.getTableHeader().repaint();
                return;
            }
        }
        putClientProperty(FlatClientProperties.SELECTED_STATE, null);
        setSelected(initValue);
        tabla.getTableHeader().repaint();
    }

    private void selectedTableRow(boolean selected) {
        for (int i = 0; i < tabla.getRowCount(); i++) {
            tabla.setValueAt(selected, i, columna);
        }
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        JComponent com = (JComponent) oldCellRenderer.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
        setBorder(com.getBorder());
        return this;
    }

    @Override
    protected void paintComponent(Graphics g) {
        if (getBorder() != null) {
            getBorder().paintBorder(this, g, 0, 0, getWidth(), getHeight());
        }
        super.paintComponent(g);
    }
}
