# TP2 – Relatório de Rastreabilidade (UML ↔ Código)

**Aluno:** Eduardo Losso · **Disciplina:** Projeto de Bloco (PB) · **Entrega:** TP2

Sistema de Gestão de Biblioteca Universitária · Java 21 · programa standalone (console).

Este relatório mostra onde cada requisito do TP1/TP2 está no modelo UML e no código, como foi demonstrado e quais decisões foram tomadas durante o TP2.

---

## 1. Estrutura da entrega

```
projeto-de-blocos/
├── docs/                      (TP1 – não alterado)
├── src/Main.java              (TP1 – não alterado)
└── tp2/
    ├── docs/
    │   ├── Eduardo_Losso_PB_TP2.pdf     (diagramas + este relatório)
    │   ├── relatorio-rastreabilidade.md
    │   └── diagramas/                   (.puml e .png de cada diagrama)
    │       ├── diagrama-classes
    │       ├── uc01-sequencia   uc01-comunicacao
    │       ├── uc02-sequencia   uc02-comunicacao
    │       └── uc03-sequencia   uc03-comunicacao
    ├── src/                   (17 arquivos .java, um por classe/enum)
    └── tests/VerificacaoTP2.java   (verificações com asserções simples, sem framework)
```

---

## 2. Classes do diagrama × código

A comparação foi feita por um script que leu o `diagrama-classes.puml` e os arquivos `.java` e comparou nomes, visibilidade, número de parâmetros e atributos.
Resultado: **17 de 17 classes iguais ao diagrama (0 divergências de nome, visibilidade, atributos e assinaturas), nenhum arquivo Java fora do diagrama.**

| Classe (diagrama) | Arquivo | Situação | Divergência |
|---|---|---|---|
| Pessoa (abstrata) | `src/Pessoa.java` | Implementada | — |
| Membro (abstrata) | `src/Membro.java` | Implementada | Deixou de ser concreta (seção 6.6) |
| Aluno | `src/Aluno.java` | Implementada | Nova no TP2 (seção 6.6) |
| Professor | `src/Professor.java` | Implementada | Nova no TP2; prazo de 21 dias (seção 6.6) |
| Funcionario | `src/Funcionario.java` | Implementada | Nova no TP2 (seção 6.6) |
| Bibliotecario | `src/Bibliotecario.java` | Implementada | — |
| Livro | `src/Livro.java` | Implementada | — |
| Exemplar | `src/Exemplar.java` | Implementada | — |
| Emprestimo | `src/Emprestimo.java` | Implementada | — |
| Multa | `src/Multa.java` | Implementada | — |
| Reserva | `src/Reserva.java` | Implementada | — |
| Biblioteca | `src/Biblioteca.java` | Implementada | — |
| RegraDeNegocioException | `src/RegraDeNegocioException.java` | Implementada | Aviso de compilação (seção 6.5) |
| Main | `src/Main.java` | Implementada | 9 métodos auxiliares (seção 6.1) |
| SituacaoExemplar, EstadoConservacao, SituacaoPagamento | um arquivo cada | Implementados | `TipoMembro` foi removido (seção 6.6) |

**Conceitos de POO no código**

- **Encapsulamento:** todos os atributos são `private`. O acesso é feito por métodos públicos. `getMultas()` e `getExemplares()` devolvem uma cópia da lista, para que ninguém altere a coleção por fora.
- **Herança:** `Membro` e `Bibliotecario` herdam de `Pessoa`; `Aluno`, `Professor` e `Funcionario` herdam de `Membro`; `RegraDeNegocioException` herda de `Exception`.
- **Polimorfismo (prazo):** `Membro.prazoDias()` devolve 14 e é sobrescrito em `Professor`, que devolve 21. O `Emprestimo` chama `membro.prazoDias()` sem saber qual é o tipo do membro, então o mesmo `new Emprestimo(...)` gera datas previstas diferentes.
- **Polimorfismo (permissão):** `Pessoa.podeRealizarOperacaoAdministrativa()` é abstrato. `Bibliotecario` retorna `true` e `Membro` retorna `false`. A `Biblioteca.verificarPermissao(operador)` chama esse método sem saber qual é a subclasse do objeto (regra 11).
- **Coleções:** a `Biblioteca` guarda listas de livros, membros, empréstimos e reservas. O `Livro` guarda os seus exemplares. O `Membro` guarda os seus empréstimos e as suas multas.
- **Composição:** é o `Livro` que cria os seus exemplares, em `adicionarExemplar`. Quando o livro é removido, os exemplares saem junto.
- **Exceções:** as recusas de regra de negócio e as entradas inválidas nos métodos da `Biblioteca` (nulos, textos vazios, datas inconsistentes) lançam `RegraDeNegocioException`, verificada pelo compilador (*checked*). Os construtores (`Pessoa`, `Livro`, `Exemplar`, `Multa`, `Biblioteca`) lançam `IllegalArgumentException` para dados inválidos. A `Main` trata os dois tipos com `try/catch`.

