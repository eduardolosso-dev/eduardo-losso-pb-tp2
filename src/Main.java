import java.time.LocalDate;
import java.util.List;

public class Main {

    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("Informe a tarifa diaria da multa como argumento: java Main <valorDiario>");
            return;
        }
        double valorDiarioMulta;
        try {
            valorDiarioMulta = Double.parseDouble(args[0]);
        } catch (NumberFormatException e) {
            System.out.println("Tarifa diaria invalida: " + args[0]);
            return;
        }
        if (valorDiarioMulta < 0) {
            System.out.println("A tarifa diaria nao pode ser negativa.");
            return;
        }

        Biblioteca biblioteca = new Biblioteca(valorDiarioMulta);
        Bibliotecario bibliotecario = new Bibliotecario("Ana Souza", "B001");
        Membro carlos = new Aluno("Carlos Lima", "M001", true);
        try {
            biblioteca.cadastrarMembro(bibliotecario, carlos);
            cadastrarDadosIniciais(biblioteca, bibliotecario);
        } catch (RegraDeNegocioException e) {
            System.out.println("Erro ao cadastrar os dados iniciais: " + e.getMessage());
            return;
        }

        LocalDate hoje = LocalDate.now();
        LocalDate retiradaSimulada = LocalDate.of(2026, 3, 2);
        LocalDate devolucaoSimulada = LocalDate.of(2026, 3, 25);

        System.out.println("Tarifa diaria da multa informada: " + valorDiarioMulta);
        System.out.println("Data do sistema: " + hoje);

        System.out.println();
        System.out.println("===== UC01 - Consultar acervo =====");
        consultar(biblioteca, "Algoritmos");
        consultar(biblioteca, "Fisica Quantica");

        System.out.println();
        System.out.println("===== UC02 - Registrar emprestimo =====");
        emprestar(biblioteca, bibliotecario, "M001", "EX-001", hoje);
        emprestar(biblioteca, bibliotecario, "M002", "EX-001", hoje);
        emprestar(biblioteca, bibliotecario, "M003", "EX-002", hoje);
        emprestar(biblioteca, carlos, "M002", "EX-002", hoje);
        emprestar(biblioteca, bibliotecario, "M999", "EX-002", hoje);
        emprestar(biblioteca, bibliotecario, "M002", "EX-999", hoje);
        System.out.println("[SIMULACAO] Emprestimo com data fixa de retirada " + retiradaSimulada + " (ja vencido).");
        emprestar(biblioteca, bibliotecario, "M002", "EX-003", retiradaSimulada);
        emprestar(biblioteca, bibliotecario, "M002", "EX-004", hoje);
        emprestar(biblioteca, bibliotecario, "M002", "EX-006", hoje);
        emprestar(biblioteca, bibliotecario, "M002", "EX-007", hoje);

        System.out.println();
        System.out.println("===== UC03 - Registrar devolucao =====");
        devolver(biblioteca, bibliotecario, "EX-001", hoje, EstadoConservacao.BOM);
        System.out.println("[SIMULACAO] Devolucao com data fixa " + devolucaoSimulada + ".");
        devolver(biblioteca, bibliotecario, "EX-003", devolucaoSimulada, EstadoConservacao.BOM);
        devolver(biblioteca, bibliotecario, "EX-004", hoje, EstadoConservacao.DANIFICADO);
        emprestar(biblioteca, bibliotecario, "M001", "EX-004", hoje);
        devolver(biblioteca, bibliotecario, "EX-007", hoje, EstadoConservacao.BOM);
        devolver(biblioteca, bibliotecario, "EX-999", hoje, EstadoConservacao.BOM);
        devolver(biblioteca, carlos, "EX-006", hoje, EstadoConservacao.BOM);
        exibirMultas(biblioteca, bibliotecario, "M001");
        exibirMultas(biblioteca, bibliotecario, "M002");
        consultar(biblioteca, "Algoritmos");

        System.out.println();
        System.out.println("===== Pagamento de multa =====");
        pagarMulta(biblioteca, bibliotecario, "M002", "EX-003");
        pagarMulta(biblioteca, bibliotecario, "M002", "EX-003");
        pagarMulta(biblioteca, bibliotecario, "M001", "EX-001");
        pagarMulta(biblioteca, carlos, "M002", "EX-003");
        exibirMultas(biblioteca, bibliotecario, "M002");

        System.out.println();
        System.out.println("===== Reservas =====");
        reservar(biblioteca, "M001", "978-85-0001-003-3", hoje);
        reservar(biblioteca, "M004", "978-85-0001-003-3", hoje);
        reservar(biblioteca, "M001", "978-85-0001-001-1", hoje);
        reservar(biblioteca, "M001", "978-85-0001-003-3", hoje);
        reservar(biblioteca, "M003", "978-85-0001-003-3", hoje);

        System.out.println();
        System.out.println("===== Cadastros (bibliotecario) =====");
        demonstrarCadastros(biblioteca, bibliotecario);

        System.out.println();
        System.out.println("===== Entradas invalidas =====");
        demonstrarEntradasInvalidas(biblioteca, bibliotecario);
    }

    private static void cadastrarDadosIniciais(Biblioteca biblioteca, Pessoa operador) throws RegraDeNegocioException {
        biblioteca.cadastrarMembro(operador, new Professor("Beatriz Alves", "M002", true));
        biblioteca.cadastrarMembro(operador, new Funcionario("Diego Rocha", "M003", false));
        biblioteca.cadastrarMembro(operador, new Aluno("Elisa Gomes", "M004", true));

        biblioteca.cadastrarLivro(operador, new Livro("978-85-0001-001-1", "Estruturas de Dados", "Maria Lima"));
        biblioteca.cadastrarLivro(operador, new Livro("978-85-0001-002-2", "Algoritmos em Java", "Joao Pereira"));
        biblioteca.cadastrarLivro(operador, new Livro("978-85-0001-003-3", "Banco de Dados Relacional", "Paula Martins"));
        biblioteca.cadastrarLivro(operador, new Livro("978-85-0001-004-4", "Redes de Computadores", "Rafael Costa"));

        biblioteca.cadastrarExemplar(operador, "978-85-0001-001-1", "EX-001");
        biblioteca.cadastrarExemplar(operador, "978-85-0001-001-1", "EX-002");
        biblioteca.cadastrarExemplar(operador, "978-85-0001-002-2", "EX-003");
        biblioteca.cadastrarExemplar(operador, "978-85-0001-002-2", "EX-004");
        biblioteca.cadastrarExemplar(operador, "978-85-0001-002-2", "EX-005");
        biblioteca.cadastrarExemplar(operador, "978-85-0001-003-3", "EX-006");
        biblioteca.cadastrarExemplar(operador, "978-85-0001-004-4", "EX-007");
    }

    private static void consultar(Biblioteca biblioteca, String termo) {
        System.out.println("Consulta pelo termo: " + termo);
        List<Livro> resultado = biblioteca.consultarAcervo(termo);
        if (resultado.isEmpty()) {
            System.out.println("  Nenhum resultado encontrado");
            return;
        }
        for (Livro livro : resultado) {
            System.out.println("  " + livro.getTitulo() + " - " + livro.getAutor() + " (ISBN " + livro.getIsbn() + ")");
            for (Exemplar exemplar : livro.getExemplares()) {
                System.out.println("    " + exemplar.getCodigoPatrimonio()
                        + " | situacao: " + exemplar.getSituacao()
                        + " | conservacao: " + exemplar.getEstadoConservacao());
            }
        }
    }

    private static void emprestar(Biblioteca biblioteca, Pessoa operador, String matricula, String codigoPatrimonio, LocalDate dataRetirada) {
        System.out.println("Emprestimo do exemplar " + codigoPatrimonio + " para a matricula " + matricula
                + " em " + dataRetirada + " (operador: " + operador.getNome() + ")");
        try {
            Emprestimo emprestimo = biblioteca.registrarEmprestimo(operador, matricula, codigoPatrimonio, dataRetirada);
            System.out.println("  Emprestimo registrado (" + emprestimo.getMembro().getTipo() + ", prazo de "
                    + emprestimo.getMembro().prazoDias() + " dias). Devolver ate " + emprestimo.getDataPrevistaDevolucao() + ".");
        } catch (RegraDeNegocioException e) {
            System.out.println("  Recusado: " + e.getMessage());
        }
    }

    private static void devolver(Biblioteca biblioteca, Pessoa operador, String codigoPatrimonio, LocalDate dataDevolucao, EstadoConservacao estado) {
        System.out.println("Devolucao do exemplar " + codigoPatrimonio + " em " + dataDevolucao
                + " no estado " + estado + " (operador: " + operador.getNome() + ")");
        try {
            biblioteca.registrarDevolucao(operador, codigoPatrimonio, dataDevolucao, estado);
            System.out.println("  Devolucao registrada.");
        } catch (RegraDeNegocioException e) {
            System.out.println("  Recusado: " + e.getMessage());
        }
    }

    private static void reservar(Biblioteca biblioteca, String matricula, String isbn, LocalDate dataReserva) {
        System.out.println("Reserva do livro " + isbn + " para a matricula " + matricula);
        try {
            Reserva reserva = biblioteca.registrarReserva(matricula, isbn, dataReserva);
            System.out.println("  Reserva registrada para " + reserva.getMembro().getNome()
                    + " em " + reserva.getDataReserva() + ".");
        } catch (RegraDeNegocioException e) {
            System.out.println("  Recusado: " + e.getMessage());
        }
    }

    private static void pagarMulta(Biblioteca biblioteca, Pessoa operador, String matricula, String codigoPatrimonio) {
        System.out.println("Pagamento da multa do exemplar " + codigoPatrimonio + " da matricula " + matricula
                + " (operador: " + operador.getNome() + ")");
        try {
            biblioteca.registrarPagamentoMulta(operador, matricula, codigoPatrimonio);
            System.out.println("  Pagamento registrado.");
        } catch (RegraDeNegocioException e) {
            System.out.println("  Recusado: " + e.getMessage());
        }
    }

    private static void exibirMultas(Biblioteca biblioteca, Pessoa operador, String matricula) {
        try {
            Membro membro = biblioteca.consultarMembro(operador, matricula);
            System.out.println("Multas de " + membro.getNome() + ":");
            List<Multa> multas = membro.getMultas();
            if (multas.isEmpty()) {
                System.out.println("  Nenhuma multa.");
                return;
            }
            for (Multa multa : multas) {
                Exemplar exemplar = multa.getEmprestimo().getExemplar();
                System.out.println("  Exemplar " + exemplar.getCodigoPatrimonio()
                        + " | dias de atraso: " + multa.getDiasAtraso()
                        + " | valor total: " + String.format("%.2f", multa.getValorTotal())
                        + " | pagamento: " + multa.getSituacaoPagamento());
            }
        } catch (RegraDeNegocioException e) {
            System.out.println("  Recusado: " + e.getMessage());
        }
    }

    private static void demonstrarCadastros(Biblioteca biblioteca, Pessoa operador) {
        try {
            biblioteca.alterarEstadoConservacao(operador, "EX-004", EstadoConservacao.BOM);
            Exemplar exemplar = biblioteca.consultarExemplar(operador, "EX-004");
            System.out.println("EX-004 regularizado: situacao " + exemplar.getSituacao()
                    + ", conservacao " + exemplar.getEstadoConservacao() + ".");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.atualizarLivro(operador, "978-85-0001-004-4", "Redes de Computadores - 2a edicao", "Rafael Costa");
            System.out.println("Livro 978-85-0001-004-4 atualizado.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.atualizarMembro(operador, "M003", "Diego Rocha", true);
            Membro membro = biblioteca.consultarMembro(operador, "M003");
            System.out.println("Membro M003 atualizado. Cadastro valido: " + membro.isCadastroValido() + ".");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.cadastrarMembro(operador, new Aluno("Outro Carlos", "M001", true));
            System.out.println("Membro M001 cadastrado.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Cadastro com matricula repetida recusado: " + e.getMessage());
        }

        try {
            biblioteca.removerExemplar(operador, "EX-001");
            System.out.println("Exemplar EX-001 removido.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.removerExemplar(operador, "EX-005");
            System.out.println("Exemplar EX-005 removido (sem historico).");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.removerLivro(operador, "978-85-0001-001-1");
            System.out.println("Livro 978-85-0001-001-1 removido.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.removerLivro(operador, "978-85-0001-004-4");
            System.out.println("Livro 978-85-0001-004-4 removido (sem historico e sem reservas).");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.removerMembro(operador, "M002");
            System.out.println("Membro M002 removido.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.removerMembro(operador, "M004");
            System.out.println("Membro M004 removido.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        try {
            biblioteca.cadastrarMembro(operador, new Professor("Fabio Nunes", "M005", true));
            biblioteca.removerMembro(operador, "M005");
            System.out.println("Membro M005 cadastrado e removido (sem historico e sem reservas).");
        } catch (RegraDeNegocioException e) {
            System.out.println("Recusado: " + e.getMessage());
        }

        consultar(biblioteca, "Redes");
        consultar(biblioteca, "Algoritmos");
    }

    private static void demonstrarEntradasInvalidas(Biblioteca biblioteca, Pessoa operador) {
        try {
            new Livro("", "Sem ISBN", "Autor");
            System.out.println("Livro sem ISBN criado.");
        } catch (IllegalArgumentException e) {
            System.out.println("Livro sem ISBN recusado: " + e.getMessage());
        }

        try {
            new Aluno(null, "M100", true);
            System.out.println("Aluno sem nome criado.");
        } catch (IllegalArgumentException e) {
            System.out.println("Aluno sem nome recusado: " + e.getMessage());
        }

        try {
            biblioteca.registrarEmprestimo(operador, "M001", "EX-002", null);
            System.out.println("Emprestimo sem data registrado.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Emprestimo sem data recusado: " + e.getMessage());
        }

        try {
            biblioteca.registrarEmprestimo(operador, "M001", "EX-002", LocalDate.of(2026, 12, 10));
            biblioteca.registrarDevolucao(operador, "EX-002", LocalDate.of(2026, 12, 1), EstadoConservacao.BOM);
            System.out.println("Devolucao com data anterior a retirada registrada.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Devolucao com data anterior a retirada recusada: " + e.getMessage());
        }

        try {
            biblioteca.atualizarLivro(operador, "978-85-0001-002-2", " ", "Joao Pereira");
            System.out.println("Livro atualizado com titulo vazio.");
        } catch (RegraDeNegocioException e) {
            System.out.println("Atualizacao com titulo vazio recusada: " + e.getMessage());
        }

        System.out.println("Consulta com termo vazio: " + biblioteca.consultarAcervo("  ").size() + " resultado(s).");
    }
}
