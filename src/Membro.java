import java.util.ArrayList;
import java.util.List;

public abstract class Membro extends Pessoa {

    public static final int PRAZO_PADRAO_DIAS = 14;
    private static final int LIMITE_EMPRESTIMOS = 3;

    private boolean cadastroValido;
    private List<Emprestimo> emprestimos;
    private List<Multa> multas;

    public Membro(String nome, String matricula, boolean cadastroValido) {
        super(nome, matricula);
        this.cadastroValido = cadastroValido;
        this.emprestimos = new ArrayList<>();
        this.multas = new ArrayList<>();
    }

    public abstract String getTipo();

    public int prazoDias() {
        return PRAZO_PADRAO_DIAS;
    }

    public boolean isCadastroValido() {
        return cadastroValido;
    }

    public void setCadastroValido(boolean cadastroValido) {
        this.cadastroValido = cadastroValido;
    }

    public List<Multa> getMultas() {
        return new ArrayList<>(multas);
    }

    public void adicionarEmprestimo(Emprestimo emprestimo) {
        emprestimos.add(emprestimo);
    }

    public void adicionarMulta(Multa multa) {
        multas.add(multa);
    }

    public Multa buscarMultaEmAberto(String codigoPatrimonio) {
        for (Multa multa : multas) {
            boolean mesmoExemplar = multa.getEmprestimo().getExemplar().getCodigoPatrimonio().equals(codigoPatrimonio);
            if (mesmoExemplar && multa.getSituacaoPagamento() == SituacaoPagamento.EM_ABERTO) {
                return multa;
            }
        }
        return null;
    }

    public int contarEmprestimosAbertos() {
        int abertos = 0;
        for (Emprestimo emprestimo : emprestimos) {
            if (emprestimo.isAtivo()) {
                abertos++;
            }
        }
        return abertos;
    }

    public boolean temLimiteDisponivel() {
        return contarEmprestimosAbertos() < LIMITE_EMPRESTIMOS;
    }

    public boolean possuiHistorico() {
        if (!emprestimos.isEmpty()) {
            return true;
        }
        return !multas.isEmpty();
    }

    @Override
    public boolean podeRealizarOperacaoAdministrativa() {
        return false;
    }
}
