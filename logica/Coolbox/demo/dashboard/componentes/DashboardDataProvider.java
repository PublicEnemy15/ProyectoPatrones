/*
 * PATRON OBSERVER:

El sistema usa el patrón Observer para actualizar el dashboard en tiempo real automáticamente:

Al iniciar, se crea un único DatabaseChangeMonitor que vigila la base de datos y permite que DashboardDataProvider se registre como observador.

Una vez registrado, el monitor empieza a consultar cada 2 segundos el conteo de registros en tablas clave (alertas, reportes, productos) y lo compara con valores almacenados. 

Si detecta cambios, notifica al DashboardDataProvider, que llama a métodos como onAlertasChanged(), onReportesChanged() o onProductosChanged().

Para actualizar la interfaz gráfica correctamente, DashboardDataProvider usa SwingUtilities.invokeLater(), asegurando que las tablas y gráficos del dashboard se refresquen en el hilo de Swing.

Gracias a este diseño, el FormDashboard ya no necesita timers manuales: registra sus componentes con el proveedor de datos y se actualiza de forma reactiva solo cuando hay cambios reales en la base de datos.
 */

package Coolbox.demo.dashboard.componentes;

import java.sql.*;
import raven.chart.data.pie.DefaultPieDataset;
import Coolbox.demo.conexion.DatabaseConnection;
import Coolbox.demo.observer.DashboardObserver;
import Coolbox.demo.observer.DatabaseChangeMonitor;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.SwingUtilities;
import java.util.ArrayList;
import java.util.List;

public class DashboardDataProvider implements DashboardObserver {
    
    // Lista de componentes UI que deben ser actualizados
    private List<JTable> tablasReportes = new ArrayList<>();
    private List<Runnable> chartUpdateCallbacks = new ArrayList<>();
    
    public DashboardDataProvider() {
        // Registrarse como observer
        DatabaseChangeMonitor.getInstance().addObserver(this);
    }
    
    // Método para registrar tabla de reportes
    public void registrarTablaReportes(JTable tabla) {
        tablasReportes.add(tabla);
    }
    
    // Método para registrar callbacks de actualización de gráficos
    public void registrarChartUpdateCallback(Runnable callback) {
        chartUpdateCallbacks.add(callback);
    }
    
    // Implementación del Observer Pattern
    @Override
    public void onAlertasChanged() {
        SwingUtilities.invokeLater(() -> {
            // Actualizar todas las tablas registradas
            for (JTable tabla : tablasReportes) {
                DefaultTableModel model = getAlertasTableModel();
                tabla.setModel(model);
            }
            System.out.println("📊 Alertas actualizadas automáticamente");
        });
    }
    
    @Override
    public void onReportesChanged() {
        SwingUtilities.invokeLater(() -> {
            // Actualizar todas las tablas registradas
            for (JTable tabla : tablasReportes) {
                DefaultTableModel model = getAlertasTableModel();
                tabla.setModel(model);
            }
            System.out.println("📈 Reportes actualizados automáticamente");
        });
    }
    
    @Override
    public void onProductosChanged() {
        SwingUtilities.invokeLater(() -> {
            // Actualizar gráficos
            for (Runnable callback : chartUpdateCallbacks) {
                callback.run();
            }
            System.out.println("📋 Productos actualizados automáticamente");
        });
    }
    
    // Resto de métodos existentes (sin cambios)
    public DefaultPieDataset getCategoriasPieData() throws SQLException {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement(
                    "SELECT c.categoria_nombre, COUNT(p.producto_id) as total "
                    + "FROM categoria c "
                    + "LEFT JOIN productos p ON c.categoria_id = p.categoria_id "
                    + "GROUP BY c.categoria_id, c.categoria_nombre"
            );
            r = p.executeQuery();
            while (r.next()) {
                dataset.addValue(r.getString("categoria_nombre"), r.getDouble("total"));
            }
            return dataset;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }
    
    public DefaultPieDataset getErroresPorCategoriaPieData() throws SQLException {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement(
                    "SELECT c.categoria_nombre, COUNT(DISTINCT r.producto_id) as total_errores "
                    + "FROM categoria c "
                    + "JOIN productos p ON c.categoria_id = p.categoria_id "
                    + "JOIN reportes r ON p.producto_id = r.producto_id "
                    + "GROUP BY c.categoria_id, c.categoria_nombre "
                    + "HAVING total_errores > 0"
            );
            r = p.executeQuery();
            while (r.next()) {
                dataset.addValue(r.getString("categoria_nombre"), r.getDouble("total_errores"));
            }
            return dataset;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }
    
    public DefaultPieDataset getTotalItemsPieData() throws SQLException {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement(
                    "SELECT c.categoria_nombre, SUM(p.cantidad) as total_items "
                    + "FROM categoria c "
                    + "LEFT JOIN productos p ON c.categoria_id = p.categoria_id "
                    + "GROUP BY c.categoria_id, c.categoria_nombre"
            );
            r = p.executeQuery();
            while (r.next()) {
                dataset.addValue(r.getString("categoria_nombre"), r.getDouble("total_items"));
            }
            return dataset;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }
    
    public DefaultPieDataset getProductosCostososData() throws SQLException {
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        Connection con = null;
        PreparedStatement p = null;
        ResultSet r = null;
        try {
            con = DatabaseConnection.getInstance().createConnection();
            p = con.prepareStatement(
                    "SELECT producto_nombre, precio "
                    + "FROM productos "
                    + "ORDER BY precio DESC "
                    + "LIMIT 6"
            );
            r = p.executeQuery();
            while (r.next()) {
                dataset.addValue(r.getString("producto_nombre"), r.getDouble("precio"));
            }
            return dataset;
        } finally {
            DatabaseConnection.getInstance().close(r, p, con);
        }
    }
    
    public DefaultTableModel getAlertasTableModel() {
        DefaultTableModel modelReportes = new DefaultTableModel(
                new Object[]{"NOMBRE", "CANTIDAD", "TIPO DE PROBLEMA", "ESTATUS"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        String sqlAlertas = "SELECT nombre_producto, cantidad, tipo_problema, estatus FROM alertas";
        String sqlReportes = """
        SELECT p.producto_nombre, r.cantidad, r.tipo_problema, 'Registrado' AS estatus
        FROM reportes r
        JOIN productos p ON p.producto_id = r.producto_id
        """;

        try (Connection con = DatabaseConnection.getInstance().createConnection(); 
             Statement stmt = con.createStatement()) {

            try (ResultSet rs = stmt.executeQuery(sqlAlertas)) {
                while (rs.next()) {
                    Object[] fila = new Object[]{
                        rs.getString("nombre_producto"),
                        rs.getInt("cantidad"),
                        rs.getString("tipo_problema"),
                        rs.getString("estatus")
                    };
                    modelReportes.addRow(fila);
                }
            }

            try (ResultSet rs2 = stmt.executeQuery(sqlReportes)) {
                while (rs2.next()) {
                    Object[] fila = new Object[]{
                        rs2.getString("producto_nombre"),
                        rs2.getInt("cantidad"),
                        rs2.getString("tipo_problema"),
                        rs2.getString("estatus")
                    };
                    modelReportes.addRow(fila);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return modelReportes;
    }
    
    // Método para limpiar recursos
    public void cleanup() {
        DatabaseChangeMonitor.getInstance().removeObserver(this);
    }
}