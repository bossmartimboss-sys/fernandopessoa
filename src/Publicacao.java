package fernandopessoainstagram.src;

import java.util.ArrayList;
import java.util.List;

public class Publicacao {

    private int id;
    private Utilizador autor;
    private String descricao;
    private String imagemUrl;
    private int gostos;
    private List<Comentario> comentarios;

    public Publicacao(int id, Utilizador autor, String descricao,
                      String imagemUrl) {

        this.id = id;
        this.autor = autor;
        this.descricao = descricao;
        this.imagemUrl = imagemUrl;
        this.gostos = 0;
        this.comentarios = new ArrayList<>();
    }

    public void gostar() {
        gostos++;
    }

    public void retirarGosto() {
        if (gostos > 0) {
            gostos--;
        }
    }

    public void setGostos(int gostos) {
        this.gostos = Math.max(0, gostos);
    }

    public void adicionarComentario(Comentario comentario) {
        comentarios.add(comentario);
    }

    public int getId() {
        return id;
    }

    public Utilizador getAutor() {
        return autor;
    }

    public String getDescricao() {
        return descricao;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public int getGostos() {
        return gostos;
    }

    public List<Comentario> getComentarios() {
        return comentarios;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}