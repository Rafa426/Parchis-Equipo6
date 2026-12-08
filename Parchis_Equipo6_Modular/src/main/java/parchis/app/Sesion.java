package parchis.app;

import parchis.anfitrion.ControladorAnfitrion;
import parchis.comunicacion.IComunicacion;
import parchis.participante.Participante;

// Agrupa lo que se creo para una partida: red, participante y, si es el
// anfitrion, su controlador.
public class Sesion {

    private final IComunicacion red;
    private final Participante participante;
    private final ControladorAnfitrion anfitrion;

    public Sesion(IComunicacion red, Participante participante, ControladorAnfitrion anfitrion) {
        this.red = red;
        this.participante = participante;
        this.anfitrion = anfitrion;
    }

    public Participante getParticipante() {
        return participante;
    }

    public boolean esAnfitrion() {
        return anfitrion != null;
    }

    // Salida normal: avisa a los demas, espera a que se envie y cierra la red.
    public void cerrar() {
        if (anfitrion != null) {
            anfitrion.cerrarPartida();
        } else {
            participante.salir();
        }
        red.esperarEnvios();
        red.detener();
    }

    // Cierra la red sin avisar a nadie.
    public void detener() {
        red.detener();
    }
}
