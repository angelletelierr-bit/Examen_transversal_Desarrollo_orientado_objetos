package cl.duoc.bicicletas.dao;

import cl.duoc.bicicletas.exception.PersistenciaException;
import cl.duoc.bicicletas.model.Bicicleta;

import java.util.List;

/**
 * Contrato de acceso a datos. El Repository depende de esta interfaz,
 * no de la implementación concreta (SQLite).
 */
public interface BicicletaDAO {

    List<Bicicleta> listar() throws PersistenciaException;

    /** Inserta y devuelve la misma bicicleta con el id generado por la BD. */
    Bicicleta insertar(Bicicleta bicicleta) throws PersistenciaException;

    void actualizar(Bicicleta bicicleta) throws PersistenciaException;

    void eliminar(long id) throws PersistenciaException;
}
