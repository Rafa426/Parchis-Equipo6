package parchis.reglas;

import parchis.modelo.EstadoPartida;
import parchis.modelo.Tablero;

// Una ficha que esta en la base solo sale con un 5.
public class ReglaSacarConCinco extends ReglaBase {

    private static final int DADO_PARA_SALIR = 5;

    @Override
    public boolean permiteMover(EstadoPartida estado, int indiceJugador, int ficha, int dado) {
        int posicion = estado.getJugadores().get(indiceJugador).getFichas()[ficha];
        if (posicion == Tablero.EN_BASE) {
            return dado == DADO_PARA_SALIR;
        }
        return true;
    }
}
