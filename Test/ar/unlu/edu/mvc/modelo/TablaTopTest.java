package ar.unlu.edu.mvc.modelo;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

class TablaTopTest {
    static final String ARCHIVO_TABLA = "TablaTest";

    TablaTop tablaTop = new TablaTop();Jugador elias= new Jugador("elias");
    Jugador joaquin= new Jugador("joaquin");
    Jugador carlos= new Jugador("carlos");
    Jugador nicolas= new Jugador("nicolas");
    Jugador rafa= new Jugador("rafa");

    @BeforeEach
    public void setUp(){
        nicolas.sumarVictoria();
        elias.sumarVictoria();elias.sumarVictoria();
        joaquin.sumarVictoria();joaquin.sumarVictoria();joaquin.sumarVictoria();
        carlos.sumarVictoria();carlos.sumarVictoria();carlos.sumarVictoria();carlos.sumarVictoria();
        rafa.sumarVictoria();rafa.sumarVictoria();rafa.sumarVictoria();rafa.sumarVictoria();rafa.sumarVictoria();
        tablaTop.agregarJugador(nicolas);
        tablaTop.agregarJugador(elias);
        tablaTop.agregarJugador(joaquin);
        tablaTop.agregarJugador(carlos);
        tablaTop.agregarJugador(rafa);
        Serializador serializador = new Serializador(ARCHIVO_TABLA);
        try {
            serializador.persistir(tablaTop);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @AfterEach
    public void tearDown() throws IOException {
        Files.deleteIfExists(Path.of(ARCHIVO_TABLA));
    }

    @Test
    public void probandoRecuperarYOrden(){
        Serializador serializador= new Serializador(ARCHIVO_TABLA);
        List<Jugador> jugadoresRecuperados;
        try {
            TablaTop tabla= (TablaTop) serializador.recuperar();
            assertEquals(5,tabla.getJugadores().size());
            jugadoresRecuperados = tabla.getJugadores();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException(e);
        }

        assertEquals("rafa",jugadoresRecuperados.get(0).getNombre());
        assertEquals("carlos",jugadoresRecuperados.get(1).getNombre());
        assertEquals("joaquin",jugadoresRecuperados.get(2).getNombre());
        assertEquals("elias",jugadoresRecuperados.get(3).getNombre());
        assertEquals("nicolas",jugadoresRecuperados.get(4).getNombre());

        List<Jugador> jugadores= tablaTop.getJugadores();

        assertEquals("rafa",jugadores.get(0).getNombre());
        assertEquals("carlos",jugadores.get(1).getNombre());
        assertEquals("joaquin",jugadores.get(2).getNombre());
        assertEquals("elias",jugadores.get(3).getNombre());
        assertEquals("nicolas",jugadores.get(4).getNombre());

    }

    @Test
    public void probandoCambioDeJugador(){
        Jugador rodolfo= new Jugador("rodolfo");
        rodolfo.sumarVictoria();rodolfo.sumarVictoria();rodolfo.sumarVictoria();rodolfo.sumarVictoria();rodolfo.sumarVictoria();rodolfo.sumarVictoria();
        tablaTop.agregarJugador(rodolfo);

        assertEquals(5,tablaTop.getJugadores().size());

        List<Jugador> jugadores= tablaTop.getJugadores();

        assertEquals("rodolfo",jugadores.get(0).getNombre());
        assertEquals("rafa",jugadores.get(1).getNombre());
        assertEquals("carlos",jugadores.get(2).getNombre());
        assertEquals("joaquin",jugadores.get(3).getNombre());
        assertEquals("elias",jugadores.get(4).getNombre());

        nicolas.sumarVictoria();
        tablaTop.agregarJugador(nicolas);
        assertEquals(5,tablaTop.getJugadores().size());

        List<Jugador> jugadores2= tablaTop.getJugadores();

        assertEquals("rodolfo",jugadores2.get(0).getNombre());
        assertEquals("rafa",jugadores2.get(1).getNombre());
        assertEquals("carlos",jugadores2.get(2).getNombre());
        assertEquals("joaquin",jugadores2.get(3).getNombre());
        assertEquals("elias",jugadores2.get(4).getNombre());

        nicolas.sumarVictoria();nicolas.sumarVictoria();
        tablaTop.agregarJugador(nicolas);
        assertEquals(5,tablaTop.getJugadores().size());

        List<Jugador> jugadores3= tablaTop.getJugadores();

        assertEquals("rodolfo",jugadores3.get(0).getNombre());
        assertEquals("rafa",jugadores3.get(1).getNombre());
        assertEquals("carlos",jugadores3.get(2).getNombre());
        assertEquals("nicolas",jugadores3.get(3).getNombre());
        assertEquals("joaquin",jugadores3.get(4).getNombre());
    }

    @Test
    public void probandoTablaVaciaAlInicio(){
        TablaTop tablaVacia = new TablaTop();
        assertTrue(tablaVacia.getJugadores().isEmpty());
    }

    @Test
    public void probandoGetJugadorConMenosVictoriasEnTablaVaciaLanzaExcepcion(){
        TablaTop tablaVacia = new TablaTop();
        assertThrows(NoSuchElementException.class, tablaVacia::getJugadorConMenosVictorias);
    }

    @Test
    public void probandoGetJugadorConMenosVictorias(){
        assertEquals("nicolas", tablaTop.getJugadorConMenosVictorias().getNombre());
    }

    @Test
    public void probandoAgregarJugadoresSinLlenarTablaOrdenaDescendente(){
        TablaTop tablaVacia = new TablaTop();
        Jugador a = new Jugador("a"); a.sumarVictoria();
        Jugador b = new Jugador("b"); b.sumarVictoria(); b.sumarVictoria();
        Jugador c = new Jugador("c");

        tablaVacia.agregarJugador(a);
        tablaVacia.agregarJugador(b);
        tablaVacia.agregarJugador(c);

        List<Jugador> jugadores = tablaVacia.getJugadores();
        assertEquals(3, jugadores.size());
        assertEquals("b", jugadores.get(0).getNombre());
        assertEquals("a", jugadores.get(1).getNombre());
        assertEquals("c", jugadores.get(2).getNombre());
    }

    @Test
    public void probandoOrdenEstableConVictoriasEmpatadas(){
        TablaTop tablaVacia = new TablaTop();
        Jugador primero = new Jugador("primero"); primero.sumarVictoria();
        Jugador segundo = new Jugador("segundo"); segundo.sumarVictoria();

        tablaVacia.agregarJugador(primero);
        tablaVacia.agregarJugador(segundo);

        List<Jugador> jugadores = tablaVacia.getJugadores();
        assertEquals("primero", jugadores.get(0).getNombre());
        assertEquals("segundo", jugadores.get(1).getNombre());
    }

    @Test
    public void probandoAgregarJugadorATablaLlenaConMenosVictoriasNoLoAgrega(){
        Jugador debilucho = new Jugador("debilucho");

        tablaTop.agregarJugador(debilucho);

        assertEquals(5, tablaTop.getJugadores().size());
        assertFalse(tablaTop.getJugadores().contains(debilucho));
        assertEquals("nicolas", tablaTop.getJugadorConMenosVictorias().getNombre());
    }

    @Test
    public void probandoAgregarJugadorATablaLlenaConMismasVictoriasQueElMasDebilNoLoReemplaza(){
        Jugador empatado = new Jugador("empatado");
        empatado.sumarVictoria();

        tablaTop.agregarJugador(empatado);

        assertEquals(5, tablaTop.getJugadores().size());
        assertFalse(tablaTop.getJugadores().contains(empatado));
        assertEquals("nicolas", tablaTop.getJugadorConMenosVictorias().getNombre());
    }

    @Test
    public void probandoAgregarJugadorConMismoNombreEInstanciaDistintaSumaUnaVictoriaSinDuplicar(){
        TablaTop tablaVacia = new TablaTop();
        Jugador a = new Jugador("a"); a.sumarVictoria(); a.sumarVictoria();
        Jugador b = new Jugador("b"); b.sumarVictoria();
        tablaVacia.agregarJugador(a);
        tablaVacia.agregarJugador(b);

        // Instancia distinta (ej: tras reiniciar el servidor), misma persona por nombre.
        // Su propio contador de victorias (3) no debe pisar el acumulado de la tabla;
        // la entrada existente ("a", 2) solo debe sumar 1 por esta nueva victoria.
        Jugador aOtraInstancia = new Jugador("a");
        aOtraInstancia.sumarVictoria(); aOtraInstancia.sumarVictoria(); aOtraInstancia.sumarVictoria();

        tablaVacia.agregarJugador(aOtraInstancia);

        List<Jugador> jugadores = tablaVacia.getJugadores();
        assertEquals(2, jugadores.size());
        assertEquals("a", jugadores.get(0).getNombre());
        assertEquals(3, jugadores.get(0).getVictorias());
        assertEquals("b", jugadores.get(1).getNombre());
        assertEquals(1, jugadores.get(1).getVictorias());
    }

    @Test
    public void probandoAgregarJugadorConMismaInstanciaNoDuplicaLaVictoriaYaContada(){
        TablaTop tablaVacia = new TablaTop();
        Jugador a = new Jugador("a"); a.sumarVictoria();
        tablaVacia.agregarJugador(a);

        // Misma instancia reutilizada durante la corrida del servidor (nuevaPartida()
        // no recrea Jugador): el sumarVictoria() ya lo hizo el caller antes de este
        // llamado, así que la tabla no debe volver a sumar.
        a.sumarVictoria();
        tablaVacia.agregarJugador(a);

        List<Jugador> jugadores = tablaVacia.getJugadores();
        assertEquals(1, jugadores.size());
        assertEquals(2, jugadores.get(0).getVictorias());
    }

}
