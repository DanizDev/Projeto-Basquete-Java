package school.sptech;

import school.sptech.exception.CandidatoInvalidoException;
import school.sptech.exception.InscricaoDraftInvalidaException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Conexão JDBC simples e operações de persistência para o banco Projeto-Basquete.
 */
public class ConexaoBanco {

    private static final String URL_PADRAO =
            "jdbc:h2:file:./data/Projeto-Basquete;MODE=MySQL;DATABASE_TO_LOWER=TRUE;AUTO_SERVER=TRUE";
    private static final String USUARIO_PADRAO = "sa";
    private static final String SENHA_PADRAO = "";

    private static final String TIPO_TEMPORADA = "TEMPORADA_UNIVERSITARIA";
    private static final String TIPO_COMBINE = "COMBINE";

    private static final String SELECT_INSCRICOES = """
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

    private final String url;
    private final String usuario;
    private final String senha;

    public ConexaoBanco() {
        this(URL_PADRAO, USUARIO_PADRAO, SENHA_PADRAO);
    }

    public ConexaoBanco(String url, String usuario, String senha) {
        this.url = url;
        this.usuario = usuario;
        this.senha = senha;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, usuario, senha);
    }

    public void inicializarBanco() {
        String sqlSemComentarios = removerComentariosLinha(carregarSchemaSql());
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            for (String comando : sqlSemComentarios.split(";")) {
                String trimmed = comando.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao inicializar o banco de dados: " + e.getMessage(), e);
        }
    }

    public Long salvarCandidato(Candidato candidato) {
        if (candidato == null) {
            throw new CandidatoInvalidoException("O candidato não pode ser nulo.");
        }
        if (buscarIdCandidato(candidato.getDocumento()).isPresent()) {
            throw new CandidatoInvalidoException(
                    "Já existe um prospecto cadastrado no banco com o documento: " + candidato.getDocumento());
        }

        String sql = "INSERT INTO candidato (nome, documento, email, data_nascimento) VALUES (?, ?, ?, ?)";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, candidato.getNome());
            ps.setString(2, candidato.getDocumento());
            ps.setString(3, candidato.getEmail());
            ps.setDate(4, Date.valueOf(candidato.getDataNascimento()));
            ps.executeUpdate();
            return obterIdGerado(ps, "candidato");
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar candidato no banco: " + e.getMessage(), e);
        }
    }

    public List<Candidato> listarCandidatos() {
        String sql = "SELECT nome, documento, email, data_nascimento FROM candidato ORDER BY id";
        List<Candidato> lista = new ArrayList<>();

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearCandidato(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao listar candidatos: " + e.getMessage(), e);
        }
    }

    public Optional<Candidato> buscarCandidatoPorDocumento(String documento) {
        String docNormalizado = validarDocumento(documento);
        String sql = "SELECT nome, documento, email, data_nascimento FROM candidato WHERE documento = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docNormalizado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapearCandidato(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar candidato por documento: " + e.getMessage(), e);
        }
    }

    public Long salvarInscricao(InscricaoDraft inscricao) {
        if (inscricao == null || inscricao.getCandidato() == null || inscricao.getAvaliacao() == null) {
            throw new InscricaoDraftInvalidaException("Inscrição, candidato e avaliação são obrigatórios.");
        }

        Candidato candidato = inscricao.getCandidato();
        Long candidatoId = buscarIdCandidato(candidato.getDocumento())
                .orElseGet(() -> salvarCandidato(candidato));

        try (Connection conn = getConnection()) {
            Long avaliacaoId = inserirAvaliacao(conn, inscricao.getAvaliacao());
            String sql = "INSERT INTO inscricao_draft (pontuacao_base, meses_observacao, candidato_id, avaliacao_id) VALUES (?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setDouble(1, inscricao.getPontuacaoBase());
                ps.setInt(2, inscricao.getMesesObservacao());
                ps.setLong(3, candidatoId);
                ps.setLong(4, avaliacaoId);
                ps.executeUpdate();
                return obterIdGerado(ps, "inscrição");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao salvar inscrição no banco: " + e.getMessage(), e);
        }
    }

    public List<InscricaoDraft> listarInscricoes() {
        return consultarInscricoes(SELECT_INSCRICOES + " ORDER BY i.id", null);
    }

    public List<InscricaoDraft> buscarInscricoesPorDocumento(String documento) {
        String docNormalizado = validarDocumento(documento);
        return consultarInscricoes(SELECT_INSCRICOES + " WHERE c.documento = ? ORDER BY i.id", docNormalizado);
    }

    public List<InscricaoDraft> listarTemporadaUniversitaria() {
        return consultarInscricoes(SELECT_INSCRICOES + " WHERE a.tipo_avaliacao = ? ORDER BY i.id", TIPO_TEMPORADA);
    }

    public void avancarMesGeral() {
        String sql = "UPDATE inscricao_draft SET meses_observacao = meses_observacao + 1";
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao avançar mês no banco: " + e.getMessage(), e);
        }
    }

    private List<InscricaoDraft> consultarInscricoes(String sql, String parametro) {
        List<InscricaoDraft> lista = new ArrayList<>();
        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            if (parametro != null) {
                ps.setString(1, parametro);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearInscricao(rs));
                }
            }
            return lista;
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao consultar inscrições no banco: " + e.getMessage(), e);
        }
    }

    private Optional<Long> buscarIdCandidato(String documento) {
        String docNormalizado = validarDocumento(documento);
        String sql = "SELECT id FROM candidato WHERE documento = ?";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, docNormalizado);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(rs.getLong("id")) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Erro ao buscar ID do candidato: " + e.getMessage(), e);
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
                        "Tipo de avaliação não suportado: " + avaliacao.getClass().getSimpleName());
            }

            ps.executeUpdate();
            return obterIdGerado(ps, "avaliação");
        }
    }

    private Long obterIdGerado(PreparedStatement ps, String entidade) throws SQLException {
        try (ResultSet keys = ps.getGeneratedKeys()) {
            if (keys.next()) {
                return keys.getLong(1);
            }
            throw new IllegalStateException("Falha ao obter ID gerado para " + entidade + ".");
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

    private InscricaoDraft mapearInscricao(ResultSet rs) throws SQLException {
        Candidato candidato = mapearCandidato(rs);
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

        InscricaoDraft inscricao = new InscricaoDraft(rs.getDouble("pontuacao_base"), candidato, avaliacao);
        int meses = rs.getInt("meses_observacao");
        for (int i = 0; i < meses; i++) {
            inscricao.adicionarMes();
        }
        return inscricao;
    }

    private String carregarSchemaSql() {
        try (InputStream is = ConexaoBanco.class.getResourceAsStream("/schema.sql")) {
            if (is != null) {
                return new String(is.readAllBytes(), StandardCharsets.UTF_8);
            }
            Path localPath = Path.of("database", "schema.sql");
            if (Files.exists(localPath)) {
                return Files.readString(localPath, StandardCharsets.UTF_8);
            }
            throw new IllegalStateException("Arquivo schema.sql não encontrado no classpath nem em database/schema.sql.");
        } catch (IOException e) {
            throw new IllegalStateException("Erro ao ler schema.sql: " + e.getMessage(), e);
        }
    }

    private String removerComentariosLinha(String sql) {
        StringBuilder sb = new StringBuilder();
        for (String linha : sql.split("\\R")) {
            if (!linha.trim().startsWith("--")) {
                sb.append(linha).append('\n');
            }
        }
        return sb.toString();
    }
}
