package cl.duoc.ecostock.dao;

import cl.duoc.ecostock.model.LocalConcesion;

import java.util.List;

public interface LocalConcesionDAO {

    List<LocalConcesion> obtenerTodos() throws PersistenciaException;

    void insertar(LocalConcesion local) throws PersistenciaException;
}
