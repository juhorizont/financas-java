package br.edu.ifsc.fln.financas.dao;

import java.util.List;

public interface CrudDAO<T> {

    void inserir(T objeto) throws DAOException;

    List<T> listar() throws DAOException;

    T buscarPorId(int id) throws DAOException;

    void atualizar(T objeto) throws DAOException;

    void excluir(int id) throws DAOException;
}