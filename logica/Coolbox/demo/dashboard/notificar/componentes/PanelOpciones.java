package Coolbox.demo.dashboard.notificar.componentes;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;

public class PanelOpciones extends JToggleButton {
    private final Opciones data;
    private final JRadioButton radioButton;

    public PanelOpciones(Opciones data) {
        this.data = data;
        this.radioButton = new JRadioButton();
        init();
    }

    public Opciones getData() {
        return data;
    }

    public boolean isSelected() {
        return radioButton.isSelected();
    }

    private void init() {
        setLayout(new MigLayout("fillx,wrap 3", "[grow 0][fill][grow 0]", "[top]"));
        putClientProperty(FlatClientProperties.STYLE, "" +
                "background:null;" +
                "selectedBackground:null;" +
                "pressedBackground:null;" +
                "borderWidth:1;");
                
        radioButton.setModel(getModel());
        add(radioButton);

        // Crear el panel de texto
        JPanel panel = new JPanel(new MigLayout("insets 0,nogrid"));

        JLabel lbName = new JLabel(data.getNombre());
        lbName.putClientProperty(FlatClientProperties.STYLE, "font:bold;");
        panel.add(lbName);

        JLabel lbAlmacen = new JLabel(data.getAlmacen());
        lbAlmacen.putClientProperty(FlatClientProperties.STYLE, "" +
                "background:$TextField.background;" +
                "border:3,5,3,5,$Component.borderColor,1,15;");
        lbAlmacen.setIcon(new FlatSVGIcon("Coolbox/demo/notificar/iconos/globe.svg", 0.9f));
        panel.add(lbAlmacen, "wrap");

        panel.add(new JLabel(data.getDescripcion()), "wrap");

        // Crear ícono basado en `data.getSize()`
        if (data.getTamano() == null) {
            // Tamaño ilimitado: ícono de infinito
            JLabel lbLimit = new JLabel("Advertencia");
            lbLimit.setIcon(new FlatSVGIcon("Coolbox/demo/notificar/iconos/infinity.svg", 0.9f));
            lbLimit.putClientProperty(FlatClientProperties.STYLE, "foreground:#ffb400;");
            panel.add(lbLimit);
        } else if ("BajoStock".equals(data.getTamano())) {
            // Caso de bajo stock: ícono personalizado
            JLabel lbOutStock = new JLabel("Nivel critico de stock");
            lbOutStock.setIcon(new FlatSVGIcon("Coolbox/demo/notificar/iconos/outstock.svg", 0.9f));
            lbOutStock.putClientProperty(FlatClientProperties.STYLE, "foreground:#8B0C1A;");
            panel.add(lbOutStock);
        } else if ("Danado".equals(data.getTamano())) {
            // Caso de bajo stock: ícono personalizado
            JLabel lbOutStock = new JLabel("Producto dañado");
            lbOutStock.setIcon(new FlatSVGIcon("Coolbox/demo/notificar/iconos/danado.svg", 0.9f));
            lbOutStock.putClientProperty(FlatClientProperties.STYLE, "foreground:#5856D6;");
            panel.add(lbOutStock);
        }else {
            // Otros casos: mostrar el tamaño como texto
            panel.add(new JLabel(data.getTamano()));
        }

        // Descripción del tamaño
        JLabel lbSizeDescription = new JLabel(data.getTamanoDescripcion());
        lbSizeDescription.putClientProperty(FlatClientProperties.STYLE, "foreground:$Label.disabledForeground;");
        panel.add(lbSizeDescription);

        // Añadir el panel al botón
        add(panel);
    }
}
