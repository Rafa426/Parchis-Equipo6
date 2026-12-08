package parchis.reglas;

import java.util.List;
import parchis.modelo.EstadoPartida;
import parchis.modelo.Jugador;

// Lo unico que el anfitrion sabe de las reglas. Se puede cambiar el conjunto
// de reglas completo implementando esta interfaz (MotorReglas ya la implementa).
public interface IReglas {

    int tirarDado();

    // Numeros (0 a 3) de las fichas que se pueden mover con ese dado.
    List<Integer> movimientosValidos(EstadoPartida estado, int indiceJugador, int dado);

    // Mueve la ficha y devuelve un texto que describe lo que paso.
    String mover(EstadoPartida estado, int indiceJugador, int ficha, int dado);

    boolean haGanado(Jugador jugador);

    // Avisa que se tiro el dado (algunas reglas llevan la cuenta de los tiros).
    void alTirar(int dado);

    // Despues de un tiro: true si el mismo jugador debe tirar otra vez.
    boolean repiteTurno(int dado);

    // Avisa que el turno cambio de jugador o que empezo la partida.
    void alCambiarTurno();
}
