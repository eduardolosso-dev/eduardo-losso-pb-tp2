import java.time.LocalDate;

public class Reserva {

    private Livro livro;
    private Membro membro;
    private LocalDate dataReserva;

    public Reserva(Livro livro, Membro membro, LocalDate dataReserva) {
        this.livro = livro;
        this.membro = membro;
        this.dataReserva = dataReserva;
    }

    public Livro getLivro() {
        return livro;
    }

    public Membro getMembro() {
        return membro;
    }

    public LocalDate getDataReserva() {
        return dataReserva;
    }
}
