package school.sptech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.PontuacaoInvalidaException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("Testes da classe AvaliacaoCombine")
class AvaliacaoCombineTest {

    @Test
    @DisplayName("Deve calcular índice físico, pontuação bruta, desconto e líquida no Combine")
    void deveCalcularCombineCorretamente() {
        AvaliacaoCombine combine = new AvaliacaoCombine("Chicago Draft Combine", 0.20, 8.0, 2.5);

        assertEquals(8.0, combine.getNotaFisica(), 0.0001);
        assertEquals(2.5, combine.getBonusMensalTreino(), 0.0001);
        assertEquals(10.0, combine.calcularIndiceFisico(80.0), 0.0001);
        assertEquals(155.0, combine.calcularPontuacaoBruta(80.0, 3), 0.0001);
        assertEquals(31.0, combine.calcularDescontoRisco(80.0, 3), 0.0001);
        assertEquals(124.0, combine.calcularPontuacaoLiquida(80.0, 3), 0.0001);
    }

    @Test
    @DisplayName("No mês zero, pontuação bruta do Combine deve ser igual à pontuação base")
    void deveRetornarPontuacaoBaseNoMesZero() {
        AvaliacaoCombine combine = new AvaliacaoCombine("Combine", 0.20, 8.0, 2.5);
        assertEquals(80.0, combine.calcularPontuacaoBruta(80.0, 0), 0.0001);
        assertEquals(64.0, combine.calcularPontuacaoLiquida(80.0, 0), 0.0001);
    }

    @Test
    @DisplayName("Deve lançar PontuacaoInvalidaException para nota física <= 0 ou parâmetros inválidos")
    void deveRejeitarParametrosInvalidos() {
        assertThrows(PontuacaoInvalidaException.class,
                () -> new AvaliacaoCombine("Combine", 0.20, 0.0, 2.5));
        assertThrows(PontuacaoInvalidaException.class,
                () -> new AvaliacaoCombine("Combine", 0.20, -5.0, 2.5));
        assertThrows(PontuacaoInvalidaException.class,
                () -> new AvaliacaoCombine("Combine", 0.20, null, 2.5));
        assertThrows(PontuacaoInvalidaException.class,
                () -> new AvaliacaoCombine("Combine", 0.20, 8.0, -1.0));
        assertThrows(PontuacaoInvalidaException.class,
                () -> new AvaliacaoCombine("Combine", 0.20, 8.0, null));

        AvaliacaoCombine combine = new AvaliacaoCombine("Combine", 0.20, 8.0, 2.5);
        assertThrows(PontuacaoInvalidaException.class, () -> combine.calcularIndiceFisico(null));
        assertThrows(PontuacaoInvalidaException.class, () -> combine.calcularIndiceFisico(0.0));
        assertThrows(PontuacaoInvalidaException.class, () -> combine.calcularPontuacaoBruta(80.0, -2));
    }
}
