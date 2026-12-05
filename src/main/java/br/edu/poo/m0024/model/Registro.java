package br.edu.poo.m0024.model;

import java.io.Serializable;

/**
 * Classe abstrata com o que Tutor e Pet têm em comum: o id e a forma de se
 * descrever. Não dá para criar um "Registro" direto (new Registro() não
 * compila); só as classes filhas (Tutor e Pet) podem ser instanciadas.
 *
 * Implementa Serializable para que os objetos possam ser gravados em arquivo
 * na cópia de segurança.
 */
public abstract class Registro implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    // Métodos abstratos: cada filha é obrigada a escrever o seu.

    // Uma linha só (usada na cópia de segurança)
    public abstract String getResumo();

    // Várias linhas, em formato de "cartão" (usada nas listagens)
    public abstract String getDetalhes();

    @Override
    public String toString() {
        return getResumo();
    }
}
