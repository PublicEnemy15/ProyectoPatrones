package Coolbox.demo.productos.logica;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import javax.imageio.ImageIO;
import net.coobird.thumbnailator.Thumbnails;
import Coolbox.demo.conexion.DatabaseConnection;

public class MostradorDeProductos {

    public List<ModeloDeProducto> getAll() throws SQLException {
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement("select * from productos join categoria using (categoria_id) order by categoria_nombre, producto_nombre");
            r = p.executeQuery();
            List<ModeloDeProducto> list = new ArrayList<>();
            while (r.next()) {
                String productoId = r.getString("producto_id");
                String nombre = r.getString("producto_nombre");
                String almacen = r.getString("almacen");
                Date fecha = r.getDate("fecha");
                double precio = r.getDouble("precio");
                int cantidad = r.getInt("cantidad");
                int cantidadMinima = r.getInt("cantidad_minima");
                int cantidadMaxima = r.getInt("cantidad_maxima");
                Timestamp ultimaActualizacion = r.getTimestamp("ultima_actualizacion");
                String descripcion = r.getString("descripcion");
                int categoriaId = r.getInt("categoria_id");
                String categoriaNombre = r.getString("categoria_nombre");
                PerfilDeProducto perfil = new PerfilDeProducto(r.getBytes("perfil"));
                list.add(new ModeloDeProducto(productoId, nombre, almacen, fecha, precio, 
                    cantidad, cantidadMinima, cantidadMaxima,
                    descripcion, perfil, new ModeloDeCategorias(categoriaId, categoriaNombre)));
            }
            return list;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }

    public List<ModeloDeProducto> search(String buscar) throws SQLException {
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement("select * from productos join categoria using (categoria_id) where (categoria_nombre like ? or producto_nombre like ? or descripcion like ? or almacen like ?) order by categoria_nombre, producto_nombre");
            p.setString(1, "%" + buscar + "%");
            p.setString(2, "%" + buscar + "%");
            p.setString(3, "%" + buscar + "%");
            p.setString(4, "%" + buscar + "%");
            r = p.executeQuery();
            List<ModeloDeProducto> lista = new ArrayList<>();
            while (r.next()) {
                String productoId = r.getString("producto_id");
                String nombre = r.getString("producto_nombre");
                String almacen = r.getString("almacen");
                Date fecha = r.getDate("fecha");
                double precio = r.getDouble("precio");
                int cantidad = r.getInt("cantidad");
                int cantidadMinima = r.getInt("cantidad_minima");
                int cantidadMaxima = r.getInt("cantidad_maxima");
                Timestamp ultimaActualizacion = r.getTimestamp("ultima_actualizacion");
                String descripcion = r.getString("descripcion");
                int categoriaId = r.getInt("categoria_id");
                String categoriaNombre = r.getString("categoria_nombre");
                PerfilDeProducto perfil = new PerfilDeProducto(r.getBytes("perfil"));
                lista.add(new ModeloDeProducto(productoId, nombre, almacen, fecha, precio,
                    cantidad, cantidadMinima, cantidadMaxima,
                    descripcion, perfil, new ModeloDeCategorias(categoriaId, categoriaNombre)));
            }
            return lista;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }

