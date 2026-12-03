package school.sptech;

import school.sptech.exception.InscricaoDraftInvalidaException;


public class InscricaoDraft {

    private Double pontuacaoBase;
    private Integer mesesObservacao;
    private Candidato candidato;
    private AvaliacaoDraft avaliacao;

    public InscricaoDraft(Double pontuacaoBase, Candidato candidato, AvaliacaoDraft avaliacao) {
        if (avaliacao == null) {
            throw new InscricaoDraftInvalidaException("A avaliação da inscrição não pode ser nula.");
        }
        if (candidato == null) {
            throw new InscricaoDraftInvalidaException("O candidato da inscrição não pode ser nulo.");
        }
        if (pontuacaoBase == null || pontuacaoBase <= 0.0) {
            throw new InscricaoDraftInvalidaException("A pontuação base da inscrição deve ser maior que zero.");
        }
        this.pontuacaoBase = pontuacaoBase;
        this.mesesObservacao = 0;
        this.candidato = candidato;
        this.avaliacao = avaliacao;
    }

    public Double getPontuacaoBase() {
        return pontuacaoBase;
    }

    public Integer getMesesObservacao() {
        return mesesObservacao;
    }

    public Candidato getCandidato() {
        return candidato;
    }

    public AvaliacaoDraft getAvaliacao() {
        return avaliacao;
    }

    public void adicionarMes() {
        this.mesesObservacao++;
    }

    public Double calcularPontuacaoBruta() {
        return avaliacao.calcularPontuacaoBruta(pontuacaoBase, mesesObservacao);
    }

    public Double calcularDescontoRisco() {
        return avaliacao.calcularDescontoRisco(pontuacaoBase, mesesObservacao);
    }

    public Double calcularPontuacaoLiquida() {
        return avaliacao.calcularPontuacaoLiquida(pontuacaoBase, mesesObservacao);
    }

    @Override
    public String toString() {
        return String.format(
                "InscricaoDraft{candidato='%s', avaliacao='%s', pontuacaoBase=%.2f, meses=%d, liquida=%.2f}",
                candidato.getNome(), avaliacao.getDescricao(), pontuacaoBase,
                mesesObservacao, calcularPontuacaoLiquida());
    }
}
