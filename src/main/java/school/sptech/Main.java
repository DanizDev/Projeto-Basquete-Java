package school.sptech;

import school.sptech.dao.CandidatoDao;
import school.sptech.dao.DatabaseConnection;
import school.sptech.dao.InscricaoDraftDao;
import school.sptech.exception.CandidatoInvalidoException;
import school.sptech.exception.InscricaoDraftInvalidaException;
import school.sptech.exception.PontuacaoInvalidaException;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Scanner;

public class Main {

    private static final DateTimeFormatter FORMATO_DATA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final Locale LOCALE_BR = Locale.forLanguageTag("pt-BR");

    private final ComissaoDraft comissao = new ComissaoDraft("Liga Nacional de Basquete", "LNB-2026");
    private final Map<String, Candidato> prospectos = new LinkedHashMap<>();
    private final Scanner scanner = new Scanner(System.in);
    private final DatabaseConnection databaseConnection = new DatabaseConnection();
    private final CandidatoDao candidatoDao = new CandidatoDao(databaseConnection);
    private final InscricaoDraftDao inscricaoDao = new InscricaoDraftDao(databaseConnection, candidatoDao);
    private int mesAtual = 0;

    public static void main(String[] args) {
        new Main().executar();
    }

    private void executar() {
        exibirBanner();
        databaseConnection.inicializarBanco();
        carregarDadosDoBanco();
        if (prospectos.isEmpty() && comissao.getInscricoes().isEmpty()) {
            perguntarModoPartidaRapida();
        }
        boolean executando = true;

        while (executando && scanner.hasNextLine()) {
            exibirMenu();
            String opcao = scanner.nextLine().trim();

            try {
                switch (opcao) {
                    case "1" -> cadastrarProspecto();
                    case "2" -> inscreverProspecto();
                    case "3" -> simularAvancoMes();
                    case "4" -> consultarProspecto();
                    case "5" -> listarJogosUniversitarios();
                    case "6" -> {
                        exibirDraftBoardFinal();
                        executando = false;
                    }
                    case "0" -> {
                        System.out.println("\nEncerrando o Simulador de Draft. Até a próxima temporada!");
                        executando = false;
                    }
                    default -> System.out.println("❌ Opção inválida. Escolha um número entre 0 e 6.");
                }
            } catch (CandidatoInvalidoException | PontuacaoInvalidaException | InscricaoDraftInvalidaException e) {
                System.out.println("❌ Erro de validação: " + e.getMessage());
            } catch (DateTimeParseException e) {
                System.out.println("❌ Data inválida. Utilize o formato dd/MM/yyyy (ex: 15/03/2005).");
            } catch (NumberFormatException e) {
                System.out.println("❌ Valor numérico inválido. Informe um número válido (ex: 80 ou 0.10).");
            } catch (IllegalStateException e) {
                System.out.println("❌ Erro no banco de dados: " + e.getMessage());
            }
        }
    }

    private void carregarDadosDoBanco() {
        List<Candidato> candidatosSalvos = candidatoDao.listarTodos();
        for (Candidato candidato : candidatosSalvos) {
            prospectos.put(candidato.getDocumento(), candidato);
        }

        List<InscricaoDraft> inscricoesSalvas = inscricaoDao.listarTodas();
        for (InscricaoDraft inscricaoSalva : inscricoesSalvas) {
            Candidato candidato = inscricaoSalva.getCandidato();
            prospectos.putIfAbsent(candidato.getDocumento(), candidato);
            comissao.registrarInscricao(
                    inscricaoSalva.getAvaliacao(), candidato, inscricaoSalva.getPontuacaoBase());
            InscricaoDraft registrada = comissao.getInscricoes().getLast();
            for (int i = 0; i < inscricaoSalva.getMesesObservacao(); i++) {
                registrada.adicionarMes();
            }
            mesAtual = Math.max(mesAtual, inscricaoSalva.getMesesObservacao());
        }

        if (!prospectos.isEmpty() || !comissao.getInscricoes().isEmpty()) {
            System.out.printf("📦 Dados carregados do banco de dados: %d prospecto(s) e %d inscrição(ões) (mês atual: %d).%n",
                    prospectos.size(), comissao.getInscricoes().size(), mesAtual);
        }
    }

