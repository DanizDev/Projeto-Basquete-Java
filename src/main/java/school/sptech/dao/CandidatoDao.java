package school.sptech.dao;

import school.sptech.Candidato;
import school.sptech.exception.CandidatoInvalidoException;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * DAO responsável pela persistência de {@link Candidato} no banco de dados.
 */
public class CandidatoDao {

    private final DatabaseConnection db;

    public CandidatoDao(DatabaseConnection db) {
        this.db = db;
    }

    public Long salvar(Candidato candidato) {
        if (candidato == null) {
            throw new CandidatoInvalidoException("O candidato não pode ser nulo.");
        }
        if (buscarIdPorDocumento(candidato.getDocumento()).isPresent()) {
            throw new CandidatoInvalidoException(
                    "Já existe um prospecto cadastrado no banco com o documento: " + candidato.getDocumento());
        }

        String sql = "INSERT INTO candidato (nome, documento, email, data_nascimento) VALUES (?, ?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, candidato.getNome());
            ps.setString(2, candidato.getDocumento());
            ps.setString(3, candidato.getEmail());
            ps.setDate(4, Date.valueOf(candidato.getDataNascimento()));
            ps.executeUpdate();

            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new IllegalStateException("Falha ao obter ID gerado para candidato.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar candidato no banco: " + e.getMessage(), e);
        }
    }

    public Optional<Candidato> buscarPorDocumento(String documento) {
        String docNormalizado = validarDocumento(documento);
        String sql = "SELECT nome, documento, email, data_nascimento FROM candidato WHERE documento = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docNormalizado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapearCandidato(rs));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar candidato por documento: " + e.getMessage(), e);
        }
    }

    public Optional<Long> buscarIdPorDocumento(String documento) {
        String docNormalizado = validarDocumento(documento);
        String sql = "SELECT id FROM candidato WHERE documento = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docNormalizado);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(rs.getLong("id"));
                }
                return Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar ID do candidato por documento: " + e.getMessage(), e);
        }
    }

    public List<Candidato> listarTodos() {
        String sql = "SELECT nome, documento, email, data_nascimento FROM candidato ORDER BY id";
        List<Candidato> lista = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCandidato(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar candidatos do banco: " + e.getMessage(), e);
        }
    }

    private String validarDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new CandidatoInvalidoException("O documento para busca não pode ser nulo ou vazio.");
        }
        return documento.trim();
    }

    private Candidato mapearCandidato(ResultSet rs) throws SQLException {
        return new Candidato(
                rs.getString("nome"),
                rs.getString("documento"),
                rs.getString("email"),
                rs.getDate("data_nascimento").toLocalDate()
        );
    }
}
