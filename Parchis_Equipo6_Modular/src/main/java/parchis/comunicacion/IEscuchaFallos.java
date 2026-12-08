package parchis.comunicacion;

// Se avisa cuando no se pudo enviar un mensaje.
public interface IEscuchaFallos {

    void alFallarEnvio(String texto);
}
