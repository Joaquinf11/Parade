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
        this.primerJugadorRonda=this.jugadores.peek();
    }


    @Override
    protected void agarrarCartaMazo() {
    }

    @Override
    protected void pasarASiguienteRonda() {
        this.partida.setRondaDescarte(this.jugadores);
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
