package Coolbox.demo.productos.componentes;

import java.awt.Component;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.TableCellRenderer;

public class AlinearEncabezado implements TableCellRenderer {

    private final TableCellRenderer EncabezadoViejo;
    private final TableCellRenderer CeldaVieja;

    public AlinearEncabezado(JTable tabla) {
        this.EncabezadoViejo = tabla.getTableHeader().getDefaultRenderer();
        this.CeldaVieja = tabla.getDefaultRenderer(Object.class);
        tabla.setDefaultRenderer(Object.class, new TableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable jtable, Object o, boolean bln, boolean bln1, int row, int column) {
                JLabel label = (JLabel) CeldaVieja.getTableCellRendererComponent(jtable, o, bln, bln1, row, column);
                label.setHorizontalAlignment(getAlignment(column));
                return label;
            }
        });
    }

    @Override
    public Component getTableCellRendererComponent(JTable jtable, Object o, boolean bln, boolean bln1, int row, int column) {
        JLabel label = (JLabel) EncabezadoViejo.getTableCellRendererComponent(jtable, o, bln, bln1, row, column);
        label.setHorizontalAlignment(getAlignment(column));
        return label;
    }

    protected int getAlignment(int column) {
        return SwingConstants.CENTER;
    }
}

