import java.util.ArrayList;
import java.util.List;

public class Livro {

    private String isbn;
    private String titulo;
    private String autor;
    private List<Exemplar> exemplares;

    public Livro(String isbn, String titulo, String autor) {
        if (isbn == null || isbn.isBlank() || titulo == null || titulo.isBlank() || autor == null || autor.isBlank()) {
            throw new IllegalArgumentException("ISBN, titulo e autor sao obrigatorios.");
        }
        this.isbn = isbn;
        this.titulo = titulo;
        this.autor = autor;
        this.exemplares = new ArrayList<>();
    }

    public String getIsbn() {
        return isbn;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getAutor() {
        return autor;
    }

    public void setAutor(String autor) {
        this.autor = autor;
    }

    public List<Exemplar> getExemplares() {
        return new ArrayList<>(exemplares);
    }

    public Exemplar adicionarExemplar(String codigoPatrimonio) {
        Exemplar exemplar = new Exemplar(codigoPatrimonio, this);
        exemplares.add(exemplar);
        return exemplar;
    }

    public void removerExemplar(Exemplar exemplar) {
        exemplares.remove(exemplar);
    }

    public boolean correspondeAoTermo(String termo) {
        String termoMinusculo = termo.toLowerCase();
        if (titulo.toLowerCase().contains(termoMinusculo)) {
            return true;
        }
        if (autor.toLowerCase().contains(termoMinusculo)) {
            return true;
        }
        return isbn.equals(termo);
    }

    public boolean possuiExemplarEmprestado() {
        for (Exemplar exemplar : exemplares) {
            if (exemplar.getSituacao() == SituacaoExemplar.EMPRESTADO) {
                return true;
            }
        }
        return false;
    }
}
