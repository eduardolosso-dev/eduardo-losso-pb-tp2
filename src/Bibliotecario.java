public class Bibliotecario extends Pessoa {

    public Bibliotecario(String nome, String matricula) {
        super(nome, matricula);
    }

    @Override
    public boolean podeRealizarOperacaoAdministrativa() {
        return true;
    }
}
