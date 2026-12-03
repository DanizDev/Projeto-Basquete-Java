package school.sptech;

import school.sptech.exception.PontuacaoInvalidaException;


public class AvaliacaoCombine extends AvaliacaoDraft {

    private Double notaFisica;
    private Double bonusMensalTreino;

    public AvaliacaoCombine(String descricao, Double taxaDescontoRisco,
                            Double notaFisica, Double bonusMensalTreino) {
        super(descricao, taxaDescontoRisco);
        setNotaFisica(notaFisica);
        setBonusMensalTreino(bonusMensalTreino);
    }

    public Double getNotaFisica() {
        return notaFisica;
    }

    public void setNotaFisica(Double notaFisica) {
        if (notaFisica == null || notaFisica <= 0.0) {
            throw new PontuacaoInvalidaException("A nota física do Combine deve ser maior que zero.");
        }
        this.notaFisica = notaFisica;
    }

    public Double getBonusMensalTreino() {
        return bonusMensalTreino;
    }

    public void setBonusMensalTreino(Double bonusMensalTreino) {
        if (bonusMensalTreino == null || bonusMensalTreino < 0.0) {
            throw new PontuacaoInvalidaException("O bônus mensal de treino não pode ser nulo ou negativo.");
        }
        this.bonusMensalTreino = bonusMensalTreino;
    }

    public Double calcularIndiceFisico(Double pontuacaoBase) {
        if (pontuacaoBase == null || pontuacaoBase <= 0.0) {
            throw new PontuacaoInvalidaException("A pontuação base deve ser maior que zero.");
        }
        if (notaFisica == null || notaFisica <= 0.0) {
            throw new PontuacaoInvalidaException("A nota física deve ser maior que zero para calcular o índice físico.");
        }
        return pontuacaoBase / notaFisica;
    }

    @Override
    public Double calcularPontuacaoBruta(Double pontuacaoBase, Integer meses) {
        validarParametros(pontuacaoBase, meses);
        return (calcularIndiceFisico(pontuacaoBase) * bonusMensalTreino * meses) + pontuacaoBase;
    }
}
