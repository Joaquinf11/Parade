package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Queue;

import static org.junit.jupiter.api.Assertions.*;

class JuegoTest {

    private static final String ARCHIVO_TABLA = "TablaTop";
    private static final String ARCHIVO_PARTIDA = "JuegoTestPartidaGuardada";

    @BeforeEach
    public void limpiarAntes() {
        try {
            Files.deleteIfExists(Path.of(ARCHIVO_TABLA));
            Files.deleteIfExists(Path.of(ARCHIVO_PARTIDA));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

//    @AfterEach
//    public void limpiarDespues() {
//        try {
//            Files.deleteIfExists(Path.of(ARCHIVO_TABLA));
//            Files.deleteIfExists(Path.of(ARCHIVO_PARTIDA));
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }
//    }

    private void agregar(Juego juego, String nombre) {
        try {
            juego.agregarJugador(nombre);
        } catch (JuegoException | RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private void empezar(Juego juego) {
        try {
            juego.empezarPartida();
        } catch (JuegoException | RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private String turnoDe(Juego juego) {
        try {
            return juego.getJugadorTurno().getNombre();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private List<String> carnavalDe(Juego juego) {
        try {
            return juego.listarCartasCarnaval();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private List<String> manoDe(Juego juego, String nombre) {
        try {
            return juego.listarCartasEnMano(nombre);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private List<IJugador> jugadoresDe(Juego juego) {
        try {
            return juego.listarJugadores();
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private List<String> dadasVueltaDe(Juego juego, String nombre) {
        try {
            return juego.listarCartasAreaDadasVuelta(nombre);
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    private List<Integer> calcularIndicesRequeridos(List<String> carnaval, String cartaTiradaStr, int valorTirada) {
        int n = carnaval.size();
        String colorTirada = cartaTiradaStr.split(",")[0];
        List<String> salvadas = new ArrayList<>();
        int valorRestante = valorTirada;
        for (int i = n - 2; i >= 0 && valorRestante != 0; i--) {
            salvadas.add(carnaval.get(i));
            valorRestante--;
        }
        List<Integer> requeridos = new ArrayList<>();
        for (int j = 0; j < n; j++) {
            String candidata = carnaval.get(j);
            if (candidata.equals(cartaTiradaStr) || salvadas.contains(candidata)) {
                continue;
            }
            String colorCandidata = candidata.split(",")[0];
            int valorCandidata = Integer.parseInt(candidata.split(",")[1]);
            if (colorCandidata.equals(colorTirada) || valorCandidata <= valorTirada) {
                requeridos.add(j);
            }
        }
        return requeridos;
    }

    @Test
    public void probandoAgregarJugadorNombreVacioLanzaExcepcion() {
        Juego juego = new Juego();
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.agregarJugador(""));
        assertEquals("El nombre ingresado es invalido", excepcion.getMessage());
    }

    @Test
    public void probandoAgregarJugadorNombreNuloLanzaNullPointerException() {
        // Comportamiento real verificado: nombre.isEmpty() explota con NullPointerException
        // antes de poder validar y lanzar la JuegoException("El nombre ingresado es invalido").
        Juego juego = new Juego();
        assertThrows(NullPointerException.class, () -> juego.agregarJugador(null));
    }

    @Test
    public void probandoAgregarJugadorSuperandoLimiteLanzaExcepcion() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        agregar(juego, "Caro");
        agregar(juego, "Dani");
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.agregarJugador("Eva"));
        assertEquals("No se pueden agregar mas jugadores", excepcion.getMessage());
    }

    @Test
    public void probandoAgregarJugadorRepetidoLanzaExcepcion() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.agregarJugador("Ana"));
        assertEquals("El jugador ya se encuentra agregado", excepcion.getMessage());
    }

    @Test
    public void probandoAgregarJugadorCasoFeliz() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        try {
            assertEquals("Ana", juego.getUltimoJugadorAgregado());
        } catch (RemoteException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void probandoGetUltimoJugadorAgregadoSinJugadoresLanzaExcepcion() {
        Juego juego = new Juego();
        assertThrows(NoSuchElementException.class, juego::getUltimoJugadorAgregado);
    }

    @Test
    public void probandoEmpezarPartidaSegunCantidadDeJugadores() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        JuegoException excepcion = assertThrows(JuegoException.class, juego::empezarPartida);
        assertEquals("Faltan jugadores", excepcion.getMessage());
        agregar(juego, "Beto");
        assertDoesNotThrow(juego::empezarPartida);
    }

    @Test
    public void probandoEmpezarJuegoSinJugadoresSuficientesLanzaExcepcion() {
        Juego juego = new Juego();
        JuegoException excepcion = assertThrows(JuegoException.class, juego::empezarPartida);
        assertEquals("Faltan jugadores", excepcion.getMessage());
    }

    @Test
    public void probandoEmpezarJuegoCasoFeliz() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        int mazoAntes = juego.getCantidadCartasMazo();
        empezar(juego);
        int mazoDespues = juego.getCantidadCartasMazo();
        assertEquals(16, mazoAntes - mazoDespues);
        assertEquals(6, carnavalDe(juego).size());
        assertEquals(5, manoDe(juego, "Ana").size());
        assertEquals(5, manoDe(juego, "Beto").size());
        assertNotNull(turnoDe(juego));
    }

    @Test
    public void probandoOperacionesDeRondaAntesDeEmpezarLanzanPartidaInvalida() {
        Juego juego = new Juego();
        assertSinPartidaEnCurso(() -> juego.tirarCarta("Ana", 0));
        assertSinPartidaEnCurso(() -> juego.agarrarCartasCarnaval("Ana", new ArrayList<>()));
        assertSinPartidaEnCurso(() -> juego.finalizarTurno("Ana"));
    }

    @Test
    public void probandoOperacionesDeRondaDespuesDeTerminarLanzanPartidaInvalidaYNoTocanLaMano() {
        Juego juego = juegoEmpezado();
        String turno = turnoDe(juego);
        juego.getPartida().finPartida();
        int cartasAntes = manoDe(juego, turno).size();

        assertSinPartidaEnCurso(() -> juego.tirarCarta(turno, 0));
        assertSinPartidaEnCurso(() -> juego.agarrarCartasCarnaval(turno, new ArrayList<>()));
        assertSinPartidaEnCurso(() -> juego.finalizarTurno(turno));
        assertEquals(cartasAntes, manoDe(juego, turno).size());
    }

    private void assertSinPartidaEnCurso(org.junit.jupiter.api.function.Executable operacion) {
        JuegoException excepcion = assertThrows(JuegoException.class, operacion);
        assertEquals("No hay una partida en curso", excepcion.getMessage());
    }

    private Juego juegoEmpezado() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        empezar(juego);
        return juego;
    }

    private String fueraDeTurno(Juego juego) {
        return turnoDe(juego).equals("Ana") ? "Beto" : "Ana";
    }

    @Test
    public void probandoTirarCartaFueraDeTurnoLanzaExcepcion() {
        Juego juego = juegoEmpezado();
        String turno = turnoDe(juego);
        String otro = fueraDeTurno(juego);
        List<String> carnavalAntes = carnavalDe(juego);
        List<String> manoAntes = manoDe(juego, otro);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.tirarCarta(otro, 0));

        assertEquals("No es tu turno", excepcion.getMessage());
        assertEquals(turno, turnoDe(juego));
        assertEquals(carnavalAntes, carnavalDe(juego));
        assertEquals(manoAntes, manoDe(juego, otro));
    }

    @Test
    public void probandoAccionesConJugadorInexistenteLanzanExcepcion() {
        Juego juego = juegoEmpezado();
        String turno = turnoDe(juego);
        List<String> carnavalAntes = carnavalDe(juego);

        JuegoException tirar = assertThrows(JuegoException.class, () -> juego.tirarCarta("Zoe", 0));
        JuegoException agarrar = assertThrows(JuegoException.class, () -> juego.agarrarCartasCarnaval("Zoe", new ArrayList<>()));
        JuegoException finalizar = assertThrows(JuegoException.class, () -> juego.finalizarTurno("Zoe"));

        assertEquals("Jugador inexistente", tirar.getMessage());
        assertEquals("Jugador inexistente", agarrar.getMessage());
        assertEquals("Jugador inexistente", finalizar.getMessage());
        assertEquals(turno, turnoDe(juego));
        assertEquals(carnavalAntes, carnavalDe(juego));
    }

    @Test
    public void probandoAnalizarCartasCarnavalFueraDeTurnoLanzaExcepcion() throws JuegoException, RemoteException {
        Juego juego = juegoEmpezado();
        String turno = turnoDe(juego);
        String otro = fueraDeTurno(juego);
        juego.tirarCarta(turno, 0);
        List<String> carnavalAntes = carnavalDe(juego);

        JuegoException excepcion = assertThrows(JuegoException.class,
                () -> juego.agarrarCartasCarnaval(otro, new ArrayList<>()));

        assertEquals("No es tu turno", excepcion.getMessage());
        assertEquals(turno, turnoDe(juego));
        assertEquals(carnavalAntes, carnavalDe(juego));
    }

    @Test
    public void probandoFinalizarTurnoFueraDeTurnoLanzaExcepcion() throws JuegoException, RemoteException {
        Juego juego = juegoEmpezado();
        String turno = turnoDe(juego);
        String otro = fueraDeTurno(juego);
        juego.tirarCarta(turno, 0);

        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.finalizarTurno(otro));

        assertEquals("No es tu turno", excepcion.getMessage());
        assertEquals(turno, turnoDe(juego));
    }

    @Test
    public void probandoFlujoFelizDeUnTurno() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        empezar(juego);

        String turnoInicial = turnoDe(juego);
        Jugador jugadorEnTurno = null;
        for (Jugador jugador : juego.getJugadores()) {
            if (jugador.getNombre().equals(turnoInicial)) {
                jugadorEnTurno = jugador;
            }
        }
        assertNotNull(jugadorEnTurno);

        jugadorEnTurno.agregarCartasEnManoAlArea();
        jugadorEnTurno.agarrarCarta(new Carta(0, Color.ROJO));

        int mazoAntes = juego.getCantidadCartasMazo();
        int carnavalAntes = carnavalDe(juego).size();

        try {
            juego.tirarCarta(turnoInicial, 0);
        } catch (JuegoException | RemoteException e) {
            throw new RuntimeException(e);
        }

        List<String> carnavalTrasTiro = carnavalDe(juego);
        assertEquals(carnavalAntes + 1, carnavalTrasTiro.size());
        assertTrue(carnavalTrasTiro.contains("ROJO,0"));
        assertEquals(0, manoDe(juego, turnoInicial).size());

        List<Integer> indicesRequeridos = calcularIndicesRequeridos(carnavalTrasTiro, "ROJO,0", 0);

        try {
            juego.agarrarCartasCarnaval(turnoInicial, indicesRequeridos);
        } catch (JuegoException | RemoteException e) {
            throw new RuntimeException(e);
        }

        assertEquals(carnavalTrasTiro.size() - indicesRequeridos.size(), carnavalDe(juego).size());
        assertEquals(1, manoDe(juego, turnoInicial).size());
        assertEquals(mazoAntes - 1, juego.getCantidadCartasMazo());
        assertNotEquals(turnoInicial, turnoDe(juego));
    }

    @Test
    public void probandoNuevaPartidaConservaVictoriasYReseteaEstado() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        List<Jugador> jugadores = juego.getJugadores();
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(3, Color.ROJO));
        jugadores.get(0).sumarPuntos();
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(7, Color.AZUL));
        jugadores.get(1).sumarPuntos();

        juego.getPartida().finPartida();

        assertEquals(1, jugadores.get(0).getVictorias());

        try {
            juego.nuevaPartida();
        } catch (JuegoException | RemoteException e) {
            throw new RuntimeException(e);
        }

        assertEquals(1, jugadores.get(0).getVictorias());
        assertEquals(0, jugadores.get(0).getPuntos());
        assertEquals(0, jugadores.get(0).getCantidadCartasEnArea());
        assertEquals(5, manoDe(juego, "Ana").size());
    }

    @Test
    public void probandoSacarJugadorInexistenteNoLanzaExcepcion() {
        // Comportamiento real verificado: buscarJugador devuelve null y jugadores.remove(null)
        // es un no-op seguro; removerObservador(null) tampoco lanzo excepcion en este caso.
        Juego juego = new Juego();
        agregar(juego, "Ana");
        assertDoesNotThrow(() -> juego.sacarJugador("Fantasma", null));
        assertEquals(1, jugadoresDe(juego).size());
    }

    @Test
    public void probandoSacarJugadorExistenteLoRemueveDelListado() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        assertDoesNotThrow(() -> juego.sacarJugador("Ana", null));
        List<IJugador> restantes = jugadoresDe(juego);
        assertEquals(1, restantes.size());
        assertEquals("Beto", restantes.get(0).getNombre());
    }

    @Test
    public void probandoSacarJugadorEnPartidaReiniciaElEstadoDelJuego() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        agregar(juego, "Caro");
        empezar(juego);
        int cartasPorJugador = juego.getJugadores().get(0).getCartas().size();
        assertDoesNotThrow(() -> juego.sacarJugador("Caro", null));
        for (Jugador jugador : juego.getJugadores()) {
            assertTrue(jugador.getCartas().isEmpty());
        }
        empezar(juego);
        for (Jugador jugador : juego.getJugadores()) {
            assertEquals(cartasPorJugador, jugador.getCartas().size());
        }
    }

