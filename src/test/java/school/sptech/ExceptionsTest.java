package school.sptech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.CandidatoInvalidoException;
import school.sptech.exception.InscricaoDraftInvalidaException;
import school.sptech.exception.PontuacaoInvalidaException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

@DisplayName("Testes das exceções customizadas")
class ExceptionsTest {

    @Test
    @DisplayName("Exceções customizadas devem estender RuntimeException e preservar a mensagem")
    void excecoesDevemEstenderRuntimeExceptionEPreservarMensagem() {
        CandidatoInvalidoException candidatoEx = new CandidatoInvalidoException("Candidato inválido");
        PontuacaoInvalidaException pontuacaoEx = new PontuacaoInvalidaException("Pontuação inválida");
        InscricaoDraftInvalidaException inscricaoEx = new InscricaoDraftInvalidaException("Inscrição inválida");

        assertInstanceOf(RuntimeException.class, candidatoEx);
        assertInstanceOf(RuntimeException.class, pontuacaoEx);
        assertInstanceOf(RuntimeException.class, inscricaoEx);

        assertEquals("Candidato inválido", candidatoEx.getMessage());
        assertEquals("Pontuação inválida", pontuacaoEx.getMessage());
        assertEquals("Inscrição inválida", inscricaoEx.getMessage());
    }
}
