/*
*Aplicación de OCP (Open-Closed Principle):

La clase FormReportes aplica el Principio Abierto-Cerrado (OCP) al permitir extender su funcionalidad sin cambiar su código base. 

Usa encabezados de tabla personalizados como CheckBoxEncabezado (selección múltiple) y AlinearEncabezado (alineación de columnas), que se pueden heredar para nuevos comportamientos.

Al iniciar, configura la base de datos, el diseño con MigLayout y una tabla personalizada. Un Timer actualiza los datos cada 5 segundos para mantenerlos sincronizados automáticamente.

Además, la clase delega tareas específicas a componentes como DatabaseConnection, MostradorDeProductos y SimpleModalBorder, logrando un diseño modular y extensible sin alterar la lógica central del formulario.
 */

package Coolbox.demo.forms;

import Coolbox.demo.productos.componentes.AlinearEncabezado;
import Coolbox.demo.productos.componentes.CheckBoxEncabezado;
import Coolbox.demo.conexion.DatabaseConnection;
import Coolbox.demo.productos.logica.MostradorDeProductos;
import Coolbox.demo.sistema.Form;
import Coolbox.demo.utilidades.SystemForm;
import FranquitoLibrary.Modal.Componentes.SimpleModalBorder;
import FranquitoLibrary.Modal.ModalDialog;
import FranquitoLibrary.Modal.Opcion.Location;
import FranquitoLibrary.Modal.Opcion.Option;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import javax.swing.table.TableRowSorter;
import java.util.ArrayList;
import java.util.List;

@SystemForm(name = "Reportes", description = "Visualizacion de reportes", tags = {"list"})
public class FormReportes extends Form {

    private JTable tabla;
    private DefaultTableModel model;
    private MostradorDeProductos mostrar;
    
//private void initAutoRefresh() {
    // Crear un temporizador para refrescar reportes cada 5  segundos
    //Timer timer = new Timer(5000, e -> SwingUtilities.invokeLater(this::datos));
    //timer.start();
//}

// Modificar el constructor para iniciar el auto-refresh
public FormReportes() {
    mostrar = new MostradorDeProductos();
    init();
    try {
        DatabaseConnection.getInstance().connectToDatabase();
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, 
            "Error al conectar con la base de datos: " + e.getMessage(),
            "Error", 
            JOptionPane.ERROR_MESSAGE);
    }
    datos();
    //initAutoRefresh(); // Añadir esta línea
}

