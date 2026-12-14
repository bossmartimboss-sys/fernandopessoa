package fernandopessoainstagram.src;

public class Utilizador {

    private int id;
    private String nome;
    private String username;
    private String email;
    private int seguidores;
    private int aSeguir;

    public Utilizador(int id, String nome, String username,
                      String email) {

        this.id = id;
        this.nome = nome;
        this.username = username;
        this.email = email;
        this.seguidores = 0;
        this.aSeguir = 0;
    }

    public void seguir() {
        this.aSeguir++;
    }

    public void deixarDeSeguir() {
        if (this.aSeguir > 0) {
            this.aSeguir--;
        }
    }

    public void ganharSeguidor() {
        this.seguidores++;
    }

    public void perderSeguidor() {
        if (this.seguidores > 0) {
            this.seguidores--;
        }
    }

    public void setSeguidores(int seguidores) {
        this.seguidores = Math.max(0, seguidores);
    }

    public void setASeguir(int aSeguir) {
        this.aSeguir = Math.max(0, aSeguir);
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public int getSeguidores() {
        return seguidores;
    }

    public int getASeguir() {
        return aSeguir;
    }
}