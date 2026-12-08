package cl.duoc.ecostock.dao;

import cl.duoc.ecostock.model.AlimentoRescatado;

import java.util.List;

public interface AlimentoRescatadoDAO {

    List<AlimentoRescatado> obtenerTodos() throws PersistenciaException;

    void insertar(AlimentoRescatado alimento) throws PersistenciaException;

    void actualizar(AlimentoRescatado alimento) throws PersistenciaException;

    void eliminar(int id) throws PersistenciaException;
}