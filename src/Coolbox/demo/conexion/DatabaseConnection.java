
    /*
     * PATRÓN SOLID: Singleton
     * 
     * EXPLICACIÓN DEL FLUJO DE APLICACIÓN:
     * 
     * - El constructor es privado para evitar instanciación directa desde fuera de la clase.
     * - La única forma de obtener la instancia es mediante el método estático getInstance().
     * - getInstance() comprueba si instance es null, y si lo es, crea la instancia.
     * - Así se garantiza que solo habrá una única instancia en toda la aplicación.
     * 
     * Este patrón asegura el acceso global y centralizado a la conexión con la base de datos,
     * evitando múltiples pools de conexiones innecesarios y gestionando de forma segura los recursos.
     * 
     */

package Coolbox.demo.conexion;

import org.apache.commons.dbcp2.BasicDataSource;
import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnection {

    private static DatabaseConnection instance;

    private BasicDataSource dataSource;

    private String host = "localhost";
    private String port = "3306";
    private String database = "sample_db";
    private String username = "root";
    private String password = "51Jairsiño)";

    public static DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    private DatabaseConnection() {
        try {
            connectToDatabase();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database connection", e);
        }
    }

    public void connectToDatabase() throws SQLException {
        dataSource = new BasicDataSource();
        dataSource.setUrl("jdbc:mysql://" + host + ":" + port + "/" + database + "?serverTimezone=UTC");
        dataSource.setUsername(username);
        dataSource.setPassword(password);
        dataSource.setMinIdle(5);
        dataSource.setMaxIdle(10);
        dataSource.setMaxOpenPreparedStatements(100);
    }

    public Connection createConnection() throws SQLException {
        if (dataSource == null) {
            throw new SQLException("DataSource is not initialized. Database connection failed.");
        }
        return dataSource.getConnection();
    }

    public void close(AutoCloseable... close) throws SQLException {
        try {
            for (AutoCloseable c : close) {
                if (c != null) {
                    c.close();
                }
            }
        } catch (Exception e) {
            throw new SQLException("Error on closing", e);
        }
    }
}
