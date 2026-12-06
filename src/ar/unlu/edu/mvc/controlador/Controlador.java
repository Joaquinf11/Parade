package ar.unlu.edu.mvc.controlador;

import ar.edu.unlu.rmimvc.cliente.IControladorRemoto;
import ar.edu.unlu.rmimvc.observer.IObservableRemoto;
import ar.unlu.edu.mvc.exceptions.JuegoException;

import ar.unlu.edu.mvc.exceptions.TipoException;
import ar.unlu.edu.mvc.modelo.IJuego;
import ar.unlu.edu.mvc.modelo.IJugador;
import ar.unlu.edu.mvc.vista.IVista;


import ar.unlu.edu.mvc.modelo.Evento;

import java.io.IOException;
import java.rmi.RemoteException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Controlador implements IControladorRemoto {
    private final IVista vista;
    private String jugador;
    private  IJuego juego;

    public Controlador(IVista vista) {
        vista.setControlador(this);
        this.vista = vista;
    }

    public <T extends IObservableRemoto> void setModeloRemoto(T t) throws RemoteException {
        this.juego = (IJuego) t;
    }

    @Override
    public void actualizar(IObservableRemoto iObservableRemoto, Object o) throws RemoteException {
        switch ((Evento) o){
            case JUGADOR_AGREGADO:
                    this.vista.jugadorAgregado(getUltimoJugadorAgregado());
                 break;
            case PARTIDA_COMENZADA:
                this.vista.iniciarJuego();
                break;
            case CAMBIO_TURNO:
               this.vista.mostrarMensaje("Es el turno de " + getNombreJugadorTurno());
               if (isTurno()) {
                   this.vista.cambioDeTurno();
               }
                break;
            case CARTA_TIRADA:
                if (isTurno()) {
                    this.vista.cartaTirada();
                }
                break;
            case CARTA_AGREGADA_CARNAVAL:
                this.vista.mostrarCarnaval();
                break;
            case CARTA_AGREGADA_AREA:
                this.vista.mostrarAreaDeJuego(this.getNombreJugadorTurno());
                this.vista.mostrarCarnaval();
                break;
            case MAZO_SIN_CARTAS:
                this.vista.actualizarCantidadCartasMazo();
                break;
            case FIN_TURNO:
                if (isTurno()){
                    this.vista.finDeTurno();
                }
                this.vista.actualizarCantidadCartasMazo();
                break;
            case ULTIMA_RONDA:
                this.vista.comienzoUltimaRonda();
                break;
            case RONDA_DESCARTE:
                this.vista.comienzoRondaDescarte();
                break;
            case CARTA_DESCARTADA:
                this.vista.actualizarCartasEnMano();
                break;
            case FIN_PARTIDA:
                this.vista.finDelJuego(this.getNombreGanador());
                break;
            case ABANDONO_JUGADOR:
                this.vista.abandonoJugador();
                break;
            case PARTIDA_CARGADA:
                this.vista.partidaCargada();
                break;
        }
    }

    private String getUltimoJugadorAgregado() {
        try {
            return this.juego.getUltimoJugadorAgregado();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    private String getNombreGanador() {
        try {
            return this.juego.getGanador().getNombre();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void iniciar() {
        this.vista.iniciar();
    }



    public void agregarJugador(String nombre) {
        try {
            this.juego.agregarJugador(nombre);
            this.jugador = nombre;
        }catch (RemoteException e) {
            e.printStackTrace();
        }
        catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
            if (e.getTipo() == TipoException.JUGADOR_INVALIDO){
                this.vista.mostrarMenuInicial();
            }
        }
    }

    public boolean isTurno(){
        try {
            return this.juego.getJugadorTurno().getNombre().equals(this.jugador);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return false;
    }

    public void empezarPartida(){
        try {
            this.juego.empezarPartida();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
        }
    }

    public List<String> listarCartasCarnaval(){
        try {
            return  this.juego.listarCartasCarnaval();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }
    public List<IJugador> listarJugadores() {
        try {
            return this.juego.listarJugadores();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }
    public List<String> listarNombreJugadores() {
        List<String> resultado= new ArrayList<>();
        List<IJugador> jugadores= listarJugadores();
        for (IJugador jugador: jugadores) {
            resultado.add(jugador.getNombre());
        }
        return resultado;
    }

    public List<String> listarCartasEnMano(){
        try {
            return  this.juego.listarCartasEnMano(this.jugador);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }



    public String getNombreJugadorTurno(){
        try {
            return this.juego.getJugadorTurno().getNombre();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void jugarCarta(int cartaMano ){
        try {
            this.juego.tirarCarta(this.jugador, cartaMano);
        } catch (RemoteException e) {
            e.printStackTrace();

        }
        catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
        }
    }

    public void analizarCartasCarnaval(List<Integer> elegidas){
        try {
            this.juego.analizarCartasCarnaval(this.jugador, elegidas);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
        }
    }


    public Collection<List<String>> listarCartasArea(String nombreJugador) {
        try {
            return this.juego.listarCartasArea(nombreJugador);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public void finalizarTurno() {
        try {
            this.juego.finalizarTurno(this.jugador);
        }
        catch (RemoteException e) {
            e.printStackTrace();
        }
        catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
        }
    }


    public int getCantidadCartasMazo() {
        try {
            return this.juego.getCantidadCartasMazo();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return 0;
    }


    public void removeJugador(String jugador) {
        try {
            this.juego.sacarJugador(jugador,this);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
    }


    public void cargarPartida(String nombrePartida) {
        try {
            this.juego.cargarPartida(nombrePartida, this.jugador);
        } catch (RemoteException e) {
            e.printStackTrace();
        } catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
        }
    }

    public void guardarPartida(String nombrePartida) {
        try {
            this.juego.guardarPartida(nombrePartida);
            this.vista.mostrarMensaje("Partida guardada con exito");
        } catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
        } catch (IOException e) {
            this.vista.mostrarMensaje("No se pudo guardar la partida");
        }
    }

    public void nuevaPartida() {
        try {
            this.juego.nuevaPartida();
        } catch (RemoteException e) {
            e.printStackTrace();
        } catch (JuegoException e) {
            this.vista.mostrarMensaje(e.getMessage());
        }
    }

    public List<String> listarCartasAreaDadasVuelta(String nombreJugador) {
        try {
             return this.juego.listarCartasAreaDadasVuelta(nombreJugador);
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<IJugador> getJugadoresTabla() {
        try {
            return this.juego.getJugadoresTabla();
        } catch (RemoteException e) {
            e.printStackTrace();
        }
        return null;
    }
}
