package school.sptech.dao;

import school.sptech.AvaliacaoCombine;
import school.sptech.AvaliacaoDraft;
import school.sptech.AvaliacaoTemporadaUniversitaria;
import school.sptech.Candidato;
import school.sptech.InscricaoDraft;
import school.sptech.NivelConferencia;
import school.sptech.exception.CandidatoInvalidoException;
import school.sptech.exception.InscricaoDraftInvalidaException;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO responsável pela persistência de {@link InscricaoDraft} e das subclasses de {@link AvaliacaoDraft}.
 */
public class InscricaoDraftDao {

    private static final String TIPO_TEMPORADA = "TEMPORADA_UNIVERSITARIA";
    private static final String TIPO_COMBINE = "COMBINE";

    private static final String BASE_SELECT = """
            SELECT i.pontuacao_base,
                   i.meses_observacao,
                   c.nome,
                   c.documento,
                   c.email,
                   c.data_nascimento,
                   a.tipo_avaliacao,
                   a.descricao,
                   a.taxa_desconto_risco,
                   a.nivel_conferencia,
                   a.nota_fisica,
                   a.bonus_mensal_treino
              FROM inscricao_draft i
              JOIN candidato c ON c.id = i.candidato_id
              JOIN avaliacao_draft a ON a.id = i.avaliacao_id
            """;

    private final DatabaseConnection db;
    private final CandidatoDao candidatoDao;

    public InscricaoDraftDao(DatabaseConnection db, CandidatoDao candidatoDao) {
        this.db = db;
        this.candidatoDao = candidatoDao;
    }

    public Long salvar(InscricaoDraft inscricao) {
        if (inscricao == null || inscricao.getCandidato() == null || inscricao.getAvaliacao() == null) {
            throw new InscricaoDraftInvalidaException("Inscrição, candidato e avaliação são obrigatórios.");
        }

        Candidato candidato = inscricao.getCandidato();
        Long candidatoId = candidatoDao.buscarIdPorDocumento(candidato.getDocumento())
                .orElseGet(() -> candidatoDao.salvar(candidato));

        try (Connection conn = db.getConnection()) {
            Long avaliacaoId = inserirAvaliacao(conn, inscricao.getAvaliacao());
            String sql = "INSERT INTO inscricao_draft (pontuacao_base, meses_observacao, candidato_id, avaliacao_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDouble(1, inscricao.getPontuacaoBase());
                ps.setInt(2, inscricao.getMesesObservacao());
                ps.setLong(3, candidatoId);
                ps.setLong(4, avaliacaoId);
                ps.executeUpdate();

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getLong(1);
                    }
                    throw new IllegalStateException("Falha ao obter ID gerado para inscrição.");
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar inscrição no banco: " + e.getMessage(), e);
        }
    }

    public List<InscricaoDraft> listarTodas() {
        String sql = BASE_SELECT + " ORDER BY i.id";
        List<InscricaoDraft> lista = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearInscricao(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar inscrições do banco: " + e.getMessage(), e);
        }
    }

    public List<InscricaoDraft> buscarPorDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new CandidatoInvalidoException("O documento para busca não pode ser nulo ou vazio.");
        }
        String sql = BASE_SELECT + " WHERE c.documento = ? ORDER BY i.id";
        List<InscricaoDraft> lista = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, documento.trim());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearInscricao(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar inscrições por documento: " + e.getMessage(), e);
        }
    }

    public List<InscricaoDraft> listarTemporadaUniversitaria() {
        String sql = BASE_SELECT + " WHERE a.tipo_avaliacao = ? ORDER BY i.id";
        List<InscricaoDraft> lista = new ArrayList<>();

        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, TIPO_TEMPORADA);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearInscricao(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar avaliações da temporada universitária: " + e.getMessage(), e);
        }
    }

    public void avancarMesGeral() {
        String sql = "UPDATE inscricao_draft SET meses_observacao = meses_observacao + 1";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao avançar mês das inscrições no banco: " + e.getMessage(), e);
        }
    }

    private Long inserirAvaliacao(Connection conn, AvaliacaoDraft avaliacao) throws SQLException {
        String sql = """
                INSERT INTO avaliacao_draft (
                    tipo_avaliacao,
                    descricao,
                    taxa_desconto_risco,
                    nivel_conferencia,
                    nota_fisica,
                    bonus_mensal_treino
                ) VALUES (?, ?, ?, ?, ?, ?)
                """;
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(2, avaliacao.getDescricao());
            ps.setDouble(3, avaliacao.getTaxaDescontoRisco());

            if (avaliacao instanceof AvaliacaoTemporadaUniversitaria temporada) {
                ps.setString(1, TIPO_TEMPORADA);
                ps.setString(4, temporada.getNivelConferencia().name());
                ps.setNull(5, Types.DOUBLE);
                ps.setNull(6, Types.DOUBLE);
            } else if (avaliacao instanceof AvaliacaoCombine combine) {
                ps.setString(1, TIPO_COMBINE);
                ps.setNull(4, Types.VARCHAR);
                ps.setDouble(5, combine.getNotaFisica());
                ps.setDouble(6, combine.getBonusMensalTreino());
            } else {
                throw new InscricaoDraftInvalidaException(
                        "Tipo de avaliação não suportado para persistência: " + avaliacao.getClass().getSimpleName());
            }

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
                throw new IllegalStateException("Falha ao obter ID gerado para avaliação.");
            }
        }
    }

    private InscricaoDraft mapearInscricao(ResultSet rs) throws SQLException {
        Candidato candidato = new Candidato(
                rs.getString("nome"),
                rs.getString("documento"),
                rs.getString("email"),
                rs.getDate("data_nascimento").toLocalDate()
        );

        String tipo = rs.getString("tipo_avaliacao");
        String descricao = rs.getString("descricao");
        double taxaDescontoRisco = rs.getDouble("taxa_desconto_risco");

        AvaliacaoDraft avaliacao;
        if (TIPO_TEMPORADA.equals(tipo)) {
            NivelConferencia nivel = NivelConferencia.valueOf(rs.getString("nivel_conferencia"));
            avaliacao = new AvaliacaoTemporadaUniversitaria(descricao, taxaDescontoRisco, nivel);
        } else if (TIPO_COMBINE.equals(tipo)) {
            double notaFisica = rs.getDouble("nota_fisica");
            double bonusMensal = rs.getDouble("bonus_mensal_treino");
            avaliacao = new AvaliacaoCombine(descricao, taxaDescontoRisco, notaFisica, bonusMensal);
        } else {
            throw new IllegalStateException("Tipo de avaliação desconhecido no banco: " + tipo);
        }

        double pontuacaoBase = rs.getDouble("pontuacao_base");
        int meses = rs.getInt("meses_observacao");
        InscricaoDraft inscricao = new InscricaoDraft(pontuacaoBase, candidato, avaliacao);
        for (int i = 0; i < meses; i++) {
            inscricao.adicionarMes();
        }
        return inscricao;
    }
}
