package ar.unlu.edu.mvc.vista.vistagrafica.paneles;

import ar.unlu.edu.mvc.controlador.Controlador;
import ar.unlu.edu.mvc.vista.vistagrafica.botones.CartaButton;
import ar.unlu.edu.mvc.vista.vistagrafica.botones.LabelVertical;
import ar.unlu.edu.mvc.vista.vistagrafica.botones.TipoCarta;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class VistaJuego {
    private static final Color COLOR_AMARILLO = new Color(201, 217, 5);
    private static final Color COLOR_VIOLETA = new Color(199, 86, 195);
    private final Controlador controlador;
    private final VistaGrafica vista;

    protected JPanel panelVentanaJuego;
    private JPanel panelJugador1;
    private JPanel panelJugador2;
    private JPanel panelJugador3;
    private JPanel panelJugador4;
    private JPanel panelCarnaval;
    private JPanel panelCartasMano1;
    private JPanel panelArea1;
    private JPanel panelArea2;
    private JPanel panelArea3;
    private JPanel panelArea4;
    private JPanel panelCentro;

    private JPanel panelBotones;
    private JButton tirarCartaButton;
    private JButton analizarCartasButton;
    private JButton finalizarTurnoButton;
    private JPanel panelAmarillo4;
    private JPanel panelVerde4;
    private JPanel panelAzul4;
    private JPanel panelRojo4;
    private JPanel panelVioleta4;
    private JPanel panelNegro4;
    private JPanel panelAmarillo2;
    private JPanel panelVerde2;
    private JPanel panelAzul2;
    private JPanel panelRojo2;
    private JPanel panelVioleta2;
    private JPanel panelNegro2;
    private JPanel panelNombre2;
    private JLabel nombre2Label;
    private JPanel panelCartasNombre3;
    private JPanel panelNombre3;
    private LabelVertical nombre3Label;
    private JPanel panelCartasNombre4;
    private JPanel panelNombre4;
    private JPanel panelAmarillo1;
    private JPanel panelVerde1;
    private JPanel panelAzul1;
    private JPanel panelRojo1;
    private JPanel panelVioleta1;
    private JPanel panelNegro1;
    private JPanel panelAmarillo3;
    private JPanel panelVerde3;
    private JPanel panelAzul3;
    private JPanel panelRojo3;
    private JPanel panelVioleta3;
    private JPanel panelNegro3;
    private JPanel panelMazo;
    private CartaButton mazoButton;

    private JLabel cantCartasMazo;
    private JLabel mazoLabel;
    private JPanel panelEstado;
    private JLabel estadoLinea1;
    private JLabel estadoLinea2;
    private LabelVertical nombre4Label;
    private final List<CartaButton> cartasCarnaval;
    private  final List<CartaButton> cartasEnMano;
    private List<Integer> cartasElegidasCarnaval;
    private int cartaElegidaMano;

    private List<String> oponentes;


    public VistaJuego(Controlador controlador, VistaGrafica grafica){
        this.controlador = controlador;
        this.vista= grafica;
        this.cartasCarnaval= new ArrayList<>();
        this.cartasEnMano= new ArrayList<>();
        this.cartasElegidasCarnaval= new ArrayList<>();
        this.cartaElegidaMano=-1;

        tirarCartaButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if(cartaElegidaMano != -1 ){
                    if (cartasEnMano.size() <= cartaElegidaMano) {
                        cartasEnMano.get(cartaElegidaMano).setBorderPainted(false);
                    }
                    controlador.jugarCarta(cartaElegidaMano);
                    cartaElegidaMano = -1;
                }
            }
        });
        tirarCartaButton.setEnabled(false);

        analizarCartasButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlador.analizarCartasCarnaval(cartasElegidasCarnaval);
            }
        });
        analizarCartasButton.setEnabled(false);

        finalizarTurnoButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlador.finalizarTurno();
            }
        });
    }

    public JPanel getPanel(){
        return this.panelVentanaJuego;
    }

    public void iniciarVentanaJuego()  {
        mazoButton = new CartaButton("imagenes/Carta,dorso.jpg", TipoCarta.DORSO_VERTICAL);
        GridBagConstraints posicionMazo = new GridBagConstraints();
        posicionMazo.gridx = 0;
        posicionMazo.gridy = 1;
        panelMazo.add(mazoButton, posicionMazo);
        setCantCartasMazo(this.controlador.getCantidadCartasMazo());


        panelAmarillo1.setLayout(new BoxLayout(panelAmarillo1,BoxLayout.Y_AXIS));
        panelVerde1.setLayout(new BoxLayout(panelVerde1,BoxLayout.Y_AXIS));
        panelAzul1.setLayout(new BoxLayout(panelAzul1,BoxLayout.Y_AXIS));
        panelRojo1.setLayout(new BoxLayout(panelRojo1,BoxLayout.Y_AXIS));
        panelVioleta1.setLayout(new BoxLayout(panelVioleta1,BoxLayout.Y_AXIS));
        panelNegro1.setLayout(new BoxLayout(panelNegro1,BoxLayout.Y_AXIS));


        panelAmarillo2.setLayout(new BoxLayout(panelAmarillo2,BoxLayout.Y_AXIS));
        panelVerde2.setLayout(new BoxLayout(panelVerde2,BoxLayout.Y_AXIS));
        panelAzul2.setLayout(new BoxLayout(panelAzul2,BoxLayout.Y_AXIS));
        panelRojo2.setLayout(new BoxLayout(panelRojo2,BoxLayout.Y_AXIS));
        panelVioleta2.setLayout(new BoxLayout(panelVioleta2,BoxLayout.Y_AXIS));
        panelNegro2.setLayout(new BoxLayout(panelNegro2,BoxLayout.Y_AXIS));


        panelAmarillo3.setLayout(new BoxLayout(panelAmarillo3,BoxLayout.X_AXIS));
        panelVerde3.setLayout(new BoxLayout(panelVerde3,BoxLayout.X_AXIS));
        panelAzul3.setLayout(new BoxLayout(panelAzul3,BoxLayout.X_AXIS));
        panelRojo3.setLayout(new BoxLayout(panelRojo3,BoxLayout.X_AXIS));
        panelVioleta3.setLayout(new BoxLayout(panelVioleta3,BoxLayout.X_AXIS));
        panelNegro3.setLayout(new BoxLayout(panelNegro3,BoxLayout.X_AXIS));



        panelAmarillo4.setLayout(new BoxLayout(panelAmarillo4,BoxLayout.X_AXIS));
        panelVerde4.setLayout(new BoxLayout(panelVerde4,BoxLayout.X_AXIS));
        panelAzul4.setLayout(new BoxLayout(panelAzul4,BoxLayout.X_AXIS));
        panelRojo4.setLayout(new BoxLayout(panelRojo4,BoxLayout.X_AXIS));
        panelVioleta4.setLayout(new BoxLayout(panelVioleta4,BoxLayout.X_AXIS));
        panelNegro4.setLayout(new BoxLayout(panelNegro4,BoxLayout.X_AXIS));


        setOponentes();

        actualizarCartasCarnaval();
        actualizarCartasEnMano();
        actualizarAreaDeJuego(this.vista.getNombreJugador());
        for (String jugador: oponentes){
            actualizarAreaDeJuego(jugador);
        }

    }

    public void desactivarCartasEnMano(){
        tirarCartaButton.setEnabled(false);
        for (JButton button : this.cartasEnMano){
            button.setEnabled(false);
        }

    }

    public void desactivarCartasCarnaval(){
        analizarCartasButton.setEnabled(false);
        for (JButton button : this.cartasCarnaval){
            button.setEnabled(false);
        }

    }

    public void activarCartasMano() {
        tirarCartaButton.setEnabled(true);
        for (JButton button : this.cartasEnMano){
            button.setEnabled(true);
        }

    }

    public void activarCartasCarnaval() {
        analizarCartasButton.setEnabled(true);
        for (JButton button : this.cartasCarnaval){
            button.setEnabled(true);
        }
        this.panelCarnaval.updateUI();
        this.panelBotones.updateUI();
        this.panelVentanaJuego.updateUI();
    }

    public void actualizarCartasCarnaval() {
        cartasCarnaval.clear();
        panelCarnaval.removeAll();

        JLayeredPane layeredPane = new JLayeredPane();
        layeredPane.setOpaque(false);

        List<String> cartasCarnavalS= this.controlador.listarCartasCarnaval();

        int cartaAncho = 95;
        int cartaAlto = 125;
        int anchoDisponible =panelCarnaval.getWidth();
        if (anchoDisponible==0 ){
            anchoDisponible = 800;
        }
        int distanciaEntreCartas = cartaAncho;
        if (!cartasCarnavalS.isEmpty()) {
            int espacioNecesario = cartasCarnavalS.size() * cartaAncho;
            if (espacioNecesario > anchoDisponible) {
                distanciaEntreCartas = (anchoDisponible - cartaAncho) / Math.max(1, (cartasCarnavalS.size() - 1));
            }
        }

        for(int i = 0;  i < cartasCarnavalS.size(); i++) {
            CartaButton button = new CartaButton("imagenes/cartas/" + cartasCarnavalS.get(i) + ".png", TipoCarta.CARNAVAL);
            button.putClientProperty("indice", i);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int indiceCartaElegida = (int) button.getClientProperty("indice");
                    if (cartasElegidasCarnaval.contains(indiceCartaElegida)){
                        cartasElegidasCarnaval.remove(Integer.valueOf(indiceCartaElegida));
                        button.setLocation(button.getX(),0);
                        button.setBorderPainted(false);
                    }
                    else {
                        cartasElegidasCarnaval.add(indiceCartaElegida);
                        button.setLocation(button.getX(),-10);
                        button.setBorderPainted(true);
                    }
                }
            });
            button.setBounds(i * distanciaEntreCartas, 0, cartaAncho, cartaAlto);
            this.cartasCarnaval.add(button);
            layeredPane.add(button, Integer.valueOf(i));
        }

        int totalWidth = (cartasCarnavalS.size() - 1) * distanciaEntreCartas + cartaAncho;
        layeredPane.setPreferredSize(new Dimension(totalWidth, cartaAlto));

        panelCarnaval.setLayout(new BorderLayout());
        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setOpaque(false);
        panelCentral.add(layeredPane);

        panelCarnaval.add(panelCentral, BorderLayout.CENTER);
        panelCarnaval.invalidate();
        panelCentro.invalidate();
        panelVentanaJuego.invalidate();
        panelVentanaJuego.validate();
        panelVentanaJuego.repaint();
    }

    public void desactivarTodosLosBotones() {
        desactivarCartasCarnaval();
        desactivarCartasEnMano();
        tirarCartaButton.setEnabled(false);
        analizarCartasButton.setEnabled(false);
        finalizarTurnoButton.setEnabled(false);
    }

    public void actualizarCartasEnMano() {
        cartasEnMano.clear();
        panelCartasMano1.removeAll();
        List<String> cartasEnManoS= this.controlador.listarCartasEnMano();

        for (int i = 0; i < cartasEnManoS.size(); i++) {

            CartaButton button= new CartaButton("imagenes/cartas/" + cartasEnManoS.get(i) + ".png",TipoCarta.MANO);
            button.setEnabled(false);
            button.putClientProperty("indice",i);
            button.addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    int indice=(int) button.getClientProperty("indice");
                    if (cartaElegidaMano == -1){
                        cartaElegidaMano=indice;
                        button.setBorderPainted(true);
                    } else if (indice == cartaElegidaMano) {
                        cartaElegidaMano = -1;
                        button.setBorderPainted(false);
                    } else {
                        cartasEnMano.get(cartaElegidaMano).setBorderPainted(false);
                        cartaElegidaMano=indice;
                        button.setBorderPainted(true);
                    }
                }
            });
            this.cartasEnMano.add(button);
            this.panelCartasMano1.add(button);
        }
        panelCartasMano1.updateUI();
    }

    public void actualizarAreaDeJuego(String nombre) {
        Collection<List<String>> cartas=this.controlador.listarCartasArea(nombre);
        JPanel[] paneles = getPanelesJugador(nombre);
        if (cartas != null) {
            clearPaneles(paneles);
            List<String> colores = getColores(cartas);
            int indiceColor = 0;
            for (List<String> cartasPorColor : cartas) {
                for (int i = 0; i < cartasPorColor.size(); i++) {
                    boolean esUltima = i == cartasPorColor.size() - 1;
                    TipoCarta tipo = getTipoConOrientacion(esUltima,nombre);
                    CartaButton button = new CartaButton("imagenes/cartas/" + cartasPorColor.get(i) + ".png", tipo);
                    agregarCartaAlArea(getPanelFromColor(paneles, colores.get(indiceColor)), button, nombre);
                }
                indiceColor++;
            }
            JPanel panelPrincipal = paneles[paneles.length - 1];
            panelPrincipal.setVisible(true);
            panelPrincipal.updateUI();
        }
    }

    private JPanel[] getPanelesJugador(String nombre) {
        if (nombre.equals(this.vista.getNombreJugador())){
            return new JPanel[] {panelAmarillo1, panelVerde1, panelRojo1, panelAzul1, panelNegro1, panelVioleta1, panelArea1};
        }
        else if (nombre.equals(nombre2Label.getText())) {
            return new JPanel[]{panelAmarillo2, panelVerde2, panelRojo2, panelAzul2, panelNegro2, panelVioleta2, panelArea2};
        } else if (nombre.equals(nombre3Label.getText())) {
            return new JPanel[]{panelAmarillo3, panelVerde3, panelRojo3, panelAzul3, panelNegro3, panelVioleta3, panelArea3};
        } else if (nombre.equals(nombre4Label.getText())) {
            return new JPanel[]{panelAmarillo4, panelVerde4, panelRojo4, panelAzul4, panelNegro4, panelVioleta4, panelArea4};
        }
        return null;
    }

    private void agregarCartaAlArea(JPanel panelColor, CartaButton carta, String nombre) {
        if (nombre.equals(nombre4Label.getText())) {
            panelColor.add(carta, 0);
        } else {
            panelColor.add(carta);
        }
    }

    private void clearPaneles(JPanel[] paneles) {
        for (int i = 0; i < paneles.length - 1; i++) {
            paneles[i].removeAll();
        }
    }

    private List<String> getColores(Collection<List<String>> cartas) {
        List<String> colores = new ArrayList<>();
        for (List<String> cartasPorColor : cartas) {
            String color = cartasPorColor.get(0).split(",")[0];
            colores.add(color);
        }
        return colores;
    }

    private TipoCarta getTipoConOrientacion(boolean esUltima,String nombre) {

        if (nombre.equals(this.vista.getNombreJugador()) || nombre.equals(nombre2Label.getText())) {
            if (esUltima){
                return TipoCarta.ULTIMA_AREA_VERTICAL;
            }
            else {
                return TipoCarta.NUM_AREA_VERTICAL;
            }
        }
        if (nombre.equals(nombre3Label.getText())){
            if (esUltima){
                return TipoCarta.ULTIMA_AREA_HORIZONTAL_DER;
            }
            else {
                return TipoCarta.NUM_AREA_HORIZONTAL_DER;
            }
        }
        if (nombre.equals(nombre4Label.getText())) {
            if (esUltima){
                return TipoCarta.ULTIMA_AREA_HORIZONTAL_IZQ;
            }
            else {
                return TipoCarta.NUM_AREA_HORIZONTAL_IZQ;
            }
        }
        return null;
    }

    public void darVueltaCartasDelAreaDeTodos(){
        darVueltaCartasDelArea(this.vista.getNombreJugador());
        for(String oponente : oponentes){
            darVueltaCartasDelArea(oponente);
        }
    }

    public void darVueltaCartasDelArea(String nombre) {
       List<String> cartas = this.controlador.listarCartasAreaDadasVuelta(nombre);
       JPanel[] paneles= getPanelesJugador(nombre);
       for (String str : cartas){
           String color= str.split(",")[0];
           JPanel jpanel = getPanelFromColor(paneles,color);
           int cantidad = Integer.parseInt(str.split(",")[1]);
           jpanel.removeAll();
           for (int i = 0; i < cantidad; i++) {
               boolean esUltima= i == cantidad - 1;
               TipoCarta tipo= getTipoVueltaConOrientacion(esUltima,nombre);
               CartaButton cartaButton= new CartaButton("imagenes/Carta,dorso.jpg",tipo);
               agregarCartaAlArea(jpanel, cartaButton, nombre);
           }
           jpanel.updateUI();
       }

    }

    private TipoCarta getTipoVueltaConOrientacion(boolean esUltima, String nombre) {
        if (nombre.equals(this.vista.getNombreJugador()) || nombre.equals(nombre2Label.getText())) {
            return esUltima ? TipoCarta.ULTIMA_AREA_VUELTA_VERTICAL : TipoCarta.NUM_AREA_VUELTA_VERTICAL;
        } else if (nombre.equals(nombre3Label.getText())) {
            return esUltima ? TipoCarta.ULTIMA_AREA_VUELTA_HORIZONTAL_DER : TipoCarta.NUM_AREA_VUELTA_HORIZONTAL_DER;
        } else if (nombre.equals(nombre4Label.getText())) {
            return esUltima ? TipoCarta.ULTIMA_AREA_VUELTA_HORIZONTAL_IZQ : TipoCarta.NUM_AREA_VUELTA_HORIZONTAL_IZQ;
        }
        return null;
    }

    private JPanel getPanelFromColor(JPanel[] paneles, String color) {
        return switch (color) {
            case "AMARILLO" -> paneles[0];
            case "VERDE" -> paneles[1];
            case "ROJO" -> paneles[2];
            case "AZUL" -> paneles[3];
            case "NEGRO" -> paneles[4];
            case "VIOLETA" -> paneles[5];
            default -> null;
        };
    }


    public void desactivaBotonAnalizarCartas() {
        analizarCartasButton.setEnabled(false);
    }

    public void setCantCartasMazo(int cantidad){
        cantCartasMazo.setText(cantidad+"" );
    }

    public void setFinalizarButton(boolean b) {
        finalizarTurnoButton.setEnabled(b);
    }

    public void removePanelCarnaval() {
        panelCentro.removeAll();
        panelCentro.setVisible(false);
    }

    public void clearCartasElegidas() {
        cartasElegidasCarnaval.clear();
    }

    public void setEstado(String estado) {
        String[] partes = estado.trim().split(" ", 2);
        this.estadoLinea1.setText(partes[0]);
        this.estadoLinea2.setText(partes.length > 1 ? partes[1] : "");
        this.panelEstado.setVisible(true);
    }

    public void setOponentes() {
        this.oponentes =this.controlador.listarNombreJugadores();
        this.oponentes.remove(vista.getNombreJugador());
        int contador= this.oponentes.size();
        for (String nombre : oponentes){
            if (nombre2Label.getText().isEmpty() && contador == this.oponentes.size()){
                nombre2Label.setText(nombre);
                contador--;
            }
            else if (nombre3Label == null && contador == this.oponentes.size() - 1){
                nombre3Label= new LabelVertical(nombre);
                panelNombre3.add(nombre3Label, BorderLayout.EAST);
                panelJugador3.setVisible(true);
                contador--;
            }
            else {
                nombre4Label = new LabelVertical(nombre, -90);
                panelNombre4.add(nombre4Label, BorderLayout.WEST);
                panelJugador4.setVisible(true);
            }
        }
    }

    public void mostrarPuntos(String resultado) {
        JTextArea puntos = new JTextArea(resultado);
        puntos.setFont(new Font("Ravie",Font.PLAIN,20));
        puntos.setForeground(COLOR_AMARILLO);
        puntos.setBackground(COLOR_VIOLETA);
        puntos.setEditable(false);
        puntos.setAlignmentX(Component.CENTER_ALIGNMENT);
        puntos.setAlignmentY(Component.CENTER_ALIGNMENT);
        JPanel panelPuntos = new JPanel(new GridBagLayout());
        panelPuntos.add(puntos);
        panelCentro.add(panelPuntos);
        panelCentro.setVisible(true);
    }

    public void finDelJuego() {
        actualizarAreaDeJuego(this.vista.getNombreJugador());
        for ( String oponente : oponentes){
            actualizarAreaDeJuego(oponente);
        }
        darVueltaCartasDelAreaDeTodos();
    }

    public void resetPartida() {
       panelCentro.removeAll();
       panelMazo.remove(mazoButton);
       panelEstado.setVisible(false);
       panelVentanaJuego.updateUI();
    }
}
