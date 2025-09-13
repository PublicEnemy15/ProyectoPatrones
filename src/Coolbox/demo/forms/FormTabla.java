/*
Se aplica el principio ISP (Interface Segregation Principle):

La clase FormTabla aplica el Principio de Segregación de Interfaces (ISP) al depender de MostradorDeProductos, que ofrece solo los métodos necesarios para las operaciones CRUD: getAll(), create(), edit() y delete(). 

De este modo, evita acoplarse a interfaces grandes o métodos que no utiliza, cumpliendo con el ISP al mantener su dependencia enfocada y sencilla.

En su flujo, FormTabla inicializa la tabla con columnas específicas y configura MostradorDeProductos para manejar los datos. Las operaciones de crear, editar y eliminar se realizan a través de botones que invocan solo los métodos necesarios. 

Además, un timer actualiza la tabla automáticamente cada 3 segundos para mantenerla sincronizada.

Gracias a esta aplicación del ISP, FormTabla logra bajo acoplamiento y alta cohesión. La presentación y la interacción quedan claramente separadas de la lógica de datos, haciendo el código más mantenible, flexible y fácil de extender en el futuro.

 */

package Coolbox.demo.forms;

import Coolbox.demo.productos.componentes.AlinearEncabezado;
import Coolbox.demo.productos.componentes.CheckBoxEncabezado;
import Coolbox.demo.productos.componentes.Crear;
import Coolbox.demo.productos.componentes.PerfilTabla;
import Coolbox.demo.conexion.DatabaseConnection;
import Coolbox.demo.productos.logica.ModeloDeProducto;
import Coolbox.demo.productos.logica.MostradorDeProductos;
import Coolbox.demo.sistema.Form;
import Coolbox.demo.utilidades.SystemForm;
import FranquitoLibrary.Modal.Componentes.SimpleModalBorder;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import FranquitoLibrary.Modal.ModalDialog;
import FranquitoLibrary.Modal.Opcion.Location;
import FranquitoLibrary.Modal.Opcion.Option;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import java.sql.*;
import java.util.Arrays;
import java.util.regex.Pattern;
import javax.swing.table.TableRowSorter;
import javax.swing.Timer;

@SystemForm(name = "Tabla", description = "Visualizacion de productos", tags = {"list"})
public class FormTabla extends Form {
    private JTable tabla;
    private DefaultTableModel model;
    private MostradorDeProductos mostrar;
        
