package ar.unlu.edu.mvc.modelo;

import ar.unlu.edu.mvc.exceptions.JuegoException;
import ar.unlu.edu.mvc.exceptions.TipoException;

import java.io.Serial;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class Carnaval implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final List<Carta> cartas;

    public Carnaval() {
        this.cartas = new ArrayList<>();
    }

    public List<Carta> getCartas() {
        return List.copyOf(this.cartas);
    }


    public void agregarCarta(Carta carta) {
        this.cartas.add(carta);
    }

    private boolean puedeAgarrarCarnaval(Carta cartaTirada) {
        return   this.cartas.size() > cartaTirada.getValor();
    }

    public void validarEleccion(Carta cartaTirada, List<Integer> cartasElegidas) throws JuegoException {
        List<Integer> revisadas = new ArrayList<>();
        for (int cartaElegida : cartasElegidas) {
            if (cartaElegida < 0 || cartaElegida >= this.cartas.size()) {
                throw new JuegoException("La carta elegida del carnaval no existe", TipoException.CARTA_EXCEPTION);
            }
            if (revisadas.contains(cartaElegida)) {
                throw new JuegoException("No podes elegir la misma carta dos veces", TipoException.CARTA_EXCEPTION);
            }
            revisadas.add(cartaElegida);
        }
        if (!this.puedeAgarrarCarnaval(cartaTirada)) {
            throw new JuegoException("La carta tirada: " + cartaTirada.toString() + " tiene mayor valor a la cantidad de cartas que hay en el carnaval", TipoException.CARTA_EXCEPTION);
        }
        for (int cartaElegida : cartasElegidas) {
            if (this.estaSalvada(cartaElegida, cartaTirada)) {
                throw new JuegoException("Elegiste una carta salvada", TipoException.CARTA_EXCEPTION);
            }
        }
        for (int cartaElegida : cartasElegidas) {
            Carta carta = this.cartas.get(cartaElegida);
            if (!this.sePuedeAgarrar(carta, cartaTirada)) {
                throw new JuegoException("La carta elegida: " + carta.toString() + " no se puede agarrar", TipoException.CARTA_EXCEPTION);
            }
        }
        if (cartasElegidas.size() < this.indicesParaAgarrar(cartaTirada).size()) {
            throw new JuegoException("Podes seleccionar mas cartas del carnaval", TipoException.CARTA_EXCEPTION);
        }
    }

    public List<Carta> sacarCartas(List<Integer> indices) {
        List<Carta> sacadas = new ArrayList<>();
        for (int indice : indices) {
            sacadas.add(this.cartas.get(indice));
        }
        for (Carta carta : sacadas) {
            this.cartas.remove(carta);
        }
        return sacadas;
    }

    public boolean hayCartasParaAgarrar(Carta cartaTirada) {
        return !this.indicesParaAgarrar(cartaTirada).isEmpty();
    }

    private boolean estaSalvada(int indiceElegida, Carta cartaTirada) {
        return indiceElegida >= (this.cartas.size() - 1) - cartaTirada.getValor();
    }

    private boolean sePuedeAgarrar(Carta cartaCarnaval, Carta cartaTirada) {
        return cartaCarnaval.equalsColor(cartaTirada) || cartaCarnaval.getValor() <= cartaTirada.getValor();
    }

    private List<Integer> indicesParaAgarrar(Carta cartaTirada) {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < this.cartas.size(); i++) {
            if (!this.estaSalvada(i, cartaTirada) && this.sePuedeAgarrar(this.cartas.get(i), cartaTirada)) {
                indices.add(i);
            }
        }
        return indices;
    }

}
