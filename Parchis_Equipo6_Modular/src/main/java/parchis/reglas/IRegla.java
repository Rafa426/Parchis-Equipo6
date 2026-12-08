package parchis.reglas;

import parchis.modelo.EstadoPartida;
import parchis.modelo.Jugador;

// Una sola regla del juego. Cada regla es una clase aparte y se conecta al
// MotorReglas con agregar(). Para crear una regla nueva basta con extender
// ReglaBase y escribir solo los metodos que esa regla necesita.
public interface IRegla {

    // Dice si esta regla deja mover la ficha con ese dado.
    // La ficha solo se puede mover si TODAS las reglas la dejan.
    boolean permiteMover(EstadoPartida estado, int indiceJugador, int ficha, int dado);

    // Se llama despues de mover la ficha. Devuelve un texto para el evento
    // (por ejemplo " y captura...") o "" si la regla no hizo nada.
    String despuesDeMover(EstadoPartida estado, int indiceJugador, int ficha, int dado);

    // Se llama cada vez que alguien tira el dado.
    void alTirar(int dado);

    // Despues de un tiro: true si el mismo jugador debe tirar otra vez.
    boolean repiteTurno(int dado);

    // Se llama cuando el turno pasa a otro jugador (o empieza la partida).
    void alCambiarTurno();

    // true si esta regla dice que el jugador ya gano.
    boolean haGanado(Jugador jugador);
}