    private void exibirBanner() {
        System.out.println("==========================================================");
        System.out.println("     SIMULADOR DE DRAFT DE BASQUETE - PREPARAÇÃO PRÉ-DRAFT");
        System.out.printf("     Liga: %s (%s)%n", comissao.getNomeLiga(), comissao.getCodigoRegistro());
        System.out.println("==========================================================");
    }

    private void perguntarModoPartidaRapida() {
        if (!scanner.hasNextLine()) {
            return;
        }
        String resposta = lerTexto("Deseja carregar 3 prospectos de exemplo prontos (Partida Rápida)? (S/N): ")
                .trim().toUpperCase(LOCALE_BR);

        if ("S".equals(resposta) || "SIM".equals(resposta)) {
            carregarProspectosExemplo();
        } else {
            System.out.println("Ok! Começando a preparação pré-Draft com a lista vazia.");
        }
    }

    private void carregarProspectosExemplo() {
        Candidato armador = new Candidato(
                "Lucas Andrade (Armador)", "101", "lucas.andrade@draft.com", LocalDate.of(2005, 3, 15));
        Candidato ala = new Candidato(
                "Mateo Silva (Ala)", "102", "mateo.silva@draft.com", LocalDate.of(2004, 8, 10));
        Candidato pivo = new Candidato(
                "Gabriel Rocha (Pivô)", "103", "gabriel.rocha@draft.com", LocalDate.of(2004, 11, 22));

        prospectos.put(armador.getDocumento(), armador);
        prospectos.put(ala.getDocumento(), ala);
        prospectos.put(pivo.getDocumento(), pivo);

        candidatoDao.salvar(armador);
        candidatoDao.salvar(ala);
        candidatoDao.salvar(pivo);

        comissao.registrarInscricao(
                new AvaliacaoTemporadaUniversitaria(
                        "Jogos Universitários - Armador", 0.10, NivelConferencia.HIGH_MAJOR),
                armador, 82.0);
        inscricaoDao.salvar(comissao.getInscricoes().getLast());

        comissao.registrarInscricao(
                new AvaliacaoCombine(
                        "Treino Físico e Peneira (Combine) - Ala", 0.15, 8.0, 2.5),
                ala, 80.0);
        inscricaoDao.salvar(comissao.getInscricoes().getLast());

        comissao.registrarInscricao(
                new AvaliacaoTemporadaUniversitaria(
                        "Liga Internacional - Pivô", 0.12, NivelConferencia.INTERNACIONAL),
                pivo, 85.0);
        inscricaoDao.salvar(comissao.getInscricoes().getLast());

        System.out.println("\n✅ Partida Rápida carregada! 3 prospectos prontos para acompanhamento de olheiros:");
        System.out.println("   - Doc 101: Lucas Andrade (Armador) | Desempenho em Jogos Universitários | Nota Inicial: 82,00");
        System.out.println("   - Doc 102: Mateo Silva (Ala) | Treino Físico e Peneira (Combine) | Nota Inicial: 80,00");
        System.out.println("   - Doc 103: Gabriel Rocha (Pivô) | Desempenho em Jogos Universitários | Nota Inicial: 85,00");
    }

    private void exibirMenu() {
        System.out.printf("%n--- MENU PRINCIPAL (Mês de treinos e jogos atual: %d) ---%n", mesAtual);
        System.out.println("1 - Cadastrar novo prospecto");
        System.out.println("2 - Inscrever prospecto em avaliação (Jogos Universitários ou Treino Físico e Peneira)");
        System.out.println("3 - Avançar 1 mês de treinos e jogos (acompanhamento de olheiros)");
        System.out.println("4 - Consultar ficha e Nota Final no Draft por documento");
        System.out.println("5 - Listar inscrições de Desempenho em Jogos Universitários");
        System.out.println("6 - Encerrar preparação pré-Draft e exibir Draft Board Final");
        System.out.println("0 - Sair");
        System.out.print("Escolha uma opção: ");
    }

