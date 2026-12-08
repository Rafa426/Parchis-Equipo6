package parchis.comunicacion;

// El servidor TCP entrega aqui cada mensaje que llega.
public interface IReceptorExterno {

    void recibir(Mensaje mensaje);
}
