public class Multa {

    private Membro membro;
    private Emprestimo emprestimo;
    private int diasAtraso;
    private double valorTotal;
    private SituacaoPagamento situacaoPagamento;

    public Multa(Emprestimo emprestimo, int diasAtraso, double valorDiario) {
        if (emprestimo == null || diasAtraso <= 0 || valorDiario < 0) {
            throw new IllegalArgumentException("Multa exige emprestimo, dias de atraso positivos e tarifa nao negativa.");
        }
        this.emprestimo = emprestimo;
        this.membro = emprestimo.getMembro();
        this.diasAtraso = diasAtraso;
        this.valorTotal = diasAtraso * valorDiario;
        this.situacaoPagamento = SituacaoPagamento.EM_ABERTO;
    }

    public Membro getMembro() {
        return membro;
    }

    public Emprestimo getEmprestimo() {
        return emprestimo;
    }

    public int getDiasAtraso() {
        return diasAtraso;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public SituacaoPagamento getSituacaoPagamento() {
        return situacaoPagamento;
    }

    public void registrarPagamento() throws RegraDeNegocioException {
        if (situacaoPagamento == SituacaoPagamento.PAGO) {
            throw new RegraDeNegocioException("A multa do exemplar " + emprestimo.getExemplar().getCodigoPatrimonio() + " ja foi paga.");
        }
        situacaoPagamento = SituacaoPagamento.PAGO;
    }
}
