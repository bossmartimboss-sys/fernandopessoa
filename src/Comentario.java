
package fernandopessoainstagram.src;

public class Comentario {

    private int id;
    private Utilizador autor;
    private String texto;

    public Comentario(int id, Utilizador autor, String texto) {
        this.id = id;
        this.autor = autor;
        this.texto = texto;
    }

    public int getId() {
        return id;
    }

    public Utilizador getAutor() {
        return autor;
    }

    public String getTexto() {
        return texto;
    }

    public void setTexto(String texto) {
        this.texto = texto;
    }

    @Override
    public String toString() {
        return autor.getUsername() + ": " + texto;
    }
}
