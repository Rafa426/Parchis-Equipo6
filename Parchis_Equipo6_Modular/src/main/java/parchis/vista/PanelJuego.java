package parchis.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.Toolkit;
import java.awt.datatransfer.StringSelection;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import parchis.modelo.EstadoPartida;
import parchis.modelo.EstadoPartida.Fase;
import parchis.modelo.Jugador;
import parchis.modelo.Tablero;

public class PanelJuego extends JPanel {

    // true  = modo calibración: haces clic en el tablero siguiendo las instrucciones en pantalla
    // false = modo normal (cuando ya pegaste las coordenadas en inicializarCoordenadas)
    private static final boolean MODO_CALIBRACION = false;

    // Tamaño de referencia: todas las coordenadas se guardan como si el tablero midiera 600x600
    // y se escalan al tamaño real de la ventana al dibujar.
    private static final int REF = 600;

    private final JLabel lblTurno = new JLabel(" ");
    private final JLabel lblDado = new JLabel("Dado: -");
    private final JButton btnDado = new JButton("Tirar dado");
    private final JButton[] btnFichas = new JButton[4];
    private final JButton btnSalir = new JButton("Salir de la partida");
    private final JTextArea txtLog = new JTextArea();
    private int ultimaVersion = -1;

    private final LienzoTablero lienzoTablero = new LienzoTablero();

    public PanelJuego() {
        setLayout(new BorderLayout(8, 8));

        lblTurno.setFont(lblTurno.getFont().deriveFont(Font.BOLD, 16f));
        add(lblTurno, BorderLayout.NORTH);

        add(lienzoTablero, BorderLayout.CENTER);

        JPanel controles = new JPanel(new GridLayout(0, 1, 4, 4));
        controles.add(lblDado);
        controles.add(btnDado);
        for (int i = 0; i < btnFichas.length; i++) {
            btnFichas[i] = new JButton("Mover ficha " + (i + 1));
            controles.add(btnFichas[i]);
        }
        controles.add(btnSalir);
        add(controles, BorderLayout.EAST);

        txtLog.setEditable(false);
        JScrollPane scrollLog = new JScrollPane(txtLog);
        scrollLog.setPreferredSize(new Dimension(100, 130));
        add(scrollLog, BorderLayout.SOUTH);
    }

    public JButton getBtnDado() { return btnDado; }
    public JButton getBtnFicha(int i) { return btnFichas[i]; }
    public JButton getBtnSalir() { return btnSalir; }

    public void reiniciar() {
        txtLog.setText("");
        ultimaVersion = -1;
    }

    public void actualizar(EstadoPartida estado, int miColor) {
        boolean jugando = estado.getFase() == Fase.JUGANDO;
        boolean miTurno = jugando && estado.indiceDeColor(miColor) == estado.getTurno();

        lblTurno.setText(textoTurno(estado, miTurno));
        if (estado.getDado() == 0) {
            lblDado.setText("Dado: -");
        } else {
            lblDado.setText("Dado: " + estado.getDado());
        }

        btnDado.setEnabled(miTurno && !estado.isEsperandoMover());
        for (int i = 0; i < btnFichas.length; i++) {
            btnFichas[i].setEnabled(miTurno && estado.isEsperandoMover() && estado.puedeMover(i));
        }

        if (estado.getVersion() > ultimaVersion) {
            ultimaVersion = estado.getVersion();
            txtLog.append(estado.getEvento() + "\n");
            txtLog.setCaretPosition(txtLog.getDocument().getLength());
        }

        lienzoTablero.setEstado(estado);
        lienzoTablero.repaint();
    }

    private String textoTurno(EstadoPartida estado, boolean miTurno) {
        if (estado.getFase() == Fase.FINALIZADA) return "PARTIDA TERMINADA. Ganador: " + estado.getGanador();
        if (miTurno) {
            if (estado.isEsperandoMover()) return "TU TURNO: elige una ficha para mover";
            return "TU TURNO: tira el dado";
        }
        Jugador j = estado.jugadorEnTurno();
        if (j == null) return " ";
        return "Turno de " + j.getNombre() + " (" + Tablero.COLORES[j.getColor()] + ")";
    }

