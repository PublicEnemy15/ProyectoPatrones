package Coolbox.demo.productos.componentes;

import Coolbox.demo.productos.logica.ModeloDeProducto;
import java.awt.Component;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.TableCellRenderer;


public class PerfilTabla extends JPanel implements TableCellRenderer {
    private final TableCellRenderer ViejaCasilla;
    public PerfilTabla(JTable tabla) {
        ViejaCasilla = tabla.getDefaultRenderer(Object.class);
    }

    @Override
    public Component getTableCellRendererComponent(JTable jtable, Object o, boolean bln, boolean bln1, int i, int i1) {
        Component com = ViejaCasilla.getTableCellRendererComponent(jtable, o, bln, bln1, i, i1);
        PerfilCasilla cell = new PerfilCasilla((ModeloDeProducto) o, com.getFont());
        cell.setBackground(com.getBackground());
        return cell;
    }
}
