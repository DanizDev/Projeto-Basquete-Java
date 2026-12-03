# Simulador de Draft de Basquete

Gerencie jovens talentos durante os meses de **preparação pré-Draft**! Neste simulador interativo em Java 26, você assume o papel da diretoria e dos olheiros da liga: cadastra novos jogadores (prospectos), escolhe o formato de acompanhamento em jogos universitários ou treinos físicos, avança os meses de treinos e jogos e acompanha quem sobe no ranking até revelar a ordem oficial de escolhas no **Draft Board Final**.

---

## Guia Rápido dos Termos do Jogo

| Termo no Jogo | O que significa |
| :--- | :--- |
| **Nota Inicial** | O nível com que o jogador chega antes do acompanhamento dos olheiros. |
| **Potencial Acumulado** | A evolução total gerada pelos meses de jogos universitários ou treinos físicos (valor antes de descontos). |
| **Desconto por Risco** | Redução aplicada sobre o potencial por risco físico, lesão ou adaptação ao nível profissional. |
| **Nota Final no Draft** | A pontuação definitiva que vale para o ranking e define a ordem de escolha no *Draft Board*. |
| **Avançar Mês** | Simula a passagem de mais um mês de treinos e jogos rumo ao dia do Draft, atualizando a nota de todos os inscritos. |

### Tipos de Avaliação
- **Desempenho em Jogos Universitários:** avalia a evolução do jogador em partidas oficiais considerando o peso da liga:
  - `Elite Universitária (High Major - peso 1.25x)`
  - `Divisão Intermediária (Mid Major - peso 1.10x)`
  - `Liga Internacional (peso 1.15x)`
- **Treino Físico e Peneira (Combine):** avalia o condicionamento e o ganho mensal nos treinos físicos da peneira oficial do Draft.

---

## Pré-requisitos e Como Executar

- **Java JDK 26** (`openjdk-26` configurado no projeto / `JAVA_HOME`)
- **Apache Maven 3.9+** (ou Maven integrado do IntelliJ IDEA)

### Pelo IntelliJ IDEA
1. Abra a pasta `projeto-basquete-java` no IntelliJ IDEA.
2. Confirme em **File > Project Structure > Project** que o SDK está definido como **openjdk-26** (Language Level 26).
3. **Para jogar o simulador:** abra `src/main/java/school/sptech/Main.java` e clique no ícone verde de **Run** ao lado do método `main`.
4. **Para rodar os testes unitários:** clique com o botão direito em `src/test/java` e selecione **Run 'All Tests'** (ou use **Maven > Lifecycle > test**; sem *goal* explícito, o projeto executa `clean test` por padrão).

### Pelo Terminal (PowerShell / CMD)
```powershell
# Executar todos os testes JUnit 5
mvn test

# Compilar e iniciar o simulador interativo
mvn compile exec:java
```

Ou executando a classe compilada diretamente com o `java` do JDK 26:

```powershell
mvn compile
java -cp target/classes school.sptech.Main
```

---

## Como Jogar (Passo a Passo)

### Modo Partida Rápida vs Começar do Zero
Logo ao iniciar o jogo, você pode escolher:
- **`S` (Partida Rápida):** carrega automaticamente **3 prospectos prontos** para testar o simulador imediatamente:
  - Doc `101` — **Lucas Andrade (Armador)** | *Desempenho em Jogos Universitários* (`Elite Universitária 1.25x`) | Nota Inicial: `82,00`
  - Doc `102` — **Mateo Silva (Ala)** | *Treino Físico e Peneira (Combine)* | Nota Inicial: `80,00`
  - Doc `103` — **Gabriel Rocha (Pivô)** | *Desempenho em Jogos Universitários* (`Liga Internacional 1.15x`) | Nota Inicial: `85,00`
- **`N` (Lista Vazia):** começa a preparação pré-Draft do zero para você cadastrar seu próprio elenco.

### Menu Principal

| Opção | Ação | Como usar |
| :---: | :--- | :--- |
| **1** | Cadastrar novo prospecto | Informe nome, documento único, e-mail (com `@`) e data de nascimento (`dd/MM/yyyy`). |
| **2** | Inscrever prospecto em avaliação | Informe o documento do jogador, escolha entre **Jogos Universitários (`1`)** ou **Treino Físico e Peneira (`2`)**, taxa de risco (`0.0` a `1.0`) e a **Nota Inicial do Prospecto**. |
| **3** | Avançar 1 mês de treinos e jogos | Simula 1 mês de acompanhamento de olheiros para todos os inscritos e mostra quanto cada jogador subiu na **Nota Final no Draft**. |
| **4** | Consultar ficha e Nota Final no Draft | Digite o documento do jogador para ver todas as avaliações dele, Potencial Acumulado, Desconto por Risco e Nota Final total. |
| **5** | Listar inscrições de Jogos Universitários | Exibe apenas os prospectos avaliados por **Desempenho em Jogos Universitários** e suas respectivas ligas. |
| **6** | Encerrar preparação pré-Draft e exibir Draft Board Final | Ordena todos os prospectos da maior para a menor **Nota Final no Draft** (`#1 Escolha`, `#2 Escolha`, ...) e encerra a simulação. |
| **0** | Sair | Sai do simulador imediatamente. |

