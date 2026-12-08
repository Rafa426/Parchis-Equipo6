package parchis.reglas;

// Con un 6 se tira otra vez, maximo tres seis seguidos. Al sacar el tercer 6
// el jugador mueve y el turno pasa al siguiente.
public class ReglaSeisRepite extends ReglaBase {

    private static final int MAX_SEISES = 3;

    private int seisesSeguidos = 0;

    @Override
    public void alTirar(int dado) {
        if (dado == 6) {
            seisesSeguidos++;
        } else {
            seisesSeguidos = 0;
        }
    }

    @Override
    public boolean repiteTurno(int dado) {
        return dado == 6 && seisesSeguidos < MAX_SEISES;
    }

    @Override
    public void alCambiarTurno() {
        seisesSeguidos = 0;
    }
}
