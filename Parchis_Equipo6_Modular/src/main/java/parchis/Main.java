package parchis;

import javax.swing.SwingUtilities;
import parchis.vista.VentanaPrincipal;

public class Main {

    private static class Arranque implements Runnable {

        @Override
        public void run() {
            new VentanaPrincipal().setVisible(true);
        }
    }

    public static void main(String[] args) {
        System.setProperty("java.net.preferIPv4Stack", "true");
        SwingUtilities.invokeLater(new Arranque());
    }
}
