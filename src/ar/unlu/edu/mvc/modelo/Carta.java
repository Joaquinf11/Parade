package ar.unlu.edu.mvc.modelo;

import java.io.Serial;
import java.io.Serializable;
import java.util.Objects;

public class Carta implements Serializable {
    @Serial
    private static final long serialVersionUID = 1L;
    private final int valor;
    private final Color color;

    public Carta(int valor, Color color) {
        this.valor = valor;
        this.color = color;
    }

    public int getValor() {
        return this.valor;
    }

    public Color getColor() {
        return this.color;
    }

    public boolean equalsColor(Carta carta){
        return carta.getColor() == this.color;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()){
            return false;
        }
        Carta carta = (Carta) o;
        return this.getColor().equals(carta.getColor()) && this.getValor() == carta.getValor();
    }

    @Override
    public int hashCode() {
        return Objects.hash(color, valor);
    }

    @Override
    public String toString(){
        return  this.getColor().toString() + "," + this.getValor();
    }
}
