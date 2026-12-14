public class Professor extends Membro {

    public static final int PRAZO_PROFESSOR_DIAS = 21;

    public Professor(String nome, String matricula, boolean cadastroValido) {
        super(nome, matricula, cadastroValido);
    }

    @Override
    public String getTipo() {
        return "PROFESSOR";
    }

    @Override
    public int prazoDias() {
        return PRAZO_PROFESSOR_DIAS;
    }
}
