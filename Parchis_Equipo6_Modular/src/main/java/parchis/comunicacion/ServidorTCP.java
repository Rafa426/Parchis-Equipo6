package parchis.comunicacion;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;

// Escucha en un puerto. Cada conexion trae un mensaje y se atiende en orden.
public class ServidorTCP extends Thread {

    private final ServerSocket servidor;
    private final IReceptorExterno receptor;
    private volatile boolean activo = true;

    public ServidorTCP(int puerto, IReceptorExterno receptor) throws IOException {
        this.servidor = new ServerSocket(puerto);
        this.receptor = receptor;
        setDaemon(true);
    }

    @Override
    public void run() {
        while (activo) {
            try {
                Socket socket = servidor.accept();
                atender(socket);
            } catch (IOException e) {
                if (activo) {
                    System.out.println("Servidor: " + e.getMessage());
                }
            }
        }
    }

    private void atender(Socket socket) {
        String ip = socket.getInetAddress().getHostAddress();
        try {
            socket.setSoTimeout(5000);
            BufferedReader entrada = new BufferedReader(
                    new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
            String linea = entrada.readLine();
            while (linea != null) {
                if (!linea.trim().isEmpty()) {
                    Mensaje mensaje = Mensaje.deserializar(linea);
                    mensaje.setIpOrigen(ip);
                    receptor.recibir(mensaje);
                }
                linea = entrada.readLine();
            }
        } catch (IOException e) {
            System.out.println("Conexion interrumpida: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                // no hay nada mas que hacer
            }
        }
    }

    public void detener() {
        activo = false;
        try {
            servidor.close();
        } catch (IOException e) {
            System.out.println("No se pudo cerrar el servidor: " + e.getMessage());
        }
    }
}
