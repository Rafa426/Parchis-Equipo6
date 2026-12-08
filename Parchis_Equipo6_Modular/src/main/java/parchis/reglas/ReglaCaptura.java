package parchis.reglas;

import parchis.modelo.EstadoPartida;
import parchis.modelo.Jugador;
import parchis.modelo.Tablero;

// Si una ficha cae sobre una ficha rival, la rival regresa a su base.
// Solo cuenta en el circuito; en el pasillo final y en la meta no hay capturas.
public class ReglaCaptura extends ReglaBase {

    @Override
    public String despuesDeMover(EstadoPartida estado, int indiceJugador, int ficha, int dado) {
        Jugador jugador = estado.getJugadores().get(indiceJugador);
        int progreso = jugador.getFichas()[ficha];
        if (progreso < 0 || progreso > Tablero.FIN_CIRCUITO) {
            return "";
        }
        int casilla = Tablero.absoluta(jugador.getColor(), progreso);
        String texto = "";
        for (int k = 0; k < estado.getJugadores().size(); k++) {
            Jugador rival = estado.getJugadores().get(k);
            if (k == indiceJugador || !rival.isActivo()) {
                continue;
            }
            int[] fichas = rival.getFichas();
            for (int i = 0; i < fichas.length; i++) {
                boolean enCircuito = fichas[i] >= 0 && fichas[i] <= Tablero.FIN_CIRCUITO;
                if (enCircuito && Tablero.absoluta(rival.getColor(), fichas[i]) == casilla) {
                    fichas[i] = Tablero.EN_BASE;
                    texto = texto + " y captura la ficha " + (i + 1) + " de " + rival.getNombre();
                }
            }
        }
        return texto;
    }
}
