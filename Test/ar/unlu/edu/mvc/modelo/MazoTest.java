package ar.unlu.edu.mvc.modelo;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Stack;

import static org.junit.jupiter.api.Assertions.*;

class MazoTest {
    Mazo mazo;

    @BeforeEach
    public void setUp() {
        mazo = new Mazo();
    }

    @Test
    public void probandoMazoInicialTiene66Cartas() {
        assertEquals(66, mazo.getCantidadCartas());
    }

    @Test
    public void probandoMazoInicialTiene11CartasPorColor() {
        Map<Color, Integer> conteoPorColor = new HashMap<>();
        for (Carta carta : mazo.getCartas()) {
            conteoPorColor.merge(carta.getColor(), 1, Integer::sum);
        }

        assertEquals(6, conteoPorColor.size());
        for (Color color : Color.values()) {
            assertEquals(11, conteoPorColor.get(color));
        }
    }

    @Test
    public void probandoValoresDeCadaColorVanDe0A10SinRepetir() {
        Map<Color, Set<Integer>> valoresPorColor = new HashMap<>();
        for (Carta carta : mazo.getCartas()) {
            valoresPorColor.putIfAbsent(carta.getColor(), new HashSet<>());
            boolean agregado = valoresPorColor.get(carta.getColor()).add(carta.getValor());
            assertTrue(agregado);
        }

        for (Color color : Color.values()) {
            Set<Integer> valores = valoresPorColor.get(color);
            assertEquals(11, valores.size());
            for (int valor = 0; valor <= 10; valor++) {
                assertTrue(valores.contains(valor));
            }
        }
    }

    @Test
    public void probandoSacarCartaDisminuyeCantidad() {
        mazo.sacarCarta();
        assertEquals(65, mazo.getCantidadCartas());
    }

    @Test
    public void probandoSacarCartaDevuelveCartaNoNula() {
        Carta carta = mazo.sacarCarta();
        assertNotNull(carta);
    }

    @Test
    public void probandoSacarTodasLasCartasDejaMazoVacio() {
        for (int i = 0; i < 66; i++) {
            assertNotNull(mazo.sacarCarta());
        }

        assertFalse(mazo.tieneCartas());
        assertEquals(0, mazo.getCantidadCartas());
    }

    @Test
    public void probandoSacarCartaConMazoVacioDevuelveNull() {
        for (int i = 0; i < 66; i++) {
            mazo.sacarCarta();
        }

        assertNull(mazo.sacarCarta());
    }

    @Test
    public void probandoTieneCartasTrueCuandoHayCartas() {
        assertTrue(mazo.tieneCartas());
    }

    @Test
    public void probandoTieneCartasFalseCuandoMazoVacio() {
        for (int i = 0; i < 66; i++) {
            mazo.sacarCarta();
        }

        assertFalse(mazo.tieneCartas());
    }

    @Test
    public void probandoGetCartasDevuelveCopiaPopNoAfectaOriginal() {
        Stack<Carta> copia = mazo.getCartas();
        copia.pop();

        assertEquals(65, copia.size());
        assertEquals(66, mazo.getCantidadCartas());
    }

    @Test
    public void probandoGetCartasDevuelveCopiaClearNoAfectaOriginal() {
        Stack<Carta> copia = mazo.getCartas();
        copia.clear();

        assertEquals(0, copia.size());
        assertEquals(66, mazo.getCantidadCartas());
    }
}
