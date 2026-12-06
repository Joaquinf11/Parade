package ar.unlu.edu.mvc.modelo;

import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.edu.unlu.rmimvc.observer.IObservadorRemoto;
import ar.unlu.edu.mvc.exceptions.JuegoException;

import java.io.IOException;
import java.io.Serializable;
import java.rmi.RemoteException;
import java.util.List;
import java.util.Collection;

public interface IJuego  extends IObservableRemoto, Serializable {
    IJugador getJugadorTurno() throws RemoteException;

    void sacarJugador(String jugador, IObservadorRemoto o)throws RemoteException;

    void agregarJugador(String nombre) throws JuegoException,RemoteException;

    List<IJugador> listarJugadores() throws RemoteException;

    void empezarPartida() throws JuegoException, RemoteException;

    void tirarCarta(String jugador, int indice) throws JuegoException, RemoteException;

    void analizarCartasCarnaval(String jugador, List<Integer> indices) throws JuegoException, RemoteException;

    List<String> listarCartasCarnaval()throws RemoteException;

    List<String> listarCartasEnMano(String nombre)throws RemoteException;

    void finalizarTurno(String jugador) throws JuegoException, RemoteException;

    Collection<List<String>> listarCartasArea(String nombreJugador) throws RemoteException;

    IJugador getGanador() throws RemoteException;

    int getCantidadCartasMazo() throws RemoteException;

    void cargarPartida(String nombrePartida, String nombreJugador) throws JuegoException, RemoteException;

    void guardarPartida(String nombrePartida) throws JuegoException, IOException;

    String getUltimoJugadorAgregado() throws  RemoteException;

    void nuevaPartida() throws RemoteException, JuegoException;

    List<String> listarCartasAreaDadasVuelta(String nombreJugador) throws  RemoteException;

    List<IJugador> getJugadoresTabla() throws RemoteException;
}
