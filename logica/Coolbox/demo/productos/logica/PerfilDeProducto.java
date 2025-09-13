package Coolbox.demo.productos.logica;

import java.io.File;
import java.util.Vector;
import javax.swing.Icon;
import javax.swing.ImageIcon;


public class PerfilDeProducto {

    public Icon getIcon() {
        return icon;
    }

    public void setIcon(Icon icon) {
        this.icon = icon;
    }

    public File getPath() {
        return path;
    }

    public void setPath(File path) {
        this.path = path;
    }

    public PerfilDeProducto(File path) {
        this.path = path;
    }

    public PerfilDeProducto(byte[] bytes) {
        if (bytes != null) {
            icon = new ImageIcon(bytes);
        }
    }

    public PerfilDeProducto(Icon icon) {
        this.icon = icon;
    }

    private Icon icon;
    private File path;

    public Vector<?> toTableRow(int i) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}
