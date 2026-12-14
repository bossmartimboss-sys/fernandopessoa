
package fernandopessoainstagram.src;

public class Perfil {

    private Utilizador utilizador;
    private String biografia;
    private String fotoPerfil;
    private String localizacao;
    private String website;

    public Perfil(Utilizador utilizador, String biografia,
                  String fotoPerfil, String localizacao, String website) {

        this.utilizador = utilizador;
        this.biografia = biografia;
        this.fotoPerfil = fotoPerfil;
        this.localizacao = localizacao;
        this.website = website;
    }

    public Utilizador getUtilizador() {
        return utilizador;
    }

    public String getBiografia() {
        return biografia;
    }

    public String getFotoPerfil() {
        return fotoPerfil;
    }

    public String getLocalizacao() {
        return localizacao;
    }

    public String getWebsite() {
        return website;
    }

    public void setBiografia(String biografia) {
        this.biografia = biografia;
    }

    public void setFotoPerfil(String fotoPerfil) {
        this.fotoPerfil = fotoPerfil;
    }

    public void setLocalizacao(String localizacao) {
        this.localizacao = localizacao;
    }

    public void setWebsite(String website) {
        this.website = website;
    }
}
