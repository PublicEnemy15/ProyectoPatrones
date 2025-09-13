package Coolbox.demo.productos.logica;
 
import java.sql.Date;
import java.sql.Timestamp;
import java.text.DateFormat;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.text.SimpleDateFormat;
 
public class ModeloDeProducto {
 
    private String productoId;
    private String nombre;
    private String almacen;
    private Date fecha;
    private double precio;
    private int cantidad;
    private int cantidadMinima;
    private int cantidadMaxima;
    private Timestamp ultimaActualizacion;
    private String descripcion;
    private PerfilDeProducto perfil;
    private ModeloDeCategorias categoria;

    // Constructor actualizado con nuevos campos
    public ModeloDeProducto(String productoId, String nombre, String almacen, Date fecha, double precio, int cantidad, int cantidadMinima, int cantidadMaxima, String descripcion, PerfilDeProducto perfil, ModeloDeCategorias categoria) {
        this.productoId = productoId;
        this.nombre = nombre;
        this.almacen = almacen;
        this.fecha = fecha;
        this.precio = precio;
        this.cantidad = cantidad;
        this.cantidadMinima = cantidadMinima;
        this.cantidadMaxima = cantidadMaxima;
        this.ultimaActualizacion = ultimaActualizacion;
        this.descripcion = descripcion;
        this.perfil = perfil;
        this.categoria = categoria;
    }
 
    public ModeloDeProducto() {
    }

    public int getCantidad() {
        return cantidad;
    }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
    }

    public int getCantidadMinima() {
        return cantidadMinima;
    }

    public void setCantidadMinima(int cantidadMinima) {
        this.cantidadMinima = cantidadMinima;
    }

    public int getCantidadMaxima() {
        return cantidadMaxima;
    }

    public void setCantidadMaxima(int cantidadMaxima) {
        this.cantidadMaxima = cantidadMaxima;
    }

    public Timestamp getUltimaActualizacion() {
        return ultimaActualizacion;
    }

    public void setUltimaActualizacion(Timestamp ultimaActualizacion) {
        this.ultimaActualizacion = ultimaActualizacion;
    }

    public PerfilDeProducto getPerfil() {
        return perfil;
    }
 
    public void setProfile(PerfilDeProducto perfil) {
        this.perfil = perfil;
    }
 
    public String getProductoId() {
        return productoId;
    }
 
    public void setProductoId(String productoId) {
        this.productoId = productoId;
    }
 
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
 
    public Date getFecha() {
        return fecha;
    }
 
    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }
 
    public double getPrecio() {
        return precio;
    }
 
    public void setPrecio(double precio) {
        this.precio = precio;
    }
 
    public String getDescripcion() {
        return descripcion;
    }
 
    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
 
    public ModeloDeCategorias getCategoria() {
        return categoria;
    }
 
    public void setCategoria(ModeloDeCategorias categoria) {
        this.categoria = categoria;
    }
 
    // Método toTableRow actualizado para mostrar todos los campos en el orden correcto
    public Object[] toTableRow(int rowNum) {
        DateFormat df = new SimpleDateFormat("dd-MMMM-yyyy");
        NumberFormat nf = new DecimalFormat("$ #,##0.##");
        DateFormat tf = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
        
        return new Object[]{
            false,           // SELECT
            rowNum,          // #
            this,           // NOMBRE
            productoId,     // ID
            categoria,      // CATEGORIA
            fecha == null ? "" : df.format(fecha),  // FECHA
            nf.format(precio),  // PRECIO
            cantidad,       // CANTIDAD
            cantidadMinima, // MINIMO
            cantidadMaxima, // MAXIMO
            ultimaActualizacion == null ? "" : tf.format(ultimaActualizacion), // ÚLTIMA ACTUALIZACIÓN
            descripcion    // DESCRIPCION
        };
    }

    @Override
    public String toString() {
        return nombre;
    }
}