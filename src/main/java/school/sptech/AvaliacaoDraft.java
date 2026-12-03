package school.sptech;

import school.sptech.exception.PontuacaoInvalidaException;

public abstract class AvaliacaoDraft {

    private String descricao;
    private Double taxaDescontoRisco;

    protected AvaliacaoDraft(String descricao, Double taxaDescontoRisco) {
        setDescricao(descricao);
        setTaxaDescontoRisco(taxaDescontoRisco);
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new PontuacaoInvalidaException("A descrição da avaliação não pode ser nula ou vazia.");
        }
        this.descricao = descricao.trim();
    }

    public Double getTaxaDescontoRisco() {
        return taxaDescontoRisco;
    }

    public void setTaxaDescontoRisco(Double taxaDescontoRisco) {
        if (taxaDescontoRisco == null || taxaDescontoRisco < 0.0 || taxaDescontoRisco > 1.0) {
            throw new PontuacaoInvalidaException("A taxa de desconto de risco deve estar entre 0.0 e 1.0.");
        }
        this.taxaDescontoRisco = taxaDescontoRisco;
    }

    protected void validarParametros(Double pontuacaoBase, Integer meses) {
        if (pontuacaoBase == null || pontuacaoBase <= 0.0) {
            throw new PontuacaoInvalidaException("A pontuação base deve ser maior que zero.");
        }
        if (meses == null || meses < 0) {
            throw new PontuacaoInvalidaException("A quantidade de meses de observação não pode ser nula ou negativa.");
        }
    }

    public abstract Double calcularPontuacaoBruta(Double pontuacaoBase, Integer meses);

    public Double calcularDescontoRisco(Double pontuacaoBase, Integer meses) {
        validarParametros(pontuacaoBase, meses);
        return calcularPontuacaoBruta(pontuacaoBase, meses) * taxaDescontoRisco;
    }

    public Double calcularPontuacaoLiquida(Double pontuacaoBase, Integer meses) {
        validarParametros(pontuacaoBase, meses);
        return calcularPontuacaoBruta(pontuacaoBase, meses) - calcularDescontoRisco(pontuacaoBase, meses);
    }
}
