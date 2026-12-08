package parchis.reglas;

import parchis.modelo.EstadoPartida;
import parchis.modelo.Tablero;

// Para llegar a la meta la cuenta debe ser exacta: si el dado se pasa de la
// meta, esa ficha no se puede mover.
public class ReglaMetaExacta extends ReglaBase {

    @Override
    public boolean permiteMover(EstadoPartida estado, int indiceJugador, int ficha, int dado) {
        int posicion = estado.getJugadores().get(indiceJugador).getFichas()[ficha];
        if (posicion == Tablero.EN_BASE) {
            return true; // de la base se encarga ReglaSacarConCinco
        }
        return posicion + dado <= Tablero.META;
    }

    @Override
    public String despuesDeMover(EstadoPartida estado, int indiceJugador, int ficha, int dado) {
        int posicion = estado.getJugadores().get(indiceJugador).getFichas()[ficha];
        if (posicion == Tablero.META) {
            return " y llega a la meta";
        }
        return "";
    }
}
