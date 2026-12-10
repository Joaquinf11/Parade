package ar.unlu.edu.mvc.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AreaDeJuegoTest {
    AreaDeJuego areaDeJuego;

    @BeforeEach
    public void setUp() {
        areaDeJuego = new AreaDeJuego();
    }

    @Test
    public void probandoAgregarCartaConNullLanzaExcepcion() {
        assertThrows(NullPointerException.class, () -> areaDeJuego.agregarCarta(null));
    }

    @Test
    public void probandoAgregarCartaAumentaCantidadPorColor() {
        areaDeJuego.agregarCarta(new Carta(3, Color.ROJO));

        assertEquals(1, areaDeJuego.getCantidadDeCartasPorColor(Color.ROJO));
    }

    @Test
    public void probandoAgregarVariasCartasMismoColorAcumulan() {
        areaDeJuego.agregarCarta(new Carta(3, Color.ROJO));
        areaDeJuego.agregarCarta(new Carta(7, Color.ROJO));
        areaDeJuego.agregarCarta(new Carta(1, Color.ROJO));

        assertEquals(3, areaDeJuego.getCantidadDeCartasPorColor(Color.ROJO));
    }

    @Test
    public void probandoGetCantidadDeCartasPorColorSinCartasDevuelveCero() {
        assertEquals(0, areaDeJuego.getCantidadDeCartasPorColor(Color.AZUL));
    }

    @Test
    public void probandoGetCantidadDeCartasPorColorConColorNullDevuelveCero() {
        assertEquals(0, areaDeJuego.getCantidadDeCartasPorColor(null));
    }

    @Test
    public void probandoGetTodasLasCartasEsCopiaSuperficialMutarListaAfectaEstadoInterno() {
        areaDeJuego.agregarCarta(new Carta(5, Color.VERDE));

        Collection<List<Carta>> todas = areaDeJuego.getTodasLasCartas();
        List<Carta> listaVerde = todas.iterator().next();
        listaVerde.add(new Carta(9, Color.VERDE));

        assertEquals(2, areaDeJuego.getCantidadDeCartasPorColor(Color.VERDE));
    }

    @Test
    public void probandoGetCantidadDeCartasTotalesSumaBocaArribaYBocaAbajo() {
        areaDeJuego.agregarCarta(new Carta(1, Color.ROJO));
        areaDeJuego.agregarCarta(new Carta(2, Color.AZUL));
        areaDeJuego.agregarCarta(new Carta(3, Color.AZUL));
        areaDeJuego.ponerCartasBocaAbajo(Color.AZUL);

        assertEquals(3, areaDeJuego.getCantidadDeCartasTotales());
        assertEquals(1, areaDeJuego.getCantidadDeCartasPorColor(Color.ROJO));
        assertEquals(List.of("AZUL,2"), areaDeJuego.listarCartasDadasVuelta());
    }

    @Test
    public void probandoGetCantidadDeCartasTotalesInicialEsCero() {
        assertEquals(0, areaDeJuego.getCantidadDeCartasTotales());
    }

    @Test
    public void probandoTiene6ColoresFalseInicialmente() {
        assertFalse(areaDeJuego.tiene6colores());
    }

    @Test
    public void probandoTiene6ColoresTrueConSeisColores() {
        for (Color color : Color.values()) {
            areaDeJuego.agregarCarta(new Carta(1, color));
        }

        assertTrue(areaDeJuego.tiene6colores());
    }

    @Test
    public void probandoPonerCartasBocaAbajoRemueveColorDeBocaArribaYTiene6ColoresVuelveAFalse() {
        for (Color color : Color.values()) {
            areaDeJuego.agregarCarta(new Carta(1, color));
        }
        assertTrue(areaDeJuego.tiene6colores());

        areaDeJuego.ponerCartasBocaAbajo(Color.ROJO);

        assertFalse(areaDeJuego.tiene6colores());
        assertEquals(0, areaDeJuego.getCantidadDeCartasPorColor(Color.ROJO));
    }

    @Test
    public void probandoPonerCartasBocaAbajoSumaCantidadesEnLlamadasSucesivas() {
        areaDeJuego.agregarCarta(new Carta(1, Color.NEGRO));
        areaDeJuego.agregarCarta(new Carta(2, Color.NEGRO));
        areaDeJuego.ponerCartasBocaAbajo(Color.NEGRO);
        assertEquals(List.of("NEGRO,2"), areaDeJuego.listarCartasDadasVuelta());

        areaDeJuego.agregarCarta(new Carta(3, Color.NEGRO));
        areaDeJuego.ponerCartasBocaAbajo(Color.NEGRO);

        assertEquals(List.of("NEGRO,3"), areaDeJuego.listarCartasDadasVuelta());
    }

    @Test
    public void probandoPonerCartasBocaAbajoConColorInexistenteNoHaceNada() {
        areaDeJuego.ponerCartasBocaAbajo(Color.VIOLETA);

        assertTrue(areaDeJuego.listarCartasDadasVuelta().isEmpty());
        assertFalse(areaDeJuego.tiene6colores());
    }

    @Test
    public void probandoCalcularPuntosCadaCartaBocaAbajoRestaUno() {
        areaDeJuego.agregarCarta(new Carta(4, Color.ROJO));
        areaDeJuego.agregarCarta(new Carta(6, Color.ROJO));
        areaDeJuego.ponerCartasBocaAbajo(Color.ROJO);

        assertEquals(-2, areaDeJuego.calcularPuntos());
    }

    @Test
    public void probandoCalcularPuntosCartasBocaArribaRestanSuValor() {
        areaDeJuego.agregarCarta(new Carta(4, Color.ROJO));
        areaDeJuego.agregarCarta(new Carta(6, Color.AZUL));

        assertEquals(-10, areaDeJuego.calcularPuntos());
    }

    @Test
    public void probandoCalcularPuntosAreaVaciaEsCero() {
        assertEquals(0, areaDeJuego.calcularPuntos());
    }

    @Test
    public void probandoCalcularPuntosEsMenorOIgualACero() {
        areaDeJuego.agregarCarta(new Carta(4, Color.ROJO));
        areaDeJuego.agregarCarta(new Carta(6, Color.AZUL));
        areaDeJuego.agregarCarta(new Carta(2, Color.VERDE));
        areaDeJuego.ponerCartasBocaAbajo(Color.VERDE);

        assertEquals(-11, areaDeJuego.calcularPuntos());
    }

    @Test
    public void probandoListarCartasDadasVueltaSinCartasBocaAbajoDevuelveListaVacia() {
        assertTrue(areaDeJuego.listarCartasDadasVuelta().isEmpty());
    }

    @Test
    public void probandoListarCartasDadasVueltaFormatoExacto() {
        areaDeJuego.agregarCarta(new Carta(1, Color.AMARILLO));
        areaDeJuego.agregarCarta(new Carta(2, Color.AMARILLO));
        areaDeJuego.ponerCartasBocaAbajo(Color.AMARILLO);

        List<String> listado = areaDeJuego.listarCartasDadasVuelta();

        assertEquals(1, listado.size());
        assertEquals("AMARILLO,2", listado.get(0));
    }
}
