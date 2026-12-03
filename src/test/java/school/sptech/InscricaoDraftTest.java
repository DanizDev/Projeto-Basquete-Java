package school.sptech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.InscricaoDraftInvalidaException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes da classe InscricaoDraft")
class InscricaoDraftTest {

    @Test
    @DisplayName("Deve iniciar com 0 meses e delegar cálculos após adicionar meses")
    void deveIniciarComZeroMesesEDelegarCalculos() {
        Candidato candidato = new Candidato("Lucas Andrade", "123", "lucas@draft.com", LocalDate.of(2005, 3, 15));
        AvaliacaoDraft avaliacao = new AvaliacaoTemporadaUniversitaria(
                "NCAA High-Major", 0.10, NivelConferencia.HIGH_MAJOR);

        InscricaoDraft inscricao = new InscricaoDraft(80.0, candidato, avaliacao);

        assertEquals(0, inscricao.getMesesObservacao());
        assertEquals(80.0, inscricao.getPontuacaoBase(), 0.0001);
        assertEquals(candidato, inscricao.getCandidato());
        assertEquals(avaliacao, inscricao.getAvaliacao());
        assertEquals(0.0, inscricao.calcularPontuacaoBruta(), 0.0001);

        inscricao.adicionarMes();
        inscricao.adicionarMes();
        inscricao.adicionarMes();

        assertEquals(3, inscricao.getMesesObservacao());
        assertEquals(300.0, inscricao.calcularPontuacaoBruta(), 0.0001);
        assertEquals(30.0, inscricao.calcularDescontoRisco(), 0.0001);
        assertEquals(270.0, inscricao.calcularPontuacaoLiquida(), 0.0001);
        assertTrue(inscricao.toString().contains("Lucas Andrade"));
    }

    @Test
    @DisplayName("Deve lançar InscricaoDraftInvalidaException quando dados do construtor forem inválidos")
    void deveValidarConstrutor() {
        Candidato candidato = new Candidato("Lucas", "123", "lucas@draft.com", LocalDate.of(2005, 3, 15));
        AvaliacaoDraft avaliacao = new AvaliacaoCombine("Combine", 0.20, 8.0, 2.5);

        assertThrows(InscricaoDraftInvalidaException.class,
                () -> new InscricaoDraft(80.0, candidato, null));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> new InscricaoDraft(80.0, null, avaliacao));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> new InscricaoDraft(null, candidato, avaliacao));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> new InscricaoDraft(0.0, candidato, avaliacao));
        assertThrows(InscricaoDraftInvalidaException.class,
                () -> new InscricaoDraft(-10.0, candidato, avaliacao));
    }
}
