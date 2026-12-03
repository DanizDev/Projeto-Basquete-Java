package school.sptech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.PontuacaoInvalidaException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Testes da classe AvaliacaoTemporadaUniversitaria")
class AvaliacaoTemporadaUniversitariaTest {

    @Test
    @DisplayName("Deve calcular pontuação bruta, desconto e líquida para HIGH_MAJOR")
    void deveCalcularHighMajor() {
        AvaliacaoTemporadaUniversitaria avaliacao = new AvaliacaoTemporadaUniversitaria(
                "NCAA Division I", 0.10, NivelConferencia.HIGH_MAJOR);

        assertEquals(NivelConferencia.HIGH_MAJOR, avaliacao.getNivelConferencia());
        assertEquals(300.0, avaliacao.calcularPontuacaoBruta(80.0, 3), 0.0001);
        assertEquals(30.0, avaliacao.calcularDescontoRisco(80.0, 3), 0.0001);
        assertEquals(270.0, avaliacao.calcularPontuacaoLiquida(80.0, 3), 0.0001);
    }

    @Test
    @DisplayName("Deve calcular corretamente para MID_MAJOR, INTERNACIONAL e mês zero")
    void deveCalcularMidMajorInternacionalEMesZero() {
        AvaliacaoTemporadaUniversitaria midMajor = new AvaliacaoTemporadaUniversitaria(
                "Conferência Mid-Major", 0.15, NivelConferencia.MID_MAJOR);
        AvaliacaoTemporadaUniversitaria internacional = new AvaliacaoTemporadaUniversitaria(
                "EuroLeague", 0.10, NivelConferencia.INTERNACIONAL);

        assertEquals(220.0, midMajor.calcularPontuacaoBruta(100.0, 2), 0.0001);
        assertEquals(115.0, internacional.calcularPontuacaoBruta(100.0, 1), 0.0001);
        assertEquals(0.0, internacional.calcularPontuacaoBruta(100.0, 0), 0.0001);
        assertEquals(0.0, internacional.calcularPontuacaoLiquida(100.0, 0), 0.0001);
    }

    @Test
    @DisplayName("Deve lançar PontuacaoInvalidaException quando nível de conferência for nulo ou parâmetros inválidos")
    void deveRejeitarNivelNuloEParametrosInvalidos() {
        assertThrows(PontuacaoInvalidaException.class,
                () -> new AvaliacaoTemporadaUniversitaria("NCAA", 0.10, null));

        AvaliacaoTemporadaUniversitaria avaliacao = new AvaliacaoTemporadaUniversitaria(
                "NCAA", 0.10, NivelConferencia.HIGH_MAJOR);
        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.setNivelConferencia(null));
        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.calcularPontuacaoBruta(0.0, 2));
        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.calcularPontuacaoBruta(80.0, -1));
    }
}
