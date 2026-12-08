package parchis.reglas;

import parchis.modelo.Jugador;

// Gana quien lleve todas sus fichas (cuatro) a la meta.
public class ReglaGanarConCuatro extends ReglaBase {

    @Override
    public boolean haGanado(Jugador jugador) {
        return jugador.fichasEnMeta() == jugador.getFichas().length;
    }
}
