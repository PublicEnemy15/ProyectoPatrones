package Coolbox.demo.productos.logica;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import Coolbox.demo.conexion.DatabaseConnection;

public class MostradorDeCategorias {

    public List<ModeloDeCategorias> getAll() throws SQLException {
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement("select * from categoria");
            r = p.executeQuery();
            List<ModeloDeCategorias> list = new ArrayList<>();
            while (r.next()) {
                int categoriaid = r.getInt("categoria_id");
                String categoriaName = r.getString("categoria_nombre");
                list.add(new ModeloDeCategorias(categoriaid, categoriaName));
            }
            return list;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }
}
