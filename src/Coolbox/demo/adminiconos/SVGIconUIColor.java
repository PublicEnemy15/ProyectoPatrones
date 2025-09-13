package Coolbox.demo.adminiconos;

import com.formdev.flatlaf.extras.FlatSVGIcon;
import com.formdev.flatlaf.util.ColorFunctions;

import javax.swing.*;
import java.awt.*;

/*
 * PRINCIPIO SRP (Single Responsibility Principle):

La clase SVGIconUIColor sigue el Principio de Responsabilidad Única (SRP) al enfocarse solo en crear iconos SVG adaptados a los colores del tema de la interfaz.

Al instanciarla, se le pasa el recurso SVG, escala, clave de color del tema y opcionalmente transparencia. 

Su constructor configura un filtro que reemplaza los colores originales por los del UIManager, aplicando la transparencia si se indica.

La clase mantiene cada parte bien separada: los getters/setters solo gestionan propiedades, mientras la lógica de cambio de color está centralizada en el filtro. 

Esto hace que el código sea limpio, mantenible y fácil de modificar solo si se cambia la forma de aplicar los colores del tema.


- El flujo es:

*1. El constructor recibe el nombre del recurso, la escala, la clave de color y alpha.

*2. Define un filtro de color con setColorFilter() que toma el color actual  y lo reemplaza por el color del tema (UIManager.getColor(colorKey)), aplicándole transparencia si es necesario.

*3. Los getters y setters solo exponen o actualizan colorKey y alpha, sin mezclar otras responsabilidades.

Así la clase cumple el principio SRP: su única razón para cambiar sería modificar la lógica de cómo se aplica el color de UI al SVGIcon.
 */

public class SVGIconUIColor extends FlatSVGIcon {

    private String colorKey;
    private float alpha;

    public SVGIconUIColor(String name, float scale, String colorKey) {
        this(name, scale, colorKey, 1f);
    }

    public SVGIconUIColor(String name, float scale, String colorKey, float alpha) {
        super(name, scale);
        this.colorKey = colorKey;
        this.alpha = alpha;

        setColorFilter(new ColorFilter(color -> {
            Color uiColor = UIManager.getColor(getColorKey());
            if (uiColor != null) {
                return getAlpha() == 1 ? uiColor : ColorFunctions.fade(uiColor, getAlpha());
            }
            return color;
        }));
    }

    public String getColorKey() {
        return colorKey;
    }

    public void setColorKey(String colorKey) {
        this.colorKey = colorKey;
    }

    public float getAlpha() {
        return alpha;
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }
}
