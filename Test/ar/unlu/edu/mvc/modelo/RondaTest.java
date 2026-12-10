package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.*;

class RondaTest {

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

    private void vaciarMazo(Mazo mazo) {
        while (mazo.tieneCartas()) {
            mazo.sacarCarta();
        }
    }

    @Test
    public void probandoCambiarTurnoConColaVaciaLanzaNoSuchElementException() {
        Queue<Jugador> jugadores = new LinkedList<>();
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        assertThrows(NoSuchElementException.class, ronda::cambiarTurno);
    }

    @Test
    public void probandoCambiarTurnoAsignaJugadorYLoQuitaDeLaCola() {
        Jugador jugador = new Jugador("joaquin");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        ronda.cambiarTurno();

        assertEquals(jugador, ronda.getJugadorTurno());
        assertTrue(jugadores.isEmpty());
    }

    @Test
    public void probandoGetJugadorTurnoEsNullAntesDeCambiarTurno() {
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin")));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        assertNull(ronda.getJugadorTurno());
    }

    @Test
    public void probandoTirarCartaAntesDeCambiarTurnoLanzaNullPointerException() {
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin")));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());

        assertThrows(NullPointerException.class, () -> ronda.tirarCarta("joaquin", 0));
    }

    @Test
    public void probandoTirarCartaConIndiceInvalidoLanzaJuegoException() {
        Jugador jugador = new Jugador("joaquin");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0));
        assertEquals("La carta elegida no existe", excepcion.getMessage());
    }

    @Test
    public void probandoTirarCartaConIndiceValidoAgregaCartaAlCarnavalYLaSacaDeLaMano() throws JuegoException {
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(3, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Carnaval carnaval = new Carnaval();
        Ronda ronda = new Ronda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        assertTrue(jugador.getCartas().isEmpty());
        assertEquals(1, carnaval.getCartas().size());
        assertTrue(carnaval.getCartas().contains(new Carta(3, Color.ROJO)));
    }

    @Test
    public void probandoAnalizarCartasCarnavalConCartaTiradaDeMayorValorLanzaJuegoException() throws JuegoException {
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(5, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Carnaval carnaval = new Carnaval();
        Ronda ronda = new Ronda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.agarrarCartasCarnaval(ronda.getJugadorTurno().getNombre(), List.of()));
        assertEquals("La carta tirada: ROJO,5 tiene mayor valor a la cantidad de cartas que hay en el carnaval", excepcion.getMessage());
    }

    @Test
    public void probandoAnalizarCartasCarnavalConCartasElegidasNullLanzaNullPointerException() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        carnaval.agregarCarta(new Carta(9, Color.AZUL));
        carnaval.agregarCarta(new Carta(9, Color.AMARILLO));
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(1, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        // La carta tirada supera el chequeo de puedeAgarrarCarnaval, pero al ser
        // cartasElegidas null, validarEleccion explota con NPE en vez
        // de propagar la JuegoException que uno esperaria.
        assertThrows(NullPointerException.class, () -> ronda.agarrarCartasCarnaval(ronda.getJugadorTurno().getNombre(), null));
    }

    @Test
    public void probandoAnalizarCartasCarnavalConCartaSalvadaElegidaLanzaJuegoException() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        carnaval.agregarCarta(new Carta(0, Color.VIOLETA));
        carnaval.agregarCarta(new Carta(0, Color.NEGRO));
        carnaval.agregarCarta(new Carta(0, Color.VERDE));
        carnaval.agregarCarta(new Carta(0, Color.AMARILLO));
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(2, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.agarrarCartasCarnaval(ronda.getJugadorTurno().getNombre(), List.of(3)));
        assertEquals("Elegiste una carta salvada", excepcion.getMessage());
    }

    @Test
    public void probandoAnalizarCartasCarnavalConCartasFaltantesLanzaJuegoException() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        carnaval.agregarCarta(new Carta(3, Color.ROJO));
        carnaval.agregarCarta(new Carta(7, Color.ROJO));
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.agarrarCartasCarnaval(ronda.getJugadorTurno().getNombre(), List.of()));
        assertEquals("Podes seleccionar mas cartas del carnaval", excepcion.getMessage());
    }

    @Test
    public void probandoAnalizarCartasCarnavalCasoFelizAgregaCartasAlAreaYLasSacaDelCarnaval() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        carnaval.agregarCarta(new Carta(3, Color.ROJO));
        carnaval.agregarCarta(new Carta(7, Color.ROJO));
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        ronda.agarrarCartasCarnaval(ronda.getJugadorTurno().getNombre(), List.of(0, 1));

        assertEquals(2, jugador.getCantidadCartasColor(Color.ROJO));
        assertEquals(1, carnaval.getCartas().size());
        assertTrue(carnaval.getCartas().contains(new Carta(0, Color.ROJO)));
        assertEquals(1, jugador.getCartas().size());
    }

    @Test
    public void probandoFinTurnoSinTirarCartaAntesLanzaJuegoException() {
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin")));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.finTurno(ronda.getJugadorTurno().getNombre()));
        assertEquals("Debes tirar una carta antes de finalizar tu turno", excepcion.getMessage());
    }

    @Test
    public void probandoFinTurnoConMazoVacioAgregaCartaNullALaMano() throws JuegoException {
        Mazo mazo = new Mazo();
        vaciarMazo(mazo);
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), mazo, juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        ronda.finTurno(ronda.getJugadorTurno().getNombre());

        assertThrows(NullPointerException.class, jugador::getCartas);
    }

    @Test
    public void probandoEsFinDeRondaPorSeisColores() {
        Jugador jugador = new Jugador("joaquin");
        for (Color color : Color.values()) {
            jugador.agregarCartaAlAreaDeJuego(new Carta(0, color));
        }
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        assertTrue(ronda.esFinDeRonda());
    }

    @Test
    public void probandoEsFinDeRondaPorMazoVacio() {
        Mazo mazo = new Mazo();
        vaciarMazo(mazo);
        Jugador jugador = new Jugador("joaquin");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), mazo, juego.getPartida());
        ronda.cambiarTurno();

        assertTrue(ronda.esFinDeRonda());
    }

    @Test
    public void probandoEsFinDeRondaFalseSinCondicionesCumplidas() {
        Jugador jugador = new Jugador("joaquin");
        jugador.agregarCartaAlAreaDeJuego(new Carta(0, Color.ROJO));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        assertFalse(ronda.esFinDeRonda());
    }

    @Test
    public void probandoFinTurnoNormalCambiaDeJugadorSiguiendoElOrdenDeLaCola() throws JuegoException {
        Jugador jugador1 = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Jugador jugador2 = new Jugador("elias");
        Queue<Jugador> jugadores = new LinkedList<>(List.of(jugador1, jugador2));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        ronda.finTurno(ronda.getJugadorTurno().getNombre());

        assertEquals(jugador2, ronda.getJugadorTurno());
        assertEquals(1, jugador1.getCartas().size());
    }

    @Test
    public void probandoFinTurnoSinTirarEnSegundoTurnoLanzaJuegoException() throws JuegoException {
        Jugador ana = crearJugadorConMano("ana", new Carta(0, Color.ROJO));
        Jugador beto = crearJugadorConMano("beto", new Carta(5, Color.AZUL));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(ana, beto));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);   // Ana tira un 0: no tiene que llevarse nada del carnaval
        ronda.finTurno(ronda.getJugadorTurno().getNombre());      // pasa el turno a Beto

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.finTurno(ronda.getJugadorTurno().getNombre()));
        assertEquals("Debes tirar una carta antes de finalizar tu turno", excepcion.getMessage());
        assertEquals(beto, ronda.getJugadorTurno());
        assertEquals(1, beto.getCartas().size());
    }

    @Test
    public void probandoTirarDosCartasEnElMismoTurnoLanzaJuegoException() throws JuegoException {
        Jugador ana = crearJugadorConMano("ana", new Carta(0, Color.ROJO), new Carta(0, Color.AZUL));
        Queue<Jugador> jugadores = new LinkedList<>(List.of(ana));
        Carnaval carnaval = new Carnaval();
        Ronda ronda = new Ronda(jugadores, carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0));
        assertEquals("Ya tiraste una carta en este turno", excepcion.getMessage());
        assertEquals(1, carnaval.getCartas().size());
        assertEquals(1, ana.getCartas().size());
    }

    @Test
    public void probandoValidarTurnoSoloAceptaAlJugadorDelTurno() {
        Queue<Jugador> jugadores = new LinkedList<>(List.of(new Jugador("joaquin"), new Jugador("elias")));
        Ronda ronda = new Ronda(jugadores, new Carnaval(), new Mazo(), juego.getPartida());
        ronda.cambiarTurno();

        assertDoesNotThrow(() -> ronda.validarTurno("joaquin"));
        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.validarTurno("elias"));
        assertEquals("No es tu turno", excepcion.getMessage());
    }

    private Ronda rondaConCartaTirada(Carnaval carnaval, Jugador jugador) throws JuegoException {
        carnaval.agregarCarta(new Carta(3, Color.ROJO));
        carnaval.agregarCarta(new Carta(7, Color.ROJO));
        Ronda ronda = new Ronda(new LinkedList<>(List.of(jugador)), carnaval, new Mazo(), juego.getPartida());
        ronda.cambiarTurno();
        ronda.tirarCarta(ronda.getJugadorTurno().getNombre(), 0);
        return ronda;
    }

    @Test
    public void probandoAnalizarCartasCarnavalConIndiceRepetidoLanzaJuegoExceptionSinTocarNada() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Ronda ronda = rondaConCartaTirada(carnaval, jugador);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.agarrarCartasCarnaval("joaquin", List.of(0, 0)));

        assertEquals("No podes elegir la misma carta dos veces", excepcion.getMessage());
        assertEquals(0, jugador.getCantidadCartasEnArea());
        assertEquals(3, carnaval.getCartas().size());
        assertEquals(jugador, ronda.getJugadorTurno());
    }

    @Test
    public void probandoAnalizarCartasCarnavalConIndiceFueraDeRangoLanzaJuegoException() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Ronda ronda = rondaConCartaTirada(carnaval, jugador);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.agarrarCartasCarnaval("joaquin", List.of(0, 1, 5)));

        assertEquals("La carta elegida del carnaval no existe", excepcion.getMessage());
        assertEquals(3, carnaval.getCartas().size());
    }

    @Test
    public void probandoAnalizarCartasCarnavalConLaCartaTiradaLanzaJuegoException() throws JuegoException {
        Carnaval carnaval = new Carnaval();
        Jugador jugador = crearJugadorConMano("joaquin", new Carta(0, Color.ROJO));
        Ronda ronda = rondaConCartaTirada(carnaval, jugador);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> ronda.agarrarCartasCarnaval("joaquin", List.of(0, 1, 2)));

        assertEquals("Elegiste una carta salvada", excepcion.getMessage());
        assertEquals(0, jugador.getCantidadCartasEnArea());
    }
}
