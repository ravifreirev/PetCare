package br.edu.poo.m0024.exception;

/**
 * Exceção própria do PetCare, lançada quando um dado digitado é inválido
 * (CPF errado, nome vazio, idade negativa etc.).
 *
 * Herança: ela estende IllegalArgumentException, então qualquer
 * "catch (IllegalArgumentException e)" também captura esta exceção.
 */
public class DadoInvalidoException extends IllegalArgumentException {

    private static final long serialVersionUID = 1L;

    public DadoInvalidoException(String mensagem) {
        super(mensagem);
    }
}
