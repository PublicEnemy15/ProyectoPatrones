package Coolbox.demo.login;

import Coolbox.demo.sistema.Form;
import Coolbox.demo.sistema.FormManager;
import Coolbox.demo.conexion.DatabaseConnection;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class Login extends Form {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JCheckBox chRememberMe;
    private JButton cmdLogin;

    public Login() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("fill,insets 20", "[center]", "[center]"));
        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        chRememberMe = new JCheckBox("Recuerdame");
        cmdLogin = new JButton("Acceder");

        JPanel panel = new JPanel(new MigLayout("wrap,fillx,insets 35 45 35 45", "fill,250:280"));
        panel.putClientProperty(FlatClientProperties.STYLE, ""
                + "arc:20;"
                + "[light]background:darken(@background,3%);"
                + "[dark]background:lighten(@background,3%)");

        txtPassword.putClientProperty(FlatClientProperties.STYLE, ""
                + "showRevealButton:true");

        cmdLogin.putClientProperty(FlatClientProperties.STYLE, ""
                + "[light]background:darken(@background,10%);"
                + "[dark]background:lighten(@background,10%);"
                + "borderWidth:0;"
                + "focusWidth:0;"
                + "innerFocusWidth:0");

        txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu usuario");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu contraseña");

        ImageIcon icono = new ImageIcon(getClass().getResource("/Coolbox/demo/login/imagenes/coolbox2.png"));
        JLabel lbTitle = new JLabel("", icono, JLabel.CENTER);
        JLabel description = new JLabel("Inicie sesión para acceder a su cuenta", JLabel.CENTER);

        lbTitle.putClientProperty(FlatClientProperties.STYLE, ""
                + "font:bold +10");
        description.putClientProperty(FlatClientProperties.STYLE, ""
                + "foreground:$Label.disabledForeground;");

        panel.add(lbTitle);
        panel.add(description);
        panel.add(new JLabel("Usuario"), "gapy 8");
        panel.add(txtUsername);
        panel.add(new JLabel("Contraseña"), "gapy 8");
        panel.add(txtPassword);
        panel.add(chRememberMe, "grow 0");
        panel.add(cmdLogin, "gapy 10");
        add(panel);

        cmdLogin.addActionListener((e) -> {
            String userName = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());

            if (validateUser(userName, password)) {
                FormManager.login();
                if (!chRememberMe.isSelected()) {
                    txtUsername.setText("");
                    txtPassword.setText("");
                }
            } else {
                JOptionPane.showMessageDialog(this, 
                        "Credenciales incorrectas", 
                        "Error de Inicio de Sesión", 
                        JOptionPane.ERROR_MESSAGE);

                if (!chRememberMe.isSelected()) {
                    txtUsername.setText("");
                    txtPassword.setText("");
                }
            }
        });
    }

private boolean validateUser(String username, String password) {
    // Usuarios de prueba
    String testUser = "admin";
    String testPass = "admin";

    return username.equals(testUser) && password.equals(testPass);
}

}
