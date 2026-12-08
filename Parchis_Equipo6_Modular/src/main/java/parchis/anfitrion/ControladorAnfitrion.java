package parchis.anfitrion;

import java.util.List;
import java.util.Random;
import parchis.comunicacion.IComunicacion;
import parchis.comunicacion.IManejador;
import parchis.comunicacion.Mensaje;
import parchis.modelo.EstadoPartida;
import parchis.modelo.EstadoPartida.Fase;
import parchis.modelo.Jugador;
import parchis.modelo.Tablero;
import parchis.reglas.IReglas;

// Solo existe en la computadora del anfitrion. Recibe lo que piden los
// jugadores (registro, listo, tirar, mover, salir), comprueba que sea valido,
// actualiza el estado de la partida y se lo envia a todos.
public class ControladorAnfitrion implements IManejador {

    private static final int MAX_JUGADORES = 4;

    private final IComunicacion red;
    private final IReglas reglas;
    private final EstadoPartida estado = new EstadoPartida();
    private final Random azar = new Random();
    private int colorAnfitrion = -1;

    public ControladorAnfitrion(IComunicacion red, IReglas reglas) {
        this.red = red;
        this.reglas = reglas;
        red.registrar("REGISTRO", this);
        red.registrar("LISTO", this);
        red.registrar("INICIAR", this);
        red.registrar("TIRAR", this);
        red.registrar("MOVER", this);
        red.registrar("SALIR", this);
    }

    @Override
    public synchronized void manejar(Mensaje m) {
        String tipo = m.getTipo();
        if (tipo.equals("REGISTRO")) {
            registro(m);
        } else if (tipo.equals("LISTO")) {
            listo(m);
        } else if (tipo.equals("INICIAR")) {
            iniciar(m);
        } else if (tipo.equals("TIRAR")) {
            tirar(m);
        } else if (tipo.equals("MOVER")) {
            mover(m);
        } else if (tipo.equals("SALIR")) {
            salir(m);
        }
    }

    // ---------- sala ----------

    private void registro(Mensaje m) {
        String nombre = Jugador.limpiar(m.getDato(0));
        int color = Integer.parseInt(m.getDato(1));
        String avatar = Jugador.limpiar(m.getDato(2));
        int puerto = Integer.parseInt(m.getDato(3));
        String ip = m.getIpOrigen();

        String error = validarRegistro(nombre, color, avatar);
        if (error != null) {
            red.enviar(ip, puerto, new Mensaje("ERROR", error));
            return;
        }
        Jugador jugador = new Jugador(nombre, color, avatar);
        jugador.setDireccion(ip, puerto);
        if (colorAnfitrion < 0) {
            colorAnfitrion = color; // el primero en registrarse es el anfitrion
        }
        // los jugadores quedan ordenados por color: ese es el orden de los turnos
        int posicion = 0;
        while (posicion < estado.getJugadores().size()
                && estado.getJugadores().get(posicion).getColor() < color) {
            posicion++;
        }
        estado.getJugadores().add(posicion, jugador);
        publicar(nombre + " entra a la sala");
    }

    private String validarRegistro(String nombre, int color, String avatar) {
        if (estado.getFase() != Fase.SALA) {
            return "La partida ya inicio";
        }
        if (estado.getJugadores().size() >= MAX_JUGADORES) {
            return "La sala esta llena";
        }
        if (nombre.isEmpty()) {
            return "Escribe un nombre";
        }
        if (avatar.isEmpty()) {
            return "Elige un avatar";
        }
        if (color < 0 || color >= Tablero.COLORES.length) {
            return "Color invalido";
        }
        for (int i = 0; i < estado.getJugadores().size(); i++) {
            Jugador j = estado.getJugadores().get(i);
            if (j.getColor() == color) {
                return "Ese color ya fue elegido";
            }
            if (j.getNombre().equalsIgnoreCase(nombre)) {
                return "Ese nombre ya esta en uso";
            }
        }
        return null;
    }

    private void listo(Mensaje m) {
        Jugador jugador = estado.jugadorDeColor(Integer.parseInt(m.getDato(0)));
        if (jugador == null || estado.getFase() != Fase.SALA) {
            return;
        }
        jugador.setListo(!jugador.isListo());
        // con cuatro jugadores listos la partida inicia sola
        if (estado.getJugadores().size() == MAX_JUGADORES && todosListos()) {
            comenzar();
        } else if (jugador.isListo()) {
            publicar(jugador.getNombre() + " esta listo");
        } else {
            publicar(jugador.getNombre() + " ya no esta listo");
        }
    }

    private void iniciar(Mensaje m) {
        int color = Integer.parseInt(m.getDato(0));
        boolean puede = estado.getFase() == Fase.SALA
                && color == colorAnfitrion
                && estado.getJugadores().size() >= 2
                && todosListos();
        if (puede) {
            comenzar();
        }
    }

    private boolean todosListos() {
        for (int i = 0; i < estado.getJugadores().size(); i++) {
            if (!estado.getJugadores().get(i).isListo()) {
                return false;
            }
        }
        return true;
    }

    private void comenzar() {
        estado.setFase(Fase.JUGANDO);
        estado.setTurno(azar.nextInt(estado.getJugadores().size())); // empieza uno al azar
        estado.setDado(0);
        quitarEspera();
        reglas.alCambiarTurno();
        publicar("Comienza la partida, inicia " + estado.jugadorEnTurno().getNombre());
    }

