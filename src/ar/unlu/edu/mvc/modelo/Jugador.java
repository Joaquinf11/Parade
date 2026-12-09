package ar.unlu.edu.mvc.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class Jugador implements IJugador, Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final String nombre;
    private List<Carta> cartasEnMano;
    private AreaDeJuego area;
    private int puntos;
    private int victorias;

    public Jugador(String nombre) {
        this.nombre = nombre;
        this.cartasEnMano = new ArrayList<>();
        this.area = new AreaDeJuego();
        this.puntos = 0;
        this.victorias = 0;
    }

    @Override
    public String getNombre() {
        return this.nombre;
    }

    public int getCantidadCartasEnArea() {
        return this.area.getCantidadDeCartasTotales();
    }

    public int getCantidadCartasColor(Color color) {
        return this.area.getCantidadDeCartasPorColor(color);
    }

    public boolean tiene6colores() {
        return this.area.tiene6colores();
    }

    public int getPuntos() {
        return this.puntos;
    }

    public void agarrarCarta(Carta carta) {
        this.cartasEnMano.add(carta);
    }

    public Carta sacarCarta(int indice) {
        return this.cartasEnMano.remove(indice);
    }

    public void agregarCartaAlAreaDeJuego(Carta carta) {
        this.area.agregarCarta(carta);
    }

    public void sumarPuntos() {
        this.puntos = this.area.calcularPuntos();

    }

    public List<Carta> getCartas() {
        return List.copyOf(this.cartasEnMano);
    }

    public Collection<List<Carta>> getCartasArea() {
        return this.area.getTodasLasCartas();
    }

    public void agregarCartasEnManoAlArea() {
        for (Carta carta : this.cartasEnMano) {
            this.area.agregarCarta(carta);
        }
        this.cartasEnMano.clear();
    }

    public void resetNuevoJuego() {
        this.puntos = 0;
        this.area = new AreaDeJuego();
        this.cartasEnMano = new ArrayList<>();

    }

    public void sumarVictoria() {
        this.victorias++;
    }

    public int getVictorias() {
        return this.victorias;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        Jugador jugador = (Jugador) o;
        return nombre.equals(jugador.nombre);
    }

    @Override
    public int hashCode() {
        return nombre.hashCode();
    }

    public List<String> listarCartasDadasVuelta() {
        return this.area.listarCartasDadasVuelta();
    }

    public void ponerCartasBocaAbajo(Color color) {
        this.area.ponerCartasBocaAbajo(color);
    }
}
