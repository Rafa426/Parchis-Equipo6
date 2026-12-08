package parchis.reglas;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import parchis.modelo.EstadoPartida;
import parchis.modelo.Jugador;
import parchis.modelo.Tablero;

// Junta todas las reglas (cada una es una clase IRegla) y las consulta.
// Para agregar o quitar una regla no hay que modificar esta clase:
// se crea la clase de la regla y se registra con agregar().
public class MotorReglas implements IReglas {

    private final List<IRegla> reglas = new ArrayList<IRegla>();
    private final Random azar = new Random();

    public void agregar(IRegla regla) {
        reglas.add(regla);
    }

    public void quitar(IRegla regla) {
        reglas.remove(regla);
    }

    @Override
    public int tirarDado() {
        return azar.nextInt(6) + 1;
    }

    // Una ficha se puede mover solo si todas las reglas lo permiten.
    @Override
    public List<Integer> movimientosValidos(EstadoPartida estado, int indiceJugador, int dado) {
        List<Integer> validos = new ArrayList<Integer>();
        int total = estado.getJugadores().get(indiceJugador).getFichas().length;
        for (int ficha = 0; ficha < total; ficha++) {
            boolean permitida = true;
            for (int i = 0; i < reglas.size(); i++) {
                if (!reglas.get(i).permiteMover(estado, indiceJugador, ficha, dado)) {
                    permitida = false;
                }
            }
            if (permitida) {
                validos.add(ficha);
            }
        }
        return validos;
    }

    // Avanza la ficha (sale de la base o suma el dado) y despues deja que
    // cada regla agregue su efecto (captura, meta, etc.).
    @Override
    public String mover(EstadoPartida estado, int indiceJugador, int ficha, int dado) {
        Jugador jugador = estado.getJugadores().get(indiceJugador);
        int[] fichas = jugador.getFichas();
        String texto;
        if (fichas[ficha] == Tablero.EN_BASE) {
            fichas[ficha] = 0;
            texto = jugador.getNombre() + " saca la ficha " + (ficha + 1);
        } else {
            fichas[ficha] = fichas[ficha] + dado;
            texto = jugador.getNombre() + " mueve la ficha " + (ficha + 1);
        }
        for (int i = 0; i < reglas.size(); i++) {
            texto = texto + reglas.get(i).despuesDeMover(estado, indiceJugador, ficha, dado);
        }
        return texto;
    }

    @Override
    public boolean haGanado(Jugador jugador) {
        for (int i = 0; i < reglas.size(); i++) {
            if (reglas.get(i).haGanado(jugador)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void alTirar(int dado) {
        for (int i = 0; i < reglas.size(); i++) {
            reglas.get(i).alTirar(dado);
        }
    }

    @Override
    public boolean repiteTurno(int dado) {
        for (int i = 0; i < reglas.size(); i++) {
            if (reglas.get(i).repiteTurno(dado)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void alCambiarTurno() {
        for (int i = 0; i < reglas.size(); i++) {
            reglas.get(i).alCambiarTurno();
        }
    }
}
