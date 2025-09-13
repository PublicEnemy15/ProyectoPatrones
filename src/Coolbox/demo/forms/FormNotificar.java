/*
 Patrón Liskov Substitution Principle (LSP)

La clase FormNotificar aplica el Principio de Sustitución de Liskov (LSP) correctamente al heredar de Form y sobrescribir métodos como formInit(), formOpen() y formRefresh() sin alterar el comportamiento esperado de la clase base.

Su flujo es claro y estructurado: al inicializar, configura la interfaz para registrar reportes de mermas, con campos para ID de producto, cantidad, fecha y tipo de problema. 

Incluye búsqueda de productos en tiempo real con eventos de teclado, validación automática de existencia y actualización dinámica del nombre del producto.

El cumplimiento del LSP se evidencia en que FormNotificar puede usarse donde se espere un Form, manteniendo el contrato original mientras extiende la funcionalidad. 

formInit() prepara componentes específicos, formOpen() limpia los campos para nuevos registros y formRefresh() actualiza datos cuando se requiere, permitiendo polimorfismo sin romper la arquitectura.

Además, el procesamiento de datos es robusto: valida stock, registra el reporte y actualiza inventario en una transacción atómica para evitar inconsistencias. 

La integración con otros formularios, como FormReportes, se maneja mediante referencias débiles que permiten actualizaciones automáticas sin acoplar fuertemente las clases.

En conjunto, esta implementación demuestra cómo el LSP permite extender y especializar formularios manteniendo la compatibilidad, garantizando consistencia y facilitando el mantenimiento y la evolución del sistema.
*/

package Coolbox.demo.forms;

import Coolbox.demo.conexion.DatabaseConnection;
import Coolbox.demo.dashboard.notificar.componentes.Opciones;
import Coolbox.demo.dashboard.notificar.componentes.PanelOpciones;
import Coolbox.demo.productos.logica.ModeloDeProducto;
import Coolbox.demo.productos.logica.MostradorDeProductos;
import Coolbox.demo.sistema.Form;
import FranquitoLibrary.Modal.Componentes.ModalBorderAction;
import FranquitoLibrary.Modal.Componentes.SimpleModalBorder;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.Date;
import java.util.ArrayList;
import java.util.List;
import raven.datetime.component.date.DatePicker;

public class FormNotificar extends Form {

    private JTextField txtID;
    private JTextField txtNombre;
    private JTextField txtAmount;
    private JFormattedTextField dateEditor;
    private ButtonGroup problemTypeGroup;
    private List<PanelOpciones> opcionesList;
    private MostradorDeProductos mostradorDeProductos;
    private FormTabla formTabla;
    private FormReportes formReportes;
    
public FormNotificar() {
    super();
    mostradorDeProductos = new MostradorDeProductos();
    opcionesList = new ArrayList<>();
}

// Añade este método para establecer la referencia
public void setFormReportes(FormReportes formReportes) {
    this.formReportes = formReportes;
}

    @Override
    public void formInit() {
        super.formInit();
        init();
    }

    private void init() {
        // Limpiar cualquier componente existente
        removeAll();
        
        setLayout(new BorderLayout());
        JPanel contentPanel = new JPanel(new MigLayout("wrap,fillx,insets n 35 n 35", "[fill]"));

        contentPanel.add(createBoldText("ID del Producto"), "cell 0 0");
        contentPanel.add(createBoldText("Nombre del Producto"), "cell 2 0");

        txtID = new JTextField();
        txtID.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "ID del producto");
        contentPanel.add(txtID, "cell 0 1,width 200");
        contentPanel.add(new JLabel("/"), "cell 1 1");

