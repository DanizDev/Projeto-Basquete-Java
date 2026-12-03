package school.sptech;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.CandidatoInvalidoException;
import school.sptech.exception.InscricaoDraftInvalidaException;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes da classe ComissaoDraft")
class ComissaoDraftTest {

    private ComissaoDraft comissao;
    private Candidato lucas;
    private Candidato mateo;
    private AvaliacaoTemporadaUniversitaria temporadaHighMajor;
    private AvaliacaoCombine combine;

    @BeforeEach
    void setup() {
        comissao = new ComissaoDraft("Liga Nacional de Basquete", "LNB-2026");
        lucas = new Candidato("Lucas Andrade", "123", "lucas@draft.com", LocalDate.of(2005, 3, 15));
        mateo = new Candidato("Mateo Silva", "456", "mateo@draft.com", LocalDate.of(2004, 8, 10));
        temporadaHighMajor = new AvaliacaoTemporadaUniversitaria(
                "Temporada NCAA", 0.10, NivelConferencia.HIGH_MAJOR);
        combine = new AvaliacaoCombine("Chicago Combine", 0.20, 8.0, 2.5);
    }

    @Test
    @DisplayName("Deve registrar inscrições, avançar meses e calcular totais corretamente")
    void deveRegistrarAvancarMesesECalcularTotais() {
        assertEquals("Liga Nacional de Basquete", comissao.getNomeLiga());
        assertEquals("LNB-2026", comissao.getCodigoRegistro());
        assertEquals(0.0, comissao.calcularPontuacaoTotalComissao(), 0.0001);

        comissao.registrarInscricao(temporadaHighMajor, lucas, 80.0);
        comissao.registrarInscricao(combine, mateo, 80.0);

        for (int i = 0; i < 3; i++) {
            comissao.avancarMesGeral();
        }

        assertEquals(2, comissao.getInscricoes().size());
        assertEquals(455.0, comissao.calcularPontuacaoTotalComissao(), 0.0001);
        assertEquals(270.0, comissao.calcularPontuacaoLiquidaCandidato("123"), 0.0001);
        assertEquals(124.0, comissao.calcularPontuacaoLiquidaCandidato("456"), 0.0001);
    }

    @Test
    @DisplayName("Deve somar múltiplas inscrições na busca por documento e no cálculo líquido do candidato")
    void deveBuscarPorDocumentoComMultiplasInscricoes() {
        comissao.registrarInscricao(temporadaHighMajor, lucas, 80.0);
        comissao.registrarInscricao(combine, lucas, 80.0);
        comissao.registrarInscricao(combine, mateo, 80.0);

        for (int i = 0; i < 3; i++) {
            comissao.avancarMesGeral();
        }

        List<InscricaoDraft> inscricoesLucas = comissao.buscarPorDocumento("123");
        assertEquals(2, inscricoesLucas.size());
        assertEquals(394.0, comissao.calcularPontuacaoLiquidaCandidato("123"), 0.0001);

        assertTrue(comissao.buscarPorDocumento("999").isEmpty());
        assertEquals(0.0, comissao.calcularPontuacaoLiquidaCandidato("999"), 0.0001);
    }

    @Test
    @DisplayName("Deve filtrar apenas inscrições do tipo AvaliacaoTemporadaUniversitaria")
    void deveFiltrarApenasTemporadaUniversitaria() {
        comissao.registrarInscricao(temporadaHighMajor, lucas, 80.0);
        comissao.registrarInscricao(combine, mateo, 80.0);

        List<InscricaoDraft> apenasTemporada = comissao.buscarAvaliacoesTemporadaUniversitaria();
        assertEquals(1, apenasTemporada.size());
        assertEquals("Lucas Andrade", apenasTemporada.getFirst().getCandidato().getNome());
    }

    @Test
    @DisplayName("Deve lançar exceções ao registrar inscrição inválida, buscar documento inválido ou tentar alterar lista")
    void deveValidarErrosERetornarListaImutavel() {
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> comissao.registrarInscricao(null, lucas, 80.0));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> comissao.registrarInscricao(temporadaHighMajor, null, 80.0));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> comissao.registrarInscricao(temporadaHighMajor, lucas, null));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> comissao.registrarInscricao(temporadaHighMajor, lucas, 0.0));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> comissao.registrarInscricao(temporadaHighMajor, lucas, -50.0));

        assertThrows(CandidatoInvalidoException.class, () -> comissao.buscarPorDocumento(null));
        assertThrows(CandidatoInvalidoException.class, () -> comissao.buscarPorDocumento("   "));

        comissao.registrarInscricao(temporadaHighMajor, lucas, 80.0);
        assertThrows(UnsupportedOperationException.class, () -> comissao.getInscricoes().clear());
    }
}