    // =================================================================
    // LÓGICA GRÁFICA DEL TABLERO
    // =================================================================
    private class LienzoTablero extends JPanel {
        private BufferedImage imgTablero;
        private EstadoPartida estado;
        private final Map<String, Point> coordenadas = new HashMap<>();

        // Rutas donde se intentará encontrar la imagen (en el classpath).
        private final String[] RUTAS_IMAGEN = {
    "/imagenes/tablero.png",
    "/imagenes/tablero.jpg.png",
    "/parchis/vista/tablero.jpg.png",
    "/tablero.jpg.png"
};

        private final Color[] coloresFichas = {Color.YELLOW, Color.BLUE, Color.RED, Color.GREEN};

        // --- Estado del modo calibración ---
        private final List<String> clavesPendientes = new ArrayList<>();
        private final Map<String, Point> capturadas = new LinkedHashMap<>();

        public LienzoTablero() {
            setPreferredSize(new Dimension(REF, REF));
            cargarImagen();
            inicializarCoordenadas();

            if (MODO_CALIBRACION) {
                clavesPendientes.addAll(construirClaves());
            }

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    int refX = (int) Math.round(e.getX() * REF / (double) getWidth());
                    int refY = (int) Math.round(e.getY() * REF / (double) getHeight());

                    if (!MODO_CALIBRACION) {
                        System.out.println("coordenadas.put(\"CLAVE\", new Point(" + refX + ", " + refY + "));");
                        return;
                    }

                    if (SwingUtilities.isRightMouseButton(e)) {
                        deshacerUltimo();
                    } else {
                        capturar(new Point(refX, refY));
                    }
                    repaint();
                }
            });
        }

        private void cargarImagen() {
            for (String ruta : RUTAS_IMAGEN) {
                URL url = PanelJuego.class.getResource(ruta);
                if (url == null) continue;
                try {
                    imgTablero = ImageIO.read(url);
                    System.out.println("Tablero cargado desde: " + ruta);
                    return;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            System.err.println("ERROR: no se encontró la imagen del tablero en el classpath. Rutas probadas:");
            for (String ruta : RUTAS_IMAGEN) System.err.println("  " + ruta);
            System.err.println("Ponla en src/main/resources (por ejemplo src/main/resources/imagenes/tablero.png) "
                    + "y haz Clean and Build.");
        }

        private List<String> construirClaves() {
            List<String> claves = new ArrayList<>();
            int colores = Tablero.COLORES.length;
            for (int c = 0; c < colores; c++) {
                for (int f = 0; f < 4; f++) claves.add("BASE_" + c + "_" + f);
            }
            for (int i = 1; i <= 68; i++) claves.add("CASILLA_" + i);
            int pasos = Tablero.META - Tablero.FIN_CIRCUITO - 1;
            for (int c = 0; c < colores; c++) {
                for (int p = 1; p <= pasos; p++) claves.add("PASILLO_" + c + "_" + p);
            }
            for (int c = 0; c < colores; c++) claves.add("META_" + c);
            return claves;
        }

        private void capturar(Point p) {
            if (clavesPendientes.isEmpty()) return;
            String clave = clavesPendientes.remove(0);
            capturadas.put(clave, p);
            coordenadas.put(clave, p);
            if (clavesPendientes.isEmpty()) terminarCalibracion();
        }

        private void deshacerUltimo() {
            if (capturadas.isEmpty()) return;
            String ultima = null;
            for (String k : capturadas.keySet()) ultima = k;
            capturadas.remove(ultima);
            coordenadas.remove(ultima);
            clavesPendientes.add(0, ultima);
        }

        private void terminarCalibracion() {
            StringBuilder sb = new StringBuilder();
            for (Map.Entry<String, Point> en : capturadas.entrySet()) {
                sb.append("coordenadas.put(\"").append(en.getKey()).append("\", new Point(")
                  .append(en.getValue().x).append(", ").append(en.getValue().y).append("));\n");
            }
            System.out.println("===== COPIA ESTO DENTRO DE inicializarCoordenadas() =====");
            System.out.println(sb);
            try {
                Toolkit.getDefaultToolkit().getSystemClipboard()
                        .setContents(new StringSelection(sb.toString()), null);
                System.out.println("(Ya está copiado al portapapeles)");
            } catch (Exception ex) {
                System.out.println("(No se pudo copiar al portapapeles; cópialo de la consola)");
            }
        }

        public void setEstado(EstadoPartida estado) {
            this.estado = estado;
        }

        private void inicializarCoordenadas() {
            coordenadas.put("BASE_0_0", new Point(468, 466));
            coordenadas.put("BASE_0_1", new Point(543, 466));
            coordenadas.put("BASE_0_2", new Point(468, 543));
            coordenadas.put("BASE_0_3", new Point(543, 543));
            coordenadas.put("BASE_1_0", new Point(468, 58));
            coordenadas.put("BASE_1_1", new Point(543, 58));
            coordenadas.put("BASE_1_2", new Point(468, 134));
            coordenadas.put("BASE_1_3", new Point(543, 134));
            coordenadas.put("BASE_2_0", new Point(57, 58));
            coordenadas.put("BASE_2_1", new Point(133, 58));
            coordenadas.put("BASE_2_2", new Point(57, 134));
            coordenadas.put("BASE_2_3", new Point(133, 134));
            coordenadas.put("BASE_3_0", new Point(57, 466));
            coordenadas.put("BASE_3_1", new Point(133, 466));
            coordenadas.put("BASE_3_2", new Point(57, 543));
            coordenadas.put("BASE_3_3", new Point(133, 543));
            coordenadas.put("CASILLA_1", new Point(375, 589));
            coordenadas.put("CASILLA_2", new Point(375, 562));
            coordenadas.put("CASILLA_3", new Point(375, 536));
            coordenadas.put("CASILLA_4", new Point(375, 509));
            coordenadas.put("CASILLA_5", new Point(375, 483));
            coordenadas.put("CASILLA_6", new Point(375, 456));
            coordenadas.put("CASILLA_7", new Point(375, 430));
            coordenadas.put("CASILLA_8", new Point(375, 403));
            coordenadas.put("CASILLA_9", new Point(397, 373));
            coordenadas.put("CASILLA_10", new Point(424, 373));
            coordenadas.put("CASILLA_11", new Point(451, 373));
            coordenadas.put("CASILLA_12", new Point(478, 373));
            coordenadas.put("CASILLA_13", new Point(505, 373));
            coordenadas.put("CASILLA_14", new Point(532, 373));
            coordenadas.put("CASILLA_15", new Point(558, 373));
            coordenadas.put("CASILLA_16", new Point(585, 373));
            coordenadas.put("CASILLA_17", new Point(585, 300));
            coordenadas.put("CASILLA_18", new Point(585, 228));
            coordenadas.put("CASILLA_19", new Point(558, 228));
            coordenadas.put("CASILLA_20", new Point(532, 228));
            coordenadas.put("CASILLA_21", new Point(505, 228));
            coordenadas.put("CASILLA_22", new Point(478, 228));
            coordenadas.put("CASILLA_23", new Point(451, 228));
            coordenadas.put("CASILLA_24", new Point(424, 228));
            coordenadas.put("CASILLA_25", new Point(397, 228));
            coordenadas.put("CASILLA_26", new Point(375, 199));
            coordenadas.put("CASILLA_27", new Point(375, 172));
            coordenadas.put("CASILLA_28", new Point(375, 146));
            coordenadas.put("CASILLA_29", new Point(375, 119));
            coordenadas.put("CASILLA_30", new Point(375, 93));
            coordenadas.put("CASILLA_31", new Point(375, 66));
            coordenadas.put("CASILLA_32", new Point(375, 40));
            coordenadas.put("CASILLA_33", new Point(375, 13));
            coordenadas.put("CASILLA_34", new Point(301, 13));
            coordenadas.put("CASILLA_35", new Point(227, 13));
            coordenadas.put("CASILLA_36", new Point(227, 40));
            coordenadas.put("CASILLA_37", new Point(227, 66));
            coordenadas.put("CASILLA_38", new Point(227, 93));
            coordenadas.put("CASILLA_39", new Point(227, 119));
            coordenadas.put("CASILLA_40", new Point(227, 146));
            coordenadas.put("CASILLA_41", new Point(227, 172));
            coordenadas.put("CASILLA_42", new Point(227, 199));
            coordenadas.put("CASILLA_43", new Point(202, 228));
            coordenadas.put("CASILLA_44", new Point(175, 228));
            coordenadas.put("CASILLA_45", new Point(148, 228));
            coordenadas.put("CASILLA_46", new Point(121, 228));
            coordenadas.put("CASILLA_47", new Point(94, 228));
            coordenadas.put("CASILLA_48", new Point(67, 228));
            coordenadas.put("CASILLA_49", new Point(40, 228));
            coordenadas.put("CASILLA_50", new Point(13, 228));
            coordenadas.put("CASILLA_51", new Point(13, 300));
            coordenadas.put("CASILLA_52", new Point(13, 373));
            coordenadas.put("CASILLA_53", new Point(40, 373));
            coordenadas.put("CASILLA_54", new Point(67, 373));
            coordenadas.put("CASILLA_55", new Point(94, 373));
            coordenadas.put("CASILLA_56", new Point(121, 373));
            coordenadas.put("CASILLA_57", new Point(148, 373));
            coordenadas.put("CASILLA_58", new Point(175, 373));
            coordenadas.put("CASILLA_59", new Point(202, 373));
            coordenadas.put("CASILLA_60", new Point(227, 403));
            coordenadas.put("CASILLA_61", new Point(227, 430));
            coordenadas.put("CASILLA_62", new Point(227, 456));
            coordenadas.put("CASILLA_63", new Point(227, 483));
            coordenadas.put("CASILLA_64", new Point(227, 509));
            coordenadas.put("CASILLA_65", new Point(227, 536));
            coordenadas.put("CASILLA_66", new Point(227, 562));
            coordenadas.put("CASILLA_67", new Point(227, 589));
            coordenadas.put("CASILLA_68", new Point(301, 589));
            coordenadas.put("PASILLO_0_1", new Point(301, 562));
            coordenadas.put("PASILLO_0_2", new Point(301, 536));
            coordenadas.put("PASILLO_0_3", new Point(301, 509));
            coordenadas.put("PASILLO_0_4", new Point(301, 483));
            coordenadas.put("PASILLO_0_5", new Point(301, 456));
            coordenadas.put("PASILLO_0_6", new Point(301, 430));
            coordenadas.put("PASILLO_0_7", new Point(301, 403));
            coordenadas.put("PASILLO_1_1", new Point(558, 300));
            coordenadas.put("PASILLO_1_2", new Point(532, 300));
            coordenadas.put("PASILLO_1_3", new Point(505, 300));
            coordenadas.put("PASILLO_1_4", new Point(478, 300));
            coordenadas.put("PASILLO_1_5", new Point(451, 300));
            coordenadas.put("PASILLO_1_6", new Point(424, 300));
            coordenadas.put("PASILLO_1_7", new Point(397, 300));
            coordenadas.put("PASILLO_2_1", new Point(301, 40));
            coordenadas.put("PASILLO_2_2", new Point(301, 66));
            coordenadas.put("PASILLO_2_3", new Point(301, 93));
            coordenadas.put("PASILLO_2_4", new Point(301, 119));
            coordenadas.put("PASILLO_2_5", new Point(301, 146));
            coordenadas.put("PASILLO_2_6", new Point(301, 172));
            coordenadas.put("PASILLO_2_7", new Point(301, 199));
            coordenadas.put("PASILLO_3_1", new Point(40, 300));
            coordenadas.put("PASILLO_3_2", new Point(67, 300));
            coordenadas.put("PASILLO_3_3", new Point(94, 300));
            coordenadas.put("PASILLO_3_4", new Point(121, 300));
            coordenadas.put("PASILLO_3_5", new Point(148, 300));
            coordenadas.put("PASILLO_3_6", new Point(175, 300));
            coordenadas.put("PASILLO_3_7", new Point(202, 300));
            coordenadas.put("META_0", new Point(300, 350));
            coordenadas.put("META_1", new Point(352, 300));
            coordenadas.put("META_2", new Point(300, 252));
            coordenadas.put("META_3", new Point(247, 300));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2d = (Graphics2D) g;
            g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            double sx = getWidth() / (double) REF;
            double sy = getHeight() / (double) REF;

            if (imgTablero != null) {
                g2d.drawImage(imgTablero, 0, 0, getWidth(), getHeight(), this);
            } else {
                g2d.setColor(Color.DARK_GRAY);
                g2d.drawString("No se encontró la imagen del tablero (revisa la consola)", 20, 30);
            }

            if (estado != null) {
                int radio = Math.max(6, (int) Math.round(14 * Math.min(sx, sy)));

                for (Jugador j : estado.getJugadores()) {
                    if (!j.isActivo()) continue;

                    Color colorAwt = coloresFichas[j.getColor() % coloresFichas.length];
                    g2d.setColor(colorAwt);

                    for (int f = 0; f < j.getFichas().length; f++) {
                        int progreso = j.getFichas()[f];
                        String clave = obtenerClaveCoordenada(j.getColor(), f, progreso);
                        Point p = coordenadas.get(clave);

                        if (p != null) {
                            int px = (int) Math.round(p.x * sx);
                            int py = (int) Math.round(p.y * sy);
                            g2d.fillOval(px - radio, py - radio, radio * 2, radio * 2);
                            g2d.setColor(Color.BLACK);
                            g2d.drawOval(px - radio, py - radio, radio * 2, radio * 2);
                            g2d.setColor(colorAwt);
                        }
                    }
                }
            }

            if (MODO_CALIBRACION) dibujarCalibracion(g2d, sx, sy);
        }

        private void dibujarCalibracion(Graphics2D g2d, double sx, double sy) {
            for (Point p : capturadas.values()) {
                int px = (int) Math.round(p.x * sx);
                int py = (int) Math.round(p.y * sy);
                g2d.setColor(Color.MAGENTA);
                g2d.fillOval(px - 4, py - 4, 8, 8);
                g2d.setColor(Color.BLACK);
                g2d.drawOval(px - 4, py - 4, 8, 8);
            }

            String texto;
            if (clavesPendientes.isEmpty()) {
                texto = "Calibración completa. Coordenadas copiadas al portapapeles y en la consola.";
            } else {
                int total = capturadas.size() + clavesPendientes.size();
                texto = "Clic en: " + clavesPendientes.get(0)
                        + "   (" + (capturadas.size() + 1) + "/" + total + ")"
                        + "   |  clic derecho = deshacer";
            }
            g2d.setFont(g2d.getFont().deriveFont(Font.BOLD, 14f));
            int ancho = g2d.getFontMetrics().stringWidth(texto) + 16;
            g2d.setColor(new Color(0, 0, 0, 180));
            g2d.fillRect(0, 0, ancho, 28);
            g2d.setColor(Color.WHITE);
            g2d.drawString(texto, 8, 19);
        }

        private String obtenerClaveCoordenada(int color, int numFicha, int progreso) {
            if (progreso == Tablero.EN_BASE) {
                return "BASE_" + color + "_" + numFicha;
            }
            if (progreso <= Tablero.FIN_CIRCUITO) {
                return "CASILLA_" + (Tablero.absoluta(color, progreso) + 1);
            }
            if (progreso < Tablero.META) {
                int paso = progreso - Tablero.FIN_CIRCUITO;
                return "PASILLO_" + color + "_" + paso;
            }
            return "META_" + color;
        }
    }
}