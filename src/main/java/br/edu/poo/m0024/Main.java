package br.edu.poo.m0024;

import br.edu.poo.m0024.exception.DadoInvalidoException;

import br.edu.poo.m0024.api.ViaCepResposta;
import br.edu.poo.m0024.api.ViaCepService;
import br.edu.poo.m0024.dao.PetDAO;
import br.edu.poo.m0024.dao.TutorDAO;
import br.edu.poo.m0024.model.Pet;
import br.edu.poo.m0024.model.Registro;
import br.edu.poo.m0024.model.Tutor;
import br.edu.poo.m0024.util.CopiaDeSeguranca;
import br.edu.poo.m0024.util.RotinaDeCopia;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final TutorDAO tutorDAO = new TutorDAO();
    private static final PetDAO petDAO = new PetDAO();
    private static final ViaCepService viaCepService = new ViaCepService();

    // Arrays com o texto das opções do menu (numeradas por um laço em exibirMenu)
    private static final String[] OPCOES_TUTOR = {
            "Cadastrar tutor",
            "Listar tutores",
            "Atualizar tutor",
            "Excluir tutor"
    };

    private static final String[] OPCOES_PET = {
            "Cadastrar pet",
            "Listar pets",
            "Atualizar pet",
            "Excluir pet"
    };

    private static final String[] OPCOES_COPIA = {
            "Salvar cópia de segurança",
            "Ver cópia de segurança"
    };

    private record DadosEndereco(
            String cep,
            String endereco,
            String cidade,
            String estado
    ) {
    }

    public static void main(String[] args) {

        System.out.println("Bem-vindo(a) ao PetCare!");
        System.out.println();

        int opcao;

        do {
            exibirMenu();

            opcao = lerInt("Escolha uma opção: ");

            System.out.println();

            try {
                switch (opcao) {
                    case 1:
                        cadastrarTutor();
                        break;
                    case 2:
                        exibirLista(tutorDAO.listar(), "Nenhum tutor cadastrado.");
                        break;
                    case 3:
                        atualizarTutor();
                        break;
                    case 4:
                        excluirTutor();
                        break;
                    case 5:
                        cadastrarPet();
                        break;
                    case 6:
                        exibirLista(petDAO.listar(), "Nenhum pet cadastrado.");
                        break;
                    case 7:
                        atualizarPet();
                        break;
                    case 8:
                        excluirPet();
                        break;
                    case 9:
                        salvarCopia();
                        break;
                    case 10:
                        verCopia();
                        break;
                    case 0:
                        System.out.println("Encerrando o PetCare. Até mais!");
                        break;
                    default:
                        System.out.println("Opção inválida!");
                        break;
                }
            } catch (IllegalArgumentException e) {
                // Erros de validação lançados pelos setters (CPF inválido, nome vazio etc.)
                System.out.println("Dado inválido: " + e.getMessage());
            } catch (RuntimeException e) {
                // Erros de banco de dados, de API etc.
                System.out.println("Erro: " + e.getMessage());
            }

            System.out.println();

        } while (opcao != 0);

        viaCepService.fechar();
        scanner.close();
    }

    // ================= MENU =================

    private static void exibirMenu() {
        System.out.println("=================================");
        System.out.println("            PETCARE");
        System.out.println("=================================");
        System.out.println("  TUTORES");
        imprimirOpcoes(OPCOES_TUTOR, 1);
        System.out.println();
        System.out.println("  PETS");
        imprimirOpcoes(OPCOES_PET, 5);
        System.out.println();
        System.out.println("  CÓPIA DE SEGURANÇA");
        imprimirOpcoes(OPCOES_COPIA, 9);
        System.out.println();
        System.out.println("    0 - Sair");
        System.out.println("=================================");
    }

    // Percorre o array com um laço e numera as opções a partir de "primeiroNumero"
    private static void imprimirOpcoes(String[] opcoes, int primeiroNumero) {
        for (int i = 0; i < opcoes.length; i++) {
            System.out.println("    " + (primeiroNumero + i) + " - " + opcoes[i]);
        }
    }

    // ================= TUTOR =================

    private static DadosEndereco obterDadosEndereco() {

        System.out.print("Digite o CEP do tutor: ");
        String cep = scanner.nextLine();

        String cepLimpo = cep.trim().replace("-", "");

        if (!cepLimpo.matches("\\d{8}")) {
            throw new DadoInvalidoException(
                    "CEP inválido. Digite 8 números."
            );
        }

        System.out.print("Digite o número da residência: ");
        String numero = scanner.nextLine().trim();

        if (numero.isBlank()) {
            throw new DadoInvalidoException(
                    "O número da residência não pode ficar vazio."
            );
        }

        // Consulta o endereço na API ViaCEP
        ViaCepResposta resposta = viaCepService.consultarCep(cepLimpo);

        if (resposta == null || resposta.getLocalidade() == null) {
            return null;
        }

        String logradouro = resposta.getLogradouro();

        if (logradouro == null || logradouro.isBlank()) {
            System.out.print(
                    "O ViaCEP não informou a rua. Digite o nome da rua: "
            );
            logradouro = scanner.nextLine().trim();
        }

        if (logradouro.isBlank()) {
            throw new DadoInvalidoException(
                    "O nome da rua não pode ficar vazio."
            );
        }

        String enderecoCompleto = logradouro + ", n° " + numero;

        return new DadosEndereco(
                cepLimpo,
                enderecoCompleto,
                resposta.getLocalidade(),
                resposta.getUf()
        );
    }

    private static void cadastrarTutor() {

        System.out.print("Digite o nome do tutor: ");
        String nome = scanner.nextLine();

        System.out.print("Digite o CPF do tutor: ");
        String cpf = scanner.nextLine();

        cpf = Tutor.validarCpf(cpf);

        System.out.print("Digite o telefone do tutor: ");
        String telefone = scanner.nextLine();

        DadosEndereco dadosEndereco = obterDadosEndereco();

        if (dadosEndereco == null) {
            System.out.println("CEP não encontrado! Cadastro cancelado.");
            return;
        }

        Tutor tutor = new Tutor(
                nome,
                cpf,
                telefone,
                dadosEndereco.cep(),
                dadosEndereco.endereco(),
                dadosEndereco.cidade(),
                dadosEndereco.estado()
        );

        tutorDAO.cadastrar(tutor);

        System.out.println();
        System.out.println("Tutor cadastrado com sucesso!");
    }

    private static void atualizarTutor() {

        int id = lerInt("Digite o ID do tutor que deseja atualizar: ");

        Tutor tutorEncontrado = tutorDAO.buscarPorId(id);

        if (tutorEncontrado == null) {
            System.out.println("Tutor não encontrado!");
            return;
        }

        System.out.println();
        System.out.println("Tutor encontrado: " + tutorEncontrado.getNome());
        System.out.println("=================================");
        System.out.println("       ATUALIZAR TUTOR");
        System.out.println("=================================");
        System.out.println("1 - Nome");
        System.out.println("2 - CPF");
        System.out.println("3 - Telefone");
        System.out.println("4 - Endereço (CEP, rua, número, cidade e estado)");
        System.out.println("0 - Voltar");
        System.out.println("=================================");

        int opcao = lerInt("Escolha o que deseja atualizar: ");

        switch (opcao) {

            case 1:
                System.out.print("Digite o novo nome: ");
                String novoNome = scanner.nextLine();

                tutorEncontrado.setNome(novoNome);
                break;

            case 2:
                System.out.print("Digite o novo CPF: ");
                String novoCpf = scanner.nextLine();

                tutorEncontrado.setCpf(novoCpf);

                // Verifica se outro tutor já utiliza esse CPF
                if (tutorDAO.cpfJaCadastrado(
                        tutorEncontrado.getCpf(),
                        tutorEncontrado.getId())) {

                    throw new DadoInvalidoException(
                            "Já existe outro tutor cadastrado com esse CPF."
                    );
                }
                break;

            case 3:
                System.out.print("Digite o novo telefone (deixe vazio para remover): ");
                String novoTelefone = scanner.nextLine();

                tutorEncontrado.setTelefone(novoTelefone);
                break;

            case 4:
                if (!atualizarEnderecoTutor(tutorEncontrado)) {
                    return;
                }
                break;

            case 0:
                System.out.println("Atualização cancelada.");
                return;

            default:
                System.out.println("Opção inválida!");
                return;
        }

        tutorDAO.atualizar(tutorEncontrado);

        System.out.println();
        System.out.println("Tutor atualizado com sucesso!");
    }


    private static boolean atualizarEnderecoTutor(Tutor tutor) {

        DadosEndereco dadosEndereco = obterDadosEndereco();

        if (dadosEndereco == null) {
            System.out.println("CEP não encontrado! Atualização cancelada.");
            return false;
        }

        tutor.setCep(dadosEndereco.cep());
        tutor.setEndereco(dadosEndereco.endereco());
        tutor.setCidade(dadosEndereco.cidade());
        tutor.setEstado(dadosEndereco.estado());

        return true;
    }


    private static void excluirTutor() {

        int id = lerInt("Digite o ID do tutor que deseja excluir: ");

        Tutor tutorParaExcluir = tutorDAO.buscarPorId(id);

        if (tutorParaExcluir == null) {
            System.out.println("Tutor não encontrado!");
            return;
        }

        // Verifica se existem pets associados ao tutor
        if (petDAO.existePetDoTutor(id)) {
            System.out.println();
            System.out.println("Este tutor possui pets cadastrados.");
            System.out.println("Exclua os pets primeiro para remover este tutor.");
            return;
        }

        tutorDAO.excluir(id);

        System.out.println();
        System.out.println("Tutor excluído com sucesso!");
    }

    // ================= PET =================

    private static void cadastrarPet() {

        System.out.print("Digite o nome do pet: ");
        String nomePet = scanner.nextLine();

        System.out.print("Digite a raça do pet: ");
        String racaPet = scanner.nextLine();

        System.out.print("Digite a espécie do pet: ");
        String especiePet = scanner.nextLine();

        System.out.print("Digite o sexo do pet: ");
        String sexoPet = scanner.nextLine();

        int idadePet = lerInt("Digite a idade do pet: ");

        int tutorId = lerInt("Digite o ID do tutor responsável: ");

        // Os setters da classe Pet validam os dados aqui
        Pet pet = new Pet(nomePet, racaPet, especiePet, sexoPet, idadePet, tutorId);

        // Garante que o tutor existe antes de gravar
        if (tutorDAO.buscarPorId(tutorId) == null) {
            System.out.println("Tutor não encontrado! Cadastre o tutor primeiro.");
            return;
        }

        petDAO.cadastrar(pet);

        System.out.println();
        System.out.println("Pet cadastrado com sucesso!");
    }

    private static void atualizarPet() {

        int id = lerInt("Digite o ID do pet que deseja atualizar: ");

        Pet petEncontrado = petDAO.buscarPorId(id);

        if (petEncontrado == null) {
            System.out.println("Pet não encontrado!");
            return;
        }

        System.out.println();
        System.out.println("Pet encontrado: " + petEncontrado.getNome());
        System.out.println("=================================");
        System.out.println("         ATUALIZAR PET");
        System.out.println("=================================");
        System.out.println("1 - Nome");
        System.out.println("2 - Raça");
        System.out.println("3 - Espécie");
        System.out.println("4 - Sexo");
        System.out.println("5 - Idade");
        System.out.println("6 - Tutor responsável");
        System.out.println("0 - Voltar");
        System.out.println("=================================");

        int opcao = lerInt("Escolha o que deseja atualizar: ");

        switch (opcao) {

            case 1: {
                System.out.print("Digite o novo nome: ");
                String novoNome = scanner.nextLine();
                petEncontrado.setNome(novoNome);
                break;
            }

            case 2: {
                System.out.print("Digite a nova raça: ");
                String novaRaca = scanner.nextLine();
                petEncontrado.setRaca(novaRaca);
                break;
            }

            case 3: {
                System.out.print("Digite a nova espécie: ");
                String novaEspecie = scanner.nextLine();
                petEncontrado.setEspecie(novaEspecie);
                break;
            }

            case 4: {
                System.out.print("Digite o novo sexo: ");
                String novoSexo = scanner.nextLine();
                petEncontrado.setSexo(novoSexo);
                break;
            }

            case 5: {
                int novaIdade = lerInt("Digite a nova idade: ");
                petEncontrado.setIdade(novaIdade);
                break;
            }

            case 6: {
                int novoTutorId = lerInt("Digite o ID do novo tutor responsável: ");

                Tutor tutorEncontrado = tutorDAO.buscarPorId(novoTutorId);

                if (tutorEncontrado == null) {
                    System.out.println("Tutor não encontrado! Atualização cancelada.");
                    return;
                }

                petEncontrado.setTutorId(novoTutorId);
                break;
            }

            case 0:
                System.out.println("Atualização cancelada.");
                return;

            default:
                System.out.println("Opção inválida!");
                return;
        }

        petDAO.atualizar(petEncontrado);

        System.out.println();
        System.out.println("Pet atualizado com sucesso!");
    }

    private static void excluirPet() {

        int id = lerInt("Digite o ID do pet que deseja excluir: ");

        Pet petParaExcluir = petDAO.buscarPorId(id);

        if (petParaExcluir == null) {
            System.out.println("Pet não encontrado!");
            return;
        }

        petDAO.excluir(id);

        System.out.println();
        System.out.println("Pet excluído com sucesso!");
    }

    // ================= CÓPIA DE SEGURANÇA =================

    private static void salvarCopia() {

        RotinaDeCopia rotina = new RotinaDeCopia(tutorDAO, petDAO);

        // A cópia roda em uma thread separada; o menu espera ela terminar (join)
        Thread thread = new Thread(rotina);

        System.out.println("Salvando cópia de segurança...");

        thread.start();

        try {
            thread.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("Cópia interrompida.");
            return;
        }

        if (rotina.getErro() != null) {
            System.out.println("Não foi possível salvar a cópia: "
                    + rotina.getErro().getMessage());
            return;
        }

        System.out.println();
        System.out.println("Cópia salva em '" + CopiaDeSeguranca.ARQUIVO + "': "
                + rotina.getTotalTutores() + " tutor(es) e "
                + rotina.getTotalPets() + " pet(s).");
    }

    private static void verCopia() {

        try {
            CopiaDeSeguranca.exibir();

        } catch (FileNotFoundException e) {
            System.out.println("Nenhuma cópia encontrada. Use primeiro a opção 9.");

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Não foi possível ler a cópia: " + e.getMessage());
        }
    }

    // ================= AUXILIAR =================

    // Polimorfismo: a lista pode ser de Tutor ou de Pet. Para cada item, o Java
    // executa o getDetalhes() da classe real do objeto (ligação dinâmica).
    private static void exibirLista(List<? extends Registro> registros, String mensagemVazia) {

        if (registros.isEmpty()) {
            System.out.println(mensagemVazia);
            return;
        }

        for (Registro registro : registros) {
            System.out.println(registro.getDetalhes());
            System.out.println();
        }
    }

    // Lê um número inteiro e repete a pergunta enquanto o usuário digitar algo inválido
    private static int lerInt(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            try {
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Digite um número válido.");
            }
        }
    }
}