# Parade - Juego de Cartas

Implementación del juego de cartas **Parade** utilizando **Java RMI** y arquitectura **MVC**. Permite partidas multijugador de 2 a 4 participantes con una estructura cliente-servidor, y ofrece interfaz gráfica y de consola.

Proyecto realizado como trabajo práctico integrador para la materia **Programación Orientada a Objetos** de la Universidad Nacional de Luján (UNLu).

## Reglas del juego

- El mazo tiene 66 cartas: 6 colores (rojo, azul, amarillo, negro, verde y violeta) con valores del 0 al 10.
- Al comenzar se colocan 6 cartas en el **carnaval** y cada jugador recibe 5 cartas.
- En su turno, el jugador tira una carta al final del carnaval. La carta tirada de valor N "salva" a las N cartas anteriores a ella.
- De las cartas no salvadas, el jugador debe agarrar las que tengan el mismo color que la carta tirada o un valor menor o igual. Esas cartas pasan a su área de juego.
- Al finalizar el turno el jugador roba una carta del mazo.
- Cuando un jugador junta los 6 colores o se termina el mazo, se juega una **última ronda** y luego una **ronda de descarte**, donde cada jugador descarta 2 cartas de su mano y las restantes pasan a su área de juego.
- Gana el jugador con **menos puntos**.



## Cómo ejecutar

1. Ejecutar `AppServidor.java`.
2. Ejecutar `AppCliente.java` una vez por cada jugador (de 2 a 4).

## Guardar y cargar partidas

- La partida se puede guardar al comienzo de un turno, antes de tirar una carta.
- Para cargarla, deben estar conectados los mismos jugadores (con los mismos nombres) que participaban de la partida guardada.

## Estructura del proyecto

- `src/AppServidor.java`: punto de entrada del servidor.
- `src/AppCliente.java`: punto de entrada del cliente.
- `src/ar/unlu/edu/mvc/modelo/`: lógica del juego (cartas, mazo, carnaval, jugador, área de juego, rondas, ranking y serialización).
- `src/ar/unlu/edu/mvc/controlador/`: controlador remoto que conecta la vista del cliente con el modelo del servidor.
- `src/ar/unlu/edu/mvc/vista/`: interfaces de usuario (consola y Swing).
