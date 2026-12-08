package parchis.comunicacion;

import java.io.IOException;

// Junta las piezas de la red: servidor (recibe), receptor (cola),
// dispatcher (reparte) y cliente (envia).
public class NodoRed implements IComunicacion {

    private final IDispatcher dispatcher = DispatcherFactory.crear();
    private final Receptor receptor = new Receptor(dispatcher);
    private final ClienteTCP cliente = new ClienteTCP();
    private ServidorTCP servidor;

    @Override
    public void iniciar(int puerto) throws IOException {
        servidor = new ServidorTCP(puerto, receptor);
        servidor.start();
        receptor.start();
        cliente.start();
    }

    @Override
    public void enviar(String ip, int puerto, Mensaje mensaje) {
        cliente.enviar(ip, puerto, mensaje);
    }

    @Override
    public void registrar(String tipo, IManejador manejador) {
        dispatcher.registrar(tipo, manejador);
    }

    @Override
    public void setEscuchaFallos(IEscuchaFallos escucha) {
        cliente.setEscuchaFallos(escucha);
    }

    @Override
    public void esperarEnvios() {
        cliente.esperarEnvios();
    }

    @Override
    public void detener() {
        if (servidor != null) {
            servidor.detener();
        }
        receptor.detener();
        cliente.detener();
    }
}
