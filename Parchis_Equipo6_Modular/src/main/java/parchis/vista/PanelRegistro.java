package parchis.vista;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.GridLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JRadioButton;
import javax.swing.JTextField;
import parchis.modelo.Tablero;

// Pantalla 1: datos del jugador y de la conexion.
public class PanelRegistro extends JPanel implements ActionListener {

    private final JTextField txtNombre = new JTextField(14);
    private final JComboBox<String> cmbColor = new JComboBox<String>(Tablero.COLORES);
    private final JComboBox<String> cmbAvatar = new JComboBox<String>(Tablero.AVATARES);
    private final JRadioButton rbCrear = new JRadioButton("Crear partida", true);
    private final JRadioButton rbUnirse = new JRadioButton("Unirme a una partida");
    private final JTextField txtIp = new JTextField("localhost", 14);
    private final JTextField txtPuertoAnfitrion = new JTextField("5000", 14);
    private final JTextField txtPuertoLocal = new JTextField("5000", 14);
    private final JButton btnEntrar = new JButton("Entrar");
    private final JLabel lblEstado = new JLabel(" ");

    public PanelRegistro() {
        ButtonGroup grupo = new ButtonGroup();
        grupo.add(rbCrear);
        grupo.add(rbUnirse);

        JPanel formulario = new JPanel(new GridLayout(0, 2, 8, 8));
        formulario.add(new JLabel("PARCHIS - EQUIPO 6"));
        formulario.add(new JLabel(" "));
        formulario.add(new JLabel("Nombre de usuario"));
        formulario.add(txtNombre);
        formulario.add(new JLabel("Color de fichas"));
        formulario.add(cmbColor);
        formulario.add(new JLabel("Avatar"));
        formulario.add(cmbAvatar);
        formulario.add(rbCrear);
        formulario.add(new JLabel(" "));
        formulario.add(rbUnirse);
        formulario.add(new JLabel(" "));
        formulario.add(new JLabel("IP del anfitrion"));
        formulario.add(txtIp);
        formulario.add(new JLabel("Puerto del anfitrion"));
        formulario.add(txtPuertoAnfitrion);
        formulario.add(new JLabel("Mi puerto de escucha"));
        formulario.add(txtPuertoLocal);
        formulario.add(btnEntrar);
        formulario.add(lblEstado);
        add(formulario);

        rbCrear.addActionListener(this);
        rbUnirse.addActionListener(this);
        cambiarModo();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        cambiarModo();
    }

    // Si el jugador crea la partida no necesita escribir IP ni puerto del anfitrion.
    private void cambiarModo() {
        boolean unirse = rbUnirse.isSelected();
        txtIp.setEnabled(unirse);
        txtPuertoAnfitrion.setEnabled(unirse);
        if (unirse) {
            txtPuertoLocal.setText("5001");
        } else {
            txtPuertoLocal.setText("5000");
        }
    }

    public void setOcupado(boolean ocupado, String texto) {
        btnEntrar.setEnabled(!ocupado);
        lblEstado.setText(texto);
    }

    public JButton getBtnEntrar() {
        return btnEntrar;
    }

    public String getNombre() {
        return txtNombre.getText();
    }

    public int getColor() {
        return cmbColor.getSelectedIndex();
    }

    public String getAvatar() {
        return (String) cmbAvatar.getSelectedItem();
    }

    public boolean esAnfitrion() {
        return rbCrear.isSelected();
    }

    public String getIp() {
        return txtIp.getText().trim();
    }

    public String getPuertoAnfitrion() {
        return txtPuertoAnfitrion.getText().trim();
    }

    public String getPuertoLocal() {
        return txtPuertoLocal.getText().trim();
    }
}
