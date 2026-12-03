package school.sptech;

import school.sptech.exception.CandidatoInvalidoException;
import school.sptech.exception.InscricaoDraftInvalidaException;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;


public class ComissaoDraft {

    private String nomeLiga;
    private String codigoRegistro;
    private final List<InscricaoDraft> inscricoes = new ArrayList<>();

    public ComissaoDraft(String nomeLiga, String codigoRegistro) {
        this.nomeLiga = nomeLiga;
        this.codigoRegistro = codigoRegistro;
    }

    public String getNomeLiga() {
        return nomeLiga;
    }

    public void setNomeLiga(String nomeLiga) {
        this.nomeLiga = nomeLiga;
    }

    public String getCodigoRegistro() {
        return codigoRegistro;
    }

    public void setCodigoRegistro(String codigoRegistro) {
        this.codigoRegistro = codigoRegistro;
    }

    public List<InscricaoDraft> getInscricoes() {
        return Collections.unmodifiableList(inscricoes);
    }

    public void registrarInscricao(AvaliacaoDraft avaliacao, Candidato candidato, Double pontuacaoBase) {
        if (avaliacao == null || candidato == null || pontuacaoBase == null || pontuacaoBase <= 0.0) {
            throw new InscricaoDraftInvalidaException(
                    "Dados inválidos para inscrição: avaliação, candidato e pontuação base positiva são obrigatórios.");
        }
        inscricoes.add(new InscricaoDraft(pontuacaoBase, candidato, avaliacao));
    }

    public void avancarMesGeral() {
        for (InscricaoDraft inscricao : inscricoes) {
            inscricao.adicionarMes();
        }
    }

    public List<InscricaoDraft> buscarPorDocumento(String documento) {
        if (documento == null || documento.isBlank()) {
            throw new CandidatoInvalidoException("O documento para busca não pode ser nulo ou vazio.");
        }
        String docNormalizado = documento.trim();
        List<InscricaoDraft> encontradas = new ArrayList<>();
        for (InscricaoDraft inscricao : inscricoes) {
            if (inscricao.getCandidato().getDocumento().equals(docNormalizado)) {
                encontradas.add(inscricao);
            }
        }
        return encontradas;
    }

    public Double calcularPontuacaoTotalComissao() {
        double total = 0.0;
        for (InscricaoDraft inscricao : inscricoes) {
            total += inscricao.calcularPontuacaoBruta();
        }
        return total;
    }

    public Double calcularPontuacaoLiquidaCandidato(String documento) {
        List<InscricaoDraft> inscricoesCandidato = buscarPorDocumento(documento);
        double total = 0.0;
        for (InscricaoDraft inscricao : inscricoesCandidato) {
            total += inscricao.calcularPontuacaoLiquida();
        }
        return total;
    }

    public List<InscricaoDraft> buscarAvaliacoesTemporadaUniversitaria() {
        List<InscricaoDraft> resultado = new ArrayList<>();
        for (InscricaoDraft inscricao : inscricoes) {
            if (inscricao.getAvaliacao() instanceof AvaliacaoTemporadaUniversitaria) {
                resultado.add(inscricao);
            }
        }
        return resultado;
    }
}
