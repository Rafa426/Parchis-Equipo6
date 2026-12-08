package parchis.comunicacion;

public class DispatcherFactory {

    private DispatcherFactory() {
    }

    public static IDispatcher crear() {
        return new Dispatcher();
    }
}