---

## 3. Requisitos e regras × código × UML × demonstração

| Requisito / regra | Onde está no código | Caso de uso e diagramas | Demonstração (Main) |
|---|---|---|---|
| RF01 – CRUD de livros, exemplares e membros | `Biblioteca.cadastrar*/consultar*/atualizar*/remover*` | Diagrama de classes | Seção "Cadastros" |
| RF02 – regularizar exemplar danificado | `Biblioteca.alterarEstadoConservacao` → `Exemplar.alterarEstadoConservacao` | Nota nos diagramas do UC03 | EX-004 volta a DISPONIVEL |
| RF03 – consulta por título, autor ou ISBN | `Biblioteca.consultarAcervo`, `Livro.correspondeAoTermo` | UC01: sequência e comunicação | "Algoritmos" e "Fisica Quantica" |
| RF04 – mostrar a situação de cada exemplar | `Main.consultar` com `Exemplar.getSituacao/getEstadoConservacao` | UC01 | Consulta mostra INDISPONIVEL/DANIFICADO |
| RF05 / regra 12 – cadastro válido | `Membro.isCadastroValido` em `registrarEmprestimo` e `registrarReserva` | UC02 (`break` cadastro inválido) | Diego (M003) recusado |
| RF05 / RN02 / regra 3 – máximo de 3 empréstimos | `Membro.temLimiteDisponivel`, `contarEmprestimosAbertos`, `LIMITE_EMPRESTIMOS` | UC02 (3.4, 3.4.1, 3.4.1.1) | 4º empréstimo de Beatriz recusado |
| RF06 – vencido ocupa uma vaga, mas não bloqueia as demais | `contarEmprestimosAbertos` conta `isAtivo()` | Nota do UC02 | Beatriz, com 1 vencido, pega mais 2 |
| RF07 / RN01 / regra 1 – prazo padrão de 14 dias (21 para professor, seção 6.6) | `Membro.prazoDias`, `Professor.prazoDias`, `Emprestimo` (construtor) | UC02 (3.7, 3.7.1 e nota) | "Devolver ate …" mostra o tipo e o prazo |
| RF07 / RN03 / regras 4, 5 e 10 – só exemplar disponível e em bom estado | `Exemplar.podeSerEmprestado` | UC02 (`break` exemplar) | EX-001 emprestado e EX-004 danificado recusados |
| RF08 / regra 8 – encerrar e gravar a data efetiva | `Emprestimo.encerrar` | UC03 (3.8) | Devoluções registradas |
| RF09 / RN04 / regras 2 e 9 – multa por dia de atraso, vinculada | `Emprestimo.calcularDiasAtraso`, `Multa` (construtor), `Membro.adicionarMulta` | UC03 (`opt` / 3.5–3.7) | Multa de Beatriz: 9 dias, EM_ABERTO |
| RF09 / RN04 – pagamento da multa (extensão, seção 6.7) | `Biblioteca.registrarPagamentoMulta`, `Membro.buscarMultaEmAberto`, `Multa.registrarPagamento` | Diagrama de classes | Seção "Pagamento de multa" |
| Robustez a entradas inválidas (seção 6.8) | `Biblioteca.exigirTexto`, validações de nulo e data, construtores com `IllegalArgumentException` | Diagrama de classes | Seção "Entradas invalidas" |
| RF10 / RN05 – dano deixa INDISPONIVEL, sem multa | `Exemplar.registrarDevolucao` | UC03 (`alt` do estado) | EX-004 devolvido DANIFICADO |
| RF11 / RN06 / regras 6 e 7 – reserva do livro com exemplar emprestado, sem duplicar a reserva do mesmo membro | `Biblioteca.registrarReserva`, `membroJaReservou`, `Livro.possuiExemplarEmprestado`, `Reserva` | Diagrama de classes (sem caso de uso no TP1) | Reserva aceita no livro 003 e recusada no livro 001 |
| Regra 11 – papel do bibliotecário | `Biblioteca.verificarPermissao` (polimorfismo) | UC02 e UC03 (3.1 / 3.1.1) | Carlos como operador recusado |
| Preservação do histórico | `exemplarPossuiHistorico`, `livroPossuiHistorico`, `Membro.possuiHistorico`, `membroPossuiReserva` | Nota N3 do diagrama de classes | Remoções recusadas e permitidas |

