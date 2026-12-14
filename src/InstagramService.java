
package fernandopessoainstagram.src;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Properties;
import java.util.Base64;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class InstagramService {

    private static final Path FICHEIRO_DADOS =
        Path.of("dados-instagram.properties");

    private Utilizador fernandoPessoa;
    private Perfil perfil;
    private List<Publicacao> publicacoes;

    private boolean seguindo;
    private Set<Integer> publicacoesGostadas;
    private int proximoComentarioId = 1;

    private Utilizador visitante;

    public InstagramService() {

        fernandoPessoa = new Utilizador(
            1,
            "Fernando Pessoa",
            "fernandopessoa",
            "fernando@email.com"
        );

        fernandoPessoa.setSeguidores(85200);
        fernandoPessoa.setASeguir(350);

        visitante = new Utilizador(
            2,
            "Visitante",
            "visitante",
            "visitante@email.com"
        );

        perfil = new Perfil(
            fernandoPessoa,
            "Poeta português | Lisboa, Portugal\nTenho em mim todos os sonhos do mundo.",
            "/imagens/fp6.jpg",
            "Lisboa, Portugal",
            "www.fernandopessoa.pt"
        );

        publicacoes = new ArrayList<>();
        publicacoesGostadas = new HashSet<>();

        adicionarPublicacao(
            1,
            "Tenho em mim todos os sonhos do mundo.",
            "/imagens/fp1.jpg",
            2450
        );

        adicionarPublicacao(
            2,
            "A minha pátria é a língua portuguesa.",
            "/imagens/fp2.jpg",
            1820
        );

        adicionarPublicacao(
            3,
            "Pensar é estar doente dos olhos.",
            "/imagens/fp3.jpg",
            3100
        );

        adicionarPublicacao(
            4,
            "Navegar é preciso; viver não é preciso.",
            "/imagens/fp4.jpg",
            2750
        );

        adicionarPublicacao(
            5,
            "Tenho em mim todos os sonhos do mundo.",
            "/imagens/fp5.jpg",
            4200
        );

        carregarDados();
    }

    private void adicionarPublicacao(
        int id,
        String descricao,
        String imagem,
        int gostos
    ) {

        Publicacao publicacao = new Publicacao(
            id,
            fernandoPessoa,
            descricao,
            imagem
        );

        publicacao.setGostos(gostos);
        publicacoes.add(publicacao);
    }

    // --------------------------------------------------
    // CARREGAR DADOS GUARDADOS
    // --------------------------------------------------

    private synchronized void carregarDados() {

        if (!Files.exists(FICHEIRO_DADOS)) {
            return;
        }

        Properties dados = new Properties();

        try (InputStream input = Files.newInputStream(FICHEIRO_DADOS)) {

            dados.load(input);

            fernandoPessoa.setSeguidores(
                obterInteiro(dados, "seguidores", 85200)
            );

            seguindo = Boolean.parseBoolean(
                dados.getProperty("seguindo", "false")
            );

            String gostadas = dados.getProperty("gostadas", "");

            if (!gostadas.isBlank()) {

                for (String id : gostadas.split(",")) {

                    try {
                        publicacoesGostadas.add(Integer.parseInt(id.trim()));
                    } catch (NumberFormatException ignored) {
                    }
                }
            }

            // Recuperar gostos das publicações

            for (Publicacao publicacao : publicacoes) {

                int gostos = obterInteiro(
                    dados,
                    "gostos." + publicacao.getId(),
                    publicacao.getGostos()
                );

                publicacao.setGostos(gostos);
            }

            // Recuperar comentários

            for (Publicacao publicacao : publicacoes) {

                int idPublicacao = publicacao.getId();

                int quantidade = obterInteiro(
                    dados,
                    "comentarios." + idPublicacao + ".quantidade",
                    0
                );

                for (int i = 0; i < quantidade; i++) {

                    String prefixo =
                        "comentarios." + idPublicacao + "." + i;

                    int idComentario = obterInteiro(
                        dados,
                        prefixo + ".id",
                        proximoComentarioId
                    );

                    String textoCodificado =
                        dados.getProperty(prefixo + ".texto", "");

                    try {

                        byte[] bytes = Base64.getDecoder().decode(
                            textoCodificado
                        );

                        String texto = new String(
                            bytes,
                            StandardCharsets.UTF_8
                        );

                        Comentario comentario = new Comentario(
                            idComentario,
                            visitante,
                            texto
                        );

                        publicacao.adicionarComentario(comentario);

                        proximoComentarioId = Math.max(
                            proximoComentarioId,
                            idComentario + 1
                        );

                    } catch (IllegalArgumentException ignored) {
                        System.out.println(
                            "Não foi possível recuperar um comentário."
                        );
                    }
                }
            }

            System.out.println("Dados anteriores carregados!");

        } catch (IOException e) {

            System.out.println("Erro ao carregar os dados:");
            e.printStackTrace();
        }
    }

    // --------------------------------------------------
    // GUARDAR DADOS
    // --------------------------------------------------

    private synchronized void guardarDados() {

        Properties dados = new Properties();

        dados.setProperty(
            "seguidores",
            String.valueOf(fernandoPessoa.getSeguidores())
        );

        dados.setProperty(
            "seguindo",
            String.valueOf(seguindo)
        );

        // Guardar publicações gostadas

        StringBuilder gostadas = new StringBuilder();

        for (Integer id : publicacoesGostadas) {

            if (gostadas.length() > 0) {
                gostadas.append(",");
            }

            gostadas.append(id);
        }

        dados.setProperty("gostadas", gostadas.toString());

        // Guardar número de gostos e comentários

        for (Publicacao publicacao : publicacoes) {

            int idPublicacao = publicacao.getId();

            dados.setProperty(
                "gostos." + idPublicacao,
                String.valueOf(publicacao.getGostos())
            );

            List<Comentario> comentarios =
                publicacao.getComentarios();

            dados.setProperty(
                "comentarios." + idPublicacao + ".quantidade",
                String.valueOf(comentarios.size())
            );

            for (int i = 0; i < comentarios.size(); i++) {

                Comentario comentario = comentarios.get(i);

                String prefixo =
                    "comentarios." + idPublicacao + "." + i;

                String textoCodificado = Base64.getEncoder()
                    .encodeToString(
                        comentario.getTexto().getBytes(
                            StandardCharsets.UTF_8
                        )
                    );

                dados.setProperty(
                    prefixo + ".id",
                    String.valueOf(comentario.getId())
                );

                dados.setProperty(
                    prefixo + ".texto",
                    textoCodificado
                );
            }
        }

        try (OutputStream output =
                 Files.newOutputStream(FICHEIRO_DADOS)) {

            dados.store(
                output,
                "Dados do Instagram do Fernando Pessoa"
            );

        } catch (IOException e) {

            System.out.println("Erro ao guardar os dados:");
            e.printStackTrace();
        }
    }

    private int obterInteiro(
        Properties dados,
        String chave,
        int valorPadrao
    ) {

        try {
            return Integer.parseInt(
                dados.getProperty(chave, String.valueOf(valorPadrao))
            );
        } catch (NumberFormatException e) {
            return valorPadrao;
        }
    }

    // --------------------------------------------------
    // GETTERS
    // --------------------------------------------------

    public Perfil getPerfil() {
        return perfil;
    }

    public Utilizador getFernandoPessoa() {
        return fernandoPessoa;
    }

    public List<Publicacao> getPublicacoes() {
        return publicacoes;
    }

    public boolean isSeguindo() {
        return seguindo;
    }

    // --------------------------------------------------
    // SEGUIR / DEIXAR DE SEGUIR
    // --------------------------------------------------

    public synchronized boolean alternarSeguir() {

        if (seguindo) {

            fernandoPessoa.perderSeguidor();
            visitante.deixarDeSeguir();
            seguindo = false;

        } else {

            fernandoPessoa.ganharSeguidor();
            visitante.seguir();
            seguindo = true;
        }

        guardarDados();

        return seguindo;
    }

    // --------------------------------------------------
    // PROCURAR PUBLICAÇÃO
    // --------------------------------------------------

    public Publicacao procurarPublicacao(int id) {

        for (Publicacao publicacao : publicacoes) {

            if (publicacao.getId() == id) {
                return publicacao;
            }
        }

        return null;
    }

    // --------------------------------------------------
    // GOSTOS
    // --------------------------------------------------

    public synchronized boolean alternarGosto(int id) {

        Publicacao publicacao = procurarPublicacao(id);

        if (publicacao == null) {
            return false;
        }

        if (publicacoesGostadas.contains(id)) {

            publicacoesGostadas.remove(id);
            publicacao.retirarGosto();

            guardarDados();

            return false;

        } else {

            publicacoesGostadas.add(id);
            publicacao.gostar();

            guardarDados();

            return true;
        }
    }

    public boolean temGosto(int id) {
        return publicacoesGostadas.contains(id);
    }

    // --------------------------------------------------
    // COMENTÁRIOS
    // --------------------------------------------------

    public synchronized boolean comentarPublicacao(
        int id,
        String texto
    ) {

        Publicacao publicacao = procurarPublicacao(id);

        if (publicacao == null || texto == null || texto.isBlank()) {
            return false;
        }

        Comentario comentario = new Comentario(
            proximoComentarioId++,
            visitante,
            texto.trim()
        );

        publicacao.adicionarComentario(comentario);

        guardarDados();

        return true;
    }

    public void adicionarPublicacao(Publicacao publicacao) {
        publicacoes.add(publicacao);
        guardarDados();
    }
}
