package Coolbox.demo.dashboard.notificar.componentes;

import javax.swing.ButtonModel;
import javax.swing.JToggleButton;


public class Opciones {

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getAlmacen() {
        return almacen;
    }

    public void setAlmacen(String almacen) {
        this.almacen = almacen;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescription(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTamano() {
        return tamano;
    }

    public void setSize(String tamano) {
        this.tamano = tamano;
    }

    public String getTamanoDescripcion() {
        return tamanoDescripcion;
    }

    public void setTamanoDescripcion(String tamanoDescripcion) {
        this.tamanoDescripcion = tamanoDescripcion;
    }
    
    public ButtonModel getModel() {
        return button.getModel();
    }

    public Opciones(String nombre, String almacen, String descripcion, String tamano, String tamanoDescripcion) {
        this.nombre = nombre;
        this.almacen = almacen;
        this.descripcion = descripcion;
        this.tamano = tamano;
        this.tamanoDescripcion = tamanoDescripcion;
        this.button = new JToggleButton();
    }

    private String nombre;
    private String almacen;
    private String descripcion;
    private String tamano;
    private String tamanoDescripcion;
    private JToggleButton button;
}
