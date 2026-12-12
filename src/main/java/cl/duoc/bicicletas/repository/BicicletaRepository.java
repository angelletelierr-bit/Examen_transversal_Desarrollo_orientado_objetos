package cl.duoc.bicicletas.repository;

import cl.duoc.bicicletas.dao.BicicletaDAO;
import cl.duoc.bicicletas.exception.PersistenciaException;
import cl.duoc.bicicletas.exception.ValidacionException;
import cl.duoc.bicicletas.model.Bicicleta;
import cl.duoc.bicicletas.model.Convencional;
import cl.duoc.bicicletas.model.Electrica;
import cl.duoc.bicicletas.util.FormatoMoneda;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

/**
 * Centraliza las operaciones sobre las bicicletas. Mantiene una colección
 * tipada en memoria y delega la persistencia en un BicicletaDAO (interfaz).
 * El controlador solo habla con esta clase, nunca con el DAO.
 */
public class BicicletaRepository {

    public static final String TODOS = "Todos";

    private final BicicletaDAO dao;
    private final List<Bicicleta> bicicletas = new ArrayList<>();

    /** El DAO se inyecta por constructor: el Repository no conoce la clase concreta. */
    public BicicletaRepository(BicicletaDAO dao) {
        this.dao = dao;
    }

    /** Recarga la colección desde la base de datos. */
    public void cargar() throws PersistenciaException {
        bicicletas.clear();
        bicicletas.addAll(dao.listar());
    }

    public List<Bicicleta> listarTodas() {
        return Collections.unmodifiableList(bicicletas);
    }

    /** Busca por código o modelo (contiene el texto, sin importar mayúsculas). */
    public List<Bicicleta> buscar(String texto) {
        return buscar(texto, TODOS);
    }

    /** Sobrecarga: además del texto, filtra por tipo ("Todos", "Convencional" o "Electrica"). */
    public List<Bicicleta> buscar(String texto, String tipo) {
        String criterio = texto == null ? "" : texto.trim().toLowerCase();
        boolean todosLosTipos = tipo == null || TODOS.equals(tipo);

        List<Bicicleta> resultado = new ArrayList<>();
        for (Bicicleta b : bicicletas) {
            boolean coincideTexto = criterio.isEmpty()
                    || b.getCodigo().toLowerCase().contains(criterio)
                    || b.getModelo().toLowerCase().contains(criterio);
            boolean coincideTipo = todosLosTipos || b.getTipo().equals(tipo);
            if (coincideTexto && coincideTipo) {
                resultado.add(b);
            }
        }
        return resultado;
    }

    /** Inserta si es nueva (id = 0) o actualiza si ya existe. Valida antes de persistir. */
    public Bicicleta guardar(Bicicleta bicicleta) throws ValidacionException, PersistenciaException {
        bicicleta.setCodigo(bicicleta.getCodigo().trim().toUpperCase());
        bicicleta.setModelo(bicicleta.getModelo().trim());
        bicicleta.validar(); // polimórfico: valida marchas o autonomía según la subclase

        if (existeCodigo(bicicleta.getCodigo(), bicicleta.getId())) {
            throw new ValidacionException("Ya existe una bicicleta con el código " + bicicleta.getCodigo());
        }

        if (bicicleta.getId() == 0) {
            dao.insertar(bicicleta);
            bicicletas.add(bicicleta);
        } else {
            dao.actualizar(bicicleta);
            reemplazarEnColeccion(bicicleta);
        }
        return bicicleta;
    }

    public void eliminar(Bicicleta bicicleta) throws PersistenciaException {
        dao.eliminar(bicicleta.getId());
        bicicletas.removeIf(b -> b.getId() == bicicleta.getId());
    }

    /** Resumen del inventario: recorre la colección con ambos subtipos (polimorfismo). */
    public String resumen() {
        int convencionales = 0;
        int electricas = 0;
        long totalPorHora = 0;
        for (Bicicleta b : bicicletas) {
            totalPorHora += b.getTarifaHora(); // cada subclase responde con su propia tarifa
            if (b instanceof Convencional) {
                convencionales++;
            } else if (b instanceof Electrica) {
                electricas++;
            }
        }
        return String.format("Total: %d bicicletas  ·  %d convencionales  ·  %d eléctricas  ·  "
                        + "Ingreso potencial: %s por hora",
                bicicletas.size(), convencionales, electricas,
                FormatoMoneda.pesos(totalPorHora));
    }

    // ---------------------------------------------------------------------

    private boolean existeCodigo(String codigo, long idExcluido) {
        Iterator<Bicicleta> it = bicicletas.iterator();
        while (it.hasNext()) {
            Bicicleta b = it.next();
            if (b.getId() != idExcluido && b.getCodigo().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }

    private void reemplazarEnColeccion(Bicicleta actualizada) {
        for (int i = 0; i < bicicletas.size(); i++) {
            if (bicicletas.get(i).getId() == actualizada.getId()) {
                bicicletas.set(i, actualizada);
                return;
            }
        }
        bicicletas.add(actualizada);
    }
}
