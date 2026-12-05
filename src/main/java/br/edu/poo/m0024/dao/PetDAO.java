package br.edu.poo.m0024.dao;
import br.edu.poo.m0024.database.Conexao;
import br.edu.poo.m0024.model.Pet;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class PetDAO implements CrudDAO<Pet> {

    // ================= CADASTRAR =================

    @Override
    public void cadastrar(Pet pet) {

        String sql = "INSERT INTO pet (nome, idade, especie, raca, sexo, tutor_id) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Conexao.connect();
        PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, pet.getNome());
            stmt.setInt(2, pet.getIdade());
            stmt.setString(3, pet.getEspecie());
            stmt.setString(4, pet.getRaca());
            stmt.setString(5, pet.getSexo());
            stmt.setInt(6, pet.getTutorId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao acessar o banco de dados: " + e.getMessage(), e
            );
        }
    }

    // ================= LISTAR =================

    @Override
    public List<Pet> listar() {

        String sql = """
            SELECT
                p.id,
                p.nome,
                p.idade,
                p.especie,
                p.raca,
                p.sexo,
                p.tutor_id,
                t.nome AS tutor_nome
            FROM pet p
            INNER JOIN tutor t ON p.tutor_id = t.id
            ORDER BY p.id
            """;

        List<Pet> pets = new ArrayList<>();

        try (Connection conexao = Conexao.connect();
             PreparedStatement stmt = conexao.prepareStatement(sql);
             ResultSet resultado = stmt.executeQuery()) {

            while (resultado.next()) {

                Pet pet = new Pet(
                        resultado.getInt("id"),
                        resultado.getString("nome"),
                        resultado.getString("raca"),
                        resultado.getString("especie"),
                        resultado.getString("sexo"),
                        resultado.getInt("idade"),
                        resultado.getInt("tutor_id")
                );

                // Nome do tutor vindo do JOIN, só para exibir
                pet.setNomeTutor(resultado.getString("tutor_nome"));

                pets.add(pet);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao acessar o banco de dados: " + e.getMessage(), e
            );
        }

        return pets;
    }

    // ================= BUSCAR POR ID =================

    @Override
    public Pet buscarPorId(int id) {
        String sql = "SELECT * FROM pet WHERE id = ?";

        try (Connection conexao = Conexao.connect();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, id);

            try (ResultSet resultado = stmt.executeQuery()) {

                if (resultado.next()) {
                    return new Pet(
                            resultado.getInt("id"),
                            resultado.getString("nome"),
                            resultado.getString("raca"),
                            resultado.getString("especie"),
                            resultado.getString("sexo"),
                            resultado.getInt("idade"),
                            resultado.getInt("tutor_id")
                    );
                }

                return null;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao acessar o banco de dados: " + e.getMessage(), e
            );
        }
    }

    // ================= ATUALIZAR =================

    @Override
    public void atualizar(Pet pet) {

        String sql = "UPDATE pet SET nome = ?, idade = ?, especie = ?, raca = ?, sexo = ?, tutor_id = ? WHERE id = ?";

        try (Connection conexao = Conexao.connect();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setString(1, pet.getNome());
            stmt.setInt(2, pet.getIdade());
            stmt.setString(3, pet.getEspecie());
            stmt.setString(4, pet.getRaca());
            stmt.setString(5, pet.getSexo());
            stmt.setInt(6, pet.getTutorId());
            stmt.setInt(7, pet.getId());

            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao acessar o banco de dados: " + e.getMessage(), e
            );
        }
    }

    // ================= EXISTE PET DO TUTOR =================


    public boolean existePetDoTutor(int tutorId) {

        String sql = "SELECT 1 FROM pet WHERE tutor_id = ? LIMIT 1";

        try (Connection conexao = Conexao.connect();
             PreparedStatement stmt = conexao.prepareStatement(sql)) {

            stmt.setInt(1, tutorId);

            try (ResultSet resultado = stmt.executeQuery()) {
                return resultado.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao consultar pets: " + e.getMessage(), e
            );
        }
    }

    // ================= EXCLUIR =================

    @Override
    public void excluir(int id) {

        String sql = "DELETE FROM pet WHERE id = ?";

        try (Connection conexao = Conexao.connect();
        PreparedStatement stmt = conexao.prepareStatement(sql)){

            stmt.setInt(1, id);
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Erro ao acessar o banco de dados: " + e.getMessage(), e
            );
        }
    }
}
