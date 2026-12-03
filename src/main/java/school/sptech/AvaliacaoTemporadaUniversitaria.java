package school.sptech;

import school.sptech.exception.PontuacaoInvalidaException;


public class AvaliacaoTemporadaUniversitaria extends AvaliacaoDraft {

    private NivelConferencia nivelConferencia;

    public AvaliacaoTemporadaUniversitaria(String descricao, Double taxaDescontoRisco,
                                           NivelConferencia nivelConferencia) {
        super(descricao, taxaDescontoRisco);
        setNivelConferencia(nivelConferencia);
    }

    public NivelConferencia getNivelConferencia() {
        return nivelConferencia;
    }

    public void setNivelConferencia(NivelConferencia nivelConferencia) {
        if (nivelConferencia == null) {
            throw new PontuacaoInvalidaException("O nível de conferência não pode ser nulo.");
        }
        this.nivelConferencia = nivelConferencia;
    }

    @Override
    public Double calcularPontuacaoBruta(Double pontuacaoBase, Integer meses) {
        validarParametros(pontuacaoBase, meses);
        return pontuacaoBase * nivelConferencia.getFatorCompetitivo() * meses;
    }
}