**Recusas cobertas pelas pré-condições** (decisão de projeto: não aparecem nos diagramas do UC02, mas estão implementadas):

- `registrarEmprestimo`: "Membro com matricula … nao encontrado" e "Exemplar … nao encontrado".
- No UC03, "exemplar inexistente" e "sem empréstimo ativo" aparecem nos diagramas como `break`.

---

## 4. Casos de uso × diagramas de interação × métodos

| Caso de uso | Diagramas | Métodos chamados (na ordem) |
|---|---|---|
| UC01 Consultar acervo | `uc01-sequencia`, `uc01-comunicacao` | `consultarAcervo` → `correspondeAoTermo` → (Main) `getTitulo`, `getAutor`, `getIsbn`, `getExemplares`, `getCodigoPatrimonio`, `getSituacao`, `getEstadoConservacao` |
| UC02 Registrar empréstimo | `uc02-sequencia`, `uc02-comunicacao` | `registrarEmprestimo` → `verificarPermissao` → `podeRealizarOperacaoAdministrativa` → `buscarMembro` → `isCadastroValido` → `temLimiteDisponivel` → `contarEmprestimosAbertos` → `isAtivo` → `buscarExemplar` → `podeSerEmprestado` → `new Emprestimo` → `prazoDias` → `emprestimos.add` → `adicionarEmprestimo` → `marcarComoEmprestado` → (Main) `getDataPrevistaDevolucao` |
| UC03 Registrar devolução | `uc03-sequencia`, `uc03-comunicacao` | `registrarDevolucao` → `verificarPermissao` → `podeRealizarOperacaoAdministrativa` → `buscarExemplar` → `buscarEmprestimoAtivo` → `calcularDiasAtraso` → [atraso] `new Multa` (chama `getMembro`) → `getMembro` → `adicionarMulta` → `encerrar` → `registrarDevolucao(estado)` |

Conferi a ordem das chamadas em `Biblioteca.registrarEmprestimo` e `Biblioteca.registrarDevolucao` comparando com a numeração dos diagramas de comunicação, e ela é a mesma.

---

## 5. Testes e validação

| Tipo | O que foi feito | Resultado |
|---|---|---|
| **Testes com framework** | Não existem: o projeto não usa JUnit nem outros frameworks de teste. | — |
| **Verificações com asserções** (`tests/VerificacaoTP2.java`) | Um programa Java comum, com `main`, que usa as classes da aplicação. Ele confere o estado dos objetos depois de cada operação: empréstimo, limite, cadastro inválido, permissões, devolução no prazo, atrasada e com dano, reservas, CRUD, remoções e **ausência de alterações parciais depois das recusas**. Cada verificação imprime `[OK]` ou `[FALHOU]` e, no fim, o total. | **106 de 106 aprovadas.** Na 1ª execução, 1 verificação falhou por erro na própria verificação (o valor esperado estava errado), que foi corrigida. O sistema não foi alterado. |
| **Cenários de demonstração da Main** | `java Main 1.00`, sem argumento, com argumento inválido e com valor negativo | Todos os cenários deram a saída esperada (18 recusas e 9 registros com sucesso). |
| **Verificações manuais** | Comparação diagrama × código por script (17/17, 0 divergências); busca por comentários no código; conferência de que os arquivos do TP1 não mudaram | 17/17 classes iguais; nenhum comentário; TP1 intacto |
| **Compilação** | `javac --release 21 -Xlint:all` (javac 21.0.13.1) | Compilou. 1 aviso (seção 6.5) |
| **Renderização PlantUML** | `plantuml -tpng` nos 7 arquivos | Todos renderizaram sem erro; conferidos visualmente (seção 6.4) |

