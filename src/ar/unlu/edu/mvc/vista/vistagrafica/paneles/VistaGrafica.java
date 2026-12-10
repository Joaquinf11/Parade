package ar.unlu.edu.mvc.vista.vistagrafica.paneles;

import ar.unlu.edu.mvc.controlador.Controlador;
import ar.unlu.edu.mvc.vista.IVista;
import ar.unlu.edu.mvc.modelo.IJugador;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.util.List;

public class VistaGrafica extends  JFrame implements IVista {
    private static final Color COLOR_AMARILLO = new Color(201, 217, 5);
    private static final Color COLOR_VIOLETA = new Color(199, 86, 195);
    private static final Color COLOR_FONDO_REGLAS = new Color(43, 16, 48);
    private static final Color COLOR_TEXTO_REGLAS = new Color(255, 244, 214);

    Controlador controlador;

    private  JPanel panelMensaje;
    private VistaMenuInicial vistaMenuInicial;
    private VistaIngresarJugador vistaIngresarJugador;
    private VistaCargarPartida vistaCargarPartida;
    private VistaGuardarPartida vistaGuardarPartida;
    private VistaJuego vistaJuego;

    private String jugador;
    private Pantalla ultimaPantalla;
    private final JPanel panelAyuda;
    private final JTextArea ayudaText;
    private final JPanel panelTop;


    private final JMenuItem nuevaPartidaItem;

    private final JButton volverButton;

