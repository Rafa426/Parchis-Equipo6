package parchis.comunicacion;

// Quien quiera recibir mensajes de un tipo implementa esta interfaz.
public interface IManejador {

    void manejar(Mensaje mensaje);
}
