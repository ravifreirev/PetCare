package br.edu.poo.m0024.dao;

import br.edu.poo.m0024.model.Registro;

import java.util.List;

/**
 * Interface com as 5 operações do CRUD. TutorDAO e PetDAO a implementam,
 * cada um do seu jeito (cada um escreve o seu SQL).
 *
 * "T extends Registro" quer dizer: o DAO só trabalha com Tutor ou Pet.
 */
public interface CrudDAO<T extends Registro> {

    void cadastrar(T objeto);

    List<T> listar();

    T buscarPorId(int id);

    void atualizar(T objeto);

    void excluir(int id);
}
