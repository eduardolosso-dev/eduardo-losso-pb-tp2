import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Emprestimo {

    private Membro membro;
    private Exemplar exemplar;
    private LocalDate dataRetirada;
    private LocalDate dataPrevistaDevolucao;
    private LocalDate dataDevolucao;
    private boolean ativo;

    public Emprestimo(Membro membro, Exemplar exemplar, LocalDate dataRetirada) {
        this.membro = membro;
        this.exemplar = exemplar;
        this.dataRetirada = dataRetirada;
        this.dataPrevistaDevolucao = dataRetirada.plusDays(membro.prazoDias());
        this.dataDevolucao = null;
        this.ativo = true;
    }

    public Membro getMembro() {
        return membro;
    }

    public Exemplar getExemplar() {
        return exemplar;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public LocalDate getDataPrevistaDevolucao() {
        return dataPrevistaDevolucao;
    }

    public LocalDate getDataDevolucao() {
        return dataDevolucao;
    }

    public boolean isAtivo() {
        return ativo;
    }

    public int calcularDiasAtraso(LocalDate data) {
        if (!data.isAfter(dataPrevistaDevolucao)) {
            return 0;
        }
        long dias = ChronoUnit.DAYS.between(dataPrevistaDevolucao, data);
        return (int) dias;
    }

    public void encerrar(LocalDate data) {
        dataDevolucao = data;
        ativo = false;
    }
}
