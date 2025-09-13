package Coolbox.demo.productos.componentes;

import Coolbox.demo.productos.logica.ModeloDeProducto;
import FranquitoLibrary.Extras.SuperEllipse2D;
import com.formdev.flatlaf.FlatClientProperties;
import java.awt.Font;
import java.awt.Rectangle;
import java.awt.Shape;
import javaswingdev.picturebox.DefaultPictureBoxRender;


public class PerfilCasilla extends javax.swing.JPanel {

    public PerfilCasilla(ModeloDeProducto data, Font fuente) {
        initComponents();
        lblNombre.setFont(fuente);
        lblAlmacen.setFont(fuente);
        lblNombre.setText(data.getNombre());
        lblAlmacen.setText(data.getAlmacen());
        lblAlmacen.putClientProperty(FlatClientProperties.STYLE, ""
                + "foreground:$Label.disabledForeground");
        if (data.getPerfil().getIcon() != null) {
            pic.setImage(data.getPerfil().getIcon());
        }

        pic.setPictureBoxRender(new DefaultPictureBoxRender() {
            @Override
            public Shape render(Rectangle rec) {
                return new SuperEllipse2D(rec.x, rec.y, rec.width, rec.height, 3f).getShape();
            }
        });
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pic = new javaswingdev.picturebox.PictureBox();
        lblNombre = new javax.swing.JLabel();
        lblAlmacen = new javax.swing.JLabel();

        lblNombre.setText("Name");

        lblAlmacen.setText("Location");

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(pic, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblNombre)
                    .addComponent(lblAlmacen))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblNombre)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(lblAlmacen)
                        .addGap(4, 4, 4))
                    .addComponent(pic, javax.swing.GroupLayout.PREFERRED_SIZE, 55, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JLabel lblAlmacen;
    private javax.swing.JLabel lblNombre;
    private javaswingdev.picturebox.PictureBox pic;
    // End of variables declaration//GEN-END:variables
}
