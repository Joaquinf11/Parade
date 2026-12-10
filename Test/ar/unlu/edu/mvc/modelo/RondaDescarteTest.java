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
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.*;

class RondaDescarteTest {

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

        assertDoesNotThrow(() -> new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida()));
    }

    @Test
    public void probandoConstructorNoRemueveAlPrimerJugadorDeLaCola() {
        Jugador jugador1 = new Jugador("joaquin");
        Jugador jugador2 = new Jugador("elias");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador1, jugador2));

        new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        assertEquals(2, jugadores.size());
        assertEquals(jugador1, jugadores.peek());
    }

    @Test
    public void probandoTirarCartaAntesDeCambiarTurnoLanzaNullPointerException() {
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin")));
        RondaDescarte ronda = new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        assertThrows(NullPointerException.class, () -> ronda.tirarCarta("joaquin", 0));
    }

    @Test
    public void probandoTirarCartaConManoVaciaLanzaJuegoException() {
        Jugador jugador = new Jugador("joaquin");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        RondaDescarte ronda = new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0));
        assertEquals("La carta elegida no existe", excepcion.getMessage());
    }

    @Test
    public void probandoTirarCartaConIndiceValidoQuitaLaCartaDeLaManoYSePierde() throws JuegoException {
        Jugador jugador1 = crearJugadorConMano("joaquin", new Carta(3, Color.ROJO));
        Jugador jugador2 = new Jugador("elias");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador1, jugador2));
        Carnaval carnaval = new Carnaval();
        RondaDescarte ronda = new RondaDescarte(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        assertTrue(jugador1.getCartas().isEmpty());
        assertTrue(carnaval.getCartas().isEmpty());
    }

    @Test
    public void probandoEsFinDeRondaCuentaCuatroTurnosTotalesParaDosJugadores() throws JuegoException, RemoteException {
        // Se necesita poblar la lista interna de jugadores de Juego para que
        // juego.finJuego() (llamado dentro de finTurno cuando termina la
        // ronda de descarte) no explote con NoSuchElementException al buscar
        // el primer jugador en evaluarAreaDeJuego().
        juego.agregarJugador("dummy1");
        juego.agregarJugador("dummy2");

        Jugador jugadorA = crearJugadorConMano("jugadorA", new Carta(0, Color.ROJO), new Carta(1, Color.AZUL));
        Jugador jugadorB = crearJugadorConMano("jugadorB", new Carta(2, Color.VERDE), new Carta(3, Color.NEGRO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugadorA, jugadorB));
        RondaDescarte ronda = new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        assertEquals(jugadorA, ronda.getJugadorTurno());

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        assertEquals(jugadorB, ronda.getJugadorTurno());

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        assertEquals(jugadorA, ronda.getJugadorTurno());

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        assertEquals(jugadorB, ronda.getJugadorTurno());

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        assertEquals(jugadorB, ronda.getJugadorTurno());
        assertEquals(List.of(jugadorA, jugadorB), List.copyOf(jugadores));
    }

    @Test
    public void probandoConTresJugadoresTodosDescartanDosCartas() throws JuegoException, RemoteException {
        juego.agregarJugador("dummy1");
        juego.agregarJugador("dummy2");
        Jugador jugadorA = crearJugadorConMano("jugadorA", new Carta(0, Color.ROJO), new Carta(1, Color.AZUL));
        Jugador jugadorB = crearJugadorConMano("jugadorB", new Carta(2, Color.VERDE), new Carta(3, Color.NEGRO));
        Jugador jugadorC = crearJugadorConMano("jugadorC", new Carta(4, Color.AMARILLO), new Carta(5, Color.VIOLETA));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugadorA, jugadorB, jugadorC));
        RondaDescarte ronda = new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        for (int turno = 0; turno < 5; turno++) {
            ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        }

        assertEquals(jugadorC, ronda.getJugadorTurno());
        assertEquals(1, jugadorC.getCartas().size());

        ronda.tirarCarta(jugadorC.getNombre(), 0);

        assertTrue(jugadorA.getCartas().isEmpty());
        assertTrue(jugadorB.getCartas().isEmpty());
        assertTrue(jugadorC.getCartas().isEmpty());
    }

    @Test
    public void probandoAnalizarCartasCarnavalEnRondaDescarteLanzaExcepcion() {
        Jugador jugadorA = crearJugadorConMano("jugadorA", new Carta(0, Color.ROJO));
        Jugador jugadorB = crearJugadorConMano("jugadorB", new Carta(2, Color.VERDE));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugadorA, jugadorB));
        RondaDescarte ronda = new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.agarrarCartasCarnaval("jugadorA", List.of(0)));

        assertEquals("En la ronda de descarte no se agarran cartas del carnaval", excepcion.getMessage());
        assertEquals(1, jugadorA.getCartas().size());
        assertEquals(jugadorA, ronda.getJugadorTurno());
    }

    @Test
    public void probandoTirarCartaFueraDeTurnoLanzaExcepcion() {
        Jugador joaquin = crearJugadorConMano("joaquin", new Carta(1, Color.ROJO));
        Jugador elias = crearJugadorConMano("elias", new Carta(2, Color.AZUL));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(joaquin, elias));
        RondaDescarte ronda = new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.tirarCarta("elias", 0));

        assertEquals("No es tu turno", excepcion.getMessage());
        assertEquals("joaquin", ronda.getJugadorTurno().getNombre());
        assertEquals(1, joaquin.getCartas().size());
        assertEquals(1, elias.getCartas().size());
    }

    @Test
    public void probandoFinTurnoFueraDeTurnoLanzaExcepcion() {
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin"), new Jugador("elias")));
        RondaDescarte ronda = new RondaDescarte(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.setTiroCarta(true);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.finTurno("elias"));

        assertEquals("No es tu turno", excepcion.getMessage());
        assertEquals("joaquin", ronda.getJugadorTurno().getNombre());
    }
}
