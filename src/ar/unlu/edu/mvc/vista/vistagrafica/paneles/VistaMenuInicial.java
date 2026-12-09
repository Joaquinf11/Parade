package ar.unlu.edu.mvc.vista.vistagrafica.paneles;

import ar.unlu.edu.mvc.controlador.Controlador;

import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class VistaMenuInicial implements Pantalla {
    private JPanel panelPrincipal;
    private JLabel lTitulo;
    private JPanel panelCentro;
    private JButton salirButton;
    private JButton empezarButton;
    private JButton agregarJugButton;
    private JButton cargarPartidaButton;

    private final VistaGrafica vistaGrafica;
    private final Controlador controlador;

    public VistaMenuInicial(Controlador controlador, VistaGrafica vistaGrafica){
        this.controlador = controlador;
        this.vistaGrafica=vistaGrafica;
        lTitulo.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));
        salirButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                 vistaGrafica.removeJugador();
                 vistaGrafica.dispose();
            }
        });
        agregarJugButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vistaGrafica.mostrarIngresarJugador();
            }
        });
        empezarButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                    controlador.empezarPartida();
                }
        });

        cargarPartidaButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                vistaGrafica.mostrarCargarPartida();
            }
        });
    }

    @Override
    public JPanel getPanel(){
        return this.panelPrincipal;
    }



    public void setAgregarJugador(boolean b) {
        agregarJugButton.setEnabled(b);
    }
}
