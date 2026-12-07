package ar.unlu.edu.mvc.modelo;

import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;
import ar.edu.unlu.rmimvc.observer.ObservableRemoto;
import ar.unlu.edu.mvc.exceptions.JuegoException;
import ar.unlu.edu.mvc.exceptions.TipoException;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.*;

public class Juego extends ObservableRemoto implements IJuego {
    private final List<Jugador> jugadores;
    private Partida partida;
    private TablaTop tablaTop;
    private transient int vistasConectadas;

    public Juego() {
        this.jugadores = new LinkedList<>();
        this.partida = new Partida(this.jugadores, this);
        this.tablaTop = cargarTablaTop();
    }

    private TablaTop cargarTablaTop() {
        try {
            Object recuperado = new Serializador("TablaTop").recuperar();
            if (recuperado instanceof TablaTop) {
                return (TablaTop) recuperado;
            }
        } catch (IOException | ClassNotFoundException e) {
            e.printStackTrace();
        }
        return new TablaTop();
    }

    @Override
    public void agregarObservador(IObservadorRemoto observador) throws RemoteException {
        super.agregarObservador(observador);
        this.vistasConectadas++;
    }

    @Override
    public void removerObservador(IObservadorRemoto observador) throws RemoteException {
        super.removerObservador(observador);
        this.vistasConectadas--;
    }

    private void validarTodasLasVistasTienenJugador() throws JuegoException {
        if (this.jugadores.size() < this.vistasConectadas) {
            throw new JuegoException("Todavia hay jugadores que no ingresaron su nombre", TipoException.FALTAN_JUGADORES);
        }
    }

    @Override
    public int getCantidadCartasMazo() {
        return this.partida.getCantidadCartasMazo();
    }

    @Override
    public void cargarPartida(String nombrePartida, String nombreJugador) throws JuegoException, RemoteException {
        if (hayPartidaEnCurso()) {
            throw new JuegoException("Ya hay una partida en curso", TipoException.PARTIDA_EN_CURSO);
        }
        if (buscarJugador(nombreJugador) == null) {
            throw new JuegoException("Primero tenes que agregar tu jugador", TipoException.JUGADOR_INVALIDO);
        }
        validarTodasLasVistasTienenJugador();
        Partida guardada = recuperarPartida(nombrePartida);
        validarPartidaGuardada(guardada);
        this.jugadores.clear();
        this.jugadores.addAll(guardada.getJugadores());
        this.partida = guardada;
        this.partida.setJuego(this);
        this.notificar(Evento.PARTIDA_CARGADA);
        this.partida.notificarCarga();
    }

    private Partida recuperarPartida(String nombrePartida) throws JuegoException {
        Object recuperado;
        try {
            recuperado = new Serializador(nombrePartida).recuperar();
        } catch (IOException | ClassNotFoundException e) {
            throw new JuegoException("No se pudo cargar la partida", TipoException.PARTIDA_INVALIDA);
        }
        if (!(recuperado instanceof Partida)) {
            throw new JuegoException("No existe una partida con ese nombre", TipoException.PARTIDA_INVALIDA);
        }
        return (Partida) recuperado;
    }

    private void validarPartidaGuardada(Partida guardada) throws JuegoException {
        if (!guardada.estaEnCurso()) {
            throw new JuegoException("La partida guardada ya termino", TipoException.PARTIDA_INVALIDA);
        }
        if (guardada.getJugadores().size() != this.jugadores.size()) {
            throw new JuegoException("Los jugadores agregados no coinciden con los de la partida guardada", TipoException.PARTIDA_INVALIDA);
        }
        for (Jugador jugador : guardada.getJugadores()) {
            if (buscarJugador(jugador.getNombre()) == null) {
                throw new JuegoException("Los jugadores agregados no coinciden con los de la partida guardada", TipoException.PARTIDA_INVALIDA);
            }
        }
    }

    @Override
    public void guardarPartida(String nombrePartida) throws JuegoException, IOException {
        if (!hayPartidaEnCurso()) {
            throw new JuegoException("No hay una partida en curso para guardar", TipoException.PARTIDA_INVALIDA);
        }
        if (nombrePartida == null || nombrePartida.isBlank()) {
            throw new JuegoException("Debe ingresar un nombre para guardar la partida", TipoException.PARTIDA_INVALIDA);
        }
        if (!this.partida.estaAlComienzoDelTurno()) {
            throw new JuegoException("Solo se puede guardar al comienzo de un turno", TipoException.PARTIDA_INVALIDA);
        }
        new Serializador(nombrePartida).persistir(this.partida);
    }

    @Override
    public String getUltimoJugadorAgregado() throws RemoteException {
        return this.jugadores.getLast().getNombre();
    }

    @Override
    public void nuevaPartida() throws RemoteException, JuegoException {
        validarPuedeComenzar();
        this.reiniciarEstado();
        this.empezarPartida();
    }

    private void reiniciarEstado() {
        for (Jugador jugador : this.jugadores) {
            jugador.resetNuevoJuego();
        }
        this.partida = new Partida(this.jugadores, this);
    }