        txtID.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                buscarProductoPorID();
            }
        });

        txtNombre = new JTextField();
        txtNombre.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Nombre del producto");
        txtNombre.setEditable(false);
        contentPanel.add(txtNombre, "cell 2 1,width 200");

        JLabel lbDataDescripcion = new JLabel("Se le mostrará el nombre del item para confirmar si es correcto");
        lbDataDescripcion.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground;");
        contentPanel.add(lbDataDescripcion, "cell 2 2");

        contentPanel.add(createBoldText("Cantidad"),"cell 0 4");
        contentPanel.add(createBoldText("Fecha"),"cell 2 4");

        txtAmount = new JTextField();
        dateEditor = new JFormattedTextField();
        DatePicker datePicker = new DatePicker();
        datePicker.setEditor(dateEditor);
        
        txtAmount.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingrese cantidad de items");
        contentPanel.add(txtAmount,"width 200,cell 0 5");
        contentPanel.add(dateEditor,"width 200,cell 2 5, gapy n 10");

        contentPanel.add(createBoldText("Problemas más recurrentes"));

        problemTypeGroup = new ButtonGroup();
        List<Opciones> list = getListPlanType();
        for (int i = 0; i < list.size(); i++) {
            Opciones planType = list.get(i);
            PanelOpciones buttonPlanType = new PanelOpciones(planType);
            opcionesList.add(buttonPlanType);
            problemTypeGroup.add(buttonPlanType);
            contentPanel.add(buttonPlanType, (i == list.size() - 1) ? "span 3,gapy 5 10" : "span 3, gapy 5");
        }

        JButton cmdNext = new JButton("Notificar", new FlatSVGIcon("Coolbox/demo/notificar/iconos/next.svg", 0.9f)) {
            @Override
            public boolean isDefaultButton() {
                return true;
            }
        };

        cmdNext.putClientProperty(FlatClientProperties.STYLE, "foreground:#F0F0F0;");
        cmdNext.setHorizontalTextPosition(SwingConstants.LEADING);



