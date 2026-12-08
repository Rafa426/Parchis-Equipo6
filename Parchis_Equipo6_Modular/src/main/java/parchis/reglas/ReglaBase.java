package parchis.reglas;

import parchis.modelo.EstadoPartida;
import parchis.modelo.Jugador;

// Valores neutros: una regla que extiende esta clase solo reescribe lo que le
// interesa y lo demas no tiene efecto.
public abstract class ReglaBase implements IRegla {

    @Override
    public boolean permiteMover(EstadoPartida estado, int indiceJugador, int ficha, int dado) {
        return true;
    }

    @Override
    public String despuesDeMover(EstadoPartida estado, int indiceJugador, int ficha, int dado) {
        return "";
    }

    @Override
    public void alTirar(int dado) {
    }

    @Override
    public boolean repiteTurno(int dado) {
        return false;
    }

    @Override
    public void alCambiarTurno() {
    }

    @Override
    public boolean haGanado(Jugador jugador) {
        return false;
    }
}
