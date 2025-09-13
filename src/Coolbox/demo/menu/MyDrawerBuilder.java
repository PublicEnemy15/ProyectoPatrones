package Coolbox.demo.menu;

import Coolbox.demo.Demo;
import FranquitoLibrary.Extras.AvatarIcon;
import FranquitoLibrary.Modal.DrawerC.Data.Item;
import FranquitoLibrary.Modal.DrawerC.DrawerPanel;
import FranquitoLibrary.Modal.DrawerC.Menu.MenuAction;
import FranquitoLibrary.Modal.DrawerC.Menu.MenuEvent;
import FranquitoLibrary.Modal.DrawerC.Menu.MenuOption;
import FranquitoLibrary.Modal.DrawerC.Menu.MenuStyle;
import FranquitoLibrary.Modal.DrawerC.Render.DrawerStraightDotLineStyle;
import FranquitoLibrary.Modal.DrawerC.Simple.Footer.LightDarkButtonFooter;
import FranquitoLibrary.Modal.DrawerC.Simple.Footer.SimpleFooterData;
import FranquitoLibrary.Modal.DrawerC.Simple.Header.SimpleHeaderData;
import FranquitoLibrary.Modal.DrawerC.Simple.SimpleDrawerBuilder;
import com.formdev.flatlaf.FlatClientProperties;
import Coolbox.demo.forms.*;
import Coolbox.demo.sistema.AllForms;
import Coolbox.demo.sistema.Form;
import Coolbox.demo.sistema.FormManager;

import FranquitoLibrary.Modal.DrawerC.Data.MenuItem;
import FranquitoLibrary.Modal.Opcion.Option;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public class MyDrawerBuilder extends SimpleDrawerBuilder {

    // PRINCIPIO SRP (Single Responsibility):
    // Esta clase tiene una única razón de cambio: definir la configuración y construcción del Drawer.
    // Si queremos cambiar el estilo del Drawer, cambiamos esta clase. Nada más.
    private final int SHADOW_SIZE = 12;

    public MyDrawerBuilder() {
        super(createSimpleMenuOption());

        // PRINCIPIO OCP (Open/Closed):
        // Estamos extendiendo la funcionalidad del constructor de SimpleDrawerBuilder
        // agregando un listener para cambio de modo claro/oscuro
        // sin modificar la clase base.
        LightDarkButtonFooter lightDarkButtonFooter = (LightDarkButtonFooter) footer;
        lightDarkButtonFooter.addModeChangeListener(isDarkMode -> {
            // evento para intercalar de modos
        });
    }

    @Override
    public SimpleHeaderData getSimpleHeaderData() {
        // SRP: Este método se ocupa sólo de construir el header del Drawer.
        AvatarIcon icon = new AvatarIcon(getClass().getResource("/Coolbox/demo/login/imagenes/LogoCB1.png"), 50, 50, 3.5f);
        icon.setType(AvatarIcon.Type.MASK_SQUIRCLE);
        icon.setBorder(2, 2);

        changeAvatarIconBorderColor(icon);

        UIManager.addPropertyChangeListener(evt -> {
            if (evt.getPropertyName().equals("lookAndFeel")) {
                changeAvatarIconBorderColor(icon);
            }
        });

        return new SimpleHeaderData()
                .setIcon(icon)
                .setTitle("COOLBOX")
                .setDescription("Administrador");
    }

    private void changeAvatarIconBorderColor(AvatarIcon icon) {
        // SRP: Cambia el color del borde del ícono según el tema actual.
        icon.setBorderColor(new AvatarIcon.BorderColor(UIManager.getColor("Component.accentColor"), 0.7f));
    }

    @Override
    public SimpleFooterData getSimpleFooterData() {
        // SRP: Define sólo el contenido del footer.
        return new SimpleFooterData()
                .setTitle("Proyecto Coolbox")
                .setDescription("Version " + Demo.DEMO_VERSION);
    }

    public static MenuOption createSimpleMenuOption() {
        // SRP: Este método sólo define la estructura y comportamiento del menú lateral.
        // OCP: Personalizamos el menú agregando eventos sin cambiar la implementación de MenuOption.
        MenuOption simpleMenuOption = new MenuOption();
        MenuItem items[] = new MenuItem[]{
            new Item.Label("MAIN"),
            new Item("Dashboard", "dashboard.svg", FormDashboard.class),
            new Item.Label("GESTION INVENTARIO"),
            new Item("Administrar", "forms.svg")
                    .subMenu("Agregar, editar, o eliminar items", FormTabla.class)
                    .subMenu("Catalago de Productos", FormResponsiveLayout.class),
            new Item("Reportes", "components.svg")
                    .subMenu("Notificar Item", FormNotificar.class)
                    .subMenu("Generar reportes", FormReportes.class),
            new Item.Label("OTHER"),
            new Item("Opciones", "setting.svg", FormSetting.class),
            new Item("Acerca de", "about.svg"),
            new Item("Cerrar sesion", "logout.svg")
        };

        simpleMenuOption.setMenuStyle(new MenuStyle() {
            @Override
            public void styleMenu(JComponent component) {
                component.putClientProperty(FlatClientProperties.STYLE, getDrawerBackgroundStyle());
            }
        });
        simpleMenuOption.getMenuStyle().setDrawerLineStyleRenderer(new DrawerStraightDotLineStyle());
        simpleMenuOption.setMenuItemAutoSelectionMode(MenuOption.MenuItemAutoSelectionMode.SELECT_SUB_MENU_LEVEL);
        simpleMenuOption.addMenuEvent(new MenuEvent() {
            @Override
            public void selected(MenuAction action, int[] index) {
                System.out.println("Menu selecionado " + Arrays.toString(index));
                Class<?> itemClass = action.getItem().getItemClass();
                int i = index[0];
                if (i == 4) {
                    action.consume();
                    FormManager.showAbout();
                    return;
                } else if (i == 5) {
                    action.consume();
                    FormManager.logout();
                    return;
                }
                if (itemClass == null || !Form.class.isAssignableFrom(itemClass)) {
                    action.consume();
                    return;
                }
                Class<? extends Form> formClass = (Class<? extends Form>) itemClass;
                FormManager.showForm(AllForms.getForm(formClass));
            }
        });
        simpleMenuOption.setMenus(items)
                .setBaseIconPath("Coolbox/demo/menu/iconos")
                .setIconScale(0.45f);
        return simpleMenuOption;
    }

    @Override
    public int getDrawerWidth() {
        return 270 + SHADOW_SIZE;
    }

    @Override
    public int getDrawerCompactWidth() {
        return 80 + SHADOW_SIZE;
    }

    @Override
    public int getOpenDrawerAt() {
        return 1000;
    }

    @Override
    public Option getOption() {
        Option option = super.getOption();
        option.setOpacity(0.3f);
        option.getBorderOption()
                .setShadowSize(new Insets(0, 0, 0, SHADOW_SIZE));
        return option;
    }

    @Override
    public boolean openDrawerAtScale() {
        return false;
    }

    @Override
    public void build(DrawerPanel drawerPanel) {
        // SRP: Este método sólo se encarga de aplicar el estilo al DrawerPanel.
        drawerPanel.putClientProperty(FlatClientProperties.STYLE, getDrawerBackgroundStyle());
    }

    private static String getDrawerBackgroundStyle() {
        return "" +
                "[light]background:tint($Panel.background,20%);" +
                "[dark]background:tint($Panel.background,5%);";
    }
}
