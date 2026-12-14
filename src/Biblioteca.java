import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class Biblioteca {

    private List<Livro> livros;
    private List<Membro> membros;
    private List<Emprestimo> emprestimos;
    private List<Reserva> reservas;
    private double valorDiarioMulta;

    public Biblioteca(double valorDiarioMulta) {
        if (valorDiarioMulta < 0) {
            throw new IllegalArgumentException("A tarifa diaria da multa nao pode ser negativa.");
        }
        this.livros = new ArrayList<>();
        this.membros = new ArrayList<>();
        this.emprestimos = new ArrayList<>();
        this.reservas = new ArrayList<>();
        this.valorDiarioMulta = valorDiarioMulta;
    }

    public void cadastrarLivro(Pessoa operador, Livro livro) throws RegraDeNegocioException {
        verificarPermissao(operador);
        if (livro == null) {
            throw new RegraDeNegocioException("Livro nao informado.");
        }
        if (buscarLivro(livro.getIsbn()) != null) {
            throw new RegraDeNegocioException("Ja existe um livro com o ISBN " + livro.getIsbn() + ".");
        }
        livros.add(livro);
    }

    public List<Livro> consultarAcervo(String termo) {
        List<Livro> resultado = new ArrayList<>();
        if (termo == null || termo.isBlank()) {
            return resultado;
        }
        for (Livro livro : livros) {
            if (livro.correspondeAoTermo(termo)) {
                resultado.add(livro);
            }
        }
        return resultado;
    }

    public void atualizarLivro(Pessoa operador, String isbn, String titulo, String autor) throws RegraDeNegocioException {
        verificarPermissao(operador);
        exigirTexto(titulo, "titulo");
        exigirTexto(autor, "autor");
        Livro livro = buscarLivro(isbn);
        if (livro == null) {
            throw new RegraDeNegocioException("Livro com ISBN " + isbn + " nao encontrado.");
        }
        livro.setTitulo(titulo);
        livro.setAutor(autor);
    }

    public void removerLivro(Pessoa operador, String isbn) throws RegraDeNegocioException {
        verificarPermissao(operador);
        Livro livro = buscarLivro(isbn);
        if (livro == null) {
            throw new RegraDeNegocioException("Livro com ISBN " + isbn + " nao encontrado.");
        }
        if (livroPossuiHistorico(livro)) {
            throw new RegraDeNegocioException("O livro " + livro.getTitulo() + " possui exemplares com historico de emprestimos e nao pode ser removido.");
        }
        if (livroPossuiReserva(livro)) {
            throw new RegraDeNegocioException("O livro " + livro.getTitulo() + " possui reservas e nao pode ser removido.");
        }
        livros.remove(livro);
    }

    public Exemplar cadastrarExemplar(Pessoa operador, String isbn, String codigoPatrimonio) throws RegraDeNegocioException {
        verificarPermissao(operador);
        exigirTexto(codigoPatrimonio, "codigo de patrimonio");
        Livro livro = buscarLivro(isbn);
        if (livro == null) {
            throw new RegraDeNegocioException("Livro com ISBN " + isbn + " nao encontrado.");
        }
        if (buscarExemplar(codigoPatrimonio) != null) {
            throw new RegraDeNegocioException("Ja existe um exemplar com o codigo " + codigoPatrimonio + ".");
        }
        return livro.adicionarExemplar(codigoPatrimonio);
    }

    public Exemplar consultarExemplar(Pessoa operador, String codigoPatrimonio) throws RegraDeNegocioException {
        verificarPermissao(operador);
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);
        if (exemplar == null) {
            throw new RegraDeNegocioException("Exemplar " + codigoPatrimonio + " nao encontrado.");
        }
        return exemplar;
    }

    public void alterarEstadoConservacao(Pessoa operador, String codigoPatrimonio, EstadoConservacao estado) throws RegraDeNegocioException {
        verificarPermissao(operador);
        if (estado == null) {
            throw new RegraDeNegocioException("Estado de conservacao nao informado.");
        }
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);
        if (exemplar == null) {
            throw new RegraDeNegocioException("Exemplar " + codigoPatrimonio + " nao encontrado.");
        }
        exemplar.alterarEstadoConservacao(estado);
    }

    public void removerExemplar(Pessoa operador, String codigoPatrimonio) throws RegraDeNegocioException {
        verificarPermissao(operador);
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);
        if (exemplar == null) {
            throw new RegraDeNegocioException("Exemplar " + codigoPatrimonio + " nao encontrado.");
        }
        if (exemplarPossuiHistorico(exemplar)) {
            throw new RegraDeNegocioException("O exemplar " + codigoPatrimonio + " possui historico de emprestimos e nao pode ser removido.");
        }
        Livro livro = exemplar.getLivro();
        livro.removerExemplar(exemplar);
    }

    public void cadastrarMembro(Pessoa operador, Membro membro) throws RegraDeNegocioException {
        verificarPermissao(operador);
        if (membro == null) {
            throw new RegraDeNegocioException("Membro nao informado.");
        }
        if (buscarMembro(membro.getMatricula()) != null) {
            throw new RegraDeNegocioException("Ja existe um membro com a matricula " + membro.getMatricula() + ".");
        }
        membros.add(membro);
    }

    public Membro consultarMembro(Pessoa operador, String matricula) throws RegraDeNegocioException {
        verificarPermissao(operador);
        Membro membro = buscarMembro(matricula);
        if (membro == null) {
            throw new RegraDeNegocioException("Membro com matricula " + matricula + " nao encontrado.");
        }
        return membro;
    }

    public void atualizarMembro(Pessoa operador, String matricula, String nome, boolean cadastroValido) throws RegraDeNegocioException {
        verificarPermissao(operador);
        exigirTexto(nome, "nome");
        Membro membro = buscarMembro(matricula);
        if (membro == null) {
            throw new RegraDeNegocioException("Membro com matricula " + matricula + " nao encontrado.");
        }
        membro.setNome(nome);
        membro.setCadastroValido(cadastroValido);
    }

    public void removerMembro(Pessoa operador, String matricula) throws RegraDeNegocioException {
        verificarPermissao(operador);
        Membro membro = buscarMembro(matricula);
        if (membro == null) {
            throw new RegraDeNegocioException("Membro com matricula " + matricula + " nao encontrado.");
        }
        if (membro.possuiHistorico()) {
            throw new RegraDeNegocioException("O membro " + membro.getNome() + " possui historico de emprestimos ou multas e nao pode ser removido.");
        }
        if (membroPossuiReserva(membro)) {
            throw new RegraDeNegocioException("O membro " + membro.getNome() + " possui reservas e nao pode ser removido.");
        }
        membros.remove(membro);
    }

    public Emprestimo registrarEmprestimo(Pessoa operador, String matricula, String codigoPatrimonio, LocalDate dataRetirada) throws RegraDeNegocioException {
        verificarPermissao(operador);
        if (dataRetirada == null) {
            throw new RegraDeNegocioException("Data de retirada nao informada.");
        }
        Membro membro = buscarMembro(matricula);
        if (membro == null) {
            throw new RegraDeNegocioException("Membro com matricula " + matricula + " nao encontrado.");
        }
        if (!membro.isCadastroValido()) {
            throw new RegraDeNegocioException("O membro " + membro.getNome() + " nao possui cadastro valido.");
        }
        if (!membro.temLimiteDisponivel()) {
            throw new RegraDeNegocioException("O membro " + membro.getNome() + " ja possui 3 emprestimos abertos.");
        }
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);
        if (exemplar == null) {
            throw new RegraDeNegocioException("Exemplar " + codigoPatrimonio + " nao encontrado.");
        }
        if (!exemplar.podeSerEmprestado()) {
            throw new RegraDeNegocioException("O exemplar " + codigoPatrimonio + " nao pode ser emprestado (situacao: "
                    + exemplar.getSituacao() + ", conservacao: " + exemplar.getEstadoConservacao() + ").");
        }
        Emprestimo emprestimo = new Emprestimo(membro, exemplar, dataRetirada);
        emprestimos.add(emprestimo);
        membro.adicionarEmprestimo(emprestimo);
        exemplar.marcarComoEmprestado();
        return emprestimo;
    }

    public void registrarDevolucao(Pessoa operador, String codigoPatrimonio, LocalDate dataDevolucao, EstadoConservacao estado) throws RegraDeNegocioException {
        verificarPermissao(operador);
        if (dataDevolucao == null || estado == null) {
            throw new RegraDeNegocioException("Data de devolucao e estado de conservacao sao obrigatorios.");
        }
        Exemplar exemplar = buscarExemplar(codigoPatrimonio);
        if (exemplar == null) {
            throw new RegraDeNegocioException("Exemplar " + codigoPatrimonio + " nao encontrado.");
        }
        Emprestimo emprestimo = buscarEmprestimoAtivo(exemplar);
        if (emprestimo == null) {
            throw new RegraDeNegocioException("O exemplar " + codigoPatrimonio + " nao possui emprestimo ativo.");
        }
        if (dataDevolucao.isBefore(emprestimo.getDataRetirada())) {
            throw new RegraDeNegocioException("A data de devolucao " + dataDevolucao + " e anterior a data de retirada " + emprestimo.getDataRetirada() + ".");
        }
        int diasAtraso = emprestimo.calcularDiasAtraso(dataDevolucao);
        if (diasAtraso > 0) {
            Multa multa = new Multa(emprestimo, diasAtraso, valorDiarioMulta);
            Membro membro = emprestimo.getMembro();
            membro.adicionarMulta(multa);
        }
        emprestimo.encerrar(dataDevolucao);
        exemplar.registrarDevolucao(estado);
    }

    public void registrarPagamentoMulta(Pessoa operador, String matricula, String codigoPatrimonio) throws RegraDeNegocioException {
        verificarPermissao(operador);
        Membro membro = buscarMembro(matricula);
        if (membro == null) {
            throw new RegraDeNegocioException("Membro com matricula " + matricula + " nao encontrado.");
        }
        Multa multa = membro.buscarMultaEmAberto(codigoPatrimonio);
        if (multa == null) {
            throw new RegraDeNegocioException("O membro " + membro.getNome() + " nao possui multa em aberto para o exemplar " + codigoPatrimonio + ".");
        }
        multa.registrarPagamento();
    }

    public Reserva registrarReserva(String matricula, String isbn, LocalDate dataReserva) throws RegraDeNegocioException {
        if (dataReserva == null) {
            throw new RegraDeNegocioException("Data da reserva nao informada.");
        }
        Membro membro = buscarMembro(matricula);
        if (membro == null) {
            throw new RegraDeNegocioException("Membro com matricula " + matricula + " nao encontrado.");
        }
        if (!membro.isCadastroValido()) {
            throw new RegraDeNegocioException("O membro " + membro.getNome() + " nao possui cadastro valido.");
        }
        Livro livro = buscarLivro(isbn);
        if (livro == null) {
            throw new RegraDeNegocioException("Livro com ISBN " + isbn + " nao encontrado.");
        }
        if (!livro.possuiExemplarEmprestado()) {
            throw new RegraDeNegocioException("O livro " + livro.getTitulo() + " nao possui exemplar emprestado. Reserva nao permitida.");
        }
        if (membroJaReservou(membro, livro)) {
            throw new RegraDeNegocioException("O membro " + membro.getNome() + " ja possui reserva para o livro " + livro.getTitulo() + ".");
        }
        Reserva reserva = new Reserva(livro, membro, dataReserva);
        reservas.add(reserva);
        return reserva;
    }

    private void verificarPermissao(Pessoa operador) throws RegraDeNegocioException {
        if (operador == null || !operador.podeRealizarOperacaoAdministrativa()) {
            throw new RegraDeNegocioException("Operacao permitida somente ao bibliotecario.");
        }
    }

    private void exigirTexto(String valor, String campo) throws RegraDeNegocioException {
        if (valor == null || valor.isBlank()) {
            throw new RegraDeNegocioException("O campo " + campo + " nao pode ser vazio.");
        }
    }

    private Membro buscarMembro(String matricula) {
        for (Membro membro : membros) {
            if (membro.getMatricula().equals(matricula)) {
                return membro;
            }
        }
        return null;
    }

    private Livro buscarLivro(String isbn) {
        for (Livro livro : livros) {
            if (livro.getIsbn().equals(isbn)) {
                return livro;
            }
        }
        return null;
    }

    private Exemplar buscarExemplar(String codigoPatrimonio) {
        for (Livro livro : livros) {
            for (Exemplar exemplar : livro.getExemplares()) {
                if (exemplar.getCodigoPatrimonio().equals(codigoPatrimonio)) {
                    return exemplar;
                }
            }
        }
        return null;
    }

    private Emprestimo buscarEmprestimoAtivo(Exemplar exemplar) {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.isAtivo() && emprestimo.getExemplar() == exemplar) {
                return emprestimo;
            }
        }
        return null;
    }

    private boolean exemplarPossuiHistorico(Exemplar exemplar) {
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.getExemplar() == exemplar) {
                return true;
            }
        }
        return false;
    }

    private boolean livroPossuiHistorico(Livro livro) {
        for (Exemplar exemplar : livro.getExemplares()) {
            if (exemplarPossuiHistorico(exemplar)) {
                return true;
            }
        }
        return false;
    }

    private boolean livroPossuiReserva(Livro livro) {
        for (Reserva reserva : reservas) {
            if (reserva.getLivro() == livro) {
                return true;
            }
        }
        return false;
    }

    private boolean membroPossuiReserva(Membro membro) {
        for (Reserva reserva : reservas) {
            if (reserva.getMembro() == membro) {
                return true;
            }
        }
        return false;
    }

    private boolean membroJaReservou(Membro membro, Livro livro) {
        for (Reserva reserva : reservas) {
            if (reserva.getMembro() == membro && reserva.getLivro() == livro) {
                return true;
            }
        }
        return false;
    }
}