    // ---------- turnos ----------

    private boolean esTurno(int color) {
        Jugador enTurno = estado.jugadorEnTurno();
        return estado.getFase() == Fase.JUGANDO && enTurno != null && enTurno.getColor() == color;
    }

    private void tirar(Mensaje m) {
        int color = Integer.parseInt(m.getDato(0));
        if (!esTurno(color) || estado.isEsperandoMover()) {
            return;
        }
        int indice = estado.getTurno();
        int dado = reglas.tirarDado();
        estado.setDado(dado);
        reglas.alTirar(dado);

        String nombre = estado.getJugadores().get(indice).getNombre();
        List<Integer> validos = reglas.movimientosValidos(estado, indice, dado);
        if (validos.isEmpty()) {
            terminarTiro(nombre + " saca " + dado + " y no puede mover");
        } else {
            estado.setEsperandoMover(true);
            estado.limpiarMovibles();
            for (int i = 0; i < validos.size(); i++) {
                estado.marcarMovible(validos.get(i));
            }
            publicar(nombre + " saca " + dado);
        }
    }

    private void mover(Mensaje m) {
        int color = Integer.parseInt(m.getDato(0));
        int ficha = Integer.parseInt(m.getDato(1));
        if (!esTurno(color) || !estado.isEsperandoMover()) {
            return;
        }
        if (ficha < 0 || ficha > 3 || !estado.puedeMover(ficha)) {
            return;
        }
        int indice = estado.getTurno();
        String texto = reglas.mover(estado, indice, ficha, estado.getDado());
        Jugador jugador = estado.getJugadores().get(indice);
        if (reglas.haGanado(jugador)) {
            estado.setFase(Fase.FINALIZADA);
            quitarEspera();
            estado.setGanador(jugador.getNombre());
            publicar(texto + ". " + jugador.getNombre() + " gana la partida");
            return;
        }
        terminarTiro(texto);
    }

    // Despues de un tiro, las reglas dicen si el jugador tira otra vez;
    // si no, pasa el turno al siguiente jugador.
    private void terminarTiro(String texto) {
        quitarEspera();
        if (reglas.repiteTurno(estado.getDado())) {
            publicar(texto + ". Tira otra vez");
            return;
        }
        reglas.alCambiarTurno();
        estado.avanzarTurno();
        publicar(texto + ". Turno de " + estado.jugadorEnTurno().getNombre());
    }

    private void quitarEspera() {
        estado.setEsperandoMover(false);
        estado.limpiarMovibles();
    }

    // ---------- abandono ----------

    private void salir(Mensaje m) {
        int color = Integer.parseInt(m.getDato(0));
        Jugador jugador = estado.jugadorDeColor(color);
        if (jugador == null) {
            return;
        }
        if (color == colorAnfitrion) {
            cerrarPartida();
            return;
        }
        if (estado.getFase() == Fase.SALA) {
            estado.getJugadores().remove(jugador);
            publicar(jugador.getNombre() + " sale de la sala");
            return;
        }
        if (!jugador.isActivo()) {
            return;
        }
        boolean eraSuTurno = estado.getFase() == Fase.JUGANDO && estado.jugadorEnTurno() == jugador;
        jugador.setActivo(false);
        jugador.retirarFichas();
        if (estado.getFase() == Fase.JUGANDO && estado.activos() <= 1) {
            for (int i = 0; i < estado.getJugadores().size(); i++) {
                if (estado.getJugadores().get(i).isActivo()) {
                    estado.setGanador(estado.getJugadores().get(i).getNombre());
                }
            }
            estado.setFase(Fase.FINALIZADA);
            quitarEspera();
            publicar(jugador.getNombre() + " abandona. " + estado.getGanador() + " gana la partida");
            return;
        }
        if (eraSuTurno) {
            quitarEspera();
            reglas.alCambiarTurno();
            estado.avanzarTurno();
            publicar(jugador.getNombre() + " abandona. Turno de " + estado.jugadorEnTurno().getNombre());
        } else {
            publicar(jugador.getNombre() + " abandona la partida");
        }
    }

    // El anfitrion cierra la partida: se avisa a todos los demas.
    public synchronized void cerrarPartida() {
        Mensaje fin = new Mensaje("FIN", "El anfitrion cerro la partida");
        for (int i = 0; i < estado.getJugadores().size(); i++) {
            Jugador j = estado.getJugadores().get(i);
            if (j.getColor() != colorAnfitrion && j.isActivo() && j.getIp() != null) {
                red.enviar(j.getIp(), j.getPuerto(), fin);
            }
        }
    }

    // Sube la version del estado y lo envia a todos los jugadores activos.
    private void publicar(String evento) {
        estado.setEvento(evento);
        estado.siguienteVersion();
        Mensaje mensaje = new Mensaje("ESTADO", estado.aDatos());
        for (int i = 0; i < estado.getJugadores().size(); i++) {
            Jugador j = estado.getJugadores().get(i);
            if (j.isActivo() && j.getIp() != null) {
                red.enviar(j.getIp(), j.getPuerto(), mensaje);
            }
        }
    }
}
