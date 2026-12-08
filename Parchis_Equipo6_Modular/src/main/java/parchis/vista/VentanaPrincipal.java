package parchis.vista;

import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import parchis.app.Ensamblador;
import parchis.app.Sesion;
import parchis.modelo.EstadoPartida;
import parchis.modelo.EstadoPartida.Fase;
import parchis.modelo.Jugador;
import parchis.participante.Participante;

// Ventana con tres pantallas (registro, sala y juego). Recibe los clics de
// todos los botones y se los pasa al Participante. Los metodos de IVista los
// llama el hilo de red, por eso cada uno pasa su trabajo al hilo de Swing
// con invokeLater.
public class VentanaPrincipal extends JFrame implements IVista, ActionListener {

    private final CardLayout cartas = new CardLayout();
    private final JPanel contenedor = new JPanel(cartas);
    private final PanelRegistro registro = new PanelRegistro();
    private final PanelSala sala = new PanelSala();
    private final PanelJuego juego = new PanelJuego();
    private Sesion sesion;
    private boolean finMostrado;

    // ---------- tareas para el hilo de Swing ----------

    private class TareaEstado implements Runnable {

        private final EstadoPartida estado;

        TareaEstado(EstadoPartida estado) {
            this.estado = estado;
        }

        @Override
        public void run() {
            pintarEstado(estado);
        }
    }

    private class TareaError implements Runnable {

        private final String texto;

        TareaError(String texto) {
            this.texto = texto;
        }

        @Override
        public void run() {
            pintarError(texto);
        }
    }

    private class TareaFin implements Runnable {

        private final String texto;

        TareaFin(String texto) {
            this.texto = texto;
        }

        @Override
        public void run() {
            pintarFin(texto);
        }
    }

    private class CierreVentana extends WindowAdapter {

        @Override
        public void windowClosing(WindowEvent e) {
            cerrarTodo();
        }
    }

    // ---------- construccion ----------

    public VentanaPrincipal() {
        super("Parchis - Equipo 6");
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        contenedor.add(registro, "registro");
        contenedor.add(sala, "sala");
        contenedor.add(juego, "juego");
        add(contenedor);

        registro.getBtnEntrar().addActionListener(this);
        sala.getBtnListo().addActionListener(this);
        sala.getBtnIniciar().addActionListener(this);
        sala.getBtnSalir().addActionListener(this);
        juego.getBtnDado().addActionListener(this);
        for (int i = 0; i < 4; i++) {
            juego.getBtnFicha(i).addActionListener(this);
        }
        juego.getBtnSalir().addActionListener(this);

        addWindowListener(new CierreVentana());
        
        // MODIFICADO: Aumenta el tamaño para que quepa el tablero de 600x600 y los botones,
        // y bloquea la redimensión para que las coordenadas no se desfasen.
        setSize(950, 650); 
        setResizable(false); 
        setLocationRelativeTo(null);
    }

    // ---------- clics de los botones ----------

    @Override
    public void actionPerformed(ActionEvent e) {
        Object origen = e.getSource();
        if (origen == registro.getBtnEntrar()) {
            entrar();
            return;
        }
        if (sesion == null) {
            return;
        }
        Participante p = sesion.getParticipante();
        if (origen == sala.getBtnListo()) {
            p.alternarListo();
        } else if (origen == sala.getBtnIniciar()) {
            p.iniciarPartida();
        } else if (origen == sala.getBtnSalir() || origen == juego.getBtnSalir()) {
            salirDeLaPartida();
        } else if (origen == juego.getBtnDado()) {
            p.tirarDado();
        } else {
            for (int i = 0; i < 4; i++) {
                if (origen == juego.getBtnFicha(i)) {
                    p.mover(i);
                }
            }
        }
    }

    private void entrar() {
        String nombre = Jugador.limpiar(registro.getNombre());
        if (nombre.isEmpty()) {
            aviso("Escribe un nombre de usuario");
            return;
        }
        int puertoLocal;
        int puertoAnfitrion;
        try {
            puertoLocal = Integer.parseInt(registro.getPuertoLocal());
            if (registro.esAnfitrion()) {
                puertoAnfitrion = puertoLocal;
            } else {
                puertoAnfitrion = Integer.parseInt(registro.getPuertoAnfitrion());
            }
        } catch (NumberFormatException e) {
            aviso("Los puertos deben ser numeros");
            return;
        }
        if (puertoLocal < 1 || puertoLocal > 65535 || puertoAnfitrion < 1 || puertoAnfitrion > 65535) {
            aviso("Los puertos deben estar entre 1 y 65535");
            return;
        }
        if (!registro.esAnfitrion() && registro.getIp().isEmpty()) {
            aviso("Escribe la IP del anfitrion");
            return;
        }
        try {
            sesion = Ensamblador.crear(this, registro.esAnfitrion(), registro.getIp(),
                    puertoAnfitrion, puertoLocal);
        } catch (IOException e) {
            aviso("No se pudo abrir el puerto " + puertoLocal + ". Puede estar ocupado.");
            return;
        }
        juego.reiniciar();
        finMostrado = false;
        registro.setOcupado(true, "Conectando...");
        sesion.getParticipante().unirse(nombre, registro.getColor(), registro.getAvatar());
    }

    private void salirDeLaPartida() {
        int r = JOptionPane.showConfirmDialog(this, "Seguro que quieres salir?", "Salir",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) {
            return;
        }
        if (sesion != null) {
            sesion.cerrar();
            sesion = null;
        }
        volverAlRegistro();
    }

    private void cerrarTodo() {
        if (sesion != null) {
            sesion.cerrar();
        }
        dispose();
        System.exit(0);
    }

    private void volverAlRegistro() {
        registro.setOcupado(false, " ");
        cartas.show(contenedor, "registro");
    }

    private void aviso(String texto) {
        JOptionPane.showMessageDialog(this, texto);
    }

    // ---------- IVista (llamados desde el hilo de red) ----------

    @Override
    public void mostrarEstado(EstadoPartida estado) {
        SwingUtilities.invokeLater(new TareaEstado(estado));
    }

    @Override
    public void mostrarError(String texto) {
        SwingUtilities.invokeLater(new TareaError(texto));
    }

    @Override
    public void mostrarFin(String texto) {
        SwingUtilities.invokeLater(new TareaFin(texto));
    }

    // ---------- trabajo real, ya en el hilo de Swing ----------

    private void pintarEstado(EstadoPartida estado) {
        if (sesion == null) {
            return;
        }
        int color = sesion.getParticipante().getMiColor();
        if (estado.jugadorDeColor(color) == null) {
            return;
        }
        if (estado.getFase() == Fase.SALA) {
            sala.actualizar(estado, color, sesion.esAnfitrion());
            cartas.show(contenedor, "sala");
            return;
        }
        juego.actualizar(estado, color);
        cartas.show(contenedor, "juego");
        if (estado.getFase() == Fase.FINALIZADA && !finMostrado) {
            finMostrado = true;
            aviso("Fin de la partida. Ganador: " + estado.getGanador());
        }
    }

    private void pintarError(String texto) {
        // si todavia no se entro a la sala, el registro fallo: se vuelve a la primera pantalla
        if (sesion != null && sesion.getParticipante().getEstado() == null) {
            sesion.detener();
            sesion = null;
            volverAlRegistro();
        }
        aviso(texto);
    }

    private void pintarFin(String texto) {
        if (sesion != null) {
            sesion.detener();
            sesion = null;
        }
        volverAlRegistro();
        aviso(texto);
    }
}
