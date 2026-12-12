package cl.duoc.bicicletas.exception;

/** Se lanza cuando los datos de una bicicleta no cumplen las reglas de negocio. */
public class ValidacionException extends Exception {

    private static final long serialVersionUID = 1L;

    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}