    public FormTabla() {
        mostrar = new MostradorDeProductos();
        init();
        try {
            DatabaseConnection.getInstance().connectToDatabase();
            loadData();
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error al conectar con la base de datos: " + e.getMessage(),
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
        //timer para que actualice la heuvada de tabla :v 
        //Timer timer = new Timer(3000, new ActionListener(){
           // public void actionPerformed(ActionEvent evt){
               //  refreshData();
        //}
        //});
        //timer.start();
    }

    private void init() {
        setLayout(new MigLayout("fillx,wrap,insets 7 15 7 15", "[fill]", "[][fill,grow]"));
        add(createInfo("Tabla para la visualizacion de productos", "La tabla es un componente de la interfaz de usuario que muestra una colección de registros estructurados. Permite a los usuarios ver, ordenar y administrar datos u otros recursos de los items.", 1));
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

        // Columnas actualizadas
        Object columns[] = new Object[]{
            "SELECT", "#", "NOMBRE", "ID", "CATEGORIA", "FECHA", "PRECIO", 
            "CANTIDAD", "MINIMO", "MAXIMO", "ÚLTIMA ACTUALIZACIÓN", "DESCRIPCION"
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
                if (columnIndex == 2) {
                    return ModeloDeProducto.class;
                }
                return super.getColumnClass(columnIndex);
            }
        };

        tabla = new JTable(model);

        JScrollPane scrollPane = new JScrollPane(tabla);
        scrollPane.setBorder(BorderFactory.createEmptyBorder());

        // Configuración actualizada de anchos de columnas
        tabla.getColumnModel().getColumn(0).setMaxWidth(50);      // SELECT
        tabla.getColumnModel().getColumn(1).setMaxWidth(50);      // #
        tabla.getColumnModel().getColumn(2).setPreferredWidth(150); // NOMBRE
        tabla.getColumnModel().getColumn(3).setMaxWidth(80);      // ID
        tabla.getColumnModel().getColumn(4).setPreferredWidth(120); // CATEGORIA
        tabla.getColumnModel().getColumn(5).setPreferredWidth(100); // FECHA
        tabla.getColumnModel().getColumn(6).setPreferredWidth(80);  // PRECIO
        tabla.getColumnModel().getColumn(7).setPreferredWidth(80);  // CANTIDAD
        tabla.getColumnModel().getColumn(8).setPreferredWidth(80);  // MINIMO
        tabla.getColumnModel().getColumn(9).setPreferredWidth(80);  // MAXIMO
        tabla.getColumnModel().getColumn(10).setPreferredWidth(150); // ÚLTIMA ACTUALIZACIÓN
        tabla.getColumnModel().getColumn(11).setPreferredWidth(200); // DESCRIPCION

        tabla.getTableHeader().setReorderingAllowed(false);

        tabla.setDefaultRenderer(ModeloDeProducto.class, new PerfilTabla(tabla));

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

        JLabel title = new JLabel("Gestion de productos");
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
        JButton cmdCreate = new JButton("Crear");
        JButton cmdEdit = new JButton("Editar");
        JButton cmdDelete = new JButton("Eliminar");

        cmdCreate.addActionListener(e -> showModal());
        cmdEdit.addActionListener(e -> editProduct());
        cmdDelete.addActionListener(e -> deleteProducts());
        txtSearch.addActionListener(e -> {
String textoBusqueda = txtSearch.getText().trim();
DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();

if (modelo.getRowCount() == 0 || modelo.getColumnCount() <= 2) {
    return;
}

TableRowSorter<DefaultTableModel> sorter = new TableRowSorter<>(modelo);
tabla.setRowSorter(sorter);

if (textoBusqueda.isEmpty()) {
    sorter.setRowFilter(null);
} else {
    sorter.setRowFilter(RowFilter.regexFilter("(?i)" + Pattern.quote(textoBusqueda), 2));
}
        });
        
        
panel.add(txtSearch); 
add(panel); 
        panel.add(cmdCreate);
        panel.add(cmdEdit);
        panel.add(cmdDelete);

        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null;");
        return panel;
    }

    

private void showModal() {
    
    Crear panelCrear = new Crear();
    
    try {
        panelCrear.loadData(mostrar, null);
        
        SimpleModalBorder modalBorder = new SimpleModalBorder(
            panelCrear, 
            "Crear Producto", 
            SimpleModalBorder.OK_CANCEL_OPTION,
            (controller, action) -> {
                if (action == SimpleModalBorder.OK_OPTION) {
                    try {
                        ModeloDeProducto producto = panelCrear.getData();
                        mostrar.create(producto);
                        loadData();
                        JOptionPane.showMessageDialog(this,
                            "Producto guardado exitosamente",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                        controller.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this,
                            "Error al guardar el producto: " + e.getMessage(),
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
              .setSize(-1, 1f)  // Altura del 90% de la ventana
              .setLocation(Location.CENTER, Location.CENTER)  // Centrado
              .setAnimateDistance(0.7f, 0f);  // Animación horizontal

        ModalDialog.showModal(this, modalBorder, option);
        
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al mostrar el diálogo: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}


private void editProduct() {
    // Verificar si hay productos en la tabla
    if (model.getRowCount() == 0) {
        JOptionPane.showMessageDialog(this,
            "No hay productos para editar",
            "Advertencia",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Obtener los productos seleccionados
    List<ModeloDeProducto> selectedProducts = new ArrayList<>();
    for (int i = 0; i < model.getRowCount(); i++) {
        try {
            // Validar que el valor en la columna 0 sea un Boolean
            Object selectionValue = model.getValueAt(i, 0);
            if (selectionValue instanceof Boolean && (Boolean) selectionValue) {
                // Validar que el valor en la columna 2 sea un ModeloDeProducto
                Object productValue = model.getValueAt(i, 2);
                if (productValue instanceof ModeloDeProducto) {
                    selectedProducts.add((ModeloDeProducto) productValue);
                }
            }
        } catch (Exception e) {
            System.err.println("Error procesando fila " + i + ": " + e.getMessage());
        }
    }

    // Validar selección de productos
    if (selectedProducts.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Por favor seleccione un producto para editar",
            "Advertencia",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    if (selectedProducts.size() > 1) {
        JOptionPane.showMessageDialog(this,
            "Por favor seleccione solo un producto para editar",
            "Advertencia",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Obtener el producto seleccionado
    ModeloDeProducto productoAEditar = selectedProducts.get(0);

    // Crear y configurar el panel de edición
    Crear panelEditar = new Crear();
    try {
        panelEditar.loadData(mostrar, productoAEditar);
        
        SimpleModalBorder modalBorder = new SimpleModalBorder(
            panelEditar, 
            "Editar Producto: " + productoAEditar.getNombre(), 
            SimpleModalBorder.OK_CANCEL_OPTION,
            (controller, action) -> {
                if (action == SimpleModalBorder.OK_OPTION) {
                    try {
                        ModeloDeProducto productoEditado = panelEditar.getData();
                        // Mantener el ID del producto original
                        productoEditado.setProductoId(productoAEditar.getProductoId());
                        mostrar.edit(productoEditado);
                        loadData();
                        JOptionPane.showMessageDialog(this,
                            "Producto actualizado exitosamente",
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                        controller.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this,
                            "Error al actualizar el producto: " + e.getMessage(),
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
              .setSize(-1, 1f)
              .setLocation(Location.CENTER, Location.CENTER)
              .setAnimateDistance(0.7f, 0f);

        ModalDialog.showModal(this, modalBorder, option);
        
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al mostrar el diálogo de edición: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
 



private void deleteProducts() {
    // Obtener los productos seleccionados
    List<ModeloDeProducto> selectedProducts = new ArrayList<>();
    for (int i = 0; i < model.getRowCount(); i++) {
        Boolean isSelected = (Boolean) model.getValueAt(i, 0);
        if (isSelected) {
            ModeloDeProducto producto = (ModeloDeProducto) model.getValueAt(i, 2);
            selectedProducts.add(producto);
        }
    }

    // Validar que haya productos seleccionados
    if (selectedProducts.isEmpty()) {
        JOptionPane.showMessageDialog(this,
            "Por favor seleccione al menos un producto para eliminar",
            "Advertencia",
            JOptionPane.WARNING_MESSAGE);
        return;
    }

    // Crear panel con mensaje de confirmación
    JPanel confirmPanel = new JPanel(new MigLayout("fillx,wrap,insets 20", "[center]"));
    String mensaje = selectedProducts.size() == 1 
        ? "¿Está seguro que desea eliminar el producto seleccionado?"
        : "¿Está seguro que desea eliminar los " + selectedProducts.size() + " productos seleccionados?";
    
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
                    try {
                        tabla.setRowSorter(null);
                        // Eliminar todos los productos seleccionados
                        for (ModeloDeProducto producto : selectedProducts) {
                            mostrar.delete(producto.getProductoId());
                        }
                        
                        // Recargar la tabla
                        loadData();
                        
                        String mensajeExito = selectedProducts.size() == 1 
                            ? "Producto eliminado exitosamente"
                            : selectedProducts.size() + " productos eliminados exitosamente";
                        
                        JOptionPane.showMessageDialog(this,
                            mensajeExito,
                            "Éxito",
                            JOptionPane.INFORMATION_MESSAGE);
                        
                        controller.close();
                    } catch (Exception e) {
                        e.printStackTrace();
                        JOptionPane.showMessageDialog(this,
                            "Error al eliminar los productos: " + e.getMessage(),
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

    
    public void registrarAlertaEnBaseDeDatos(String nombreProducto, int cantidad, String tipoProblema) {
    String sql = "INSERT INTO alertas (nombre_producto, cantidad, tipo_problema, estatus) VALUES (?, ?, ?, ?)";
    try (Connection con = DatabaseConnection.getInstance().createConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, nombreProducto);
        ps.setInt(2, cantidad);
        ps.setString(3, tipoProblema);
        ps.setString(4, "Pendiente");
        ps.executeUpdate();
        FormDashboard wa= new FormDashboard();
        
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al registrar alerta en la base de datos: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
private void eliminarAlertaDeBaseDeDatos(String nombreProducto) {
    String sql = "DELETE FROM alertas WHERE nombre_producto = ?";
    try (Connection con = DatabaseConnection.getInstance().createConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, nombreProducto);
        ps.executeUpdate();
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al eliminar alerta de la base de datos: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

public void refreshData() {
    loadData();
}

void loadData() {
    try {
        // Detener cualquier edición en curso
        if (tabla.isEditing()) {
            tabla.getCellEditor().stopCellEditing();
        }
        
        // Limpiar la tabla de manera segura
        while (model.getRowCount() > 0) {
            model.removeRow(0);
        }
        
        List<ModeloDeProducto> lista = mostrar.getAll();
        for (ModeloDeProducto producto : lista) {
            Object[] fila = producto.toTableRow(tabla.getRowCount() + 1);
            model.addRow(fila);

            // Verificar si ya existe una alerta para este producto
            boolean alertaExistente = verificarAlertaExistente(producto.getNombre());

            // Verificar si la cantidad está fuera de los límites
            if (producto.getCantidad() < producto.getCantidadMinima()) {
                String mensaje = "El producto '" + producto.getNombre() + "' tiene una cantidad por debajo del mínimo permitido (" +
                        producto.getCantidad() + " < " + producto.getCantidadMinima() + ")";
                
                if (!alertaExistente) {
                    JOptionPane.showMessageDialog(this, mensaje, "Alerta de Stock", JOptionPane.WARNING_MESSAGE);
                    registrarAlertaEnBaseDeDatos(producto.getNombre(), producto.getCantidad(), "Cantidad menor al mínimo");
                }
            } else if (producto.getCantidad() > producto.getCantidadMaxima()) {
                String mensaje = "El producto '" + producto.getNombre() + "' tiene una cantidad por encima del máximo permitido (" +
                        producto.getCantidad() + " > " + producto.getCantidadMaxima() + ")";
                
                if (!alertaExistente) {
                    JOptionPane.showMessageDialog(this, mensaje, "Alerta de Stock", JOptionPane.WARNING_MESSAGE);
                    registrarAlertaEnBaseDeDatos(producto.getNombre(), producto.getCantidad(), "Cantidad mayor al máximo");
                }
            } else {
                // Eliminar la alerta si la cantidad está dentro del rango permitido
                eliminarAlertaDeBaseDeDatos(producto.getNombre());
            }
        }
    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al cargar los datos: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
}

// Método nuevo para verificar si ya existe una alerta para un producto
private boolean verificarAlertaExistente(String nombreProducto) {
    String sql = "SELECT COUNT(*) FROM alertas WHERE nombre_producto = ?";
    
    try (Connection con = DatabaseConnection.getInstance().createConnection();
         PreparedStatement ps = con.prepareStatement(sql)) {
        ps.setString(1, nombreProducto);
        
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        }
    } catch (SQLException e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this,
            "Error al verificar alertas existentes: " + e.getMessage(),
            "Error",
            JOptionPane.ERROR_MESSAGE);
    }
    
    return false;
    
}

}