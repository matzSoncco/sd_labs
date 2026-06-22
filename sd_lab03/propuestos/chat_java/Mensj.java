public class Mensj implements java.io.Serializable {
    private static final long serialVersionUID = 1L;
    String comando;
    String texto;

    public Mensj(String comando, String texto) {
        this.comando = comando;
        this.texto = texto;
    }
}