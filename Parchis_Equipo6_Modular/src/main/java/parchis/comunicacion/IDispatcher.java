package parchis.comunicacion;

public interface IDispatcher {

    void registrar(String tipo, IManejador manejador);

    void despachar(Mensaje mensaje);
}
