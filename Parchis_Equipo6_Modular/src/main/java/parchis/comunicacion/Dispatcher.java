package parchis.comunicacion;

import java.util.HashMap;
import java.util.Map;

// Reparte cada mensaje al manejador registrado para su tipo.
public class Dispatcher implements IDispatcher {

    private final Map<String, IManejador> manejadores = new HashMap<String, IManejador>();

    @Override
    public void registrar(String tipo, IManejador manejador) {
        manejadores.put(tipo, manejador);
    }

    @Override
    public void despachar(Mensaje mensaje) {
        IManejador manejador = manejadores.get(mensaje.getTipo());
        if (manejador == null) {
            System.out.println("Mensaje sin manejador: " + mensaje.getTipo());
            return;
        }
        try {
            manejador.manejar(mensaje);
        } catch (RuntimeException e) {
            System.out.println("Error al procesar " + mensaje.getTipo() + ": " + e);
        }
    }
}
