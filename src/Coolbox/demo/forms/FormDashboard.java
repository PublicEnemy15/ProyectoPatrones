/*

 * Patrón aplicado: Dependency Inversion Principle (DIP)

En el Sistema de Gestión de Productos, se aplican los principios ISP y DIP para lograr bajo acoplamiento y alta cohesión. FormTabla cumple el ISP al depender solo de MostradorDeProductos, 

una interfaz especializada con los métodos CRUD necesarios (getAll(), create(), edit(), delete()), evitando métodos innecesarios. Su flujo incluye inicializar la tabla con columnas específicas, 

manejar las operaciones de usuario con esos métodos y actualizar los datos automáticamente con un timer cada 3 segundos.

FormDashboard aplica el DIP al depender de la abstracción DashboardDataProvider, que maneja todo el acceso a datos y devuelve resultados ya preparados. 

Así, el dashboard configura gráficos y tablas sin conocer detalles de consultas o base de datos, y se actualiza automáticamente usando callbacks registrados con un patrón observer.

El uso combinado de ISP y DIP hace el sistema más flexible, fácil de probar y mantener, permitiendo cambiar la lógica de datos sin afectar la presentación y favoreciendo un diseño claro y extensible.

 */


package Coolbox.demo.forms;

import Coolbox.demo.conexion.DatabaseConnection;
import Coolbox.demo.dashboard.componentes.DashboardDataProvider;
import Coolbox.demo.productos.componentes.AlinearEncabezado;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.BorderLayout;
import java.awt.Color;
import java.sql.SQLException;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import net.miginfocom.swing.MigLayout;
import raven.chart.pie.PieChart;
import raven.chart.bar.HorizontalBarChart;
import Coolbox.demo.sistema.Form;
import Coolbox.demo.utilidades.SystemForm;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import javax.swing.SwingUtilities;

@SystemForm(name = "Dashboard", description = "dashboard para mostrar algunos detalles")
public class FormDashboard extends Form {

    private DashboardDataProvider dataProvider;
    private HorizontalBarChart barChart1;
    private HorizontalBarChart barChart2;
    private PieChart pieChart1;
    private PieChart pieChart2;
    private PieChart pieChart3;
    private JTable tablaReportes;
    private DefaultTableModel modelReportes;

    public FormDashboard() {
        dataProvider = new DashboardDataProvider();
        init();
    }

