import java.time.LocalDate;
import java.util.List;

public class VerificacaoTP2 {

    private static int aprovadas = 0;
    private static int reprovadas = 0;

    public static void main(String[] args) throws Exception {
        LocalDate d0 = LocalDate.of(2026, 3, 2);
        Biblioteca b = new Biblioteca(2.5);
        Bibliotecario bib = new Bibliotecario("Ana", "B001");
        Membro ana = new Aluno("Aluna", "M1", true);
        Membro inv = new Funcionario("Invalido", "M2", false);
        Membro prof = new Professor("Prof", "M3", true);
        b.cadastrarMembro(bib, ana);
        b.cadastrarMembro(bib, inv);
        b.cadastrarMembro(bib, prof);
        b.cadastrarLivro(bib, new Livro("111", "Estruturas de Dados", "Maria Lima"));
        b.cadastrarLivro(bib, new Livro("222", "Algoritmos", "Joao"));
        Exemplar e1 = b.cadastrarExemplar(bib, "111", "E1");
        Exemplar e2 = b.cadastrarExemplar(bib, "111", "E2");
        Exemplar e3 = b.cadastrarExemplar(bib, "222", "E3");
        Exemplar e4 = b.cadastrarExemplar(bib, "222", "E4");
        Exemplar e5 = b.cadastrarExemplar(bib, "222", "E5");

        System.out.println("--- Consulta (UC01 / RF03 / RF04) ---");
        verificar("busca por trecho do titulo ignora maiusculas", b.consultarAcervo("estruturas").size() == 1);
        verificar("busca por autor", b.consultarAcervo("Maria").size() == 1);
        verificar("busca por ISBN exato", b.consultarAcervo("222").size() == 1);
        verificar("busca sem correspondencia retorna lista vazia", b.consultarAcervo("xyz").isEmpty());
        verificar("consulta nao exige operador (membro consulta)", b.consultarAcervo("Algoritmos").get(0).getExemplares().size() == 3);

        System.out.println("--- Emprestimo (UC02) ---");
        Emprestimo emp1 = b.registrarEmprestimo(bib, "M1", "E1", d0);
        verificar("prazo de 14 dias corridos (RN01)", emp1.getDataPrevistaDevolucao().equals(LocalDate.of(2026, 3, 16)));
        verificar("emprestimo nasce ativo", emp1.isAtivo());
        verificar("exemplar fica EMPRESTADO", e1.getSituacao() == SituacaoExemplar.EMPRESTADO);
        verificar("membro conta 1 emprestimo aberto", ana.contarEmprestimosAbertos() == 1);

        esperarRecusa("exemplar ja emprestado (regra 5)", () -> b.registrarEmprestimo(bib, "M3", "E1", d0));
        verificar("  recusa nao alterou o membro M3", !prof.possuiHistorico());

        esperarRecusa("cadastro invalido (regra 12)", () -> b.registrarEmprestimo(bib, "M2", "E2", d0));
        verificar("  recusa nao gravou historico no membro invalido", !inv.possuiHistorico());
        verificar("  recusa manteve E2 DISPONIVEL", e2.getSituacao() == SituacaoExemplar.DISPONIVEL);

        esperarRecusa("operador membro sem permissao (regra 11)", () -> b.registrarEmprestimo(ana, "M3", "E2", d0));
        verificar("  recusa manteve E2 DISPONIVEL", e2.getSituacao() == SituacaoExemplar.DISPONIVEL);
        esperarRecusa("operador nulo sem permissao", () -> b.registrarEmprestimo(null, "M3", "E2", d0));
        esperarRecusa("membro inexistente", () -> b.registrarEmprestimo(bib, "M9", "E2", d0));
        esperarRecusa("exemplar inexistente", () -> b.registrarEmprestimo(bib, "M3", "E9", d0));
        verificar("  recusa nao alterou o membro M3", !prof.possuiHistorico());

        b.registrarEmprestimo(bib, "M1", "E2", d0);
        verificar("com 1 vencido o membro ainda empresta (RF06): 2 abertos", ana.contarEmprestimosAbertos() == 2);
        b.registrarEmprestimo(bib, "M1", "E3", LocalDate.of(2026, 12, 1));
        verificar("terceiro emprestimo aceito", ana.contarEmprestimosAbertos() == 3);
        verificar("temLimiteDisponivel falso com 3 abertos", !ana.temLimiteDisponivel());
        esperarRecusa("quarto emprestimo recusado (RN02)", () -> b.registrarEmprestimo(bib, "M1", "E4", d0));
        verificar("  recusa manteve 3 abertos", ana.contarEmprestimosAbertos() == 3);
        verificar("  recusa manteve E4 DISPONIVEL", e4.getSituacao() == SituacaoExemplar.DISPONIVEL);

        System.out.println("--- Polimorfismo: prazo por tipo de membro ---");
        verificar("aluno tem prazo padrao de 14 dias", ana.prazoDias() == 14);
        verificar("funcionario tem prazo padrao de 14 dias", inv.prazoDias() == 14);
        verificar("professor tem prazo de 21 dias", prof.prazoDias() == 21);
        b.cadastrarLivro(bib, new Livro("555", "Sistemas Operacionais", "Carla"));
        b.cadastrarExemplar(bib, "555", "E8");
        Emprestimo empProf = b.registrarEmprestimo(bib, "M3", "E8", d0);
        verificar("emprestimo de professor vence em 21 dias", empProf.getDataPrevistaDevolucao().equals(LocalDate.of(2026, 3, 23)));
        verificar("professor na referencia Membro devolve getTipo PROFESSOR", ((Membro) prof).getTipo().equals("PROFESSOR"));
        b.registrarDevolucao(bib, "E8", LocalDate.of(2026, 3, 23), EstadoConservacao.BOM);
        verificar("devolucao de professor no 21o dia nao gera multa", prof.getMultas().isEmpty());

        System.out.println("--- Devolucao (UC03) ---");
        esperarRecusa("devolucao por operador membro", () -> b.registrarDevolucao(ana, "E1", d0, EstadoConservacao.BOM));
        verificar("  recusa manteve emprestimo ativo", emp1.isAtivo() && e1.getSituacao() == SituacaoExemplar.EMPRESTADO);
        esperarRecusa("devolucao de exemplar inexistente", () -> b.registrarDevolucao(bib, "E9", d0, EstadoConservacao.BOM));
        esperarRecusa("devolucao sem emprestimo ativo", () -> b.registrarDevolucao(bib, "E5", d0, EstadoConservacao.BOM));
        verificar("  recusa manteve E5 DISPONIVEL", e5.getSituacao() == SituacaoExemplar.DISPONIVEL);

        verificar("devolucao no ultimo dia do prazo tem 0 dias de atraso", emp1.calcularDiasAtraso(LocalDate.of(2026, 3, 16)) == 0);
        verificar("um dia depois do prazo tem 1 dia de atraso", emp1.calcularDiasAtraso(LocalDate.of(2026, 3, 17)) == 1);

        b.registrarDevolucao(bib, "E1", LocalDate.of(2026, 3, 25), EstadoConservacao.BOM);
        List<Multa> multas = ana.getMultas();
        verificar("devolucao atrasada gera 1 multa (RF09)", multas.size() == 1);
        Multa multa = multas.get(0);
        verificar("multa com 9 dias de atraso", multa.getDiasAtraso() == 9);
        verificar("valor total = dias x tarifa (9 x 2.5)", multa.getValorTotal() == 22.5);
        verificar("multa EM_ABERTO (RN04)", multa.getSituacaoPagamento() == SituacaoPagamento.EM_ABERTO);
        verificar("multa vinculada ao emprestimo (regra 9)", multa.getEmprestimo() == emp1);
        verificar("multa vinculada ao membro (regra 9)", multa.getMembro() == ana);
        verificar("emprestimo encerrado com data efetiva (RF08)", !emp1.isAtivo() && emp1.getDataDevolucao().equals(LocalDate.of(2026, 3, 25)));
        verificar("exemplar devolvido BOM fica DISPONIVEL", e1.getSituacao() == SituacaoExemplar.DISPONIVEL);
        verificar("mesmo objeto nas listas: membro passou a 2 abertos", ana.contarEmprestimosAbertos() == 2);

        esperarRecusa("devolucao com data anterior a retirada", () -> b.registrarDevolucao(bib, "E3", LocalDate.of(2026, 11, 1), EstadoConservacao.BOM));
        verificar("  recusa manteve o emprestimo de E3 ativo", e3.getSituacao() == SituacaoExemplar.EMPRESTADO);
        esperarRecusa("devolucao sem data", () -> b.registrarDevolucao(bib, "E3", null, EstadoConservacao.BOM));
        esperarRecusa("devolucao sem estado", () -> b.registrarDevolucao(bib, "E3", d0, null));
        b.registrarDevolucao(bib, "E3", LocalDate.of(2026, 12, 5), EstadoConservacao.DANIFICADO);
        verificar("devolucao com dano: exemplar INDISPONIVEL (RF10)", e3.getSituacao() == SituacaoExemplar.INDISPONIVEL);
        verificar("devolucao com dano no prazo: sem multa extra", ana.getMultas().size() == 1);
        esperarRecusa("exemplar danificado nao pode ser emprestado (regra 10)", () -> b.registrarEmprestimo(bib, "M3", "E3", d0));
        b.alterarEstadoConservacao(bib, "E3", EstadoConservacao.BOM);
        verificar("apos regularizar (RF02) volta a DISPONIVEL", e3.getSituacao() == SituacaoExemplar.DISPONIVEL);

        b.registrarEmprestimo(bib, "M3", "E4", d0);
        b.alterarEstadoConservacao(bib, "E4", EstadoConservacao.DANIFICADO);
        verificar("alterar conservacao de exemplar emprestado mantem EMPRESTADO", e4.getSituacao() == SituacaoExemplar.EMPRESTADO);
        esperarRecusa("alterarEstadoConservacao por operador membro", () -> b.alterarEstadoConservacao(ana, "E5", EstadoConservacao.DANIFICADO));
        verificar("  recusa manteve E5 BOM", e5.getEstadoConservacao() == EstadoConservacao.BOM);

        System.out.println("--- Pagamento de multa ---");
        esperarRecusa("pagamento por operador membro", () -> b.registrarPagamentoMulta(ana, "M1", "E1"));
        verificar("  recusa manteve a multa EM_ABERTO", multa.getSituacaoPagamento() == SituacaoPagamento.EM_ABERTO);
        esperarRecusa("pagamento de membro inexistente", () -> b.registrarPagamentoMulta(bib, "M9", "E1"));
        esperarRecusa("pagamento de exemplar sem multa", () -> b.registrarPagamentoMulta(bib, "M1", "E3"));
        b.registrarPagamentoMulta(bib, "M1", "E1");
        verificar("pagamento muda a multa para PAGO", multa.getSituacaoPagamento() == SituacaoPagamento.PAGO);
        esperarRecusa("segundo pagamento da mesma multa", () -> b.registrarPagamentoMulta(bib, "M1", "E1"));

        System.out.println("--- Reserva (RF11 / RN06) ---");
        b.registrarDevolucao(bib, "E2", LocalDate.of(2026, 3, 10), EstadoConservacao.BOM);
        esperarRecusa("reserva recusada: todos os exemplares do livro 111 disponiveis", () -> b.registrarReserva("M3", "111", d0));
        Reserva r = b.registrarReserva("M1", "222", d0);
        verificar("reserva permitida com exemplar emprestado e outros disponiveis", r.getLivro().getIsbn().equals("222") && r.getMembro() == ana);
        esperarRecusa("reserva duplicada do mesmo membro no mesmo livro", () -> b.registrarReserva("M1", "222", d0));
        esperarRecusa("reserva com cadastro invalido", () -> b.registrarReserva("M2", "222", d0));
        esperarRecusa("reserva de membro inexistente", () -> b.registrarReserva("M9", "222", d0));
        esperarRecusa("reserva de livro inexistente", () -> b.registrarReserva("M1", "999", d0));

        esperarRecusa("reserva sem data", () -> b.registrarReserva("M3", "222", null));

        System.out.println("--- Entradas invalidas ---");
        esperarRecusa("emprestimo sem data", () -> b.registrarEmprestimo(bib, "M3", "E2", null));
        esperarRecusa("cadastro de livro nulo", () -> b.cadastrarLivro(bib, null));
        esperarRecusa("cadastro de membro nulo", () -> b.cadastrarMembro(bib, null));
        esperarRecusa("exemplar com codigo vazio", () -> b.cadastrarExemplar(bib, "222", " "));
        esperarRecusa("atualizar livro com titulo vazio", () -> b.atualizarLivro(bib, "222", "", "X"));
        esperarRecusa("alterar conservacao com estado nulo", () -> b.alterarEstadoConservacao(bib, "E2", null));
        verificar("consulta com termo nulo retorna lista vazia", b.consultarAcervo(null).isEmpty());
        verificar("consulta com termo em branco retorna lista vazia", b.consultarAcervo("  ").isEmpty());
        esperarIllegalArgument("livro sem ISBN", () -> new Livro("", "T", "A"));
        esperarIllegalArgument("membro sem nome", () -> new Professor(null, "M7", true));
        esperarIllegalArgument("membro sem matricula", () -> new Aluno("Nome", " ", true));
        esperarIllegalArgument("exemplar sem livro", () -> new Exemplar("E0", null));
        esperarIllegalArgument("biblioteca com tarifa negativa", () -> new Biblioteca(-1));

        System.out.println("--- CRUD e remocoes ---");
        esperarRecusa("ISBN repetido", () -> b.cadastrarLivro(bib, new Livro("111", "X", "Y")));
        esperarRecusa("codigo de patrimonio repetido", () -> b.cadastrarExemplar(bib, "222", "E1"));
        esperarRecusa("matricula repetida", () -> b.cadastrarMembro(bib, new Aluno("X", "M1", true)));
        esperarRecusa("cadastro de livro por operador membro", () -> b.cadastrarLivro(ana, new Livro("333", "X", "Y")));
        verificar("  recusa nao cadastrou o livro 333", b.consultarAcervo("333").isEmpty());
        b.atualizarLivro(bib, "111", "Estruturas de Dados II", "Maria Lima");
        verificar("atualizarLivro alterou o titulo", b.consultarAcervo("111").get(0).getTitulo().equals("Estruturas de Dados II"));
        b.atualizarMembro(bib, "M2", "Invalido", true);
        verificar("atualizarMembro tornou o cadastro valido", b.consultarMembro(bib, "M2").isCadastroValido());
        verificar("consultarExemplar retorna o exemplar", b.consultarExemplar(bib, "E5") == e5);
        esperarRecusa("consultarMembro por operador membro", () -> b.consultarMembro(ana, "M1"));

        esperarRecusa("remover exemplar com historico encerrado (E1)", () -> b.removerExemplar(bib, "E1"));
        esperarRecusa("remover exemplar emprestado (E4)", () -> b.removerExemplar(bib, "E4"));
        esperarRecusa("remover livro com exemplar com historico (111)", () -> b.removerLivro(bib, "111"));
        verificar("  recusa manteve o livro e seus exemplares", b.consultarAcervo("111").get(0).getExemplares().size() == 2);
        esperarRecusa("remover membro com historico (M1)", () -> b.removerMembro(bib, "M1"));

        Membro soReserva = new Aluno("So Reserva", "M4", true);
        b.cadastrarMembro(bib, soReserva);
        b.registrarReserva("M4", "222", d0);
        esperarRecusa("remover membro que so tem reserva (M4)", () -> b.removerMembro(bib, "M4"));
        verificar("  recusa manteve M4 cadastrado", b.consultarMembro(bib, "M4") == soReserva);

        b.removerExemplar(bib, "E5");
        verificar("remover exemplar sem historico (E5): livro 222 fica com 2 exemplares", b.consultarAcervo("222").get(0).getExemplares().size() == 2);
        b.cadastrarLivro(bib, new Livro("444", "Redes", "Rafael"));
        b.cadastrarExemplar(bib, "444", "E7");
        b.removerLivro(bib, "444");
        verificar("remover livro sem historico e sem reserva (444)", b.consultarAcervo("444").isEmpty());
        verificar("  exemplar E7 saiu junto (composicao)", b.consultarAcervo("Redes").isEmpty());
        esperarRecusa("  E7 nao e mais encontrado", () -> b.consultarExemplar(bib, "E7"));
        b.cadastrarMembro(bib, new Professor("Novo", "M5", true));
        b.removerMembro(bib, "M5");
        esperarRecusa("remover membro sem historico (M5) e depois nao encontrar", () -> b.consultarMembro(bib, "M5"));

        System.out.println();
        System.out.println("Verificacoes aprovadas: " + aprovadas + " | reprovadas: " + reprovadas);
    }

    private interface Operacao {
        void executar() throws RegraDeNegocioException;
    }

    private static void verificar(String descricao, boolean condicao) {
        if (condicao) {
            aprovadas++;
            System.out.println("[OK]     " + descricao);
        } else {
            reprovadas++;
            System.out.println("[FALHOU] " + descricao);
        }
    }

    private interface Criacao {
        void executar();
    }

    private static void esperarIllegalArgument(String descricao, Criacao criacao) {
        try {
            criacao.executar();
            verificar(descricao + " -> deveria lancar IllegalArgumentException", false);
        } catch (IllegalArgumentException e) {
            verificar(descricao + " -> recusado: " + e.getMessage(), true);
        }
    }

    private static void esperarRecusa(String descricao, Operacao operacao) {
        try {
            operacao.executar();
            verificar(descricao + " -> deveria lancar RegraDeNegocioException", false);
        } catch (RegraDeNegocioException e) {
            verificar(descricao + " -> recusado: " + e.getMessage(), true);
        }
    }
}