    @Test
    public void probandoSetRondaDescarteEmpiezaConElPrimeroDeLaColaRecibida() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        List<Jugador> jugadores = juego.getJugadores();
        Queue<Jugador> cola = new LinkedList<>(List.of(jugadores.get(1), jugadores.get(0)));

        juego.getPartida().setRondaDescarte(cola);

        assertEquals("Beto", turnoDe(juego));
        assertEquals(1, cola.size());
    }

    @Test
    public void probandoDefinirGanadorConGanadorClaro() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        agregar(juego, "Caro");
        List<Jugador> jugadores = juego.getJugadores();
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(5, Color.ROJO));
        jugadores.get(0).sumarPuntos();
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(8, Color.AZUL));
        jugadores.get(1).sumarPuntos();
        jugadores.get(2).agregarCartaAlAreaDeJuego(new Carta(10, Color.NEGRO));
        jugadores.get(2).sumarPuntos();

        Jugador ganador = juego.getPartida().definirGanador();
        assertEquals("Ana", ganador.getNombre());
    }

    @Test
    public void probandoDefinirGanadorConEmpatePorPuntosDesempataPorMenosCartas() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        List<Jugador> jugadores = juego.getJugadores();
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(2, Color.ROJO));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(3, Color.AZUL));
        jugadores.get(0).sumarPuntos();
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(5, Color.VERDE));
        jugadores.get(1).sumarPuntos();
        assertEquals(jugadores.get(0).getPuntos(), jugadores.get(1).getPuntos());

        Jugador ganador = juego.getPartida().definirGanador();
        assertEquals("Beto", ganador.getNombre());
    }

    @Test
    public void probandoDefinirGanadorConEmpatesParciales() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        agregar(juego, "Caro");
        List<Jugador> jugadores = juego.getJugadores();
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(2, Color.ROJO));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(3, Color.AZUL));
        jugadores.get(0).sumarPuntos();
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(8, Color.VERDE));
        jugadores.get(1).sumarPuntos();
        jugadores.get(2).agregarCartaAlAreaDeJuego(new Carta(5, Color.NEGRO));
        jugadores.get(2).sumarPuntos();

        Jugador ganador = juego.getPartida().definirGanador();
        assertEquals("Caro", ganador.getNombre());
    }

    @Test
    public void probandoEvaluarAreaDeJuegoSinEmpateFlipaAlJugadorConMasCartasDelColor() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        List<Jugador> jugadores = juego.getJugadores();
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(1, Color.ROJO));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(2, Color.ROJO));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(3, Color.ROJO));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(4, Color.ROJO));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(5, Color.AZUL));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(6, Color.AZUL));

        juego.getPartida().finPartida();

        List<String> anaDadasVuelta = dadasVueltaDe(juego, "Ana");
        List<String> betoDadasVuelta = dadasVueltaDe(juego, "Beto");
        assertTrue(anaDadasVuelta.contains("ROJO,3"));
        assertTrue(betoDadasVuelta.contains("AZUL,2"));
        assertFalse(betoDadasVuelta.contains("ROJO,1"));
    }

    @Test
    public void probandoEvaluarAreaDeJuegoConEmpateFlipaATodosLosEmpatados() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        agregar(juego, "Caro");
        List<Jugador> jugadores = juego.getJugadores();
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(1, Color.VERDE));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(2, Color.VERDE));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(3, Color.VERDE));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(4, Color.VERDE));
        jugadores.get(2).agregarCartaAlAreaDeJuego(new Carta(5, Color.VERDE));

        juego.getPartida().finPartida();

        List<String> anaDadasVuelta = dadasVueltaDe(juego, "Ana");
        List<String> betoDadasVuelta = dadasVueltaDe(juego, "Beto");
        List<String> caroDadasVuelta = dadasVueltaDe(juego, "Caro");
        assertTrue(anaDadasVuelta.contains("VERDE,2"));
        assertTrue(betoDadasVuelta.contains("VERDE,2"));
        assertTrue(caroDadasVuelta.isEmpty());
    }

    @Test
    public void probandoEvaluarAreaDeJuegoNoArrastraLideresDelColorAnterior() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        List<Jugador> jugadores = juego.getJugadores();
        // ROJO: empate 2 a 2
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(1, Color.ROJO));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(2, Color.ROJO));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(3, Color.ROJO));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(4, Color.ROJO));
        // AZUL: Ana 3, Beto 1 -> solo Ana es mayoria
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(5, Color.AZUL));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(6, Color.AZUL));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(7, Color.AZUL));
        jugadores.get(1).agregarCartaAlAreaDeJuego(new Carta(8, Color.AZUL));

        juego.getPartida().finPartida();

        assertTrue(dadasVueltaDe(juego, "Ana").contains("AZUL,3"));
        assertFalse(dadasVueltaDe(juego, "Beto").contains("AZUL,1"));
    }

    @Test
    public void probandoEvaluarAreaDeJuegoEmpateConLiderNoRecorridoFlipaAAmbos() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        agregar(juego, "Caro");
        List<Jugador> jugadores = juego.getJugadores();
        // ROJO: solo Caro -> Caro queda como lider
        jugadores.get(2).agregarCartaAlAreaDeJuego(new Carta(1, Color.ROJO));
        // AZUL: Ana 2, Caro 2 -> Ana empata con Caro antes de que el for llegue a Caro
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(2, Color.AZUL));
        jugadores.get(0).agregarCartaAlAreaDeJuego(new Carta(3, Color.AZUL));
        jugadores.get(2).agregarCartaAlAreaDeJuego(new Carta(4, Color.AZUL));
        jugadores.get(2).agregarCartaAlAreaDeJuego(new Carta(5, Color.AZUL));

        juego.getPartida().finPartida();

        assertTrue(dadasVueltaDe(juego, "Ana").contains("AZUL,2"));
        assertTrue(dadasVueltaDe(juego, "Caro").contains("AZUL,2"));
    }

    @Test
    public void probandoListarCartasAreaJugadorInexistenteLanzaNullPointerException() {
        Juego juego = new Juego();
        assertThrows(NullPointerException.class, () -> juego.listarCartasArea("Fantasma"));
    }

    @Test
    public void probandoListarCartasEnManoJugadorInexistenteLanzaNullPointerException() {
        Juego juego = new Juego();
        assertThrows(NullPointerException.class, () -> juego.listarCartasEnMano("Fantasma"));
    }

    @Test
    public void probandoListarJugadores() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        List<IJugador> jugadores = jugadoresDe(juego);
        assertEquals(2, jugadores.size());
    }

    private Juego partidaGuardadaDeAnaYBeto() throws JuegoException, IOException {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        empezar(juego);
        juego.guardarPartida(ARCHIVO_PARTIDA);
        return juego;
    }

    @Test
    public void probandoGuardarYCargarPartidaRestauraElEstadoEnElMismoJuego() throws JuegoException, IOException {
        Juego original = partidaGuardadaDeAnaYBeto();
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");

        juego.cargarPartida(ARCHIVO_PARTIDA, "Ana");

        assertEquals(manoDe(original, "Ana"), manoDe(juego, "Ana"));
        assertEquals(manoDe(original, "Beto"), manoDe(juego, "Beto"));
        assertEquals(carnavalDe(original), carnavalDe(juego));
        assertEquals(turnoDe(original), turnoDe(juego));
        assertEquals(original.getCantidadCartasMazo(), juego.getCantidadCartasMazo());
        JuegoException excepcion = assertThrows(JuegoException.class, juego::empezarPartida);
        assertEquals("Ya hay una partida en curso", excepcion.getMessage());
    }

    @Test
    public void probandoPartidaCargadaSigueJugandoseEnElMismoJuego() throws JuegoException, IOException {
        partidaGuardadaDeAnaYBeto();
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        juego.cargarPartida(ARCHIVO_PARTIDA, "Ana");
        String turno = turnoDe(juego);
        int cartasCarnaval = carnavalDe(juego).size();

        juego.tirarCarta(turno, 0);

        assertEquals(cartasCarnaval + 1, carnavalDe(juego).size());
        assertEquals(4, manoDe(juego, turno).size());
    }

    @Test
    public void probandoGuardarSinPartidaEnCursoLanzaExcepcion() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.guardarPartida(ARCHIVO_PARTIDA));
        assertEquals("No hay una partida en curso para guardar", excepcion.getMessage());
        assertFalse(Files.exists(Path.of(ARCHIVO_PARTIDA)));
    }

    @Test
    public void probandoGuardarSinNombreLanzaExcepcion() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        empezar(juego);
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.guardarPartida(" "));
        assertEquals("Debe ingresar un nombre para guardar la partida", excepcion.getMessage());
    }

    @Test
    public void probandoGuardarDespuesDeTirarCartaLanzaExcepcion() throws JuegoException, RemoteException {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        empezar(juego);
        juego.tirarCarta(turnoDe(juego), 0);
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.guardarPartida(ARCHIVO_PARTIDA));
        assertEquals("Solo se puede guardar al comienzo de un turno", excepcion.getMessage());
        assertFalse(Files.exists(Path.of(ARCHIVO_PARTIDA)));
    }

    @Test
    public void probandoCargarConJugadoresDistintosLanzaExcepcionYNoCambiaElJuego() throws JuegoException, IOException {
        partidaGuardadaDeAnaYBeto();
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Caro");

        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.cargarPartida(ARCHIVO_PARTIDA, "Ana"));

        assertEquals("Los jugadores agregados no coinciden con los de la partida guardada", excepcion.getMessage());
        assertEquals(2, jugadoresDe(juego).size());
        assertTrue(manoDe(juego, "Caro").isEmpty());
        assertDoesNotThrow(juego::empezarPartida);
    }

    @Test
    public void probandoCargarConDistintaCantidadDeJugadoresLanzaExcepcion() throws JuegoException, IOException {
        partidaGuardadaDeAnaYBeto();
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        agregar(juego, "Caro");
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.cargarPartida(ARCHIVO_PARTIDA, "Ana"));
        assertEquals("Los jugadores agregados no coinciden con los de la partida guardada", excepcion.getMessage());
    }

    @Test
    public void probandoCargarPartidaInexistenteLanzaExcepcion() {
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.cargarPartida(ARCHIVO_PARTIDA, "Ana"));
        assertEquals("No existe una partida con ese nombre", excepcion.getMessage());
    }

    @Test
    public void probandoCargarSinHaberAgregadoElJugadorLanzaExcepcion() throws JuegoException, IOException {
        partidaGuardadaDeAnaYBeto();
        Juego juego = new Juego();
        agregar(juego, "Ana");
        agregar(juego, "Beto");
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.cargarPartida(ARCHIVO_PARTIDA, "Dani"));
        assertEquals("Primero tenes que agregar tu jugador", excepcion.getMessage());
    }

    @Test
    public void probandoCargarConPartidaEnCursoLanzaExcepcion() throws JuegoException, IOException {
        Juego juego = partidaGuardadaDeAnaYBeto();
        JuegoException excepcion = assertThrows(JuegoException.class, () -> juego.cargarPartida(ARCHIVO_PARTIDA, "Ana"));
        assertEquals("Ya hay una partida en curso", excepcion.getMessage());
    }

    @Test
    public void probandoTablaTopVaciaSeCargaComoTablaNueva() throws IOException, RemoteException {
        Files.write(Path.of(ARCHIVO_TABLA), new byte[0]);
        Juego juego = new Juego();
        assertTrue(juego.getJugadoresTabla().isEmpty());
    }

    @Test
    public void probandoTablaTopCorruptaSeCargaComoTablaNueva() throws IOException, RemoteException {
        Files.write(Path.of(ARCHIVO_TABLA), new byte[]{1, 2, 3, 4, 5});
        Juego juego = new Juego();
        assertTrue(juego.getJugadoresTabla().isEmpty());
    }
}
