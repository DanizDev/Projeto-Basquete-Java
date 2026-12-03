package school.sptech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.CandidatoInvalidoException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes de persistência JDBC em banco H2 (ConexaoBanco)")
class DatabasePersistenceTest {

    private ConexaoBanco banco;

    @BeforeEach
    void setup() throws IOException, SQLException {
        String dbName = "draft_test_" + UUID.randomUUID().toString().replace("-", "");
        String url = "jdbc:h2:mem:" + dbName + ";MODE=MySQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1";
        banco = new ConexaoBanco(url, "sa", "");
        executarScriptSchema();
    }

    private void executarScriptSchema() throws IOException, SQLException {
        String sql = Files.readString(Path.of("database", "schema.sql"), StandardCharsets.UTF_8);
        StringBuilder semComentarios = new StringBuilder();
        for (String linha : sql.split("\\R")) {
            if (!linha.trim().startsWith("--")) {
                semComentarios.append(linha).append('\n');
            }
        }
        try (Connection conn = banco.getConnection();
             Statement stmt = conn.createStatement()) {
            for (String comando : semComentarios.toString().split(";")) {
                String trimmed = comando.trim();
                if (!trimmed.isEmpty()) {
                    stmt.execute(trimmed);
                }
            }
        }
    }

    @Test
    @DisplayName("Deve salvar, listar, buscar candidato por documento e impedir documento duplicado")
    void deveSalvarListarBuscarEValidarDuplicidadeDeCandidato() {
        Candidato lucas = new Candidato("Lucas Andrade", "101", "lucas@draft.com", LocalDate.of(2005, 3, 15));
        Candidato mateo = new Candidato("Mateo Silva", "102", "mateo@draft.com", LocalDate.of(2004, 8, 10));

        Long id1 = banco.salvarCandidato(lucas);
        Long id2 = banco.salvarCandidato(mateo);

        assertNotNull(id1);
        assertNotNull(id2);

        List<Candidato> todos = banco.listarCandidatos();
        assertEquals(2, todos.size());
        assertEquals("Lucas Andrade", todos.get(0).getNome());
        assertEquals("Mateo Silva", todos.get(1).getNome());

        Optional<Candidato> encontrado = banco.buscarCandidatoPorDocumento("101");
        assertTrue(encontrado.isPresent());
        assertEquals("lucas@draft.com", encontrado.get().getEmail());

        assertTrue(banco.buscarCandidatoPorDocumento("999").isEmpty());

        Candidato duplicado = new Candidato("Outro Jogador", "101", "outro@draft.com", LocalDate.of(2005, 1, 1));
        assertThrows(CandidatoInvalidoException.class, () -> banco.salvarCandidato(duplicado));
    }

    @Test
    @DisplayName("Deve persistir e reconstruir polimorficamente as subclasses AvaliacaoTemporadaUniversitaria e AvaliacaoCombine")
    void devePersistirEReconstruirSubclassesPolimorficamente() {
        Candidato lucas = new Candidato("Lucas Andrade", "101", "lucas@draft.com", LocalDate.of(2005, 3, 15));
        Candidato mateo = new Candidato("Mateo Silva", "102", "mateo@draft.com", LocalDate.of(2004, 8, 10));

        AvaliacaoTemporadaUniversitaria temporada = new AvaliacaoTemporadaUniversitaria(
                "NCAA High Major", 0.10, NivelConferencia.HIGH_MAJOR);
        AvaliacaoCombine combine = new AvaliacaoCombine(
                "Combine Oficial", 0.20, 8.0, 2.5);

        banco.salvarInscricao(new InscricaoDraft(80.0, lucas, temporada));
        banco.salvarInscricao(new InscricaoDraft(80.0, mateo, combine));

        List<InscricaoDraft> todas = banco.listarInscricoes();
        assertEquals(2, todas.size());

        InscricaoDraft iTemporada = todas.get(0);
        assertInstanceOf(AvaliacaoTemporadaUniversitaria.class, iTemporada.getAvaliacao());
        AvaliacaoTemporadaUniversitaria tempReconstruida = (AvaliacaoTemporadaUniversitaria) iTemporada.getAvaliacao();
        assertEquals(NivelConferencia.HIGH_MAJOR, tempReconstruida.getNivelConferencia());

        InscricaoDraft iCombine = todas.get(1);
        assertInstanceOf(AvaliacaoCombine.class, iCombine.getAvaliacao());
        AvaliacaoCombine combineReconstruida = (AvaliacaoCombine) iCombine.getAvaliacao();
        assertEquals(8.0, combineReconstruida.getNotaFisica(), 0.0001);
        assertEquals(2.5, combineReconstruida.getBonusMensalTreino(), 0.0001);

        List<InscricaoDraft> porDoc = banco.buscarInscricoesPorDocumento("102");
        assertEquals(1, porDoc.size());
        assertEquals("Mateo Silva", porDoc.getFirst().getCandidato().getNome());

        List<InscricaoDraft> apenasTemporada = banco.listarTemporadaUniversitaria();
        assertEquals(1, apenasTemporada.size());
        assertEquals("101", apenasTemporada.getFirst().getCandidato().getDocumento());
    }

    @Test
    @DisplayName("Deve persistir avanço de meses no banco e preservar cálculos exatos das pontuações")
    void devePersistirAvancoDeMesesEPreservarCalculos() {
        Candidato lucas = new Candidato("Lucas Andrade", "101", "lucas@draft.com", LocalDate.of(2005, 3, 15));
        Candidato mateo = new Candidato("Mateo Silva", "102", "mateo@draft.com", LocalDate.of(2004, 8, 10));

        banco.salvarInscricao(new InscricaoDraft(
                80.0, lucas, new AvaliacaoTemporadaUniversitaria("NCAA", 0.10, NivelConferencia.HIGH_MAJOR)));
        banco.salvarInscricao(new InscricaoDraft(
                80.0, mateo, new AvaliacaoCombine("Combine", 0.20, 8.0, 2.5)));

        banco.avancarMesGeral();
        banco.avancarMesGeral();
        banco.avancarMesGeral();

        List<InscricaoDraft> reconstruidas = banco.listarInscricoes();
        assertEquals(2, reconstruidas.size());

        InscricaoDraft temp = reconstruidas.get(0);
        assertEquals(3, temp.getMesesObservacao());
        assertEquals(300.0, temp.calcularPontuacaoBruta(), 0.0001);
        assertEquals(270.0, temp.calcularPontuacaoLiquida(), 0.0001);

        InscricaoDraft comb = reconstruidas.get(1);
        assertEquals(3, comb.getMesesObservacao());
        assertEquals(155.0, comb.calcularPontuacaoBruta(), 0.0001);
        assertEquals(124.0, comb.calcularPontuacaoLiquida(), 0.0001);
    }
}
