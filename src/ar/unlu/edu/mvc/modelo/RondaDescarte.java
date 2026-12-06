package ar.unlu.edu.mvc.modelo;


import ar.unlu.edu.mvc.exceptions.JuegoException;
import ar.unlu.edu.mvc.exceptions.TipoException;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Queue;

public class RondaDescarte extends Ronda implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final int turnosTotales;
    private int turnosJugados;


    public RondaDescarte(Queue<Jugador> jugadores, Carnaval carnaval, Mazo mazo, Partida partida) {
        super(jugadores, carnaval, mazo, partida);
        this.turnosTotales = 2 * jugadores.size();
        this.turnosJugados = 0;
    }

    @Override
    public void tirarCarta(String jugador, int cartaElegida) throws JuegoException {
        validarPartidaEnCurso();
        validarTurno(jugador);
        validarCartaElegida(cartaElegida);
        this.jugadorTurno.sacarCarta(cartaElegida);
        partida.notificar(Evento.CARTA_DESCARTADA);
        this.tiroCarta=true;
        this.finTurno(jugador);
    }

    @Override
    public void finTurno(String jugador) throws JuegoException {
        validarPartidaEnCurso();
        validarTurno(jugador);
        if (tiroCarta) {
            this.turnosJugados++;
            this.partida.notificar(Evento.FIN_TURNO);
            if (esFinDeRonda()) {
                this.partida.finPartida();
            }
            else{
                this.jugadores.add(this.jugadorTurno);
                this.cambiarTurno();
            }
        }
        else {
            throw new JuegoException("Debes tirar una carta antes de finalizar tu turno", TipoException.CARTA_EXCEPTION);
        }
    }

    @Override
    public void analizarCartasCarnaval(String jugador, List<Integer> cartasElegidas) throws JuegoException {
        throw new JuegoException("En la ronda de descarte no se agarran cartas del carnaval", TipoException.CARTA_EXCEPTION);
    }

    private void validarPartidaEnCurso() throws JuegoException {
        if (esFinDeRonda()) {
            throw new JuegoException("La partida ya termino", TipoException.CARTA_EXCEPTION);
        }
    }

    @Override
    public boolean esFinDeRonda(){
        return this.turnosJugados == this.turnosTotales;
    }

    @Override
    public void notificarCarga() {
        this.partida.notificar(Evento.RONDA_DESCARTE);
        super.notificarCarga();
    }

}