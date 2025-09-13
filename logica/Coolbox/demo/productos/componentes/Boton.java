package Coolbox.demo.productos.componentes;

import com.formdev.flatlaf.FlatClientProperties;
import javax.swing.JButton;

public class Boton extends JButton {

    public Boton() {

        putClientProperty(FlatClientProperties.STYLE, ""
                + "arc:15;"
                + "borderWidth:0;"
                + "focusWidth:0;"
                + "innerFocusWidth:0;"
                + "margin:5,20,5,20;"
                + "background:$Panel.background");
    }
}