    private void cadastrarProspecto() {
        System.out.println("\n--- Cadastro de Prospecto ---");
        String nome = lerTexto("Nome completo do jogador: ");
        String documento = lerTexto("Documento (CPF/Passaporte/ID): ");

        if (!documento.isBlank() && prospectos.containsKey(documento.trim())) {
            throw new CandidatoInvalidoException("Já existe um prospecto cadastrado com o documento: " + documento);
        }

        String email = lerTexto("E-mail de contato: ");
        LocalDate dataNascimento = lerData("Data de nascimento (dd/MM/yyyy): ");

        Candidato candidato = new Candidato(nome, documento, email, dataNascimento);
        candidatoDao.salvar(candidato);
        prospectos.put(candidato.getDocumento(), candidato);
        System.out.printf("✅ Prospecto '%s' (doc: %s) cadastrado com sucesso!%n",
                candidato.getNome(), candidato.getDocumento());
    }

    private void inscreverProspecto() {
        System.out.println("\n--- Inscrição na Preparação pré-Draft ---");
        String documento = lerTexto("Documento do prospecto: ").trim();
        Candidato candidato = prospectos.get(documento);

        if (candidato == null) {
            throw new InscricaoDraftInvalidaException(
                    "Prospecto não encontrado para o documento '" + documento + "'. Cadastre-o primeiro na opção 1.");
        }

        System.out.println("Escolha o tipo de avaliação:");
        System.out.println("1 - Desempenho em Jogos Universitários");
        System.out.println("2 - Treino Físico e Peneira (Combine)");
        String tipo = lerTexto("Escolha (1 ou 2): ").trim();

        String descricao = lerTexto("Descrição da avaliação (ex: Torneio Universitário 2026): ");
        Double taxaRisco = lerDouble("Taxa de Desconto por Risco (lesão / adaptação, de 0.0 a 1.0, ex: 0.10 para 10%): ");

        AvaliacaoDraft avaliacao;
        if ("1".equals(tipo)) {
            NivelConferencia nivel = escolherNivelConferencia();
            avaliacao = new AvaliacaoTemporadaUniversitaria(descricao, taxaRisco, nivel);
        } else if ("2".equals(tipo)) {
            Double notaFisica = lerDouble("Nota física nos testes da peneira (maior que 0, ex: 8.0): ");
            Double bonusMensal = lerDouble("Bônus mensal de evolução nos treinos (ex: 2.5): ");
            avaliacao = new AvaliacaoCombine(descricao, taxaRisco, notaFisica, bonusMensal);
        } else {
            throw new InscricaoDraftInvalidaException("Tipo de avaliação inválido. Escolha 1 ou 2.");
        }

        Double notaInicial = lerDouble("Nota Inicial do Prospecto (ex: 80): ");
        comissao.registrarInscricao(avaliacao, candidato, notaInicial);
        inscricaoDao.salvar(comissao.getInscricoes().getLast());

        System.out.printf("✅ Inscrição registrada para '%s' em '%s'.%n",
                candidato.getNome(), avaliacao.getDescricao());
    }

    private NivelConferencia escolherNivelConferencia() {
        System.out.println("Nível da Liga / Conferência:");
        System.out.println("1 - " + formatarNivelConferencia(NivelConferencia.HIGH_MAJOR));
        System.out.println("2 - " + formatarNivelConferencia(NivelConferencia.MID_MAJOR));
        System.out.println("3 - " + formatarNivelConferencia(NivelConferencia.INTERNACIONAL));
        String escolha = lerTexto("Escolha (1, 2 ou 3): ").trim();
        return switch (escolha) {
            case "1" -> NivelConferencia.HIGH_MAJOR;
            case "2" -> NivelConferencia.MID_MAJOR;
            case "3" -> NivelConferencia.INTERNACIONAL;
            default -> throw new PontuacaoInvalidaException("Nível de liga/conferência inválido. Escolha 1, 2 ou 3.");
        };
    }

