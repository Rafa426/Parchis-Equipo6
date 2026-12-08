package parchis.modelo;

// Datos fijos del tablero.
//
// Cada ficha guarda su "progreso":
//   -1        = en la base
//   0 a 63    = recorriendo el circuito (0 es la casilla de salida de su color)
//   64 a 70   = pasillo final de su color (solo la recorre su dueno)
//   71        = meta
// La casilla real del circuito (0 a 67) se calcula con absoluta().
public final class Tablero {

    public static final int CASILLAS = 68;
    public static final int LARGO_BRAZO = 17;
    public static final int FIN_CIRCUITO = 63;
    public static final int META = 71;
    public static final int EN_BASE = -1;

    // El orden de los colores es el orden de los turnos (sentido horario).
    public static final String[] COLORES = {"Amarillo", "Azul", "Rojo", "Verde"};
    public static final String[] AVATARES = {"Gato", "Perro", "Robot", "Dragon", "Pez", "Buho"};

    private Tablero() {
    }

    public static int salida(int color) {
        return color * LARGO_BRAZO + 4;
    }

    public static int absoluta(int color, int progreso) {
        return (salida(color) + progreso) % CASILLAS;
    }
}
