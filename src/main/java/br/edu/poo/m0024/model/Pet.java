
package br.edu.poo.m0024.model;

import br.edu.poo.m0024.exception.DadoInvalidoException;

public class Pet extends Registro {

    private static final long serialVersionUID = 1L;
    private String nome;
    private String raca;
    private String especie;
    private String sexo;
    private int idade;
    private int tutorId;

    // Só para exibição: vem do JOIN com a tabela tutor (não é gravado no banco)
    private String nomeTutor;

    // Construtor vazio
    public Pet() {

    }

    // Construtor com todos os atributos, menos o id
    public Pet(String nome, String raca, String especie, String sexo,
               int idade, int tutorId) {
        setNome(nome);
        setRaca(raca);
        setEspecie(especie);
        setSexo(sexo);
        setIdade(idade);
        setTutorId(tutorId);
    }

    // Construtor com todos os atributos
    public Pet(int id, String nome, String raca, String especie, String sexo,
               int idade, int tutorId) {
        setId(id);
        setNome(nome);
        setRaca(raca);
        setEspecie(especie);
        setSexo(sexo);
        setIdade(idade);
        setTutorId(tutorId);
    }

    // Getters
    public String getNome() {
        return nome;
    }

    public String getRaca() {
        return raca;
    }

    public String getEspecie() {
        return especie;
    }

    public String getSexo() {
        return sexo;
    }

    public int getIdade() {
        return idade;
    }

    public int getTutorId() {
        return tutorId;
    }

    public String getNomeTutor() {
        return nomeTutor;
    }

    // Setters com validações
    public void setNome(String nome) {

        if (nome == null || nome.isBlank()) {
            throw new DadoInvalidoException(
                    "O nome do pet não pode ficar vazio."
            );
        }

        nome = nome.trim();

        if (nome.length() > 100) {
            throw new DadoInvalidoException(
                    "O nome do pet não pode ultrapassar 100 caracteres."
            );
        }

        this.nome = nome;
    }

    public void setRaca(String raca) {

        if (raca == null || raca.isBlank()) {
            throw new DadoInvalidoException(
                    "Raça não pode ficar vazia."
            );
        }

        raca = raca.trim();

        if (raca.length() > 100) {
            throw new DadoInvalidoException(
                    "A raça não pode ultrapassar 100 caracteres."
            );
        }

        this.raca = raca;
    }

    public void setEspecie(String especie) {

        if (especie == null || especie.isBlank()) {
            throw new DadoInvalidoException(
                    "Espécie não pode ficar vazia."
            );
        }

        especie = especie.trim();

        if (especie.length() > 50) {
            throw new DadoInvalidoException(
                    "A espécie não pode ultrapassar 50 caracteres."
            );
        }

        this.especie = especie;
    }

    public void setSexo(String sexo) {

        if (sexo == null) {
            throw new DadoInvalidoException(
                    "Sexo não pode ficar vazio."
            );
        }

        // Remove caracteres invisíveis de codificação e espaços
        sexo = sexo.replace("\uFEFF", "").trim();

        if (sexo.isBlank()) {
            throw new DadoInvalidoException(
                    "Sexo não pode ficar vazio."
            );
        }

        if (sexo.length() > 10) {
            throw new DadoInvalidoException(
                    "O sexo não pode ultrapassar 10 caracteres."
            );
        }

        this.sexo = sexo;
    }

    public void setIdade(int idade) {

        if (idade < 0) {
            throw new DadoInvalidoException(
                    "Idade não pode ser negativa."
            );
        }

        this.idade = idade;
    }

    public void setTutorId(int tutorId) {

        if (tutorId <= 0) {
            throw new DadoInvalidoException(
                    "Id do tutor inválido."
            );
        }

        this.tutorId = tutorId;
    }

    public void setNomeTutor(String nomeTutor) {
        this.nomeTutor = nomeTutor;
    }

    // ========= Métodos abstratos de Registro (cada classe escreve o seu) =========

    @Override
    public String getResumo() {
        return "Pet #" + getId() + " - " + nome
                + " (" + especie + ", " + idade + " ano(s))";
    }

    @Override
    public String getDetalhes() {

        String racaExibida = (raca == null || raca.isBlank())
                ? "Não informada"
                : raca;

        String tutorExibido = (nomeTutor == null || nomeTutor.isBlank())
                ? "Não informado"
                : nomeTutor;

        return String.join(System.lineSeparator(),
                "=================================",
                "           DADOS DO PET",
                "=================================",
                "ID: " + getId(),
                "Nome: " + nome,
                "Idade: " + idade,
                "Espécie: " + especie,
                "Raça: " + racaExibida,
                "Sexo: " + sexo,
                "Tutor: " + tutorExibido,
                "ID do tutor: " + tutorId,
                "================================="
        );
    }
}
