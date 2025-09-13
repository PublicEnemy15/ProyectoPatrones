package Coolbox.demo.componentes;

import Coolbox.demo.productos.logica.ModeloDeProducto;
import Coolbox.demo.productos.logica.PerfilDeProducto;
import FranquitoLibrary.Extras.AvatarIcon;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.util.function.Consumer;

public class Card extends JPanel {

    private final ModeloDeProducto producto; 
    private final Consumer<ModeloDeProducto> event;

    public Card(ModeloDeProducto producto, Consumer<ModeloDeProducto> event) {
        this.producto = producto;
        this.event = event;
        init();
    }

    private void init() {
        putClientProperty(FlatClientProperties.STYLE, "" +
                "arc:30;" +
                "[light]background:darken($Panel.background,3%);" +
                "[dark]background:lighten($Panel.background,3%);");

        setLayout(new MigLayout("", "", "fill"));
        // crear panel header
        panelHeader = createHeader();

        // crear panel body
        panelBody = createBody();

        add(panelHeader);
        add(panelBody);
    }

private JPanel createHeader() {
    JPanel header = new JPanel(new MigLayout("fill,insets 0", "[fill]", "[top]"));
    header.putClientProperty(FlatClientProperties.STYLE, "" +
            "background:null");

    Icon icon;
    PerfilDeProducto perfil = producto.getPerfil();
    if (perfil == null || perfil.getIcon() == null) {
        System.err.println("Error: Perfil o icono de perfil no encontrado para: " + producto.getNombre());
        icon = new ImageIcon("Aplicacion/Iconos/Png/logo.png"); 
    } else {
        icon = perfil.getIcon();
    }

    JLabel label = new JLabel(new AvatarIcon(icon, 130, 130, 20));
    header.add(label);
    return header;
}

    private JPanel createBody() {
        JPanel body = new JPanel(new MigLayout("wrap", "[150]", "[][]push[]"));
        body.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null");
        JLabel title = new JLabel(producto.getNombre());
        title.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +1;");


        JButton button = new JButton("Ver");
        button.addActionListener(e -> event.accept(producto));
        button.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc:999;" +
                "margin:3,25,3,25;" +
                "borderWidth:1;" +
                "focusWidth:0;" +
                "innerFocusWidth:0;" +
                "background:null;");
        body.add(title);
        body.add(button);
        return body;
    }

    private JPanel panelHeader;
    private JPanel panelBody;
}