    public void create(ModeloDeProducto data) throws SQLException, IOException {
        Connection con = null;
        PreparedStatement p = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement("INSERT INTO productos (producto_id, producto_nombre, almacen, fecha, precio, cantidad, cantidad_minima, cantidad_maxima, ultima_actualizacion, descripcion, categoria_id, perfil) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)");
            
            p.setString(1, data.getProductoId());
            p.setString(2, data.getNombre());
            p.setString(3, data.getAlmacen());
            p.setDate(4, data.getFecha());
            p.setDouble(5, data.getPrecio());
            p.setInt(6, data.getCantidad());
            p.setInt(7, data.getCantidadMinima());
            p.setInt(8, data.getCantidadMaxima());
            p.setTimestamp(9, data.getUltimaActualizacion());
            p.setString(10, data.getDescripcion());
            p.setInt(11, data.getCategoria().getCategoriaId());
            
            if (data.getPerfil() != null) {
                p.setBytes(12, getByteImage(data.getPerfil().getPath()));
            } else {
                p.setBytes(12, null);
            }
            
            p.executeUpdate();
        } finally {
            DatabaseConnection.getInstance().close(p, con);
        }
    }

    public void edit(ModeloDeProducto data) throws SQLException, IOException {
        Connection con = null;
        PreparedStatement p = null;
        try {
            boolean EditarPerfil = data.getPerfil() == null || data.getPerfil().getPath() != null;
            String sql = EditarPerfil ? 
                "update productos set producto_nombre=?, almacen=?, fecha=?, precio=?, cantidad=?, " +
                "cantidad_minima=?, cantidad_maxima=?, ultima_actualizacion=?, descripcion=?, categoria_id=?, perfil=? where producto_id=? limit 1"
                : 
                "update productos set producto_nombre=?, almacen=?, fecha=?, precio=?, cantidad=?, " +
                "cantidad_minima=?, cantidad_maxima=?, ultima_actualizacion=?, descripcion=?, categoria_id=? where producto_id=? limit 1";
            
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement(sql);
            p.setString(1, data.getNombre());
            p.setString(2, data.getAlmacen());
            p.setDate(3, data.getFecha());
            p.setDouble(4, data.getPrecio());
            p.setInt(5, data.getCantidad());
            p.setInt(6, data.getCantidadMinima());
            p.setInt(7, data.getCantidadMaxima());
            p.setTimestamp(8, data.getUltimaActualizacion());
            p.setString(9, data.getDescripcion());
            p.setInt(10, data.getCategoria().getCategoriaId());
            
            if (EditarPerfil) {
                if (data.getPerfil() != null) {
                    p.setBytes(11, getByteImage(data.getPerfil().getPath()));
                } else {
                    p.setBytes(11, null);
                }
                p.setString(12, data.getProductoId());
            } else {
                p.setString(11, data.getProductoId());
            }

            p.executeUpdate();
        } finally {
            DatabaseConnection.getInstance().close(p, con);
        }
    }

    public ModeloDeProducto buscarPorID(String id) throws SQLException {
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement("SELECT * FROM productos WHERE producto_id = ?");
            p.setString(1, id);
            r = p.executeQuery();
            if (r.next()) {
                String nombre = r.getString("producto_nombre");
                String almacen = r.getString("almacen");
                Date fecha = r.getDate("fecha");
                double precio = r.getDouble("precio");
                int cantidad = r.getInt("cantidad");
                int cantidadMinima = r.getInt("cantidad_minima");
                int cantidadMaxima = r.getInt("cantidad_maxima");
                Timestamp ultimaActualizacion = r.getTimestamp("ultima_actualizacion");
                String descripcion = r.getString("descripcion");
                int categoriaId = r.getInt("categoria_id");
                PerfilDeProducto perfil = new PerfilDeProducto(r.getBytes("perfil"));
                return new ModeloDeProducto(id, nombre, almacen, fecha, precio,
                    cantidad, cantidadMinima, cantidadMaxima,
                    descripcion, perfil, null);
            }
            return null;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }

    // Los demás métodos permanecen igual
    public void delete(String id) throws SQLException {
        Connection con = null;
        PreparedStatement p = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement("delete from productos where producto_id=? limit 1");
            p.setString(1, id);
            p.execute();
        } finally {
            DatabaseConnection.getInstance().close(p, con);
        }
    }

    public MostradorDeCategorias getServicePositions() {
        if (servicePositions == null) {
            servicePositions = new MostradorDeCategorias();
        }
        return servicePositions;
    }

    private byte[] getByteImage(File archivo) throws IOException {
        BufferedImage imagen = Thumbnails.of(archivo)
                .width(500)
                .outputQuality(0.7f)
                .asBufferedImage();
        ByteArrayOutputStream out = null;
        try {
            out = new ByteArrayOutputStream();
            ImageIO.write(imagen, "jpg", out);
            return out.toByteArray();
        } finally {
            if (out != null) {
                out.close();
            }
        }
    }

    private MostradorDeCategorias servicePositions;
}
