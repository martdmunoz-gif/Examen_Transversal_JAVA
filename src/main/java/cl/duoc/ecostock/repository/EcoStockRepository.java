package cl.duoc.ecostock.repository;

import cl.duoc.ecostock.dao.AlimentoRescatadoDAO;
import cl.duoc.ecostock.dao.LocalConcesionDAO;
import cl.duoc.ecostock.dao.PersistenciaException;
import cl.duoc.ecostock.model.AlimentoRescatado;
import cl.duoc.ecostock.model.LocalConcesion;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 Centraliza las operaciones sobre las colecciones de lotes y locales.
 */
public class EcoStockRepository {

    private final AlimentoRescatadoDAO alimentoDAO;
    private final LocalConcesionDAO localDAO;

    private final ObservableList<AlimentoRescatado> lotes = FXCollections.observableArrayList();
    private final ObservableList<LocalConcesion> locales = FXCollections.observableArrayList();

    public EcoStockRepository(AlimentoRescatadoDAO alimentoDAO, LocalConcesionDAO localDAO) {
        this.alimentoDAO = alimentoDAO;
        this.localDAO = localDAO;
    }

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

    public double sumarPrecios() {
        double total = 0;
        for (AlimentoRescatado lote : lotes) {
            total += lote.calcularPrecioFinal();
        }
        return total;
    }
}
