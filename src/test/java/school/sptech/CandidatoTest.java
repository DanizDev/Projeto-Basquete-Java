package school.sptech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import school.sptech.exception.CandidatoInvalidoException;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

@DisplayName("Testes da classe Candidato")
class CandidatoTest {

    @Test
    @DisplayName("Deve criar candidato válido e permitir alteração pelos setters")
    void deveCriarCandidatoValido() {
        LocalDate nascimento = LocalDate.of(2005, 3, 15);
        Candidato candidato = new Candidato("Lucas Andrade", "12345678900", "lucas@draft.com", nascimento);

        assertEquals("Lucas Andrade", candidato.getNome());
        assertEquals("12345678900", candidato.getDocumento());
        assertEquals("lucas@draft.com", candidato.getEmail());
        assertEquals(nascimento, candidato.getDataNascimento());
        assertTrue(candidato.toString().contains("Lucas Andrade"));

        Candidato vazio = new Candidato();
        vazio.setNome("Mateo Silva");
        vazio.setDocumento("999");
        vazio.setEmail("mateo@nba.com");
        vazio.setDataNascimento(LocalDate.of(2004, 7, 20));
        assertEquals("Mateo Silva", vazio.getNome());
    }

    @Test
    @DisplayName("Deve lançar CandidatoInvalidoException quando nome for nulo ou vazio")
    void deveRejeitarNomeInvalido() {
        LocalDate nascimento = LocalDate.of(2005, 3, 15);
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato(null, "123", "a@b.com", nascimento));
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("   ", "123", "a@b.com", nascimento));
    }

    @Test
    @DisplayName("Deve lançar CandidatoInvalidoException quando documento for nulo ou vazio")
    void deveRejeitarDocumentoInvalido() {
        LocalDate nascimento = LocalDate.of(2005, 3, 15);
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("Lucas", null, "a@b.com", nascimento));
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("Lucas", " ", "a@b.com", nascimento));
    }

    @Test
    @DisplayName("Deve lançar CandidatoInvalidoException quando e-mail for nulo, vazio ou sem @")
    void deveRejeitarEmailInvalido() {
        LocalDate nascimento = LocalDate.of(2005, 3, 15);
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("Lucas", "123", null, nascimento));
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("Lucas", "123", "   ", nascimento));
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("Lucas", "123", "lucas.draft.com", nascimento));
    }

    @Test
    @DisplayName("Deve lançar CandidatoInvalidoException quando data de nascimento for nula ou futura")
    void deveRejeitarDataNascimentoInvalida() {
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("Lucas", "123", "a@b.com", null));
        assertThrows(CandidatoInvalidoException.class,
                () -> new Candidato("Lucas", "123", "a@b.com", LocalDate.now().plusDays(1)));
    }
}