public void refreshReportes() {
    datos();
}

    private void init() {
        setLayout(new MigLayout("fillx,wrap,insets 7 15 7 15", "[fill]", "[][fill,grow]"));
        add(createInfo("Reportes", "Visualizacion de reportes", 1));
        add(createCustomTable(), "gapx 7 7");
    }

    private JPanel createInfo(String title, String description, int level) {
        JPanel panel = new JPanel(new MigLayout("fillx,wrap", "[fill]"));
        JLabel lbTitle = new JLabel(title);
        JTextArea text = new JTextArea();
        text.setText(description);
        text.setEditable(false);
        text.setBorder(BorderFactory.createEmptyBorder());
        lbTitle.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +" + (4 - level));
        panel.add(lbTitle);
        panel.add(text);
        return panel;
    }

    private Component createCustomTable() {
        JPanel panel = new JPanel(new MigLayout("fillx,wrap,insets 10 0 10 0", "[fill]", "[][][]0[fill,grow]"));

        // Columns updated according to requirements
        Object columns[] = new Object[]{
            "SELECT", "#", "REPORTE ID", "PRODUCTO ID", "CANTIDAD", 
            "FECHA", "TIPO DE PROBLEMA", "DESCRIPCION"
        };
        
        model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 0;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0)
                    return Boolean.class;
                return super.getColumnClass(columnIndex);
            }
        };

        tabla = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Updated column width configuration
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);      // SELECT
        tabla.getColumnModel().getColumn(1).setMaxWidth(50);      // #
        tabla.getColumnModel().getColumn(2).setPreferredWidth(100); // REPORTE ID
        tabla.getColumnModel().getColumn(3).setPreferredWidth(100); // PRODUCTO ID
        tabla.getColumnModel().getColumn(4).setPreferredWidth(80);  // CANTIDAD
        tabla.getColumnModel().getColumn(5).setPreferredWidth(100); // FECHA
        tabla.getColumnModel().getColumn(6).setPreferredWidth(150); // TIPO DE PROBLEMA
        tabla.getColumnModel().getColumn(7).setPreferredWidth(200); // DESCRIPCION

        tabla.getTableHeader().setReorderingAllowed(false);

        tabla.getColumnModel().getColumn(0).setHeaderRenderer(new CheckBoxEncabezado(tabla, 0));

        tabla.getTableHeader().setDefaultRenderer(new AlinearEncabezado(tabla) {
            @Override
            protected int getAlignment(int column) {
                if (column == 1) {
                    return SwingConstants.CENTER;
                }
                return SwingConstants.LEADING;
            }
        });

        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc:20;" +
                "background:$Table.background;");
        tabla.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "" +
                "height:30;" +
                "hoverBackground:null;" +
                "pressedBackground:null;" +
                "separatorColor:$TableHeader.background;");
        tabla.putClientProperty(FlatClientProperties.STYLE, "" +
                "rowHeight:70;" +
                "showHorizontalLines:true;" +
                "intercellSpacing:0,1;" +
                "cellFocusColor:$TableHeader.hoverBackground;" +
                "selectionBackground:$TableHeader.hoverBackground;" +
                "selectionInactiveBackground:$TableHeader.hoverBackground;" +
                "selectionForeground:$Table.foreground;");
        scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
                "trackArc:$ScrollBar.thumbArc;" +
                "trackInsets:3,3,3,3;" +
                "thumbInsets:3,3,3,3;" +
                "background:$Table.background;");

        JLabel title = new JLabel("Reportes generales");
        title.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +2");
        panel.add(title, "gapx 20");

        panel.add(createHeaderAction());

        JSeparator separator = new JSeparator();
        separator.putClientProperty(FlatClientProperties.STYLE, "" +
                "foreground:$Table.gridColor;");
        panel.add(separator, "height 2");
        panel.add(scrollPane);

        return panel;
    }

    private Component createHeaderAction() {
        JPanel panel = new JPanel(new MigLayout("insets 5 20 5 20", "[fill,230]push[][]"));

        JTextField txtSearch = new JTextField();
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new FlatSVGIcon("Coolbox/demo/iconos/search.svg", 0.4f));
        JButton cmdDelete = new JButton("Eliminar");
         cmdDelete.addActionListener(e -> deleteReportes());
   txtSearch.addActionListener(e -> {String textoBusqueda = txtSearch.getText().trim().toLowerCase();
    DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    if (modelo.getRowCount() == 0 || modelo.getColumnCount() <= 2) {
    return;
}
    TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
    tabla.setRowSorter(sorter);

    if (textoBusqueda.isEmpty()) {
        sorter.setRowFilter(null);
    } else {
        sorter.setRowFilter(RowFilter.orFilter(Arrays.asList(
            RowFilter.regexFilter("(?i)" + textoBusqueda, 2)
        )));
    }});
        panel.add(txtSearch);
        panel.add(cmdDelete);

        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null;");
        return panel;
    }
    void datos() {
    DefaultTableModel ejemplo = (DefaultTableModel) tabla.getModel();
    ejemplo.setRowCount(0);
    
    // Modificación del SQL para consultar la tabla 'reportes'
    String sql = "SELECT reporte_id, producto_id, cantidad, fecha_reporte"
            + ", tipo_problema, descripcion FROM reportes";

    try (Connection conn = DatabaseConnection.getInstance().createConnection(); 
         PreparedStatement pstmt = conn.prepareStatement(sql);
         ResultSet rs = pstmt.executeQuery()) {
        
        // Procesamiento de los datos obtenidos de la tabla 'reportes'
        while (rs.next()) {
            String reporteId = rs.getString("reporte_id");
            String productoId = rs.getString("producto_id");
            int cantidad = rs.getInt("cantidad");
            Date fecha = rs.getDate("fecha_reporte");
            String tipoProblema = rs.getString("tipo_problema");
            String descripcion = rs.getString("descripcion");
            
            // Formateando la fecha
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");
            String fechaStr = dateFormat.format(fecha);
            
            // Añadiendo los datos a la tabla
            ejemplo.addRow(new Object[]{
                false, // Selección por defecto
                ejemplo.getRowCount() + 1, // Número de fila
                reporteId, 
                productoId, 
                cantidad, 
                fechaStr, 
                tipoProblema, 
                descripcion
            });
        }

    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error al cargar datos: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
    }  
}
    
    
    private void deleteReportes() {
    // Obtener los reportes seleccionados
    List<String> selectedReportes = new ArrayList<>();
    DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();
    for (int i = 0; i < modelo.getRowCount(); i++) {
        Boolean isSelected = (Boolean) modelo.getValueAt(i, 0);
        if (isSelected) {
            String reporteId = (String) modelo.getValueAt(i, 2); // Columna donde está el ID del reporte
            selectedReportes.add(reporteId);
        }
    }

    // Validar que haya reportes seleccionados
    if (selectedReportes.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Por favor seleccione al menos un reporte para eliminar",
            "Advertencia",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Crear panel con mensaje de confirmación
    JPanel confirmPanel = new JPanel(new MigLayout("fillx,wrap,insets 20", "[center]"));
    String mensaje = selectedReportes.size() == 1
        ? "¿Está seguro que desea eliminar el reporte seleccionado?"
        : "¿Está seguro que desea eliminar los " + selectedReportes.size() + " reportes seleccionados?";
    
    JLabel confirmLabel = new JLabel(mensaje);
    confirmLabel.setFont(confirmLabel.getFont().deriveFont(Font.BOLD));
    confirmPanel.add(confirmLabel);

    try {
        SimpleModalBorder modalBorder = new SimpleModalBorder(
            confirmPanel, 
            "Confirmar Eliminación", 
            SimpleModalBorder.OK_CANCEL_OPTION,
            (controller, action) -> {
                if (action == SimpleModalBorder.OK_OPTION) {
                    try (Connection conn = DatabaseConnection.getInstance().createConnection()) {
                        String deleteSql = "DELETE FROM reportes WHERE reporte_id = ?";
                        try (PreparedStatement pstmt = conn.prepareStatement(deleteSql)) {
                            for (String reporteId : selectedReportes) {
                                pstmt.setString(1, reporteId);
                                pstmt.executeUpdate();
                            }
                        }

                        // Recargar los datos en la tabla
                        datos();

                        String mensajeExito = selectedReportes.size() == 1
                            ? "Reporte eliminado exitosamente"
                            : selectedReportes.size() + " reportes eliminados exitosamente";

                        JOptionPane.showMessageDialog(this,
                            mensajeExito,
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);

                        controller.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this,
                            "Error al eliminar los reportes: " + e.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else if (action == SimpleModalBorder.CANCEL_OPTION ||
                          action == SimpleModalBorder.CLOSE_OPTION) {
                    controller.close();
                }
            }
        );

        Option option = ModalDialog.createOption();
        option.getLayoutOption()
              .setSize(400, 200)  // Tamaño fijo para el modal de confirmación
              .setLocation(Location.CENTER, Location.CENTER)
              .setAnimateDistance(0.7f, 0f);

        ModalDialog.showModal(this, modalBorder, option);

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al mostrar el diálogo de confirmación: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
    

}
