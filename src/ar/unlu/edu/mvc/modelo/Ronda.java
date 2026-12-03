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

    protected final Carnaval carnaval;
    private final Mazo mazo;
    protected Jugador jugadorTurno;
    protected Queue<Jugador> jugadores;
    protected Juego juego;
    protected boolean tiroCarta;
    protected List<Integer> indicesCartasElegidas = null;
    private Carta cartaTirada;


    public Ronda(Queue<Jugador> jugadores, Carnaval carnaval, Mazo mazo, Juego juego) {
        this.jugadores = jugadores;
        this.carnaval = carnaval;
        this.mazo = mazo;
        this.juego = juego;
        this.tiroCarta = false;
    }

    public void tirarCarta(String jugador, int cartaElegida) throws JuegoException {
        validarTurno(jugador);
        if (this.tiroCarta) {
            throw new JuegoException("Ya tiraste una carta en este turno", TipoException.CARTA_EXCEPTION);
        }
        validarCartaElegida(cartaElegida);
        Carta carta = this.jugadorTurno.sacarCarta(cartaElegida);
        this.juego.notificar(Evento.CARTA_TIRADA);
        this.carnaval.agregarCarta(carta);
        this.juego.notificar(Evento.CARTA_AGREGADA_CARNAVAL);
        this.tiroCarta = true;
        this.cartaTirada = carta;
    }

    public void analizarCartasCarnaval(String jugador, List<Integer> cartasElegidas) throws JuegoException {
        validarTurno(jugador);
        if (!this.tiroCarta) {
            throw new JuegoException("Debes tirar una carta antes de elegir cartas del carnaval", TipoException.CARTA_EXCEPTION);
        }
        if (!this.carnaval.puedeAgarrarCarnaval(this.cartaTirada)) {
            throw new JuegoException("La carta tirada: " + this.cartaTirada.toString() + " tiene mayor valor a la cantidad de cartas que hay en el carnaval", TipoException.CARTA_EXCEPTION);
        } else if (this.carnaval.agarroCartasSalvadasCarnaval(this.cartaTirada.getValor(), cartasElegidas)) {
            throw new JuegoException("Elegiste una carta salvada", TipoException.CARTA_EXCEPTION);
        } else if (this.carnaval.faltaAgarrarCartas(this.cartaTirada, cartasElegidas)) {
            throw new JuegoException("Podes seleccionar mas cartas del carnaval", TipoException.CARTA_EXCEPTION);
        } else {
            List<Carta> cartasCarnaval = this.carnaval.getCartas(cartasElegidas);
            for (Carta cartaCarnaval : cartasCarnaval) {
                if (!this.cartaTirada.equalsColor(cartaCarnaval) && cartaCarnaval.getValor() > this.cartaTirada.getValor()) {
                    throw new JuegoException("La carta elegida: " + cartaCarnaval.toString() + " no se puede agarrar", TipoException.CARTA_EXCEPTION);
                }
            }
        }
        asginarCartasCarnaval(jugador, cartasElegidas);
    }

    private void asginarCartasCarnaval(String jugador, List<Integer> cartasElegidas) throws JuegoException {
        List<Carta> cartasCarnaval = this.carnaval.getCartas(cartasElegidas);
        for (Carta cartaCarnaval : cartasCarnaval) {
            if (this.cartaTirada.equalsColor(cartaCarnaval) || cartaCarnaval.getValor() <= this.cartaTirada.getValor()) {
                jugadorTurno.agregarCartaAlAreaDeJuego(cartaCarnaval);
                this.carnaval.sacarCarta(cartaCarnaval);
            }
        }
        this.juego.notificar(Evento.CARTA_AGREGADA_AREA);
        this.indicesCartasElegidas = cartasElegidas;
        this.finTurno(jugador);
    }

    public void finTurno(String jugador) throws JuegoException {
        validarTurno(jugador);
        if (!tiroCarta) {
            throw new JuegoException("Debes tirar una carta antes de finalizar tu turno",TipoException.CARTA_EXCEPTION);
        }
        boolean faltanCartasCarnaval=this.carnaval.faltaAgarrarCartas(this.cartaTirada, indicesCartasElegidas);
        if (faltanCartasCarnaval) {
            throw new JuegoException("Debes elegir cartas del carnaval antes de finalizar turno",TipoException.CARTA_EXCEPTION);
        }
        this.jugadorTurno.agarrarCarta(this.mazo.sacarCarta());
        this.juego.notificar(Evento.FIN_TURNO);
        if (!this.mazo.tieneCartas()){
            juego.notificar(Evento.MAZO_SIN_CARTAS);
        }
        if (esFinDeRonda()){
            this.jugadores.add(this.jugadorTurno);
            this.juego.setUltimaRonda(this.jugadores);
        }
        else {
            this.indicesCartasElegidas=null;
            this.jugadores.add(this.jugadorTurno);
            this.cambiarTurno();
        }
    }

    protected void validarTurno(String jugador) throws JuegoException {
        if (!this.jugadorTurno.getNombre().equals(jugador)) {
            throw new JuegoException("No es tu turno", TipoException.TURNO_INVALIDO);
        }
    }

    protected void validarCartaElegida(int cartaElegida) throws JuegoException {
        if (cartaElegida < 0 || cartaElegida >= this.jugadorTurno.getCartas().size()) {
            throw new JuegoException("La carta elegida no existe", TipoException.CARTA_EXCEPTION);
        }
    }

    protected void cambiarTurno() {
        this.jugadorTurno = this.jugadores.remove();
        this.tiroCarta = false;
        this.juego.notificar(Evento.CAMBIO_TURNO);
    }

    public boolean esFinDeRonda(){
        return  this.jugadorTurno.getArea().tiene6colores() || !this.mazo.tieneCartas();
    }

    public IJugador getJugadorTurno() {
        return this.jugadorTurno;
    }

}
