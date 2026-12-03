package school.sptech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.PontuacaoInvalidaException;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Testes da classe abstrata AvaliacaoDraft e polimorfismo")
class AvaliacaoDraftTest {

    private static class AvaliacaoStub extends AvaliacaoDraft {
        AvaliacaoStub(String descricao, Double taxaDescontoRisco) {
            super(descricao, taxaDescontoRisco);
        }

        @Override
        public Double calcularPontuacaoBruta(Double pontuacaoBase, Integer meses) {
            validarParametros(pontuacaoBase, meses);
            return pontuacaoBase * (meses + 1);
        }
    }

    @Test
    @DisplayName("Deve calcular desconto de risco e pontuação líquida corretamente")
    void deveCalcularDescontoELiquida() {
        AvaliacaoDraft avaliacao = new AvaliacaoStub("Avaliação Base", 0.25);

        assertEquals("Avaliação Base", avaliacao.getDescricao());
        assertEquals(0.25, avaliacao.getTaxaDescontoRisco(), 0.0001);
        assertEquals(200.0, avaliacao.calcularPontuacaoBruta(100.0, 1), 0.0001);
        assertEquals(50.0, avaliacao.calcularDescontoRisco(100.0, 1), 0.0001);
        assertEquals(150.0, avaliacao.calcularPontuacaoLiquida(100.0, 1), 0.0001);
    }

    @Test
    @DisplayName("Deve aceitar taxa 0.0 e 1.0 e rejeitar descrição ou taxa inválidas")
    void deveValidarDescricaoETaxaRisco() {
        AvaliacaoStub zeroRisco = new AvaliacaoStub("Sem risco", 0.0);
        assertEquals(0.0, zeroRisco.calcularDescontoRisco(100.0, 0), 0.0001);

        AvaliacaoStub riscoTotal = new AvaliacaoStub("Risco máximo", 1.0);
        assertEquals(0.0, riscoTotal.calcularPontuacaoLiquida(100.0, 0), 0.0001);

        assertThrows(PontuacaoInvalidaException.class, () -> new AvaliacaoStub(null, 0.1));
        assertThrows(PontuacaoInvalidaException.class, () -> new AvaliacaoStub("  ", 0.1));
        assertThrows(PontuacaoInvalidaException.class, () -> new AvaliacaoStub("Desc", null));
        assertThrows(PontuacaoInvalidaException.class, () -> new AvaliacaoStub("Desc", -0.01));
        assertThrows(PontuacaoInvalidaException.class, () -> new AvaliacaoStub("Desc", 1.01));
    }

    @Test
    @DisplayName("Deve rejeitar pontuação base <= 0 ou nula e meses negativos ou nulos")
    void deveValidarParametrosDeCalculo() {
        AvaliacaoDraft avaliacao = new AvaliacaoStub("Teste", 0.10);

        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.calcularDescontoRisco(null, 2));
        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.calcularDescontoRisco(0.0, 2));
        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.calcularDescontoRisco(-10.0, 2));
        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.calcularPontuacaoLiquida(80.0, null));
        assertThrows(PontuacaoInvalidaException.class, () -> avaliacao.calcularPontuacaoLiquida(80.0, -1));
    }

    @Test
    @DisplayName("Deve demonstrar polimorfismo entre AvaliacaoTemporadaUniversitaria e AvaliacaoCombine")
    void deveAplicarPolimorfismoNasSubclasses() {
        List<AvaliacaoDraft> avaliacoes = List.of(
                new AvaliacaoTemporadaUniversitaria("NCAA", 0.10, NivelConferencia.HIGH_MAJOR),
                new AvaliacaoCombine("Combine", 0.20, 8.0, 2.5)
        );

        Double brutaTemporada = avaliacoes.get(0).calcularPontuacaoBruta(80.0, 3);
        Double brutaCombine = avaliacoes.get(1).calcularPontuacaoBruta(80.0, 3);

        assertEquals(300.0, brutaTemporada, 0.0001);
        assertEquals(155.0, brutaCombine, 0.0001);
        assertNotEquals(brutaTemporada, brutaCombine);
    }
}