    @Override
    public List<String> listarCartasAreaDadasVuelta(String nombreJugador) throws RemoteException {
        return buscarJugador(nombreJugador).listarCartasDadasVuelta();
    }

    @Override
    public List<IJugador> getJugadoresTabla() throws RemoteException {
        return new ArrayList<>(this.tablaTop.getJugadores());
    }

    @Override
    public void sacarJugador(String nombre, IObservadorRemoto o) throws RemoteException {
        removerObservador(o);
        Jugador jugador = buscarJugador(nombre);
        if (jugador != null) {
            this.jugadores.remove(jugador);
            this.reiniciarEstado();
            this.notificar(Evento.ABANDONO_JUGADOR);
        }
    }

    private Jugador buscarJugador(String nombre) {
        for (Jugador jugador : this.jugadores) {
            if (jugador.getNombre().equals(nombre)) {
                return jugador;
            }
        }
        return null;
    }

    @Override
    public void agregarJugador(String nombre) throws JuegoException, RemoteException {
        if (nombre.isEmpty()) {
            throw new JuegoException("El nombre ingresado es invalido", TipoException.JUGADOR_INVALIDO);
        } else if (this.jugadores.size() == 4) {
            throw new JuegoException("No se pueden agregar mas jugadores", TipoException.JUGADOR_INVALIDO);
        } else if (buscarJugador(nombre) == null) {
            Jugador jugador = new Jugador(nombre);
            this.jugadores.add(jugador);
            this.notificar(Evento.JUGADOR_AGREGADO);
        } else {
            throw new JuegoException("El jugador ya se encuentra agregado", TipoException.JUGADOR_YA_AGREGADO);
        }
    }

    @Override
    public void empezarPartida() throws JuegoException, RemoteException {
        validarPuedeComenzar();
        this.partida.iniciar();
    }

    private void validarPuedeComenzar() throws JuegoException, RemoteException {
        if (hayPartidaEnCurso()) {
            throw new JuegoException("Ya hay una partida en curso", TipoException.PARTIDA_EN_CURSO);
        }
        if (!sePuedeComenzar()) {
            throw new JuegoException("Faltan jugadores", TipoException.FALTAN_JUGADORES);
        }
        validarTodasLasVistasTienenJugador();
    }

    private void validarPartidaEnCurso() throws JuegoException {
        if (!hayPartidaEnCurso()) {
            throw new JuegoException("No hay una partida en curso", TipoException.PARTIDA_INVALIDA);
        }
    }

    private boolean hayPartidaEnCurso() {
        return this.partida.estaEnCurso();
    }

    @Override
    public void tirarCarta(String jugador, int cartaElegida) throws JuegoException, RemoteException {
        validarPartidaEnCurso();
        this.partida.tirarCarta(jugador, cartaElegida);
    }

    @Override
    public void analizarCartasCarnaval(String jugador, List<Integer> cartasElegidas) throws JuegoException, RemoteException {
        validarPartidaEnCurso();
        this.partida.analizarCartasCarnaval(jugador, cartasElegidas);
    }

    @Override
    public void finalizarTurno(String jugador) throws JuegoException, RemoteException {
        validarPartidaEnCurso();
        this.partida.finalizarTurno(jugador);
    }

    public void registrarVictoria(Jugador ganador) {
        ganador.sumarVictoria();
        this.tablaTop.agregarJugador(ganador);
        try {
            new Serializador("TablaTop").persistir(this.tablaTop);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public IJugador getGanador() throws RemoteException {
        return this.partida.getGanador();
    }

    private boolean sePuedeComenzar() {
        return this.jugadores.size() > 1;
    }

    @Override
    public Collection<List<String>> listarCartasArea(String nombreJugador) throws RemoteException {
        Collection<List<String>> resultado = new ArrayList<>();
        Jugador jugador = buscarJugador(nombreJugador);
        for (List<Carta> cartas : jugador.getCartasArea()) {
            List<String> listaNueva = new ArrayList<>();
            for (Carta carta : cartas) {
                listaNueva.add(carta.toString());
            }
            resultado.add(listaNueva);
        }
        return resultado;
    }

    @Override
    public List<IJugador> listarJugadores() throws RemoteException {
        return new ArrayList<>(this.jugadores);
    }

    @Override
    public IJugador getJugadorTurno() throws RemoteException {
        return this.partida.getJugadorTurno();
    }

    @Override
    public List<String> listarCartasCarnaval() throws RemoteException {
        List<String> resultado = new ArrayList<>();
        for (Carta carta : this.partida.getCartasCarnaval()) {
            resultado.add(carta.toString());
        }
        return resultado;
    }

    @Override
    public List<String> listarCartasEnMano(String nombre) throws RemoteException {
        Jugador jugador = this.buscarJugador(nombre);
        List<String> resultado = new ArrayList<>();
        for (Carta carta : jugador.getCartas()) {
            resultado.add(carta.toString());
        }
        return resultado;
    }

    public void notificar(Evento evento) {
        try {
            notificarObservadores(evento);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }

    public List<Jugador> getJugadores() {
        return this.jugadores;
    }

    Partida getPartida() {
        return this.partida;
    }
}
