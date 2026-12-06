package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Partida implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final List<Jugador> jugadores;
    private final Carnaval carnaval;
    private final Mazo mazo;
    private Ronda ronda;
    private Jugador ganador;
    private transient Juego juego;

    public Partida(List<Jugador> jugadores, Juego juego) {
        this.jugadores = jugadores;
        this.carnaval = new Carnaval();
        this.mazo = new Mazo();
        this.juego = juego;
    }

    public void setJuego(Juego juego) {
        this.juego = juego;
    }

    public void notificar(Evento evento) {
        this.juego.notificar(evento);
    }

    public void iniciar() {
        this.repartirCartas();
        this.ronda = new Ronda(new LinkedList<>(this.jugadores), this.carnaval, this.mazo, this);
        this.notificar(Evento.PARTIDA_COMENZADA);
        this.ronda.cambiarTurno();
    }

    private void repartirCartas() {
        for (int i = 1; i <= 6; i++) {
            this.carnaval.agregarCarta(this.mazo.sacarCarta());
        }

        for (int i = 1; i <= 5; i++) {
            for (Jugador jugador : this.jugadores) {
                jugador.agarrarCarta(this.mazo.sacarCarta());
            }
        }
    }

    public boolean estaEnCurso() {
        return this.ronda != null && this.ganador == null;
    }

    public boolean estaAlComienzoDelTurno() {
        return this.ronda.estaAlComienzoDelTurno();
    }

    public void notificarCarga() {
        this.ronda.notificarCarga();
    }

    public void tirarCarta(String jugador, int cartaElegida) throws JuegoException {
        this.ronda.tirarCarta(jugador, cartaElegida);
    }

    public void analizarCartasCarnaval(String jugador, List<Integer> cartasElegidas) throws JuegoException {
        this.ronda.analizarCartasCarnaval(jugador, cartasElegidas);
    }

    public void finalizarTurno(String jugador) throws JuegoException {
        this.ronda.finTurno(jugador);
    }

    public void setUltimaRonda(Queue<Jugador> jugadores) {
        this.notificar(Evento.ULTIMA_RONDA);
        this.ronda = new UltimaRonda(jugadores, this.carnaval, this.mazo, this);
        this.ronda.cambiarTurno();
    }

    public void setRondaDescarte(Queue<Jugador> jugadores) {
        this.notificar(Evento.RONDA_DESCARTE);
        this.ronda = new RondaDescarte(new LinkedList<>(this.jugadores), this.carnaval, this.mazo, this);
        this.ronda.cambiarTurno();
    }

    public void finPartida() {
        agregarCartasEnManoAlArea();
        this.calcularPuntos();
        this.ganador = definirGanador();
        this.juego.registrarVictoria(this.ganador);
        this.notificar(Evento.FIN_PARTIDA);
    }

    private void agregarCartasEnManoAlArea() {
        for (Jugador jugador : this.jugadores) {
            List<Carta> cartas = jugador.sacarCartasEnMano();
            this.notificar(Evento.CARTA_DESCARTADA);
            for (Carta carta : cartas) {
                jugador.agregarCartaAlAreaDeJuego(carta);
            }
            this.notificar(Evento.CARTA_AGREGADA_AREA);
        }
    }

    private void calcularPuntos() {
        evaluarAreaDeJuego();
        for (Jugador jugador : this.jugadores) {
            jugador.sumarPuntos();
        }
    }

    private void evaluarAreaDeJuego() {
        Jugador lider = this.jugadores.getFirst();
        List<Jugador> lideres = new ArrayList<>();
        for (Color color : Color.values()){
            lideres.clear();
            for (Jugador jugador : this.jugadores) {
                int cartasJugador = jugador.getArea().getCantidadDeCartasPorColor(color);
                int cartasLider = lider.getArea().getCantidadDeCartasPorColor(color);
                if (cartasJugador != 0 && !lider.equals(jugador)) {
                    if (cartasJugador > cartasLider) {
                        lider = jugador;
                        lideres.clear();
                        lideres.add(jugador);
                    } else if (cartasJugador == cartasLider) {
                        if (!lideres.contains(lider)) {
                            lideres.add(lider);
                        }
                        lideres.add(jugador);
                    }
                } else if (cartasLider != 0 && lideres.isEmpty()) {
                    lideres.add(lider);
                }
            }

            for (Jugador jugador : lideres) {
                jugador.ponerCartasBocaAbajo(color);
            }
        }
    }

    Jugador definirGanador() {
        List<Jugador> jugadoresConMenosPuntos = new ArrayList<>();
        Jugador jugador_anterior = this.jugadores.getFirst();
        for (Jugador jugador : this.jugadores) {
            if (jugador.getPuntos() > jugador_anterior.getPuntos()) {
                jugador_anterior = jugador;
                jugadoresConMenosPuntos.clear();
                jugadoresConMenosPuntos.add(jugador_anterior);
            } else if (jugador.getPuntos() == jugador_anterior.getPuntos()) {
                jugadoresConMenosPuntos.add(jugador);
            }
        }
        if (jugadoresConMenosPuntos.size() > 1) {
            jugador_anterior = jugadoresConMenosPuntos.removeFirst();
            for (Jugador jugador : jugadoresConMenosPuntos) {
                if (jugador.getCantidadCartasEnArea() < jugador_anterior.getCantidadCartasEnArea()) {
                    jugador_anterior = jugador;
                }
            }
        }
        return jugador_anterior;
    }

    public List<Jugador> getJugadores() {
        return this.jugadores;
    }

    public Jugador getGanador() {
        return this.ganador;
    }

    public IJugador getJugadorTurno() {
        return this.ronda.getJugadorTurno();
    }

    public int getCantidadCartasMazo() {
        return this.mazo.getCantidadCartas();
    }

    public List<Carta> getCartasCarnaval() {
        return this.carnaval.getCartas();
    }
}
