package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.rmi.RemoteException;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.*;

class UltimaRondaTest {

    Juego juego;

    @BeforeEach
    public void setUp() {
        try {
            Files.deleteIfExists(Path.of("TablaTop"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        juego = new Juego();
    }

    @AfterEach
    public void tearDown() {
        try {
            Files.deleteIfExists(Path.of("TablaTop"));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private Jugador crearJugadorConMano(String nombre, Carta... cartas) {
        Jugador jugador = new Jugador(nombre);
        for (Carta carta : cartas) {
            jugador.agarrarCarta(carta);
        }
        return jugador;
    }

    @Test
    public void probandoConstructorConColaVaciaNoLanzaExcepcion() {
        Queue<Jugador> jugadores = new LinkedList<>();

        assertDoesNotThrow(() -> new UltimaRonda(jugadores, new Carnaval(), new Mazo(), juego.getPartida()));
    }

    @Test
    public void probandoConstructorNoRemueveAlPrimerJugadorDeLaCola() {
        Jugador jugador1 = new Jugador("joaquin");
        Jugador jugador2 = new Jugador("elias");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador1, jugador2));

        new UltimaRonda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        assertEquals(2, jugadores.size());
        assertEquals(jugador1, jugadores.peek());
    }

    @Test
    public void probandoTirarCartaHeredadoAgregaCartaAlCarnaval() throws JuegoException {
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(3, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Carnaval carnaval = new Carnaval();
        UltimaRonda ronda = new UltimaRonda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        assertTrue(jugador.getCartas().isEmpty());
        assertEquals(1, carnaval.getCartas().size());
        assertTrue(carnaval.getCartas().contains(new Carta(3, Color.ROJO)));
    }

    @Test
    public void probandoTirarCartaConIndiceInvalidoLanzaJuegoException() {
        Jugador jugador = new Jugador("joaquin");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        UltimaRonda ronda = new UltimaRonda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0));
        assertEquals("La carta elegida no existe", excepcion.getMessage());
    }

    @Test
    public void probandoFinTurnoSinTirarCartaLanzaJuegoException() {
        Carnaval carnaval = new Carnaval();
        carnaval.agregarCarta(new Carta(0, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin")));
        UltimaRonda ronda = new UltimaRonda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.finTurno(ronda.getJugadorTurno().getNombre()));
        assertEquals("Debes tirar una carta antes de finalizar tu turno", excepcion.getMessage());
    }

    @Test
    public void probandoFinTurnoConCartasFaltantesEnCarnavalLanzaJuegoException() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        carnaval.agregarCarta(new Carta(3, Color.ROJO));
        carnaval.agregarCarta(new Carta(7, Color.ROJO));
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        UltimaRonda ronda = new UltimaRonda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.finTurno(ronda.getJugadorTurno().getNombre()));
        assertEquals("Debes elegir cartas del carnaval antes de finalizar turno", excepcion.getMessage());
    }

    @Test
    public void probandoFinTurnoNoAgregaCartaNuevaALaManoADiferenciaDeRonda() throws JuegoException {
        Jugador jugadorA = crearJugadorConMano("jugadorA", new Carta(0, Color.ROJO));
        Jugador jugadorB = new Jugador("jugadorB");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugadorA, jugadorB));
        Carnaval carnaval = new Carnaval();
        UltimaRonda ronda = new UltimaRonda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        ronda.finTurno(ronda.getJugadorTurno().getNombre());

        // A diferencia de Ronda.finTurno, UltimaRonda.finTurno nunca saca una
        // carta nueva del mazo: en la ultima ronda se juega solo con lo que
        // ya se tiene en mano.
        assertTrue(jugadorA.getCartas().isEmpty());
        assertEquals(jugadorB, ronda.getJugadorTurno());
    }

    @Test
    public void probandoEsFinDeRondaComparaProximoJugadorConPrimerJugador() {
        Jugador jugadorA = new Jugador("jugadorA");
        Jugador jugadorB = new Jugador("jugadorB");
        Jugador jugadorC = new Jugador("jugadorC");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugadorA, jugadorB, jugadorC));
        UltimaRonda ronda = new UltimaRonda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        ronda.cambiarTurno();
        assertFalse(ronda.esFinDeRonda());

        ronda.getJugadores().add(jugadorA);
        ronda.cambiarTurno();
        assertFalse(ronda.esFinDeRonda());

        ronda.getJugadores().add(jugadorB);
        ronda.cambiarTurno();
        assertTrue(ronda.esFinDeRonda());
    }

    @Test
    public void probandoFlujoCompletoDeUltimaRondaConDosJugadoresTerminaLlamandoRondaDescarte() throws JuegoException, RemoteException {
        Jugador jugadorA = crearJugadorConMano("jugadorA", new Carta(0, Color.ROJO));
        Jugador jugadorB = crearJugadorConMano("jugadorB", new Carta(0, Color.AZUL));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugadorA, jugadorB));
        Carnaval carnaval = new Carnaval();
        UltimaRonda ronda = new UltimaRonda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        ronda.agarrarCartasCarnaval(ronda.getJugadorTurno().getNombre(), List.of());
        assertFalse(jugadorA.tiene6colores());
        assertEquals(jugadorB, ronda.getJugadorTurno());

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        ronda.agarrarCartasCarnaval(ronda.getJugadorTurno().getNombre(), List.of(0));

        assertEquals(1, jugadorB.getCantidadCartasColor(Color.ROJO));
        assertTrue(jugadorA.getCartas().isEmpty());
        assertTrue(jugadorB.getCartas().isEmpty());
        assertEquals(jugadorA, juego.getPartida().getJugadorTurno());
    }

    @Test
    public void probandoFinTurnoFueraDeTurnoLanzaExcepcion() {
        Carnaval carnaval = new Carnaval();
        carnaval.agregarCarta(new Carta(1, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin"), new Jugador("elias")));
        UltimaRonda ronda = new UltimaRonda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.setTiroCarta(true);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.finTurno("elias"));

        assertEquals("No es tu turno", excepcion.getMessage());
        assertEquals("joaquin", ronda.getJugadorTurno().getNombre());
    }

    @Test
    public void probandoFinTurnoSinTirarConCarnavalVacioLanzaJuegoException() {
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin")));
        UltimaRonda ronda = new UltimaRonda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.finTurno(ronda.getJugadorTurno().getNombre()));
        assertEquals("Debes tirar una carta antes de finalizar tu turno", excepcion.getMessage());
    }
}
