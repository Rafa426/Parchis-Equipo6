package parchis.comunicacion;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

// Guarda los mensajes que llegan en una cola y los entrega de uno en uno
// al dispatcher, en el orden en que llegaron.
public class Receptor extends Thread implements IReceptorExterno {

    private final BlockingQueue<Mensaje> cola = new LinkedBlockingQueue<Mensaje>();
    private final IDispatcher dispatcher;

    public Receptor(IDispatcher dispatcher) {
        this.dispatcher = dispatcher;
        setDaemon(true);
    }

    @Override
    public void recibir(Mensaje mensaje) {
        cola.add(mensaje);
    }

    @Override
    public void run() {
        try {
            while (true) {
                Mensaje mensaje = cola.take();
                dispatcher.despachar(mensaje);
            }
        } catch (InterruptedException e) {
            // se detuvo el receptor
        }
    }

    public void detener() {
        interrupt();
    }
}
