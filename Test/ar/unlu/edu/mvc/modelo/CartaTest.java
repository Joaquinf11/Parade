package ar.unlu.edu.mvc.modelo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CartaTest {

    @Test
    public void probandoGetValorYGetColor(){
        Carta carta = new Carta(5, Color.ROJO);
        assertEquals(5, carta.getValor());
        assertEquals(Color.ROJO, carta.getColor());
    }

    @Test
    public void probandoEqualsColorConMismoColor(){
        Carta carta1 = new Carta(5, Color.ROJO);
        Carta carta2 = new Carta(9, Color.ROJO);
        assertTrue(carta1.equalsColor(carta2));
    }

    @Test
    public void probandoEqualsColorConDistintoColor(){
        Carta carta1 = new Carta(5, Color.ROJO);
        Carta carta2 = new Carta(5, Color.AZUL);
        assertFalse(carta1.equalsColor(carta2));
    }

    @Test
    public void probandoEqualsColorConCartaNulaLanzaExcepcion(){
        Carta carta1 = new Carta(5, Color.ROJO);
        assertThrows(NullPointerException.class, () -> carta1.equalsColor(null));
    }

    @Test
    public void probandoEqualsConMismoColorYValor(){
        Carta carta1 = new Carta(5, Color.ROJO);
        Carta carta2 = new Carta(5, Color.ROJO);
        assertTrue(carta1.equals(carta2));
    }

    @Test
    public void probandoEqualsConDistintoValor(){
        Carta carta1 = new Carta(5, Color.ROJO);
        Carta carta2 = new Carta(6, Color.ROJO);
        assertFalse(carta1.equals(carta2));
    }

    @Test
    public void probandoEqualsConDistintoColor(){
        Carta carta1 = new Carta(5, Color.ROJO);
        Carta carta2 = new Carta(5, Color.AZUL);
        assertFalse(carta1.equals(carta2));
    }

    @Test
    public void probandoEqualsConNull(){
        Carta carta1 = new Carta(5, Color.ROJO);
        assertFalse(carta1.equals(null));
    }

    @Test
    public void probandoEqualsConOtraClase(){
        Carta carta1 = new Carta(5, Color.ROJO);
        assertFalse(carta1.equals("ROJO,5"));
    }

    @Test
    public void probandoEqualsEsReflexivo(){
        Carta carta1 = new Carta(5, Color.ROJO);
        assertTrue(carta1.equals(carta1));
    }

    @Test
    public void probandoToString(){
        Carta carta = new Carta(5, Color.ROJO);
        assertEquals("ROJO,5", carta.toString());
    }

    @Test
    public void probandoConstructorPermiteValorNegativo(){
        Carta carta = new Carta(-1, Color.ROJO);
        assertEquals(-1, carta.getValor());
    }

    @Test
    public void probandoConstructorPermiteValorCero(){
        Carta carta = new Carta(0, Color.ROJO);
        assertEquals(0, carta.getValor());
    }

    @Test
    public void probandoConstructorPermiteColorNulo(){
        Carta carta = new Carta(5, null);
        assertNull(carta.getColor());
    }
}
