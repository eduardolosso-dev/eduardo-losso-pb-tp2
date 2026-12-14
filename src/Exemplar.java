public class Exemplar {

    private String codigoPatrimonio;
    private Livro livro;
    private SituacaoExemplar situacao;
    private EstadoConservacao estadoConservacao;

    public Exemplar(String codigoPatrimonio, Livro livro) {
        if (codigoPatrimonio == null || codigoPatrimonio.isBlank() || livro == null) {
            throw new IllegalArgumentException("Codigo de patrimonio e livro sao obrigatorios.");
        }
        this.codigoPatrimonio = codigoPatrimonio;
        this.livro = livro;
        this.situacao = SituacaoExemplar.DISPONIVEL;
        this.estadoConservacao = EstadoConservacao.BOM;
    }

    public String getCodigoPatrimonio() {
        return codigoPatrimonio;
    }

    public Livro getLivro() {
        return livro;
    }

    public SituacaoExemplar getSituacao() {
        return situacao;
    }

    public EstadoConservacao getEstadoConservacao() {
        return estadoConservacao;
    }

    public boolean podeSerEmprestado() {
        if (situacao != SituacaoExemplar.DISPONIVEL) {
            return false;
        }
        return estadoConservacao == EstadoConservacao.BOM;
    }

    public void marcarComoEmprestado() {
        situacao = SituacaoExemplar.EMPRESTADO;
    }

    public void registrarDevolucao(EstadoConservacao estado) {
        estadoConservacao = estado;
        if (estado == EstadoConservacao.BOM) {
            situacao = SituacaoExemplar.DISPONIVEL;
        } else {
            situacao = SituacaoExemplar.INDISPONIVEL;
        }
    }

    public void alterarEstadoConservacao(EstadoConservacao estado) {
        estadoConservacao = estado;
        if (situacao == SituacaoExemplar.EMPRESTADO) {
            return;
        }
        if (estado == EstadoConservacao.BOM) {
            situacao = SituacaoExemplar.DISPONIVEL;
        } else {
            situacao = SituacaoExemplar.INDISPONIVEL;
        }
    }
}
