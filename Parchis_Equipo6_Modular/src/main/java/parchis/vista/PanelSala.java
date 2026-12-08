package parchis.vista;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.NetworkInterface;
import java.net.SocketException;
import java.util.Enumeration;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import parchis.modelo.EstadoPartida;
import parchis.modelo.Jugador;
import parchis.modelo.Tablero;

// Pantalla 2: sala de espera. Muestra quien se ha registrado y quien esta listo.
public class PanelSala extends JPanel {

    private final JLabel lblTitulo = new JLabel(" ");
    private final JLabel lblIp = new JLabel(" ");
    private final JTextArea txtJugadores = new JTextArea();
    private final JButton btnListo = new JButton("Estoy listo");
    private final JButton btnIniciar = new JButton("Iniciar partida");
    private final JButton btnSalir = new JButton("Salir");
    private final String ipLocal = buscarIp();

    public PanelSala() {
        setLayout(new BorderLayout(10, 10));
        txtJugadores.setEditable(false);

        JPanel arriba = new JPanel(new GridLayout(0, 1));
        arriba.add(lblTitulo);
        arriba.add(lblIp);
        add(arriba, BorderLayout.NORTH);
        add(new JScrollPane(txtJugadores), BorderLayout.CENTER);

        JPanel botones = new JPanel(new FlowLayout());
        botones.add(btnListo);
        botones.add(btnIniciar);
        botones.add(btnSalir);
        add(botones, BorderLayout.SOUTH);
    }

    public JButton getBtnListo() {
        return btnListo;
    }

    public JButton getBtnIniciar() {
        return btnIniciar;
    }

    public JButton getBtnSalir() {
        return btnSalir;
    }

    public void actualizar(EstadoPartida estado, int miColor, boolean anfitrion) {
        lblTitulo.setText("SALA DE ESPERA - " + estado.getJugadores().size() + " de 4 jugadores");
        if (anfitrion) {
            lblIp.setText("IP para que se unan los demas: " + ipLocal);
        } else {
            lblIp.setText(" ");
        }

        String texto = "";
        boolean todosListos = true;
        for (int i = 0; i < estado.getJugadores().size(); i++) {
            Jugador j = estado.getJugadores().get(i);
            String estadoJugador = "esperando";
            if (j.isListo()) {
                estadoJugador = "LISTO";
            } else {
                todosListos = false;
            }
            texto = texto + j.getNombre() + "  |  color " + Tablero.COLORES[j.getColor()]
                    + "  |  avatar " + j.getAvatar() + "  |  " + estadoJugador + "\n";
        }
        txtJugadores.setText(texto);

        Jugador yo = estado.jugadorDeColor(miColor);
        if (yo != null && yo.isListo()) {
            btnListo.setText("Ya no estoy listo");
        } else {
            btnListo.setText("Estoy listo");
        }
        btnIniciar.setVisible(anfitrion);
        btnIniciar.setEnabled(todosListos && estado.getJugadores().size() >= 2);
    }

    private static String buscarIp() {
        String ips = "";
        try {
            Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces != null && interfaces.hasMoreElements()) {
                NetworkInterface ni = interfaces.nextElement();
                if (!ni.isUp() || ni.isLoopback()) {
                    continue;
                }
                Enumeration<InetAddress> direcciones = ni.getInetAddresses();
                while (direcciones.hasMoreElements()) {
                    InetAddress a = direcciones.nextElement();
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                        if (!ips.isEmpty()) {
                            ips = ips + " / ";
                        }
                        ips = ips + a.getHostAddress();
                    }
                }
            }
        } catch (SocketException e) {
            return "desconocida";
        }
        if (ips.isEmpty()) {
            return "desconocida";
        }
        return ips;
    }
}
