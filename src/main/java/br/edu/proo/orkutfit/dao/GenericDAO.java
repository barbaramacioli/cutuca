package br.edu.proo.orkutfit.dao;

import java.util.List;
import java.util.Optional;

import br.edu.proo.orkutfit.exception.PersistenciaException;

/**
 * base para todos os CRUDS
 * T é o tipo de objeto
 * ID é o tipo da chave primária
 */
public interface GenericDAO<T, ID> {

    // post
    T inserir(T objeto) throws PersistenciaException;

    // show
    Optional<T> buscarPorId(ID id) throws PersistenciaException;

    // get
    List<T> listarTodos() throws PersistenciaException;

    // put
    void atualizar(T objeto) throws PersistenciaException;
    
    // delete
    void excluir(ID id) throws PersistenciaException;
}