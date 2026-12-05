package br.edu.poo.m0024.util;

import br.edu.poo.m0024.model.Pet;
import br.edu.poo.m0024.model.Registro;
import br.edu.poo.m0024.model.Tutor;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.util.List;

/**
 * Cópia de segurança dos tutores e pets em arquivo, usando SERIALIZAÇÃO:
 * os objetos Java são gravados direto em arquivo (ObjectOutputStream) e lidos
 * de volta depois (ObjectInputStream).
 *
 * É só uma cópia para consulta: ela não altera o banco de dados.
 */
public class CopiaDeSeguranca {

    // Constante: nome do arquivo gerado na pasta do projeto
    public static final String ARQUIVO = "copia_petcare.dat";

    // Classe só com métodos estáticos: não precisa ser instanciada
    private CopiaDeSeguranca() {
    }

    public static void salvar(List<Tutor> tutores, List<Pet> pets) throws IOException {

        // Os List viram ARRAYS antes de gravar
        Tutor[] arrayTutores = tutores.toArray(new Tutor[0]);
        Pet[] arrayPets = pets.toArray(new Pet[0]);

        // try-with-resources: o arquivo é fechado automaticamente
        try (ObjectOutputStream saida = new ObjectOutputStream(
                new FileOutputStream(ARQUIVO))) {

            saida.writeObject(arrayTutores);
            saida.writeObject(arrayPets);
        }
    }

    public static void exibir() throws IOException, ClassNotFoundException {

        try (ObjectInputStream entrada = new ObjectInputStream(
                new FileInputStream(ARQUIVO))) {

            Tutor[] tutores = (Tutor[]) entrada.readObject();
            Pet[] pets = (Pet[]) entrada.readObject();

            System.out.println("========= CÓPIA DE SEGURANÇA =========");

            System.out.println("Tutores (" + tutores.length + "):");
            imprimir(tutores);

            System.out.println();

            System.out.println("Pets (" + pets.length + "):");
            imprimir(pets);

            System.out.println("======================================");
        }
    }

    // Polimorfismo: recebe um array de Registro, que pode ser de Tutor ou de Pet.
    // Para cada item, o Java executa o getResumo() da classe real do objeto.
    private static void imprimir(Registro[] itens) {

        if (itens.length == 0) {
            System.out.println("  (nenhum)");
            return;
        }

        for (Registro item : itens) {
            System.out.println("  " + item.getResumo());
        }
    }
}
