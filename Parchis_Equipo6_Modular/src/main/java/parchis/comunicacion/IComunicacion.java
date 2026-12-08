package parchis.comunicacion;

import java.io.IOException;

public interface IComunicacion {

    void iniciar(int puerto) throws IOException;

    void enviar(String ip, int puerto, Mensaje mensaje);

    void registrar(String tipo, IManejador manejador);

    void setEscuchaFallos(IEscuchaFallos escucha);

    void esperarEnvios();

    void detener();
}
