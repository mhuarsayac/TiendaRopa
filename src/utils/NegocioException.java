package utils;

/** Error de regla de negocio con un mensaje pensado para mostrarse tal cual al usuario. */
public class NegocioException extends Exception {
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
