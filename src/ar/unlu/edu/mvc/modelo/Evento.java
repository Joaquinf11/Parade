package ar.unlu.edu.mvc.modelo;

import java.io.Serializable;

public enum Evento implements Serializable {
    JUGADOR_AGREGADO,
    PARTIDA_COMENZADA,
    CAMBIO_TURNO,
    CARTA_TIRADA,
    CARTA_AGREGADA_CARNAVAL,
    CARTA_AGREGADA_AREA,
    FIN_TURNO,
    ULTIMA_RONDA,
    MAZO_SIN_CARTAS,
    RONDA_DESCARTE,
    CARTA_DESCARTADA,
    ABANDONO_JUGADOR,
    FIN_PARTIDA,
    PARTIDA_CARGADA
}
