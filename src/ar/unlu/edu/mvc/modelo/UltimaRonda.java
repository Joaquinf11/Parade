package ar.unlu.edu.mvc.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Queue;

public class UltimaRonda extends Ronda implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final Jugador primerJugadorRonda;

    public UltimaRonda(Queue<Jugador> jugadores, Carnaval carnaval, Mazo mazo, Partida partida){
        super(jugadores,carnaval,mazo,partida);
        this.primerJugadorRonda = getJugadores().peek();
    }


    @Override
    protected void agarrarCartaMazo() {
    }

    @Override
    protected void pasarASiguienteRonda() {
        getPartida().setRondaDescarte(getJugadores());
    }

    @Override
    public boolean esFinDeRonda(){
        return this.primerJugadorRonda.equals(getJugadores().peek());
    }

    @Override
    public void notificarCarga() {
        getPartida().notificar(Evento.ULTIMA_RONDA);
        super.notificarCarga();
    }
}
