package ar.unlu.edu.mvc.vista.vistagrafica.paneles;

import ar.unlu.edu.mvc.controlador.Controlador;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VistaGuardarPartida implements Pantalla {
    private JPanel panelPrincipal;
    private JButton aceptarButton;
    private JTextField ingresarNombrePartida;
    private JLabel labelNombrePartida;
    private JButton volverButton;

    public VistaGuardarPartida(Controlador controlador,VistaGrafica vistaGrafica) {
        aceptarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlador.guardarPartida(ingresarNombrePartida.getText());
            }
        });
        volverButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vistaGrafica.mostrarUltimoPanel();
            }
        });
    }

    @Override
    public JPanel getPanel() {
        return this.panelPrincipal;
    }


}
