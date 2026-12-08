package parchis.vista;

import parchis.modelo.EstadoPartida;

// Lo unico que el resto del programa sabe de la interfaz grafica.
// Para cambiar la interfaz basta con crear otra clase que implemente esto.
// Ojo: estos metodos los llama el hilo de red, no el de Swing.
public interface IVista {

    void mostrarEstado(EstadoPartida estado);

    void mostrarError(String texto);

    void mostrarFin(String texto);
}
