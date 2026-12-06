package ar.unlu.edu.mvc.vista.vistagrafica.paneles;

import ar.unlu.edu.mvc.controlador.Controlador;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VistaCargarPartida implements Pantalla {
    private JPanel panelPrincipal;
    private JButton aceptarButton;
    private JTextField ingresarNombrePartida;
    private JLabel labelNombrePartida;
    private JButton volverButton;

    public VistaCargarPartida(Controlador controlador,VistaGrafica vistaGrafica) {
        aceptarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlador.cargarPartida(ingresarNombrePartida.getText());
            }
        });
        volverButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vistaGrafica.mostrarMenuInicial();
            }
        });
    }

    @Override
    public JPanel getPanel() {
        return this.panelPrincipal;
    }


}
