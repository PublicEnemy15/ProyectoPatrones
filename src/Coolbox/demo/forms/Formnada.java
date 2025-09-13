package Coolbox.demo.forms;

import Coolbox.demo.sistema.Form;
import Coolbox.demo.utilidades.SystemForm;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;

@SystemForm(name = "Form nada", description = "input form not yet update")
public class Formnada extends Form {

    public Formnada() {
        init();
    }

    private void init() {
        setLayout(new MigLayout("al center center"));
        JLabel text = new JLabel("Input");
        add(text);
    }
}