    @Override
    public void formRefresh() {
        try {
            updateChartData();
            pieChart1.startAnimation();
            pieChart2.startAnimation();
            pieChart3.startAnimation();
            barChart1.startAnimation();
            barChart2.startAnimation();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al actualizar los datos: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateChartData() throws SQLException {
        pieChart1.setDataset(dataProvider.getCategoriasPieData());
        pieChart2.setDataset(dataProvider.getErroresPorCategoriaPieData());
        pieChart3.setDataset(dataProvider.getTotalItemsPieData());
        barChart2.setDataset(dataProvider.getProductosCostososData());
    }

    @Override
    public void formOpen() {
        try {
            updateChartData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Error al cargar los datos iniciales: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void init() {
        setLayout(new MigLayout("fillx,wrap,insets 7 15 7 15", "[fill]", "[][fill,grow]"));
        createPieChart();
        createBarChart();
        createReportesTable();
    }

    private void createPieChart() {
        // PieChart 1 - Categorías
        pieChart1 = new PieChart();
        JLabel header1 = new JLabel("Categorías");
        header1.putClientProperty(FlatClientProperties.STYLE, "font:+1");
        pieChart1.setHeader(header1);
        pieChart1.getChartColor().addColor(
                Color.decode("#f87171"), Color.decode("#fb923c"),
                Color.decode("#fbbf24"), Color.decode("#a3e635"),
                Color.decode("#34d399"), Color.decode("#22d3ee"),
                Color.decode("#818cf8"), Color.decode("#c084fc")
        );
        pieChart1.setChartType(PieChart.ChartType.DONUT_CHART);
        pieChart1.putClientProperty(FlatClientProperties.STYLE,
                "border:5,5,5,5,$Component.borderColor,,20");
        add(pieChart1, "split 3,height 290");

        // PieChart 2 - Categorías con más errores
        pieChart2 = new PieChart();
        JLabel header2 = new JLabel("Categorías con más errores");
        header2.putClientProperty(FlatClientProperties.STYLE, "font:+1");
        pieChart2.setHeader(header2);
        pieChart2.getChartColor().addColor(
                Color.decode("#f87171"), Color.decode("#fb923c"),
                Color.decode("#fbbf24"), Color.decode("#a3e635"),
                Color.decode("#34d399"), Color.decode("#22d3ee"),
                Color.decode("#818cf8"), Color.decode("#c084fc")
        );
        pieChart2.setChartType(PieChart.ChartType.DONUT_CHART);
        pieChart2.putClientProperty(FlatClientProperties.STYLE,
                "border:5,5,5,5,$Component.borderColor,,20");
        add(pieChart2, "height 303");

        // PieChart 3 - Total Items
        pieChart3 = new PieChart();
        JLabel header3 = new JLabel("Total Items");
        header3.putClientProperty(FlatClientProperties.STYLE, "font:+1");
        pieChart3.setHeader(header3);
        pieChart3.getChartColor().addColor(
                Color.decode("#f87171"), Color.decode("#fb923c"),
                Color.decode("#fbbf24"), Color.decode("#a3e635"),
                Color.decode("#34d399"), Color.decode("#22d3ee"),
                Color.decode("#818cf8"), Color.decode("#c084fc")
        );
        pieChart3.setChartType(PieChart.ChartType.DONUT_CHART);
        pieChart3.putClientProperty(FlatClientProperties.STYLE,
                "border:5,5,5,5,$Component.borderColor,,20");
        add(pieChart3, "height 290");
    }

    private void createBarChart() {
        barChart2 = new HorizontalBarChart();
        JLabel header2 = new JLabel("Productos que mas cuestan");
        header2.putClientProperty(FlatClientProperties.STYLE,
                "font:+1;border:0,0,5,0");
        barChart2.setHeader(header2);
        barChart2.setBarColor(Color.decode("#10b981"));

        JPanel panel2 = new JPanel(new BorderLayout());
        panel2.putClientProperty(FlatClientProperties.STYLE,
                "border:5,5,5,5,$Component.borderColor,,20");
        panel2.add(barChart2);
        add(panel2);
    }

    private void createReportesTable() {
        // Obtener modelo de tabla desde el proveedor de datos
        modelReportes = dataProvider.getAlertasTableModel();
        tablaReportes = new JTable(modelReportes);

        // *** ELIMINAR EL TIMER - AHORA USA OBSERVER ***
        // Registrar la tabla para actualizaciones automáticas
        dataProvider.registrarTablaReportes(tablaReportes);
        
        // Registrar callback para actualizar gráficos
        dataProvider.registrarChartUpdateCallback(() -> {
            try {
                updateChartData();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        });

        // Label de encabezado
        JLabel header1 = new JLabel("Reportes de Productos");
        header1.putClientProperty(FlatClientProperties.STYLE,
                "font:+1;border:6,6,6,6");

        // Configuración del ScrollPane
        JScrollPane scrollPane = new JScrollPane(tablaReportes);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Configuración de anchos de columna
        tablaReportes.getColumnModel().getColumn(0).setPreferredWidth(200);
        tablaReportes.getColumnModel().getColumn(1).setPreferredWidth(100);
        tablaReportes.getColumnModel().getColumn(2).setPreferredWidth(150);
        tablaReportes.getColumnModel().getColumn(3).setPreferredWidth(100);

        // Impedir reordenamiento de columnas
        tablaReportes.getTableHeader().setReorderingAllowed(false);

        // Personalización del encabezado
        tablaReportes.getTableHeader().setDefaultRenderer(new AlinearEncabezado(tablaReportes) {
            @Override
            protected int getAlignment(int column) {
                return SwingConstants.CENTER;
            }
        });

        // Estilos de la tabla
        tablaReportes.getTableHeader().putClientProperty(FlatClientProperties.STYLE,
                "height:30;"
                + "hoverBackground:null;"
                + "pressedBackground:null;"
                + "separatorColor:$TableHeader.background;");

        tablaReportes.putClientProperty(FlatClientProperties.STYLE,
                "rowHeight:70;"
                + "showHorizontalLines:true;"
                + "intercellSpacing:0,1;"
                + "cellFocusColor:$TableHeader.hoverBackground;"
                + "selectionBackground:$TableHeader.hoverBackground;"
                + "selectionInactiveBackground:$TableHeader.hoverBackground;"
                + "selectionForeground:$Table.foreground;");

        scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE,
                "trackArc:$ScrollBar.thumbArc;"
                + "trackInsets:3,3,3,3;"
                + "thumbInsets:3,3,3,3;"
                + "background:$Table.background;");

        // Panel para contener la tabla
        JPanel panel1 = new JPanel(new BorderLayout());
        panel1.putClientProperty(FlatClientProperties.STYLE,
                "arc:20;"
                + "background:$Table.background;"
                + "border:5,5,5,5,$Component.borderColor,,20");
        panel1.add(header1, BorderLayout.NORTH);
        panel1.add(scrollPane, BorderLayout.CENTER);

        add(panel1);
    }
    
    // Método para limpiar recursos al cerrar
    public void cleanup() {
        if (dataProvider != null) {
            dataProvider.cleanup();
        }
    }
}