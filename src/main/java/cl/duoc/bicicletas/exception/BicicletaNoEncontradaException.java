package cl.duoc.bicicletas.exception;

/** No se encontró la fila a modificar o eliminar (0 filas afectadas). */
public class BicicletaNoEncontradaException extends PersistenciaException {

    private static final long serialVersionUID = 1L;

    public BicicletaNoEncontradaException(long id) {
        super("No existe una bicicleta con id " + id);
    }
}
