package ar.unlu.edu.mvc.modelo;

import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JugadorTest {

    Jugador jugador = new Jugador("joaquin");


    @Test
    public void probandoConstructorConNombreNuloNoLanzaExcepcion() {
        Jugador jugadorSinNombre = assertDoesNotThrow(() -> new Jugador(null));
        assertNull(jugadorSinNombre.getNombre());
    }

    @Test
    public void probandoConstructorConNombreVacio() {
        Jugador jugadorVacio = new Jugador("");
        assertEquals("", jugadorVacio.getNombre());
    }

    @Test
    public void probandoGetNombre() {
        assertEquals("joaquin", jugador.getNombre());
    }

    @Test
    public void probandoEstadoInicial() {
        assertEquals(0, jugador.getPuntos());
        assertEquals(0, jugador.getVictorias());
        assertTrue(jugador.getCartas().isEmpty());
        assertEquals(0, jugador.getCantidadCartasEnArea());
    }

    @Test
    public void probandoGetCantidadCartasColorCuentaSoloEseColor() {
        jugador.agregarCartaAlAreaDeJuego(new Carta(5, Color.ROJO));
        jugador.agregarCartaAlAreaDeJuego(new Carta(2, Color.ROJO));
        jugador.agregarCartaAlAreaDeJuego(new Carta(3, Color.AZUL));

        assertEquals(2, jugador.getCantidadCartasColor(Color.ROJO));
        assertEquals(1, jugador.getCantidadCartasColor(Color.AZUL));
        assertEquals(0, jugador.getCantidadCartasColor(Color.VERDE));
    }

    @Test
    public void probandoAgarrarCartaAgregaAMano() {
        Carta carta = new Carta(3, Color.AZUL);
        jugador.agarrarCarta(carta);
        assertEquals(1, jugador.getCartas().size());
        assertEquals(carta, jugador.getCartas().get(0));
    }

    @Test
    public void probandoAgarrarCartaNulaNoLanzaExcepcion() {
        assertDoesNotThrow(() -> jugador.agarrarCarta(null));
    }

    @Test
    public void probandoGetCartasConCartaNulaEnManoLanzaExcepcion() {
        jugador.agarrarCarta(null);
        assertThrows(NullPointerException.class, () -> jugador.getCartas());
    }

    @Test
    public void probandoSacarCartaCasoFeliz() {
        Carta carta1 = new Carta(3, Color.ROJO);
        Carta carta2 = new Carta(5, Color.AZUL);
        jugador.agarrarCarta(carta1);
        jugador.agarrarCarta(carta2);

        Carta resultado = jugador.sacarCarta(0);

        assertEquals(carta1, resultado);
        assertEquals(1, jugador.getCartas().size());
        assertEquals(carta2, jugador.getCartas().get(0));
    }

    @Test
    public void probandoSacarCartaIndiceNegativoLanzaExcepcion() {
        jugador.agarrarCarta(new Carta(3, Color.ROJO));
        assertThrows(IndexOutOfBoundsException.class, () -> jugador.sacarCarta(-1));
    }

    @Test
    public void probandoSacarCartaIndiceFueraDeRangoLanzaExcepcion() {
        assertThrows(IndexOutOfBoundsException.class, () -> jugador.sacarCarta(0));
    }

    @Test
    public void probandoAgregarCartaAlAreaDeJuego() {
        Carta carta = new Carta(4, Color.VIOLETA);
        jugador.agregarCartaAlAreaDeJuego(carta);
        assertEquals(1, jugador.getCantidadCartasEnArea());
    }

    @Test
    public void probandoAgregarCartaNulaAlAreaLanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> jugador.agregarCartaAlAreaDeJuego(null));
    }

    @Test
    public void probandoSumarPuntosNoEsAcumulativo() {
        jugador.agregarCartaAlAreaDeJuego(new Carta(3, Color.ROJO));
        jugador.sumarPuntos();
        assertEquals(-3, jugador.getPuntos());

        jugador.agregarCartaAlAreaDeJuego(new Carta(2, Color.AZUL));
        jugador.sumarPuntos();
        assertEquals(-5, jugador.getPuntos());
    }

    @Test
    public void probandoGetCartasEsInmutable() {
        jugador.agarrarCarta(new Carta(2, Color.NEGRO));
        List<Carta> cartas = jugador.getCartas();
        assertThrows(UnsupportedOperationException.class, () -> cartas.add(new Carta(1, Color.ROJO)));
    }

    @Test
    public void probandoGetCartasArea() {
        Carta carta = new Carta(7, Color.AMARILLO);
        jugador.agregarCartaAlAreaDeJuego(carta);
        Collection<List<Carta>> cartasArea = jugador.getCartasArea();
        assertEquals(1, cartasArea.size());
        assertTrue(cartasArea.iterator().next().contains(carta));
    }

    @Test
    public void probandoAgregarCartasEnManoAlAreaVaciaLaManoYLasPasaAlArea() {
        jugador.agarrarCarta(new Carta(3, Color.ROJO));
        jugador.agarrarCarta(new Carta(5, Color.AZUL));

        jugador.agregarCartasEnManoAlArea();

        assertTrue(jugador.getCartas().isEmpty());
        assertEquals(2, jugador.getCantidadCartasEnArea());
        assertEquals(1, jugador.getCantidadCartasColor(Color.ROJO));
        assertEquals(1, jugador.getCantidadCartasColor(Color.AZUL));
    }

    @Test
    public void probandoAgregarCartasEnManoAlAreaConManoVaciaNoCambiaElArea() {
        jugador.agregarCartasEnManoAlArea();

        assertTrue(jugador.getCartas().isEmpty());
        assertEquals(0, jugador.getCantidadCartasEnArea());
    }

    @Test
    public void probandoResetNuevoJuegoReiniciaEstado() {
        jugador.agregarCartaAlAreaDeJuego(new Carta(4, Color.VERDE));
        jugador.sumarPuntos();
        jugador.agarrarCarta(new Carta(1, Color.NEGRO));

        jugador.resetNuevoJuego();

        assertEquals(0, jugador.getPuntos());
        assertEquals(0, jugador.getCantidadCartasEnArea());
        assertEquals(0, jugador.getCantidadCartasColor(Color.VERDE));
        assertTrue(jugador.getCartas().isEmpty());
    }

    @Test
    public void probandoResetNuevoJuegoNoReseteaVictorias() {
        jugador.sumarVictoria();
        jugador.sumarVictoria();
        jugador.resetNuevoJuego();
        assertEquals(2, jugador.getVictorias());
    }

    @Test
    public void probandoSumarVictoriaVariasVeces() {
        jugador.sumarVictoria();
        jugador.sumarVictoria();
        jugador.sumarVictoria();
        assertEquals(3, jugador.getVictorias());
    }

    @Test
    public void probandoEqualsMismaInstancia() {
        assertEquals(jugador, jugador);
    }

    @Test
    public void probandoEqualsMismoNombreDistintoEstado() {
        Jugador otro = new Jugador("joaquin");
        otro.sumarVictoria();
        otro.agregarCartaAlAreaDeJuego(new Carta(3, Color.ROJO));
        assertEquals(jugador, otro);
    }

    @Test
    public void probandoEqualsNombresDistintos() {
        Jugador otro = new Jugador("elias");
        assertNotEquals(jugador, otro);
    }

    @Test
    public void probandoEqualsConNull() {
        assertNotEquals(jugador, null);
    }

    @Test
    public void probandoEqualsConOtraClase() {
        assertNotEquals(jugador, "joaquin");
    }

    @Test
    public void probandoEqualsConNombreNuloLanzaExcepcion() {
        Jugador jugadorSinNombre = new Jugador(null);
        Jugador otro = new Jugador("joaquin");
        assertThrows(NullPointerException.class, () -> jugadorSinNombre.equals(otro));
    }

    @Test
    public void probandoPonerCartasBocaAbajoYListarCartasDadasVuelta() {
        jugador.agregarCartaAlAreaDeJuego(new Carta(3, Color.ROJO));
        jugador.agregarCartaAlAreaDeJuego(new Carta(4, Color.ROJO));

        jugador.ponerCartasBocaAbajo(Color.ROJO);

        List<String> dadasVuelta = jugador.listarCartasDadasVuelta();
        assertEquals(1, dadasVuelta.size());
        assertEquals("ROJO,2", dadasVuelta.get(0));
        assertEquals(2, jugador.getCantidadCartasEnArea());
    }

    @Test
    public void probandoTiene6coloresDelegaEnElArea() {
        Jugador jugador = new Jugador("joaquin");
        assertFalse(jugador.tiene6colores());

        for (Color color : Color.values()) {
            jugador.agregarCartaAlAreaDeJuego(new Carta(1, color));
        }

        assertTrue(jugador.tiene6colores());
    }
}
