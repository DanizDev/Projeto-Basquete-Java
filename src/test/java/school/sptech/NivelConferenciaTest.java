package school.sptech;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@DisplayName("Testes do enum NivelConferencia")
class NivelConferenciaTest {

    @Test
    @DisplayName("Deve retornar os fatores competitivos corretos para cada nível de conferência")
    void deveRetornarFatoresCompetitivosCorretos() {
        assertEquals(3, NivelConferencia.values().length);
        assertEquals(1.25, NivelConferencia.HIGH_MAJOR.getFatorCompetitivo(), 0.0001);
        assertEquals(1.10, NivelConferencia.MID_MAJOR.getFatorCompetitivo(), 0.0001);
        assertEquals(1.15, NivelConferencia.INTERNACIONAL.getFatorCompetitivo(), 0.0001);
    }
}
