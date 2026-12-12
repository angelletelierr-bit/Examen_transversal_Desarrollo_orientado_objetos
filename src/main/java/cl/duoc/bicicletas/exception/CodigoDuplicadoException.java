package cl.duoc.bicicletas.exception;

/** El código de bicicleta ya existe (viola la restricción UNIQUE de la tabla). */
public class CodigoDuplicadoException extends PersistenciaException {

    private static final long serialVersionUID = 1L;

    public CodigoDuplicadoException(String codigo) {
        super("Ya existe una bicicleta con el código " + codigo);
    }
}