### Ciclo Recomendado + Exemplo de Entradas Válidas
1. **Cadastrar (`1`):**
   - Nome: `Lucas Andrade` | Documento: `123` | E-mail: `lucas@draft.com` | Nascimento: `15/03/2005`
   - Nome: `Mateo Silva` | Documento: `456` | E-mail: `mateo@draft.com` | Nascimento: `10/08/2004`
2. **Inscrever (`2`):**
   - Lucas (`123`): Tipo `1` (Jogos Universitários) | Descrição: `NCAA Division I` | Risco: `0.10` | Liga: `1` (Elite Universitária 1.25x) | Nota Inicial: `80`
   - Mateo (`456`): Tipo `2` (Treino Físico e Peneira) | Descrição: `Peneira Nacional` | Risco: `0.20` | Nota física: `8` | Bônus mensal: `2.5` | Nota Inicial: `80`
3. **Avançar Meses (`3`) 3 vezes:**
   - **Lucas Andrade (3 meses):** Potencial Acumulado = `80 * 1.25 * 3 = 300,00` | Desconto por Risco (10%) = `30,00` | **Nota Final no Draft = `270,00`**
   - **Mateo Silva (3 meses):** Índice Físico = `80 / 8 = 10,0` | Potencial Acumulado = `(10 * 2.5 * 3) + 80 = 155,00` | Desconto por Risco (20%) = `31,00` | **Nota Final no Draft = `124,00`**
4. **Consultar Ficha (`4`):** informe `123` para conferir o resumo de Lucas (`270,00`).
5. **Encerrar Pré-Draft (`6`):** exibe `#1 Escolha: Lucas Andrade (270,00)`, `#2 Escolha: Mateo Silva (124,00)` e Potencial Acumulado total da liga (`455,00`).

---

## Como Funcionam os Cálculos

- **Desconto por Risco:** `Potencial Acumulado * taxaDescontoRisco` (taxa entre `0.0` e `1.0`)
- **Nota Final no Draft:** `Potencial Acumulado - Desconto por Risco`
- **Desempenho em Jogos Universitários:** `Nota Inicial * pesoLiga * meses` (no mês `0`, o Potencial Acumulado inicia em `0,00` e cresce a cada mês avançado)
- **Treino Físico e Peneira (Combine):** `(Nota Inicial / notaFisica * bonusMensalTreino * meses) + Nota Inicial` (parte da `Nota Inicial` no mês `0` e soma os bônus de treino a cada mês)

---

## Exceções (Exceptions)

Todas estendem `RuntimeException` e são tratadas no menu exibindo mensagens claras ao jogador sem encerrar o programa:

| Exceção | Quando é lançada |
| :--- | :--- |
| `CandidatoInvalidoException` | Nome ou documento nulo/vazio, documento duplicado no cadastro, e-mail sem `@` ou data de nascimento nula/futura. |
| `PontuacaoInvalidaException` | Descrição vazia, taxa de risco fora de `[0.0, 1.0]`, nível de conferência nulo, nota física `<= 0`, bônus `< 0`, nota inicial `<= 0` ou meses `< 0`. |
| `InscricaoDraftInvalidaException` | Candidato ou avaliação nulos, documento não cadastrado ao inscrever ou nota inicial `<= 0`. |

---

## Estrutura do Projeto

```text
projeto-basquete-java/
├── docs/
│   └── diagrama.png
├── diagrama.puml
├── pom.xml
├── README.md
└── src/
    ├── main/java/school/sptech/
    │   ├── exception/
    │   │   ├── CandidatoInvalidoException.java
    │   │   ├── InscricaoDraftInvalidaException.java
    │   │   └── PontuacaoInvalidaException.java
    │   ├── AvaliacaoCombine.java
    │   ├── AvaliacaoDraft.java
    │   ├── AvaliacaoTemporadaUniversitaria.java
    │   ├── Candidato.java
    │   ├── ComissaoDraft.java
    │   ├── InscricaoDraft.java
    │   ├── Main.java
    │   └── NivelConferencia.java
    └── test/java/school/sptech/
        ├── AvaliacaoCombineTest.java
        ├── AvaliacaoDraftTest.java
        ├── AvaliacaoTemporadaUniversitariaTest.java
        ├── CandidatoTest.java
        ├── ComissaoDraftTest.java
        ├── ExceptionsTest.java
        ├── InscricaoDraftTest.java
        └── NivelConferenciaTest.java
```

---

## Diagrama de Classes UML

![Diagrama de Classes UML](docs/diagrama.png)

