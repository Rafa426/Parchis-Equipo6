package parchis.comunicacion;

import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

// Envia mensajes por TCP. Los mensajes se ponen en una cola y un hilo los
// manda uno por uno, asi el orden de envio se respeta.
public class ClienteTCP extends Thread {

    private static class Envio {

        private final String ip;
        private final int puerto;
        private final Mensaje mensaje;

        Envio(String ip, int puerto, Mensaje mensaje) {
            this.ip = ip;
            this.puerto = puerto;
            this.mensaje = mensaje;
        }
    }

    private final BlockingQueue<Envio> cola = new LinkedBlockingQueue<Envio>();
    private final AtomicInteger pendientes = new AtomicInteger(0);
    private volatile IEscuchaFallos escucha;

    public ClienteTCP() {
        setDaemon(true);
    }

    public void setEscuchaFallos(IEscuchaFallos escucha) {
        this.escucha = escucha;
    }

    public void enviar(String ip, int puerto, Mensaje mensaje) {
        pendientes.incrementAndGet();
        cola.add(new Envio(ip, puerto, mensaje));
    }

    @Override
    public void run() {
        try {
            while (true) {
                Envio envio = cola.take();
                try {
                    enviarAhora(envio);
                } finally {
                    pendientes.decrementAndGet();
                }
            }
        } catch (InterruptedException e) {
            // se detuvo el cliente
        }
    }

    private void enviarAhora(Envio envio) {
        Socket socket = new Socket();
        try {
            socket.connect(new InetSocketAddress(envio.ip, envio.puerto), 3000);
            PrintWriter salida = new PrintWriter(
                    new OutputStreamWriter(socket.getOutputStream(), StandardCharsets.UTF_8), true);
            salida.println(envio.mensaje.serializar());
        } catch (IOException e) {
            IEscuchaFallos quien = escucha;
            if (quien != null) {
                quien.alFallarEnvio("No se pudo enviar a " + envio.ip + ":" + envio.puerto);
            }
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                // no hay nada mas que hacer
            }
        }
    }

    // Espera (maximo 4 segundos) a que se manden los mensajes pendientes.
    public void esperarEnvios() {
        long limite = System.currentTimeMillis() + 4000;
        while (pendientes.get() > 0 && System.currentTimeMillis() < limite) {
            try {
                Thread.sleep(20);
            } catch (InterruptedException e) {
                return;
            }
        }
    }

    public void detener() {
        interrupt();
    }
}
