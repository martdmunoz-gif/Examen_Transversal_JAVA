package cl.duoc.ecostock.repository;

import cl.duoc.ecostock.dao.AlimentoRescatadoDAO;
import cl.duoc.ecostock.dao.LocalConcesionDAO;
import cl.duoc.ecostock.dao.PersistenciaException;
import cl.duoc.ecostock.model.AlimentoRescatado;
import cl.duoc.ecostock.model.LocalConcesion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Centraliza las operaciones sobre las colecciones de lotes y locales.
 * El controlador solo habla con esta clase; la lectura y escritura
 * en la base de datos se delega a los DAO.
 */
public class EcoStockRepository {

    private final AlimentoRescatadoDAO alimentoDAO;
    private final LocalConcesionDAO localDAO;

    // Colecciones en memoria. Se declaran con el tipo de la clase padre (AlimentoRescatado),
    // por eso pueden guardar platos y envasados en la misma lista (IE 1.6.1).
    private final ObservableList<AlimentoRescatado> lotes = FXCollections.observableArrayList();
    private final ObservableList<LocalConcesion> locales = FXCollections.observableArrayList();

    public EcoStockRepository(AlimentoRescatadoDAO alimentoDAO, LocalConcesionDAO localDAO) {
        this.alimentoDAO = alimentoDAO;
        this.localDAO = localDAO;
    }

    // Carga en memoria lo que está guardado en la base de datos (al iniciar la aplicación).
    public void cargarDatos() throws PersistenciaException {
        locales.setAll(localDAO.obtenerTodos());
        lotes.setAll(alimentoDAO.obtenerTodos());
    }

    public ObservableList<AlimentoRescatado> getLotes() {
        return lotes;
    }

    public ObservableList<LocalConcesion> getLocales() {
        return locales;
    }

    public void registrarLote(AlimentoRescatado lote) throws PersistenciaException {
        if (existeCodigo(lote.getCodigo())) {
            throw new PersistenciaException("Ya existe un lote con el código " + lote.getCodigo() + ".");
        }
        alimentoDAO.insertar(lote);
        lotes.add(lote);
    }

    public void actualizarLote(AlimentoRescatado lote) throws PersistenciaException {
        alimentoDAO.actualizar(lote);
        for (int i = 0; i < lotes.size(); i++) {
            if (lotes.get(i).getId() == lote.getId()) {
                lotes.set(i, lote);
                return;
            }
        }
    }

    public void eliminarLote(AlimentoRescatado lote) throws PersistenciaException {
        alimentoDAO.eliminar(lote.getId());
        lotes.remove(lote);
    }

    public void registrarLocal(LocalConcesion local) throws PersistenciaException {
        localDAO.insertar(local);
        locales.add(local);
    }

    // Recorre la colección buscando un código repetido (C5: el código no se repite).
    public boolean existeCodigo(String codigo) {
        for (AlimentoRescatado lote : lotes) {
            if (lote.getCodigo().equalsIgnoreCase(codigo)) {
                return true;
            }
        }
        return false;
    }

    public int contarLotes() {
        return lotes.size();
    }

    // Recorre la colección de forma polimórfica: cada lote calcula su precio
    // según su tipo, sin preguntar si es plato o envasado (IE 1.5.1 y 1.6.2).
    public double sumarPrecios() {
        double total = 0;
        for (AlimentoRescatado lote : lotes) {
            total += lote.calcularPrecioFinal();
        }
        return total;
    }
}