A tarifa `1.00` usada nas execuções é **só um argumento de teste**, informado na linha de comando. Com ele, o valor da multa fica igual ao número de dias de atraso. Esse valor não está no código.

---

## 6. Decisões e divergências

### 6.1 Nove métodos auxiliares privados na `Main` (decisão aprovada)

`cadastrarDadosIniciais`, `consultar`, `emprestar`, `devolver`, `reservar`, `pagarMulta`, `exibirMultas`, `demonstrarCadastros` e `demonstrarEntradasInvalidas`.

Eles só organizam a classe de entrada, para manter métodos pequenos, e não alteram nenhuma classe de domínio. Foram incluídos no `diagrama-classes.puml`.

### 6.2 Tarifa diária da multa parametrizada (pendência de definição)

Nenhum material do projeto define o valor diário. A `Biblioteca` recebe `valorDiarioMulta` no construtor, e a `Main` lê esse valor do argumento de execução.

- Sem argumento, a `Main` imprime a instrução de uso e encerra.
- Com um valor inválido ou negativo, recusa.

A multa calcula `valorTotal = diasAtraso × valorDiario`. **O valor definitivo ainda precisa ser informado.**

### 6.3 Verificação `livroPossuiReserva` não é alcançada nas condições atuais

`removerLivro` verifica primeiro `livroPossuiHistorico` e depois `livroPossuiReserva`. A segunda nunca chega a recusar, pelo seguinte motivo:

1. Uma reserva só é aceita se o livro tem um exemplar **emprestado** (RF11).
2. Esse exemplar passou a ter um empréstimo, que nunca é apagado da lista de histórico.
3. Um exemplar com histórico não pode ser removido, então ele continua no livro.
4. Logo, todo livro com reserva tem histórico, e `livroPossuiHistorico` recusa antes.

Não é uma falha: a regra aprovada ("não remover livro com reservas") continua garantida. A verificação foi mantida porque faz parte do modelo aprovado e deixa a regra explícita.

Já `membroPossuiReserva` **é** alcançada: um membro pode reservar sem ter empréstimos. A demonstração mostra isso com Elisa (M004).

### 6.4 Renderização dos diagramas PlantUML

Os 7 arquivos `.puml` foram renderizados em PNG com o PlantUML instalado por `brew`, sem erros de sintaxe, e os PNG estão em `docs/diagramas/`. Eu conferi o resultado visual do diagrama de classes e dos diagramas do UC02. Os diagramas do UC01 e UC03 renderizaram sem erro, mas não tiveram nova conferência visual nesta rodada.

Para gerar de novo: `cd tp2/docs/diagramas && plantuml -tpng -charset UTF-8 *.puml`.

### 6.5 Aviso `serialVersionUID`

Com `-Xlint:all`, o `javac` avisa que `RegraDeNegocioException`, que é serializável por herdar de `Exception`, não declara `serialVersionUID`. É apenas um aviso: não impede a compilação nem afeta o funcionamento, porque o programa não serializa objetos. O campo não foi acrescentado porque não está no modelo aprovado.

### 6.6 Polimorfismo por tipo de membro: extensão explícita ao TP1

**Mudança.** O enum `TipoMembro` foi removido. `Membro` virou abstrata e ganhou as subclasses `Aluno`, `Professor` e `Funcionario`. O método `prazoDias()` devolve 14 em `Membro`, e `Professor` o sobrescreve para 21. O `Emprestimo` passou a calcular a data prevista com `membro.prazoDias()`.

**Por quê.** O professor pediu que herança e polimorfismo apareçam no modelo. O polimorfismo anterior (`podeRealizarOperacaoAdministrativa`) só devolvia `true` ou `false`.

