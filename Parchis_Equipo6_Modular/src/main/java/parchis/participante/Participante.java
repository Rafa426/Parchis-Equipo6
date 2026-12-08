package parchis.participante;

import parchis.comunicacion.IComunicacion;
import parchis.comunicacion.IEscuchaFallos;
import parchis.comunicacion.IManejador;
import parchis.comunicacion.Mensaje;
import parchis.modelo.EstadoPartida;
import parchis.vista.IVista;

// Lo que existe en la computadora de cada jugador (tambien la del anfitrion).
// Envia al anfitrion lo que el jugador quiere hacer y le pasa a la vista el
// estado que recibe. No conoce las reglas: las aplica el anfitrion.
public class Participante implements IManejador, IEscuchaFallos {

    private final IComunicacion red;
    private final IVista vista;
    private final String ipAnfitrion;
    private final int puertoAnfitrion;
    private final int puertoLocal;
    private volatile int miColor = -1;
    private volatile EstadoPartida estado;

    public Participante(IComunicacion red, IVista vista, String ipAnfitrion,
            int puertoAnfitrion, int puertoLocal) {
        this.red = red;
        this.vista = vista;
        this.ipAnfitrion = ipAnfitrion;
        this.puertoAnfitrion = puertoAnfitrion;
        this.puertoLocal = puertoLocal;
        red.registrar("ESTADO", this);
        red.registrar("ERROR", this);
        red.registrar("FIN", this);
        red.setEscuchaFallos(this);
    }

    public int getMiColor() {
        return miColor;
    }

    public EstadoPartida getEstado() {
        return estado;
    }

    @Override
    public void manejar(Mensaje m) {
        String tipo = m.getTipo();
        if (tipo.equals("ESTADO")) {
            recibirEstado(m);
        } else if (tipo.equals("ERROR")) {
            vista.mostrarError(m.getDato(0));
        } else if (tipo.equals("FIN")) {
            vista.mostrarFin(m.getDato(0));
        }
    }

    @Override
    public void alFallarEnvio(String texto) {
        if (estado == null) {
            vista.mostrarError(texto);
        }
    }

    private void recibirEstado(Mensaje m) {
        EstadoPartida nuevo = EstadoPartida.deDatos(m.getDatos());
        EstadoPartida actual = estado;
        if (actual != null && nuevo.getVersion() <= actual.getVersion()) {
            return; // llego un estado viejo
        }
        estado = nuevo;
        vista.mostrarEstado(nuevo);
    }

    private void enviar(String tipo, String... datos) {
        red.enviar(ipAnfitrion, puertoAnfitrion, new Mensaje(tipo, datos));
    }

    public void unirse(String nombre, int color, String avatar) {
        miColor = color;
        enviar("REGISTRO", nombre, String.valueOf(color), avatar, String.valueOf(puertoLocal));
    }

    public void alternarListo() {
        enviar("LISTO", String.valueOf(miColor));
    }

    public void iniciarPartida() {
        enviar("INICIAR", String.valueOf(miColor));
    }

    public void tirarDado() {
        enviar("TIRAR", String.valueOf(miColor));
    }

    public void mover(int ficha) {
        enviar("MOVER", String.valueOf(miColor), String.valueOf(ficha));
    }

    public void salir() {
        enviar("SALIR", String.valueOf(miColor));
    }
}