    public VistaGrafica(){
        panelTop = new JPanel();
        panelTop.setBackground(COLOR_VIOLETA);
        panelTop.setLayout(new BoxLayout(panelTop,BoxLayout.Y_AXIS));

        panelAyuda = new JPanel();
        panelAyuda.setBackground(COLOR_FONDO_REGLAS);
        panelAyuda.setLayout(new BorderLayout());

        ayudaText = new JTextArea();
        ayudaText.setEditable(false);

        ayudaText.setFont(new Font("Arial",Font.PLAIN,18));
        ayudaText.setForeground(COLOR_TEXTO_REGLAS);
        ayudaText.setBackground(COLOR_FONDO_REGLAS);
        ayudaText.setLineWrap(true);
        ayudaText.setWrapStyleWord(true);
        ayudaText.setTabSize(4);
        ayudaText.setMargin(new Insets(24, 60, 24, 60));

        JScrollPane scrollAyuda= new JScrollPane(ayudaText);
        scrollAyuda.setBackground(COLOR_FONDO_REGLAS);
        scrollAyuda.getViewport().setBackground(COLOR_FONDO_REGLAS);
        scrollAyuda.setBorder(BorderFactory.createEmptyBorder());
        scrollAyuda.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        panelAyuda.add(scrollAyuda,BorderLayout.CENTER);


        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(COLOR_AMARILLO);
        menuBar.setSize(100,30);

        volverButton=new JButton("Volver");
        volverButton.setBackground(COLOR_AMARILLO);
        volverButton.setForeground(COLOR_VIOLETA);
        volverButton.setFont(new Font("Ravie",Font.PLAIN,16));
        volverButton.setSize(200,100);
        volverButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                super.mouseClicked(e);
                mostrarUltimoPanel();
            }
        });
        JPanel panelVolver= new JPanel(new GridBagLayout());
        panelVolver.setOpaque(false);
        panelVolver.add(volverButton);
        panelAyuda.add(panelVolver, BorderLayout.SOUTH);

        JMenu ayuda= new JMenu("Ayuda");
        JMenuItem reglasItem= new JMenuItem("Reglas");
        reglasItem.setBackground(COLOR_AMARILLO);
        reglasItem.addActionListener(e -> {mostrarReglas();});
        JMenuItem comoJugarItem= new JMenuItem("Como jugar");
        comoJugarItem.setBackground(COLOR_AMARILLO);
        comoJugarItem.addActionListener(e -> mostrarComoJugar());
        ayuda.add(reglasItem);
        ayuda.add(comoJugarItem);

        JMenu salir= new JMenu("Salir");
        JMenuItem salirItem= new JMenuItem("Salir");
        salirItem.setBackground(COLOR_AMARILLO);
        salirItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlador.removeJugador(jugador);
                dispose();
            }
        });
        salir.add(salirItem);

        JMenuItem guardarItem= new JMenuItem("Guardar partida");
        guardarItem.setBackground(COLOR_AMARILLO);
        guardarItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarGuardarPartida();
            }
        });
        salir.add(guardarItem);

        nuevaPartidaItem= new JMenuItem("Nueva Partida");
        nuevaPartidaItem.setBackground(COLOR_AMARILLO);
        nuevaPartidaItem.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                controlador.nuevaPartida();
            }
        });
        nuevaPartidaItem.setEnabled(false);
        salir.add(nuevaPartidaItem);

        JMenu tabla = new JMenu("Ranking");
        JMenuItem ranking = new JMenuItem("Ver tabla");
        ranking.setBackground(COLOR_AMARILLO);
        ranking.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                mostrarTablaRanking();
            }
        });
        tabla.add(ranking);

        menuBar.add(ayuda);
        menuBar.add(tabla);
        menuBar.add(salir);

        setJMenuBar(menuBar);
        setTitle("PARADE");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        pack();
        setExtendedState(Frame.MAXIMIZED_BOTH);
        setVisible(true);

    }

    private void mostrarTablaRanking() {
        String[] columnas = {"Jugador", "Victorias"};
        List<IJugador> jugadoresTabla = this.controlador.getJugadoresTabla();
        Object[][] datos= new Object[jugadoresTabla.size()][2];
        for (int i = 0; i < jugadoresTabla.size(); i++) {
            datos[i][0] = jugadoresTabla.get(i).getNombre();
            datos[i][1] = jugadoresTabla.get(i).getVictorias();
        }


        DefaultTableModel modelo = new DefaultTableModel(datos, columnas) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        panelTop.removeAll();
        JTable tabla = new JTable(modelo);

        tabla.getColumnModel().getColumn(0).setPreferredWidth(300);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(200);

        tabla.setBackground(COLOR_VIOLETA);
        tabla.setGridColor(COLOR_AMARILLO);
        tabla.setFont(new Font("Ravie", Font.PLAIN, 26));
        tabla.setForeground(COLOR_AMARILLO);
        tabla.setRowHeight(50);

        // Centrar el contenido de las celdas
        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(SwingConstants.CENTER);
        tabla.setDefaultRenderer(Object.class, centrado);

        tabla.getTableHeader().setFont(new Font("Ravie", Font.BOLD, 30));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setBackground(COLOR_AMARILLO);
        tabla.getTableHeader().setForeground(COLOR_VIOLETA);

        tabla.setRowSelectionAllowed(false);
        tabla.setColumnSelectionAllowed(false);

        JPanel panelTabla = new JPanel();
        panelTabla.setLayout(new BorderLayout());
        panelTabla.setOpaque(false);
        panelTabla.add(tabla.getTableHeader(), BorderLayout.NORTH);
        panelTabla.add(tabla, BorderLayout.CENTER);
        panelTabla.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panelTop.add(panelTabla);
        panelTop.add(volverButton);
        setContentPane(panelTop);
        panelTop.updateUI();

    }

    private void mostrar(Pantalla pantalla) {
        setContentPane(pantalla.getPanel());
        pantalla.getPanel().updateUI();
        this.ultimaPantalla = pantalla;
    }

    public void mostrarMenuInicial(){
        mostrar(this.vistaMenuInicial);
    }

    @Override
    public void abandonoJugador() {
        this.ultimaPantalla = this.vistaMenuInicial;
        this.mostrarMensaje(""" 
                               Un jugador abandono la partida.
                               Debe comenzar una nueva partida desde el Menu
                               """);
    }

    @Override
    public void jugadorInvalido() {
        this.jugador = null;
        this.ultimaPantalla = this.vistaMenuInicial;
    }

    public void mostrarIngresarJugador(){
        mostrar(this.vistaIngresarJugador);
    }

    public void mostrarCargarPartida(){
        mostrar(this.vistaCargarPartida);
    }

    private void mostrarGuardarPartida(){
        setContentPane(this.vistaGuardarPartida.getPanel());
        this.vistaGuardarPartida.getPanel().updateUI();
    }

    public void mostrarVentanaJuego(){
        mostrar(this.vistaJuego);
    }

    private void mostrarPanelMensaje(){
        setContentPane(this.panelMensaje);
        panelMensaje.updateUI();
        panelMensaje.requestFocusInWindow();
    }

    public void mostrarUltimoPanel(){
        mostrar(this.ultimaPantalla);
    }

    public void setNombreJugador(String nombre){
        this.jugador=nombre;
    }

    public String getNombreJugador(){
        return this.jugador;
    }

    @Override
    public void setControlador(Controlador controlador){
        this.controlador = controlador;
    }

    public void iniciarJuego()  {
        nuevaPartidaItem.setEnabled(false);
        this.vistaJuego = new VistaJuego(this.controlador, this);
        vistaJuego.iniciarVentanaJuego();
        mostrarVentanaJuego();
    }

    @Override
    public void cambioDeTurno() {
        this.vistaJuego.activarCartasMano();
    }

    @Override
    public void cartaTirada() {
            this.vistaJuego.actualizarCartasEnMano();
            this.vistaJuego.desactivarCartasEnMano();
            this.vistaJuego.activarCartasCarnaval();
            this.vistaJuego.setFinalizarButton(true);
    }

    @Override
    public void mostrarCarnaval() {
        this.vistaJuego.actualizarCartasCarnaval();
    }



    @Override
    public void mostrarAreaDeJuego(String nombre) {
        this.vistaJuego.desactivarCartasCarnaval();
        this.vistaJuego.desactivaBotonAnalizarCartas();
        this.vistaJuego.actualizarAreaDeJuego(nombre);
    }



    @Override
    public void actualizarCantidadCartasMazo() {
        this.vistaJuego.setCantCartasMazo(this.controlador.getCantidadCartasMazo());
    }

    @Override
    public void finDeTurno() {
        this.vistaJuego.actualizarCartasEnMano();
        this.vistaJuego.clearCartasElegidas();
        this.vistaJuego.desactivarTodosLosBotones();
    }


    @Override
    public void iniciar() {
        this.vistaMenuInicial = new VistaMenuInicial(this.controlador,this);
        this.vistaIngresarJugador = new VistaIngresarJugador(this.controlador, this);
        this.vistaCargarPartida = new VistaCargarPartida(this.controlador, this);
        this.vistaGuardarPartida = new VistaGuardarPartida(this.controlador, this);

        this.panelMensaje= new JPanel();
        this.panelMensaje.setLayout(new GridBagLayout());
        this.panelMensaje.setVisible(true);
        this.panelMensaje.setFocusable(true);
        this.panelMensaje.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                mostrarUltimoPanel();
            }
        });
        this.panelMensaje.addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                    mostrarUltimoPanel();
            }
        });
        mostrarMenuInicial();
    }

    @Override
    public void jugadorAgregado(String nombre) {
        if (nombre.equals(this.jugador)){
            mostrarMensaje("Jugador agregado con exito");
            this.ultimaPantalla = this.vistaMenuInicial;
            this.vistaMenuInicial.setAgregarJugador(false);
        }
    }

    private void mostrarPuntos(String nombreGanador) {
        List<IJugador> jugadores= this.controlador.listarJugadores();
        String resultado="";
        for (IJugador jugador : jugadores){
            resultado += jugador.getNombre() + " tiene " + jugador.getPuntos() + "\n";
        }
        resultado+= "\n\n EL GANADOR ES " + nombreGanador;
        this.vistaJuego.mostrarPuntos(resultado);
    }

    @Override
    public void actualizarCartasEnMano() {
        this.vistaJuego.actualizarCartasEnMano();
    }

    @Override
    public void comienzoRondaDescarte() {
        mostrarMensaje("Comienza la RONDA DESCARTE");
        this.vistaJuego.removePanelCarnaval();
        this.vistaJuego.setEstado("RONDA DESCARTE");
    }

    @Override
    public void comienzoUltimaRonda() {
        mostrarMensaje("Comienza la ULTIMA RONDA");
        this.vistaJuego.setEstado(" ULTIMA RONDA");
    }

    @Override
    public void finDelJuego(String nombreGanador) {
        nuevaPartidaItem.setEnabled(true);
        this.vistaJuego.finDelJuego();
        this.vistaJuego.setEstado("FIN DEL JUEGO");
        mostrarPuntos(nombreGanador);
    }

    @Override
    public void partidaCargada() {
        iniciarJuego();
    }

    @Override
    public void mostrarMensaje(String mensaje) {
        setMensaje(mensaje);
        mostrarPanelMensaje();
    }

    private void setMensaje(String mensaje){
        panelMensaje.removeAll();
        JLabel label= new JLabel(mensaje);
        label.setFont(new Font("Ravie",Font.ITALIC,20));
        label.setForeground(COLOR_AMARILLO);
        panelMensaje.setBackground(COLOR_VIOLETA);
        panelMensaje.add(label);
    }

    public void removeJugador() {
        this.controlador.removeJugador(this.jugador);
    }

    private void mostrarComoJugar() {
        mostrarPanelAyuda("""
                ANTES DE EMPEZAR
                Agregar Jugador: escribí tu nombre y apretá Aceptar o Enter. Si hacés click en el campo, se borra lo escrito.
                Nuevo Juego: arranca la partida cuando ya se agregaron todos los jugadores.
                Cargar Partida: escribí el nombre de una partida guardada y apretá Aceptar. Volver te lleva al menú.
                Salir: cierra tu ventana y saca a tu jugador.

                LA MESA
                Abajo están tu mano y tu área de juego. Los oponentes se ubican arriba y a los costados, cada uno con su área.
                En el centro está el carnaval y a su lado el mazo, con la cantidad de cartas que quedan.
                Arriba a la izquierda aparece el estado de la partida, por ejemplo ULTIMA RONDA.
                Los botones sólo se habilitan cuando es tu turno.

                TU TURNO, PASO A PASO
                1. Hacé click en una carta de tu mano: se marca con un borde amarillo. Si hacés click otra vez, se desmarca.
                2. Apretá "Tirar carta". La carta va al final del carnaval.
                3. Si tenés que levantar cartas del carnaval, hacé click en cada una (sube al elegirla y baja si la volvés a tocar) y apretá "Agarrar cartas".
                4. Si no hay nada para levantar, apretá "Finalizar turno".
                Si la jugada no es válida, aparece un mensaje que explica por qué y podés corregirla.

                RONDA DESCARTE
                El carnaval desaparece. En tu turno elegí una carta de la mano y apretá "Tirar carta" para descartarla.

                MENSAJES
                Los avisos (por ejemplo "Es el turno de...") ocupan toda la ventana. Hacé click o apretá cualquier tecla para volver.

                MENU DE ARRIBA
                Ayuda: las reglas del juego y esta guía.
                Ranking > Ver tabla: las victorias de cada jugador.
                Salir > Guardar partida: sólo al comienzo de tu turno, antes de tirar.
                Salir > Nueva Partida: se habilita cuando termina la partida.
                Salir > Salir: abandona la partida. Los demás jugadores vuelven al menú.""");
    }

    private void mostrarReglas() {
        mostrarPanelAyuda("""
                OBJETIVO DEL JUEGO
                Los jugadores deberán jugar sus cartas de la mano mientras intentan no quedarse cartas del carnaval, pues estas representan puntos negativos.
                Se reparten 5 a cada jugador. Luego se ponen 6 cartas más en el centro de la mesa que representan el carnaval.\
                El principio del carnaval comienza a la izquierda mientras que el final es a la derecha.
                
                SECUENCIA DEL JUEGO
                Durante su turno cada jugador llevará a cabo las siguientes acciones en el orden descrito:
                1. Escoger una carta de su mano y colocarla al final del carnaval;
                2. Si se da el caso, recoger cartas del carnaval y colocarlas en su area de juego;
                3. Robar una carta del mazo.
                Después, el turno pasa al siguiente jugador que realizará las mismas acciones.
                
                ACCIONES DEL JUEGO
                1.  La carta tirada no se cuenta a la hora de contar el número de cartas en la siguiente acción.
                2. Dependiendo de la carta jugada, algunas cartas serán retiradas del carnaval.
                \t -Si el número de cartas del carnaval es menor o igual al valor numérico de la carta jugada, no se retirará ninguna carta del carnaval.
                \t -Si el número de cartas del carnaval es mayor que el valor de la carta jugada, entonces algunas cartas pueden abandonarlo.
                Para determinar que cartas tienen que ser retiradas, deberán contarse las cartas desde el final del carnaval y hacia el principio, sin tener en cuenta la carta recién jugada.\s
                Toda carta a partir de esa posición (hasta donde hemos contado) será susceptible de ser retirada.
                Para saber que cartas de las susceptibles de ser retiradas, lo serán efectivamente, se siguen las siguientes reglas:
                \t • Todas las cartas con el mismo color que la carta jugada;
                \t • Todas las cartas de valor igual o inferior al de la carta jugada (véase ejemplo más adelante).
                Las cartas retiradas se disponen en el area de juego del jugador.
                3. El jugador roba una carta del mazo, volviendo a tener 5 cartas en mano.
                
                ULTIMA RONDA
                La última ronda empieza cuando un jugador tiene en su area de juego cartas de los 6 colores presentes en el juego o bien cuando se roba la última carta del mazo.
                Sin embargo, en esta última ronda, los jugadores no robarán carta del mazo (quedándose así con 4 cartas en la mano).
                Tras esta última ronda, comienza la ronda de descarte.
                
                RONDA DESCARTE
                Cada jugador escoge 2 cartas de su mano y las descarta. Las 2 cartas restantes, se colocan en su area de juego\s
                
                PUNTUACION
                Las cartas que aún formen parte del carnaval serán descartadas.
                1. Determinar quien tiene la mayoría de cada color. El jugador o jugadores con la mayoría de cartas de un color, girarán esas cartas y cada una las contará solo como 1 punto.
                2. Después, cada jugador sumará los valores del resto de cartas que tengan boca arriba. Sumar este total con el de las cartas sumadas en el punto anterior.
                3. El ganador sera quien tenga menos puntos negativos acumulados.
                4. En caso de empate ganara quien tenga menos cartas en su area de juego (las que estan dadas vuelta tambien se cuentan).""");
    }

    private void mostrarPanelAyuda(String texto) {
        ayudaText.setText(texto);
        ayudaText.setCaretPosition(0);
        setContentPane(panelAyuda);
        panelAyuda.updateUI();
    }
}