    private void simularAvancoMes() {
        List<InscricaoDraft> inscricoes = comissao.getInscricoes();
        List<Double> notasAnteriores = new ArrayList<>(inscricoes.size());
        for (InscricaoDraft inscricao : inscricoes) {
            notasAnteriores.add(inscricao.calcularPontuacaoLiquida());
        }

        mesAtual++;
        comissao.avancarMesGeral();
        inscricaoDao.avancarMesGeral();

        System.out.printf("%n📅 1 mês de treinos e jogos concluído! (Mês atual: %d)%n", mesAtual);
        if (inscricoes.isEmpty()) {
            System.out.println("Nenhuma inscrição registrada até o momento.");
            return;
        }

        System.out.println("Veja abaixo quem subiu na Nota Final do Draft:");
        for (int i = 0; i < inscricoes.size(); i++) {
            InscricaoDraft inscricao = inscricoes.get(i);
            double anterior = notasAnteriores.get(i);
            double atual = inscricao.calcularPontuacaoLiquida();
            double diferenca = atual - anterior;
            String sinal = diferenca >= 0 ? "+" : "";

            System.out.printf(
                    " - %s | %s | Meses: %d | Potencial Acumulado (sem descontos): %s | Nota Final no Draft: %s -> %s (%s%s)%n",
                    inscricao.getCandidato().getNome(),
                    inscricao.getAvaliacao().getDescricao(),
                    inscricao.getMesesObservacao(),
                    formatarNumero(inscricao.calcularPontuacaoBruta()),
                    formatarNumero(anterior),
                    formatarNumero(atual),
                    sinal,
                    formatarNumero(diferenca));
        }
    }

    private void consultarProspecto() {
        System.out.println("\n--- Ficha do Prospecto ---");
        String documento = lerTexto("Informe o documento do prospecto: ").trim();
        List<InscricaoDraft> inscricoes = comissao.buscarPorDocumento(documento);
        Candidato candidato = prospectos.get(documento);

        if (candidato == null && inscricoes.isEmpty()) {
            System.out.println("Nenhum prospecto encontrado com o documento: " + documento);
            return;
        }

        if (candidato == null) {
            candidato = inscricoes.getFirst().getCandidato();
        }

        System.out.printf("Prospecto: %s | Doc: %s | E-mail: %s | Nascimento: %s%n",
                candidato.getNome(),
                candidato.getDocumento(),
                candidato.getEmail(),
                candidato.getDataNascimento().format(FORMATO_DATA));

        if (inscricoes.isEmpty()) {
            System.out.println("Este prospecto ainda não possui inscrições na preparação pré-Draft.");
            return;
        }

        for (InscricaoDraft inscricao : inscricoes) {
            String tipo = inscricao.getAvaliacao() instanceof AvaliacaoTemporadaUniversitaria
                    ? "Desempenho em Jogos Universitários"
                    : "Treino Físico e Peneira (Combine)";
            System.out.printf(
                    " * [%s] %s | Nota Inicial do Prospecto: %s | Meses: %d | Potencial Acumulado (sem descontos): %s | Desconto por Risco (lesão / adaptação): -%s | Nota Final no Draft (vale para o ranking): %s%n",
                    tipo,
                    inscricao.getAvaliacao().getDescricao(),
                    formatarNumero(inscricao.getPontuacaoBase()),
                    inscricao.getMesesObservacao(),
                    formatarNumero(inscricao.calcularPontuacaoBruta()),
                    formatarNumero(inscricao.calcularDescontoRisco()),
                    formatarNumero(inscricao.calcularPontuacaoLiquida()));
        }

        Double notaFinalTotal = comissao.calcularPontuacaoLiquidaCandidato(documento);
        System.out.printf("Nota Final no Draft acumulada (vale para o ranking): %s%n",
                formatarNumero(notaFinalTotal));
    }

