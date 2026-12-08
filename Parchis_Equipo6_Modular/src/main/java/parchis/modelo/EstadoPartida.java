package parchis.modelo;

import java.util.ArrayList;
import java.util.List;

// Todo lo que los jugadores necesitan ver de la partida. El anfitrion lo
// modifica y lo envia completo a todos despues de cada cambio.
public class EstadoPartida {

    public enum Fase {
        SALA, JUGANDO, FINALIZADA
    }

    private int version;
    private Fase fase = Fase.SALA;
    private final List<Jugador> jugadores = new ArrayList<Jugador>();
    private int turno = -1;
    private int dado;
    private boolean esperandoMover;
    // movibles[i] es true si la ficha i se puede mover con el dado actual
    private final boolean[] movibles = new boolean[4];
    private String evento = "";
    private String ganador = "";

    public int getVersion() {
        return version;
    }

    public void siguienteVersion() {
        version++;
    }

    public Fase getFase() {
        return fase;
    }

    public void setFase(Fase fase) {
        this.fase = fase;
    }

    public List<Jugador> getJugadores() {
        return jugadores;
    }

    public int getTurno() {
        return turno;
    }

    public void setTurno(int turno) {
        this.turno = turno;
    }

    public int getDado() {
        return dado;
    }

    public void setDado(int dado) {
        this.dado = dado;
    }

    public boolean isEsperandoMover() {
        return esperandoMover;
    }

    public void setEsperandoMover(boolean esperandoMover) {
        this.esperandoMover = esperandoMover;
    }

    public boolean puedeMover(int ficha) {
        return movibles[ficha];
    }

    public void marcarMovible(int ficha) {
        movibles[ficha] = true;
    }

    public void limpiarMovibles() {
        for (int i = 0; i < movibles.length; i++) {
            movibles[i] = false;
        }
    }

    public String getEvento() {
        return evento;
    }

    public void setEvento(String evento) {
        this.evento = evento.replace('|', ' ');
    }

    public String getGanador() {
        return ganador;
    }

    public void setGanador(String ganador) {
        this.ganador = ganador;
    }

    public Jugador jugadorDeColor(int color) {
        for (int i = 0; i < jugadores.size(); i++) {
            if (jugadores.get(i).getColor() == color) {
                return jugadores.get(i);
            }
        }
        return null;
    }

    public int indiceDeColor(int color) {
        for (int i = 0; i < jugadores.size(); i++) {
            if (jugadores.get(i).getColor() == color) {
                return i;
            }
        }
        return -1;
    }

    public Jugador jugadorEnTurno() {
        if (turno >= 0 && turno < jugadores.size()) {
            return jugadores.get(turno);
        }
        return null;
    }

    public int activos() {
        int total = 0;
        for (int i = 0; i < jugadores.size(); i++) {
            if (jugadores.get(i).isActivo()) {
                total++;
            }
        }
        return total;
    }

    // Pasa al siguiente jugador activo. Los que abandonaron se saltan.
    public void avanzarTurno() {
        int n = jugadores.size();
        for (int i = 1; i <= n; i++) {
            int k = (turno + i) % n;
            if (jugadores.get(k).isActivo()) {
                turno = k;
                return;
            }
        }
    }

    // El estado viaja como lista de textos.
    public String[] aDatos() {
        String[] d = new String[8 + jugadores.size()];
        d[0] = String.valueOf(version);
        d[1] = fase.name();
        d[2] = String.valueOf(turno);
        d[3] = String.valueOf(dado);
        d[4] = esperandoMover ? "1" : "0";
        d[5] = evento;
        d[6] = ganador;
        String texto = "";
        for (int i = 0; i < movibles.length; i++) {
            texto = texto + (movibles[i] ? "1" : "0");
        }
        d[7] = texto;
        for (int i = 0; i < jugadores.size(); i++) {
            d[8 + i] = jugadores.get(i).serializar();
        }
        return d;
    }

    public static EstadoPartida deDatos(String[] d) {
        EstadoPartida e = new EstadoPartida();
        e.version = Integer.parseInt(d[0]);
        e.fase = Fase.valueOf(d[1]);
        e.turno = Integer.parseInt(d[2]);
        e.dado = Integer.parseInt(d[3]);
        e.esperandoMover = d[4].equals("1");
        e.evento = d[5];
        e.ganador = d[6];
        for (int i = 0; i < e.movibles.length; i++) {
            e.movibles[i] = d[7].charAt(i) == '1';
        }
        for (int i = 8; i < d.length; i++) {
            e.jugadores.add(Jugador.deserializar(d[i]));
        }
        return e;
    }
}
