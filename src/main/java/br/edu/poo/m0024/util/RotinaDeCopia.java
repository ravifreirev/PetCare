package br.edu.poo.m0024.util;

import br.edu.poo.m0024.dao.CrudDAO;
import br.edu.poo.m0024.model.Pet;
import br.edu.poo.m0024.model.Tutor;

import java.io.IOException;
import java.util.List;

/**
 * Tarefa que faz a cópia de segurança. Implementa Runnable (uma interface),
 * então pode ser executada em uma THREAD separada:
 *
 *     Thread thread = new Thread(new RotinaDeCopia(...));
 *     thread.start();   // começa a rodar em paralelo
 *     thread.join();    // quem chamou espera ela terminar
 *
 * Ela recebe os DAOs pela interface CrudDAO, sem precisar saber se são
 * TutorDAO e PetDAO "de verdade".
 */
public class RotinaDeCopia implements Runnable {

    private final CrudDAO<Tutor> tutorDAO;
    private final CrudDAO<Pet> petDAO;

    private int totalTutores;
    private int totalPets;
    private Exception erro;

    public RotinaDeCopia(CrudDAO<Tutor> tutorDAO, CrudDAO<Pet> petDAO) {
        this.tutorDAO = tutorDAO;
        this.petDAO = petDAO;
    }

    // Este é o código que roda dentro da thread
    @Override
    public void run() {
        try {
            List<Tutor> tutores = tutorDAO.listar();
            List<Pet> pets = petDAO.listar();

            CopiaDeSeguranca.salvar(tutores, pets);

            totalTutores = tutores.size();
            totalPets = pets.size();

        } catch (IOException | RuntimeException e) {
            // Guarda o erro para quem chamou conseguir mostrar a mensagem
            erro = e;
        }
    }

    public int getTotalTutores() {
        return totalTutores;
    }

    public int getTotalPets() {
        return totalPets;
    }

    public Exception getErro() {
        return erro;
    }
}
