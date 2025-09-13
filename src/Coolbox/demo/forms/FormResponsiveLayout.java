package Coolbox.demo.forms;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import Coolbox.demo.componentes.Card;
import Coolbox.demo.layout.ResponsiveLayout;
import Coolbox.demo.productos.logica.ModeloDeProducto;
import Coolbox.demo.productos.logica.MostradorDeProductos;
import Coolbox.demo.sistema.Form;
import Coolbox.demo.utilidades.SystemForm;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.util.List;
import java.util.function.Consumer;
import java.sql.SQLException;

@SystemForm(name = "CATALOGO DE PRODUCTOS", description = "Visualización de productos.", tags = {"card"})
public class FormResponsiveLayout extends Form {

    public FormResponsiveLayout() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("wrap,fill", "[fill]", "[grow 0][fill]"));
        add(createInfo());
        add(createExample());
    }

    @Override
    public void formInit() {
        // Limpiar panel
        panelCard.removeAll();
        
        // Obtener productos de la base de datos
        MostradorDeProductos mostradorDeProductos = new MostradorDeProductos();
        List<ModeloDeProducto> productos;
        try {
            productos = mostradorDeProductos.getAll();
        } catch (SQLException e) {
            e.printStackTrace();
            return; // Manejar la excepción adecuadamente
        }
        
        // Agregar productos al panel de tarjetas
        for (ModeloDeProducto producto : productos) {
            panelCard.add(new Card(producto, createEventCard()));
        }
        
        panelCard.repaint();
        panelCard.revalidate();
    }

    private Consumer<ModeloDeProducto> createEventCard() {
        return p -> {
            JOptionPane.showMessageDialog(this, "Producto: " + p.getNombre() +"\n" + "\nDescripción: " + p.getDescripcion() + "\n" + "\nCantidad: " + p.getCantidad());
        };
    }

    private JPanel createInfo() {
        JPanel panel = new JPanel(new MigLayout("fillx,wrap", "[fill]"));
        JLabel title = new JLabel("CATALOGO DE PRODUCTOS");
        JTextArea text = new JTextArea();
        text.setText("Visualización de productos.");
        text.setEditable(false);
        text.setBorder(BorderFactory.createEmptyBorder());
        title.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +3");

        panel.add(title);
        panel.add(text);
        return panel;
    }

    private Component createExample() {
        // Configurar ResponsiveLayout con las especificaciones solicitadas
        responsiveLayout = new ResponsiveLayout(ResponsiveLayout.JustifyContent.FIT_CONTENT, 
                                                new Dimension(300, -1), 10, 10);
        panelCard = new JPanel(responsiveLayout);
        panelCard.putClientProperty(FlatClientProperties.STYLE, "" +
                "border:10,10,10,10;");
        JScrollPane scrollPane = new JScrollPane(panelCard);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(10);
        scrollPane.getVerticalScrollBar().setUnitIncrement(10);
        scrollPane.getHorizontalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
                "trackArc:$ScrollBar.thumbArc;" +
                "thumbInsets:0,0,0,0;" +
                "width:5;");
        scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
                "trackArc:$ScrollBar.thumbArc;" +
                "thumbInsets:0,0,0,0;" +
                "width:5;");
        scrollPane.setBorder(new TitledBorder("Catálogo de Productos"));
        
        return scrollPane;
    }

    private JPanel panelCard;
    private ResponsiveLayout responsiveLayout;
}

