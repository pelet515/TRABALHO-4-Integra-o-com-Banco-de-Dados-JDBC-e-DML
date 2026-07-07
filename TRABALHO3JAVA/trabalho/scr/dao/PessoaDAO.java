package dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import model.Pessoa;
import util.ConnectionFactory;

/**
 * DAO da entidade Pessoa. Executa os comandos DML (INSERT, SELECT, UPDATE, DELETE)
 * via PreparedStatement. Todos os recursos (Connection, PreparedStatement, ResultSet)
 * são fechados automaticamente pelo try-with-resources.
 */
public class PessoaDAO {

    // INSERT — grava a pessoa e recupera o id gerado pelo banco
    public void salvar(Pessoa p) {
        String sql = "INSERT INTO pessoa (nome, cpf, email, telefone) VALUES (?, ?, ?, ?)";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, p.getNome());
            stmt.setString(2, p.getCpf());
            stmt.setString(3, p.getEmail());
            stmt.setString(4, p.getTelefone());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    p.setId(rs.getInt("id"));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao salvar pessoa no banco: " + e.getMessage(), e);
        }
    }

    // SELECT — converte o ResultSet em uma lista de objetos Pessoa
    public List<Pessoa> listar() {
        String sql = "SELECT * FROM pessoa ORDER BY id";
        List<Pessoa> pessoas = new ArrayList<>();

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Pessoa p = new Pessoa(
                        rs.getInt("id"),
                        rs.getString("nome"),
                        rs.getString("cpf"),
                        rs.getString("email"),
                        rs.getString("telefone")
                );
                pessoas.add(p);
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao listar pessoas do banco: " + e.getMessage(), e);
        }
        return pessoas;
    }

    // UPDATE (bonificação)
    public void editar(Pessoa p) {
        String sql = "UPDATE pessoa SET nome = ?, cpf = ?, email = ?, telefone = ? WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, p.getNome());
            stmt.setString(2, p.getCpf());
            stmt.setString(3, p.getEmail());
            stmt.setString(4, p.getTelefone());
            stmt.setInt(5, p.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao editar pessoa no banco: " + e.getMessage(), e);
        }
    }

    // DELETE (bonificação)
    public void excluir(Pessoa p) {
        String sql = "DELETE FROM pessoa WHERE id = ?";

        try (Connection conn = ConnectionFactory.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, p.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Erro ao excluir pessoa do banco: " + e.getMessage(), e);
        }
    }
}
