package parchis.modelo;

public class Jugador {

    private final String nombre;
    private final int color;
    private final String avatar;
    private boolean listo;
    private boolean activo = true;
    private final int[] fichas = {-1, -1, -1, -1};
    // Solo los usa el anfitrion para saber a donde enviar los mensajes.
    private String ip;
    private int puerto;

    public Jugador(String nombre, int color, String avatar) {
        this.nombre = nombre;
        this.color = color;
        this.avatar = avatar;
    }

    public String getNombre() {
        return nombre;
    }

    public int getColor() {
        return color;
    }

    public String getAvatar() {
        return avatar;
    }

    public boolean isListo() {
        return listo;
    }

    public void setListo(boolean listo) {
        this.listo = listo;
    }

    public boolean isActivo() {
        return activo;
    }

    public void setActivo(boolean activo) {
        this.activo = activo;
    }

    public int[] getFichas() {
        return fichas;
    }

    public String getIp() {
        return ip;
    }

    public int getPuerto() {
        return puerto;
    }

    public void setDireccion(String ip, int puerto) {
        this.ip = ip;
        this.puerto = puerto;
    }

    // Cuando un jugador abandona, sus fichas desaparecen del tablero.
    public void retirarFichas() {
        for (int i = 0; i < fichas.length; i++) {
            fichas[i] = Tablero.EN_BASE;
        }
    }

    public int fichasEnMeta() {
        int total = 0;
        for (int i = 0; i < fichas.length; i++) {
            if (fichas[i] == Tablero.META) {
                total++;
            }
        }
        return total;
    }

    // nombre,color,avatar,listo,activo,ficha1,ficha2,ficha3,ficha4
    public String serializar() {
        String texto = nombre + "," + color + "," + avatar + ","
                + (listo ? 1 : 0) + "," + (activo ? 1 : 0);
        for (int i = 0; i < fichas.length; i++) {
            texto = texto + "," + fichas[i];
        }
        return texto;
    }

    public static Jugador deserializar(String texto) {
        String[] p = texto.split(",", -1);
        Jugador j = new Jugador(p[0], Integer.parseInt(p[1]), p[2]);
        j.listo = p[3].equals("1");
        j.activo = p[4].equals("1");
        for (int i = 0; i < j.fichas.length; i++) {
            j.fichas[i] = Integer.parseInt(p[5 + i]);
        }
        return j;
    }

    // Quita los caracteres que se usan como separadores en los mensajes.
    public static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        String limpio = texto.replaceAll("[|,;<>]", " ").trim();
        if (limpio.length() > 16) {
            limpio = limpio.substring(0, 16).trim();
        }
        return limpio;
    }
}