    private void listarJogosUniversitarios() {
        System.out.println("\n--- Inscrições de Desempenho em Jogos Universitários ---");
        List<InscricaoDraft> lista = comissao.buscarAvaliacoesTemporadaUniversitaria();

        if (lista.isEmpty()) {
            System.out.println("Nenhuma inscrição de Desempenho em Jogos Universitários registrada.");
            return;
        }

        for (InscricaoDraft inscricao : lista) {
            AvaliacaoTemporadaUniversitaria avaliacao =
                    (AvaliacaoTemporadaUniversitaria) inscricao.getAvaliacao();
            System.out.printf(" - %s (doc: %s) | %s [%s] | Meses: %d | Nota Final no Draft: %s%n",
                    inscricao.getCandidato().getNome(),
                    inscricao.getCandidato().getDocumento(),
                    avaliacao.getDescricao(),
                    formatarNivelConferencia(avaliacao.getNivelConferencia()),
                    inscricao.getMesesObservacao(),
                    formatarNumero(inscricao.calcularPontuacaoLiquida()));
        }
    }

    private void exibirDraftBoardFinal() {
        System.out.println("\n==========================================================");
        System.out.println("          DRAFT BOARD FINAL - RANKING DOS PROSPECTOS      ");
        System.out.println("==========================================================");

        Map<String, Candidato> candidatosInscritos = new LinkedHashMap<>();
        for (InscricaoDraft inscricao : comissao.getInscricoes()) {
            Candidato c = inscricao.getCandidato();
            candidatosInscritos.putIfAbsent(c.getDocumento(), c);
        }

        if (candidatosInscritos.isEmpty()) {
            System.out.println("Nenhum prospecto inscrito em avaliações nesta preparação pré-Draft.");
            System.out.println("Potencial Acumulado total da liga (sem descontos): 0,00");
            return;
        }

        List<Map.Entry<Candidato, Double>> ranking = new ArrayList<>();
        for (Candidato candidato : candidatosInscritos.values()) {
            Double notaFinal = comissao.calcularPontuacaoLiquidaCandidato(candidato.getDocumento());
            ranking.add(Map.entry(candidato, notaFinal));
        }

        ranking.sort(Comparator.comparingDouble((Map.Entry<Candidato, Double> e) -> e.getValue()).reversed());

        int pick = 1;
        for (Map.Entry<Candidato, Double> entry : ranking) {
            Candidato c = entry.getKey();
            System.out.printf("#%d Escolha | %-26s (doc: %s) -> Nota Final no Draft: %s%n",
                    pick++, c.getNome(), c.getDocumento(), formatarNumero(entry.getValue()));
        }

        System.out.println("----------------------------------------------------------");
        System.out.printf("Potencial Acumulado total da liga (sem descontos): %s%n",
                formatarNumero(comissao.calcularPontuacaoTotalComissao()));
        System.out.println("Preparação pré-Draft encerrada. Bom Draft!");
    }

    private String formatarNivelConferencia(NivelConferencia nivel) {
        return switch (nivel) {
            case HIGH_MAJOR -> "Elite Universitária (High Major - peso 1.25x)";
            case MID_MAJOR -> "Divisão Intermediária (Mid Major - peso 1.10x)";
            case INTERNACIONAL -> "Liga Internacional (peso 1.15x)";
        };
    }

    private String lerTexto(String prompt) {
        System.out.print(prompt);
        return scanner.hasNextLine() ? scanner.nextLine() : "";
    }

    private Double lerDouble(String prompt) {
        String valor = lerTexto(prompt).trim().replace(",", ".");
        return Double.parseDouble(valor);
    }

    private LocalDate lerData(String prompt) {
        String texto = lerTexto(prompt).trim();
        return LocalDate.parse(texto, FORMATO_DATA);
    }

    private String formatarNumero(Double valor) {
        return String.format(LOCALE_BR, "%.2f", valor);
    }
}
