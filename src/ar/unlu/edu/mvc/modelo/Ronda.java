package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;
import ar.unlu.edu.mvc.exceptions.TipoException;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Queue;

public class Ronda implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;

    private final Carnaval carnaval;
    private final Mazo mazo;
    private Jugador jugadorTurno;
    private Queue<Jugador> jugadores;
    private Partida partida;
    private boolean tiroCarta;
    private Carta cartaTirada;


    public Ronda(Queue<Jugador> jugadores, Carnaval carnaval, Mazo mazo, Partida partida) {
        this.jugadores = jugadores;
        this.carnaval = carnaval;
        this.mazo = mazo;
        this.partida = partida;
        this.tiroCarta = false;
    }

    public void tirarCarta(String jugador, int cartaElegida) throws JuegoException {
        validarTurno(jugador);
        if (this.tiroCarta) {
            throw new JuegoException("Ya tiraste una carta en este turno", TipoException.CARTA_EXCEPTION);
        }
        validarCartaElegida(cartaElegida);
        Carta carta = sacarCartaJugadorTurno(cartaElegida);
        this.partida.notificar(Evento.CARTA_TIRADA);
        this.carnaval.agregarCarta(carta);
        this.partida.notificar(Evento.CARTA_AGREGADA_CARNAVAL);
        this.tiroCarta = true;
        this.cartaTirada = carta;
    }

    public void agarrarCartasCarnaval(String jugador, List<Integer> indiceCartasElegidas) throws JuegoException {
        validarTurno(jugador);
        if (!this.tiroCarta) {
            throw new JuegoException("Debes tirar una carta antes de elegir cartas del carnaval", TipoException.CARTA_EXCEPTION);
        }
        this.carnaval.validarEleccion(this.cartaTirada, indiceCartasElegidas);
        List<Carta> cartasElegidas = this.carnaval.sacarCartas(indiceCartasElegidas);
        for (Carta carta : cartasElegidas) {
            this.jugadorTurno.agregarCartaAlAreaDeJuego(carta);
        }
        this.partida.notificar(Evento.CARTA_AGREGADA_AREA);
        this.finTurno(jugador);
    }

    public void finTurno(String jugador) throws JuegoException {
        validarTurno(jugador);
        validarFinTurno();
        agarrarCartaMazo();
        this.partida.notificar(Evento.FIN_TURNO);
        this.jugadores.add(this.jugadorTurno);
        if (esFinDeRonda()) {
            pasarASiguienteRonda();
        } else {
            cambiarTurno();
        }
    }

    protected void validarFinTurno() throws JuegoException {
        validarTiroCarta();
        if (this.carnaval.hayCartasParaAgarrar(this.cartaTirada)) {
            throw new JuegoException("Debes elegir cartas del carnaval antes de finalizar turno", TipoException.CARTA_EXCEPTION);
        }
    }

    protected void validarTiroCarta() throws JuegoException {
        if (!this.tiroCarta) {
            throw new JuegoException("Debes tirar una carta antes de finalizar tu turno", TipoException.CARTA_EXCEPTION);
        }
    }

    protected void agarrarCartaMazo() {
        this.jugadorTurno.agarrarCarta(this.mazo.sacarCarta());
        if (!this.mazo.tieneCartas()) {
            this.partida.notificar(Evento.MAZO_SIN_CARTAS);
        }
    }

    protected void pasarASiguienteRonda() {
        this.partida.setUltimaRonda(this.jugadores);
    }

    protected void validarTurno(String jugador) throws JuegoException {
        if (!this.jugadorTurno.getNombre().equals(jugador)) {
            throw new JuegoException("No es tu turno", TipoException.TURNO_INVALIDO);
        }
    }

    public boolean estaAlComienzoDelTurno() {
        return !this.tiroCarta;
    }

    public void notificarCarga() {
        this.partida.notificar(Evento.CAMBIO_TURNO);
    }

    protected void validarCartaElegida(int cartaElegida) throws JuegoException {
        if (cartaElegida < 0 || cartaElegida >= this.jugadorTurno.getCartas().size()) {
            throw new JuegoException("La carta elegida no existe", TipoException.CARTA_EXCEPTION);
        }
    }

    protected void cambiarTurno() {
        this.jugadorTurno = this.jugadores.remove();
        this.tiroCarta = false;
        this.partida.notificar(Evento.CAMBIO_TURNO);
    }

    public boolean esFinDeRonda(){
        return  this.jugadorTurno.tiene6colores() || !this.mazo.tieneCartas();
    }

    public IJugador getJugadorTurno() {
        return this.jugadorTurno;
    }

    protected Carta sacarCartaJugadorTurno(int cartaElegida) {
        return this.jugadorTurno.sacarCarta(cartaElegida);
    }

    protected Queue<Jugador> getJugadores() {
        return this.jugadores;
    }

    protected Partida getPartida() {
        return this.partida;
    }

    protected void setTiroCarta(boolean tiroCarta) {
        this.tiroCarta = tiroCarta;
    }

}