**Divergência em relação ao TP1.** A RN01 do TP1 diz "14 dias" e o TP1 diz que os três tipos de membro têm as mesmas ações. O enunciado do TP2 fala em "prazo **padrão** de 14 dias". Por isso o prazo de 14 dias vale para aluno e funcionário, e **professor passa a ter 21 dias**. O limite de 3 empréstimos, a multa e as permissões não mudam. Foi uma decisão do autor do TP2, registrada aqui.

**Consequências no código.**
- `Biblioteca.atualizarMembro` não recebe mais o tipo, porque o tipo agora é a classe do objeto.
- A multa de Beatriz (professora) na demonstração passou de 9 para 2 dias de atraso, porque o prazo dela é de 21 dias.
- Os diagramas de sequência e comunicação do UC02 ganharam a mensagem `prazoDias()` (3.7.1).

### 6.7 Pagamento de multa (extensão)

O enunciado diz que o bibliotecário "registra e controla multas". Foi acrescentado `Biblioteca.registrarPagamentoMulta(operador, matricula, codigoPatrimonio)`, que muda a multa em aberto do exemplar para `PAGO`. Ela é recusada se o operador não for bibliotecário, se o membro não existir, se não houver multa em aberto para aquele exemplar ou se a multa já foi paga. Se o membro tiver várias multas em aberto do mesmo exemplar, a mais antiga é paga primeiro. O pagamento não bloqueia nem libera empréstimos, porque essa regra não está definida.

### 6.8 Validação de entradas inválidas

- Métodos da `Biblioteca`: recusam com `RegraDeNegocioException` livro ou membro nulo, textos vazios, data nula, estado nulo e devolução com data anterior à retirada. `consultarAcervo` com termo nulo ou em branco devolve lista vazia, e não todos os livros.
- Construtores: `Pessoa`, `Livro`, `Exemplar`, `Multa` e `Biblioteca` lançam `IllegalArgumentException` para dados que violam a própria definição da classe.

### 6.9 Reserva duplicada

Um membro não pode reservar o mesmo livro duas vezes (`membroJaReservou`). Isso não estava no TP1.

### 6.10 Outras decisões de escopo

- **Administrador e bibliotecário** são o mesmo papel.
- **Reserva** registra o livro, o membro e a data, sem fila e sem prazo de retirada, porque essas regras não estão definidas.
- **Datas:**
  - no uso normal, vêm de `LocalDate.now()`;
  - nos cenários marcados com `[SIMULACAO]`, são datas fixas passadas aos mesmos métodos.
- **O estado de conservação na devolução** é um quarto dado informado, além dos três do RNF03.
- **RNF02 a RNF04** (tempo de resposta e tela do bibliotecário) ficam fora do escopo de um programa de console sem interface gráfica.

---

## 7. Pendências conhecidas

1. Definir a tarifa diária da multa.
2. Confirmar a regra de 21 dias para professor com o professor da disciplina, já que ela estende o TP1.

---

## 8. Como compilar e executar

Requisito: JDK 21.

```
cd projeto-de-blocos/tp2/src
javac -d ../out *.java
java -cp ../out Main <valorDiarioMulta>
```

Exemplo de teste: `java -cp ../out Main 1.00`. O valor é apenas de teste.

---

## 9. Como executar as verificações com asserções

A **demonstração da Main** e as **verificações com asserções** são coisas diferentes:

- **Demonstração (`src/Main.java`):** executa os cenários e mostra mensagens no console. Quem lê confere se o resultado está certo.
- **Verificações (`tests/VerificacaoTP2.java`):** o próprio programa compara o resultado obtido com o esperado e imprime `[OK]` ou `[FALHOU]`. Não usa JUnit nem framework; é uma classe Java comum com `main`.

Os comandos abaixo devem ser executados dentro da pasta `projeto-de-blocos/tp2`:

```
javac -d out src/*.java
javac -cp out -d out tests/VerificacaoTP2.java
java -cp out VerificacaoTP2
```

A última linha da saída deve ser: `Verificacoes aprovadas: 106 | reprovadas: 0`.

A tarifa de 2,50 usada dentro da verificação é **apenas um dado de teste** para conferir o cálculo dias × tarifa. Ela não é a tarifa da biblioteca.
