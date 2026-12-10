package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CarnavalTest {
    Carnaval carnaval;

    @BeforeEach
    public void setUp() {
        carnaval = new Carnaval();
    }

    @Test
    public void probandoGetCartasDevuelveCopiaInmutable() {
        carnaval.agregarCarta(new Carta(1, Color.ROJO));
        List<Carta> cartas = carnaval.getCartas();

        assertThrows(UnsupportedOperationException.class, () -> cartas.add(new Carta(2, Color.AZUL)));
    }

    @Test
    public void probandoGetCartasVaciaDevuelveListaVacia() {
        assertTrue(carnaval.getCartas().isEmpty());
    }

//    @Test
//    public void probandoAgregarCartaNullNoExplota() {
//        carnaval.agregarCarta(null);
//            System.out.printf(carnaval.getCartas().getFirst().toString());
//        assertEquals(1, carnaval.getCartas().size());
//        assertNull(carnaval.getCartas().get(0));
//    }

    @Test
    public void probandoValidarEleccionConTiradaDeValorMenorAlTamanoNoLanzaExcepcion() {
        carnaval.agregarCarta(new Carta(0, Color.ROJO));
        Carta tirada = new Carta(1, Color.AZUL);
        carnaval.agregarCarta(tirada);

        assertDoesNotThrow(() -> carnaval.validarEleccion(tirada, List.of()));
    }

    @Test
    public void probandoValidarEleccionConTiradaDeValorIgualAlTamanoLanzaJuegoException() {
        carnaval.agregarCarta(new Carta(0, Color.ROJO));
        Carta tirada = new Carta(2, Color.AZUL);
        carnaval.agregarCarta(tirada);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> carnaval.validarEleccion(tirada, List.of()));
        assertEquals("La carta tirada: AZUL,2 tiene mayor valor a la cantidad de cartas que hay en el carnaval", excepcion.getMessage());
    }

    @Test
    public void probandoValidarEleccionConCartaTiradaNullLanzaExcepcion() {
        carnaval.agregarCarta(new Carta(0, Color.ROJO));

        assertThrows(NullPointerException.class, () -> carnaval.validarEleccion(null, List.of()));
    }

    private Carta armarCarnavalConTirada() {
        carnaval.agregarCarta(new Carta(1, Color.ROJO));
        carnaval.agregarCarta(new Carta(8, Color.AZUL));
        carnaval.agregarCarta(new Carta(7, Color.VERDE));
        carnaval.agregarCarta(new Carta(9, Color.NEGRO));
        carnaval.agregarCarta(new Carta(3, Color.AMARILLO));
        Carta tirada = new Carta(2, Color.VERDE);
        carnaval.agregarCarta(tirada);
        return tirada;
    }

    private void assertEleccionInvalida(Carta tirada, List<Integer> elegidas, String mensaje) {
        JuegoException excepcion = assertThrows(JuegoException.class, () -> carnaval.validarEleccion(tirada, elegidas));
        assertEquals(mensaje, excepcion.getMessage());
    }

    @Test
    public void probandoValidarEleccionConTodasLasCartasObligatoriasNoLanzaExcepcion() {
        Carta tirada = armarCarnavalConTirada();

        assertDoesNotThrow(() -> carnaval.validarEleccion(tirada, List.of(0, 2)));
        assertDoesNotThrow(() -> carnaval.validarEleccion(tirada, List.of(2, 0)));
    }

    @Test
    public void probandoValidarEleccionConCartasFaltantesLanzaJuegoException() {
        Carta tirada = armarCarnavalConTirada();

        assertEleccionInvalida(tirada, List.of(0), "Podes seleccionar mas cartas del carnaval");
        assertEleccionInvalida(tirada, List.of(), "Podes seleccionar mas cartas del carnaval");
    }

    @Test
    public void probandoValidarEleccionConCartaSalvadaLanzaJuegoException() {
        Carta tirada = armarCarnavalConTirada();

        assertEleccionInvalida(tirada, List.of(0, 2, 3), "Elegiste una carta salvada");
    }

    @Test
    public void probandoValidarEleccionConLaCartaTiradaLanzaJuegoException() {
        Carta tirada = armarCarnavalConTirada();

        assertEleccionInvalida(tirada, List.of(0, 2, 5), "Elegiste una carta salvada");
        assertEleccionInvalida(tirada, List.of(0, 5), "Elegiste una carta salvada");
    }

    @Test
    public void probandoValidarEleccionConCartaQueNoSePuedeAgarrarLanzaJuegoException() {
        Carta tirada = armarCarnavalConTirada();

        assertEleccionInvalida(tirada, List.of(0, 1, 2), "La carta elegida: AZUL,8 no se puede agarrar");
    }

    @Test
    public void probandoValidarEleccionConIndiceRepetidoLanzaJuegoException() {
        Carta tirada = armarCarnavalConTirada();

        assertEleccionInvalida(tirada, List.of(0, 0, 2), "No podes elegir la misma carta dos veces");
        assertEleccionInvalida(tirada, List.of(2, 2), "No podes elegir la misma carta dos veces");
    }

    @Test
    public void probandoValidarEleccionConIndiceFueraDeRangoLanzaJuegoException() {
        Carta tirada = armarCarnavalConTirada();

        assertEleccionInvalida(tirada, List.of(6), "La carta elegida del carnaval no existe");
        assertEleccionInvalida(tirada, List.of(-1), "La carta elegida del carnaval no existe");
    }

    @Test
    public void probandoValidarEleccionConCartaTiradaDeMayorValorLanzaJuegoException() {
        carnaval.agregarCarta(new Carta(1, Color.ROJO));
        Carta tirada = new Carta(5, Color.AZUL);
        carnaval.agregarCarta(tirada);

        assertEleccionInvalida(tirada, List.of(), "La carta tirada: AZUL,5 tiene mayor valor a la cantidad de cartas que hay en el carnaval");
    }

    @Test
    public void probandoValidarEleccionInvalidaNoModificaElCarnaval() {
        Carta tirada = armarCarnavalConTirada();
        List<Carta> antes = carnaval.getCartas();

        assertThrows(JuegoException.class, () -> carnaval.validarEleccion(tirada, List.of(0, 0, 2)));

        assertEquals(antes, carnaval.getCartas());
    }

    @Test
    public void probandoSacarCartasDevuelveLasElegidasYLasQuitaDelCarnaval() {
        armarCarnavalConTirada();

        List<Carta> sacadas = carnaval.sacarCartas(List.of(2, 0));

        assertEquals(List.of(new Carta(7, Color.VERDE), new Carta(1, Color.ROJO)), sacadas);
        assertEquals(List.of(new Carta(8, Color.AZUL), new Carta(9, Color.NEGRO), new Carta(3, Color.AMARILLO), new Carta(2, Color.VERDE)), carnaval.getCartas());
    }

    @Test
    public void probandoHayCartasParaAgarrarAntesYDespuesDeSacarlas() {
        Carta tirada = armarCarnavalConTirada();

        assertTrue(carnaval.hayCartasParaAgarrar(tirada));
        carnaval.sacarCartas(List.of(0, 2));
        assertFalse(carnaval.hayCartasParaAgarrar(tirada));
    }

    @Test
    public void probandoHayCartasParaAgarrarConTodasSalvadasEsFalse() {
        carnaval.agregarCarta(new Carta(1, Color.ROJO));
        Carta tirada = new Carta(5, Color.ROJO);
        carnaval.agregarCarta(tirada);

        assertFalse(carnaval.hayCartasParaAgarrar(tirada));
    }

    @Test
    public void probandoValidarEleccionConValorIgualDeOtroColorEsObligatoria() {
        carnaval.agregarCarta(new Carta(2, Color.AZUL));
        carnaval.agregarCarta(new Carta(5, Color.NEGRO));
        carnaval.agregarCarta(new Carta(6, Color.AMARILLO));
        Carta tirada = new Carta(2, Color.ROJO);
        carnaval.agregarCarta(tirada);

        assertDoesNotThrow(() -> carnaval.validarEleccion(tirada, List.of(0)));
        assertEleccionInvalida(tirada, List.of(), "Podes seleccionar mas cartas del carnaval");
    }

    @Test
    public void probandoValidarEleccionConCartaInvalidaEnLugarDeUnaObligatoriaLanzaJuegoException() {
        Carta tirada = armarCarnavalConTirada();

        assertEleccionInvalida(tirada, List.of(0, 1), "La carta elegida: AZUL,8 no se puede agarrar");
    }
}