cmdNext.addActionListener(actionEvent -> {
    if (guardarReporte()) {
        ModalBorderAction modalAction = ModalBorderAction.getModalBorderAction(this);
        if (modalAction != null) {
            modalAction.doAction(SimpleModalBorder.OK_OPTION);
        } else {
            // Alternative action if modal is not found
            System.out.println("Modal border action not found");
        }
    }
});

        contentPanel.add(cmdNext, "span 3,split 2, grow 0, al trailing");

        JPanel centeringPanel = new JPanel(new GridBagLayout());
        centeringPanel.add(contentPanel);

        add(centeringPanel, BorderLayout.CENTER);
        
        // Asegurar que el panel se actualice
        revalidate();
        repaint();
    }

    @Override
    public void formOpen() {
        super.formOpen();
        // Limpiar los campos cuando se abre el formulario
        if (txtID != null) txtID.setText("");
        if (txtNombre != null) txtNombre.setText("");
        if (txtAmount != null) txtAmount.setText("");
        if (dateEditor != null) dateEditor.setText("");
        if (problemTypeGroup != null) problemTypeGroup.clearSelection();
    }

    @Override
    public void formRefresh() {
        super.formRefresh();
        // Actualizar cualquier dato que necesite ser refrescado
        if (txtID != null && !txtID.getText().isEmpty()) {
            buscarProductoPorID();
        }
    }

    private void buscarProductoPorID() {
        try {
            String id = txtID.getText();
            ModeloDeProducto producto = mostradorDeProductos.buscarPorID(id);
            if (producto != null) {
                txtNombre.setText(producto.getNombre());
            } else {
                txtNombre.setText("Producto no encontrado");
            }
        } catch (NumberFormatException e) {
            txtNombre.setText("");
        } catch (Exception e) {
            e.printStackTrace();
            txtNombre.setText("Error al buscar el producto");
        }
    }

    private boolean guardarReporte() {
    Connection con = null;
    try {
        String productoId = txtID.getText();
        int cantidad = Integer.parseInt(txtAmount.getText());
        
        // Validar que la cantidad sea positiva
        if (cantidad <= 0) {
            JOptionPane.showMessageDialog(this, "La cantidad debe ser mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        
        // Convertir la fecha
        String fechaStr = dateEditor.getText();
        java.util.Date utilDate = new java.text.SimpleDateFormat("dd/MM/yyyy").parse(fechaStr);
        java.sql.Date fechaReporte = new java.sql.Date(utilDate.getTime());
        
        String tipoProblema = getSelectedProblemType();
        
        if (tipoProblema == null) {
            JOptionPane.showMessageDialog(this, "Por favor, seleccione un tipo de problema.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        con = DatabaseConnection.getInstance().createConnection();
        // Desactivar el auto-commit para manejar la transacción
        con.setAutoCommit(false);

        // Primero verificamos si hay suficiente stock
        String checkStockSQL = "SELECT cantidad FROM productos WHERE producto_id = ?";
        try (PreparedStatement checkStmt = con.prepareStatement(checkStockSQL)) {
            checkStmt.setString(1, productoId);
            var rs = checkStmt.executeQuery();
            
            if (rs.next()) {
                int stockActual = rs.getInt("cantidad");
                if (stockActual < cantidad) {
                    JOptionPane.showMessageDialog(this, 
                        "No hay suficiente stock. Stock actual: " + stockActual, 
                        "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                    "El producto no existe.", 
                    "Error", JOptionPane.ERROR_MESSAGE);
                return false;
            }
        }

        // Insertar el reporte
        String insertReporteSQL = "INSERT INTO reportes (producto_id, cantidad, fecha_reporte, tipo_problema, descripcion) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = con.prepareStatement(insertReporteSQL)) {
            pstmt.setString(1, productoId);
            pstmt.setInt(2, cantidad);
            pstmt.setDate(3, fechaReporte);
            pstmt.setString(4, tipoProblema);
            pstmt.setString(5, "Merma registrada - " + tipoProblema);
            pstmt.executeUpdate();
        }

        // Actualizar el stock en la tabla productos
        String updateStockSQL = "UPDATE productos SET cantidad = cantidad - ? WHERE producto_id = ?";
        try (PreparedStatement updateStmt = con.prepareStatement(updateStockSQL)) {
            updateStmt.setInt(1, cantidad);
            updateStmt.setString(2, productoId);
            updateStmt.executeUpdate();
        }

        // Si todo salió bien, confirmar la transacción
        con.commit();
        
SwingUtilities.invokeLater(() -> {
    if (formReportes != null) {
        formReportes.datos(); // Método para recargar los datos
    }
});

        JOptionPane.showMessageDialog(this, 
            "Reporte guardado y stock actualizado exitosamente.", 
            "Éxito", 
            JOptionPane.INFORMATION_MESSAGE);
        return true;

    } catch (NumberFormatException e) {
        JOptionPane.showMessageDialog(this, 
            "Por favor, ingrese valores numéricos válidos para ID del producto o cantidad.", 
            "Error", JOptionPane.ERROR_MESSAGE);
        return false;
    } catch (java.text.ParseException e) {
        JOptionPane.showMessageDialog(this, 
            "Formato de fecha inválido. Use el formato dd/MM/yyyy.", 
            "Error", JOptionPane.ERROR_MESSAGE);
        return false;
    } catch (Exception e) {
        e.printStackTrace();
        if (con != null) {
            try {
                con.rollback();
            } catch (Exception rollbackEx) {
                rollbackEx.printStackTrace();
            }
        }
        JOptionPane.showMessageDialog(this, 
            "Error al procesar la operación: " + e.getMessage(), 
            "Error", JOptionPane.ERROR_MESSAGE);
        return false;
    } finally {
        if (con != null) {
            try {
                con.setAutoCommit(true);
                con.close();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

    private String getSelectedProblemType() {
        for (PanelOpciones panel : opcionesList) {
            if (panel.isSelected()) {
                return panel.getData().getNombre();
            }
        }
        return null;
    }

    private List<Opciones> getListPlanType() {
        List<Opciones> list = new ArrayList<>();
        list.add(new Opciones("Producto Dañado", "Almacén Central - Lima", 
            "Notificación para reponer o descartar productos dañados", 
            "Danado", "Productos afectados por daños físicos o defectos de fábrica"));
        list.add(new Opciones("Error de Recepción", "Almacén Central - Lima", 
            "Alerta de discrepancia en recepción de productos", 
            null, "Revisar si faltan productos o hubo exceso no registrado"));
        list.add(new Opciones("Producto Bajo de Stock", "Almacén Central - Lima", 
            "Alerta para inventario insuficiente o inconsistente", 
            "BajoStock", "Menos de 5 productos disponibles"));
        return list;
    }

    private JLabel createBoldText(String text) {
        JLabel label = new JLabel(text);
        label.putClientProperty(FlatClientProperties.STYLE, "font:bold;");
        return label;
    }

    

    private static class CustomComboRenderer extends DefaultListCellRenderer {
        private final JComboBox combo;
        private final JPanel panel;

        public CustomComboRenderer(JComboBox combo) {
            this.combo = combo;
            panel = new JPanel(new MigLayout("insets 0 1 0 1,fill", "[grow 0][grow 0][fill]", "[fill]"));
            JLabel lbRegion = new JLabel("Almacén");
            lbRegion.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground;");
            panel.add(lbRegion);
            panel.add(new JSeparator(JSeparator.VERTICAL));
        }

        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
            Component component = super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            if (index == -1) {
                component.setBackground(combo.getBackground());
                if (panel.getComponentCount() > 2) {
                    panel.remove(2);
                }
                panel.add(component);
                return panel;
            }
            return component;
        }
    }
}
