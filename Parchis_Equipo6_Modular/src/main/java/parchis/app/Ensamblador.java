package parchis.app;

import java.io.IOException;
import parchis.anfitrion.ControladorAnfitrion;
import parchis.comunicacion.IComunicacion;
import parchis.comunicacion.NodoRed;
import parchis.participante.Participante;
import parchis.reglas.IReglas;
import parchis.reglas.MotorReglas;
import parchis.reglas.ReglaCaptura;
import parchis.reglas.ReglaGanarConCuatro;
import parchis.reglas.ReglaMetaExacta;
import parchis.reglas.ReglaSacarConCinco;
import parchis.reglas.ReglaSeisRepite;
import parchis.vista.IVista;

// Es el unico lugar donde se crean y se conectan los componentes.
public class Ensamblador {

    private Ensamblador() {
    }

    public static Sesion crear(IVista vista, boolean esAnfitrion, String ipAnfitrion,
            int puertoAnfitrion, int puertoLocal) throws IOException {
        IComunicacion red = new NodoRed();
        ControladorAnfitrion anfitrion = null;
        if (esAnfitrion) {
            IReglas reglas = crearReglas();
            anfitrion = new ControladorAnfitrion(red, reglas);
        }
        // el anfitrion tambien juega: se conecta a si mismo
        String ip = ipAnfitrion;
        int puerto = puertoAnfitrion;
        if (esAnfitrion) {
            ip = "localhost";
            puerto = puertoLocal;
        }
        Participante participante = new Participante(red, vista, ip, puerto, puertoLocal);
        try {
            red.iniciar(puertoLocal);
        } catch (IOException e) {
            red.detener();
            throw e;
        }
        return new Sesion(red, participante, anfitrion);
    }

    // Aqui se decide que reglas tiene el juego. Para agregar una regla nueva:
    // crear su clase (extiende ReglaBase) y agregar una linea aqui.
    // Para quitar una regla basta con borrar su linea.
    private static IReglas crearReglas() {
        MotorReglas motor = new MotorReglas();
        motor.agregar(new ReglaSacarConCinco());
        motor.agregar(new ReglaMetaExacta());
        motor.agregar(new ReglaCaptura());
        motor.agregar(new ReglaSeisRepite());
        motor.agregar(new ReglaGanarConCuatro());
        return motor;
    }
}
