package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;
import ar.unlu.edu.mvc.exceptions.TipoException;

import java.io.Serial;
import java.io.Serializable;
import java.util.Queue;

public class UltimaRonda extends Ronda implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Jugador primerJugadorRonda;

    public UltimaRonda(Queue<Jugador> jugadores, Carnaval carnaval, Mazo mazo, Partida partida){
        super(jugadores,carnaval,mazo,partida);
        this.primerJugadorRonda=this.jugadores.peek();
    }


    @Override
    public void finTurno(String jugador) throws JuegoException {
        validarTurno(jugador);
        if (!this.tiroCarta) {
            throw new JuegoException("Debes tirar una carta antes de finalizar tu turno", TipoException.CARTA_EXCEPTION);
        }
        if (this.carnaval.hayCartasParaAgarrar(this.cartaTirada)) {
            throw new JuegoException("Debes elegir cartas del carnaval antes de finalizar turno", TipoException.CARTA_EXCEPTION);
        }
        this.partida.notificar(Evento.FIN_TURNO);
        if (esFinDeRonda()) {
            this.jugadores.add(this.jugadorTurno);
            this.partida.setRondaDescarte(this.jugadores);
        }
        else {
            this.jugadores.add(this.jugadorTurno);
            this.cambiarTurno();
        }
    }

    @Override
    public boolean esFinDeRonda(){
        return  this.primerJugadorRonda.equals(this.jugadores.peek());
    }

    @Override
    public void notificarCarga() {
        this.partida.notificar(Evento.ULTIMA_RONDA);
        super.notificarCarga();
    }
}
