package Coolbox.demo.componentes;

import FranquitoLibrary.Modal.Componentes.Modal;
import FranquitoLibrary.Modal.Listener.ModalCallback;
import FranquitoLibrary.Modal.Listener.ModalController;
import net.miginfocom.swing.MigLayout;


import java.awt.*;

public class EmptyModalBorder extends Modal {

    public static final int OPENED = 20;
    private final ModalCallback modalCallback;

    public EmptyModalBorder(Component component) {
        this(component, null);
    }

    public EmptyModalBorder(Component component, ModalCallback modalCallback) {
        this.modalCallback = modalCallback;
        setLayout(new MigLayout("fill,insets 8 0 8 0", "[fill]", "[fill]"));
        add(component);
    }

    @Override
    protected void modalOpened() {
        if (modalCallback != null) {
            modalCallback.action(createController(), OPENED);
        }
    }

    private ModalController createController() {
        return new ModalController(this) {
            @Override
            public void close() {
                getController().getModalContainer().closeModal();
            }
        };
    }
}
