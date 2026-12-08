package parchis.comunicacion;

import java.util.Arrays;

// Un mensaje es un tipo (por ejemplo "TIRAR") mas una lista de datos.
// En la red viaja como una linea de texto: TIPO|dato1|dato2|...
public class Mensaje {

    private final String tipo;
    private final String[] datos;
    private String ipOrigen;

    public Mensaje(String tipo, String... datos) {
        this.tipo = tipo;
        this.datos = datos;
    }

    public String getTipo() {
        return tipo;
    }

    public String[] getDatos() {
        return datos;
    }

    public String getDato(int i) {
        return datos[i];
    }

    public String getIpOrigen() {
        return ipOrigen;
    }

    public void setIpOrigen(String ipOrigen) {
        this.ipOrigen = ipOrigen;
    }

    public String serializar() {
        if (datos.length == 0) {
            return tipo;
        }
        return tipo + "|" + String.join("|", datos);
    }

    public static Mensaje deserializar(String linea) {
        String[] partes = linea.split("\\|", -1);
        String[] datos = Arrays.copyOfRange(partes, 1, partes.length);
        return new Mensaje(partes[0], datos);
    }
}
