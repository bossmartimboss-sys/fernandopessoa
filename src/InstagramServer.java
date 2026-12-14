package fernandopessoainstagram.src;

import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpExchange;

import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;
import java.io.OutputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.Base64;

public class InstagramServer {

    private static final InstagramService instagram =
        new InstagramService();

    private static final Path FICHEIRO_MENSAGENS =
        Path.of("mensagens-instagram.properties");
    private static final List<MensagemChat> mensagens = new ArrayList<>();
    private static int proximoIdMensagem = 1;

    private static class MensagemChat {
        private final String autor;
        private final String texto;
        private MensagemChat(String autor, String texto) {
            this.autor = autor;
            this.texto = texto;
        }
    }

    static {
        carregarMensagens();
    }

    public static void main(String[] args) {

        try {

            HttpServer server = HttpServer.create(
                new InetSocketAddress(8080),
                0
            );

            server.createContext("/", InstagramServer::gerirPedido);

            server.start();

            System.out.println("Instagram iniciado!");
            System.out.println("Abre: http://localhost:8080");

        } catch (IOException e) {

            System.out.println("Erro ao iniciar o servidor!");
            e.printStackTrace();
        }
    }

    private static void gerirPedido(HttpExchange exchange)
        throws IOException {

        String caminho = exchange.getRequestURI().getPath();
        String metodo = exchange.getRequestMethod();

        try {

            // Página principal
            if (caminho.equals("/") && metodo.equals("GET")) {

                enviarHtml(exchange, gerarPaginaPrincipal());
                return;
            }

            // Página de Reels com vídeos sobre Fernando Pessoa
            if (caminho.equals("/reels") && metodo.equals("GET")) {
                enviarHtml(exchange, gerarPaginaReels());
                return;
            }

            // Caixa de mensagens
            if (caminho.equals("/mensagens") && metodo.equals("GET")) {
                enviarHtml(exchange, gerarPaginaMensagens());
                return;
            }

            if (caminho.equals("/mensagens") && metodo.equals("POST")) {
                Map<String, String> dados = lerFormulario(exchange);
                String texto = dados.getOrDefault("mensagem", "").trim();
                if (!texto.isBlank() && texto.length() <= 1000) {
                    synchronized (mensagens) {
                        mensagens.add(new MensagemChat("visitante", texto));
                        mensagens.add(new MensagemChat("fernando", gerarRespostaPessoa(texto)));
                        guardarMensagens();
                    }
                }
                redirecionar(exchange, "/mensagens");
                return;
            }

            // Destaques independentes das publicações
            if (caminho.equals("/destaque") && metodo.equals("GET")) {
                enviarHtml(exchange, gerarPaginaDestaque(obterId(exchange), obterParametro(exchange, "story", 1)));
                return;
            }

            // Página individual de uma publicação
            if (caminho.equals("/publicacao") && metodo.equals("GET")) {

                int id = obterId(exchange);

                Publicacao publicacao =
                    instagram.procurarPublicacao(id);

                if (publicacao == null) {
                    enviarHtml(exchange, paginaErro("Publicação não encontrada."));
                    return;
                }

                enviarHtml(exchange, gerarPaginaPublicacao(publicacao));
                return;
            }

            // Seguir ou deixar de seguir
            if (caminho.equals("/seguir") && metodo.equals("POST")) {

                instagram.alternarSeguir();
                redirecionar(exchange, "/");
                return;
            }

            // Gostar ou retirar gosto
            if (caminho.equals("/gostar") && metodo.equals("POST")) {

                int id = obterId(exchange);

                Publicacao publicacao =
                    instagram.procurarPublicacao(id);

                if (publicacao == null) {
                    enviarHtml(exchange, paginaErro("Publicação não encontrada."));
                    return;
                }

                instagram.alternarGosto(id);

                redirecionar(
                    exchange,
                    "/publicacao?id=" + id
                );

                return;
            }

            // Adicionar comentário
            if (caminho.equals("/comentar") && metodo.equals("POST")) {

                int id = obterId(exchange);

                Map<String, String> dados =
                    lerFormulario(exchange);

                String texto = dados.getOrDefault("comentario", "");

                boolean sucesso =
                    instagram.comentarPublicacao(id, texto);

                if (!sucesso) {

                    redirecionar(
                        exchange,
                        "/publicacao?id=" + id
                    );

                    return;
                }

                redirecionar(
                    exchange,
                    "/publicacao?id=" + id
                );

                return;
            }

            // Ficheiros estáticos: CSS e imagens
            if (caminho.startsWith("/imagens/")
                || caminho.equals("/style.css")) {

                enviarFicheiro(exchange, caminho);
                return;
            }

            enviarHtml(exchange, paginaErro("Página não encontrada."));

        } catch (Exception e) {

            e.printStackTrace();

            enviarHtml(
                exchange,
                paginaErro("Ocorreu um erro ao processar o pedido.")
            );
        }
    }

    // --------------------------------------------------
    // GERAR PÁGINA PRINCIPAL
    // --------------------------------------------------

    private static String gerarPaginaPrincipal() {

        Perfil perfil = instagram.getPerfil();
        Utilizador utilizador = perfil.getUtilizador();

        StringBuilder html = new StringBuilder();

        html.append("""
            <!DOCTYPE html>
            <html lang="pt">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Instagram - Fernando Pessoa</title>
                <link rel="stylesheet" href="/style.css">
            </head>
            <body>

            <aside class="sidebar">

                <h1 class="logo">Instagram</h1>

                <nav>
                    <a href="/" class="menu-item"><span>⌂</span> Início</a>
                    <a href="/" class="menu-item"><span>⌕</span> Pesquisa</a>
                    <a href="/" class="menu-item"><span>◎</span> Explorar</a>
                    <a href="/reels" class="menu-item"><span>▶</span> Reels</a>
                    <a href="/mensagens" class="menu-item"><span>✉</span> Mensagens</a>
                    <a href="/" class="menu-item"><span>♡</span> Notificações</a>

                    <a href="/" class="menu-item">
                        <img class="small-avatar" src="PROFILE_IMAGE" alt="Fernando Pessoa">
                        Perfil
                    </a>
                </nav>

                <div class="bottom-menu">
                    <a href="/" class="menu-item">☰ Mais</a>
                </div>

            </aside>

            <main class="main-content">

                <section class="profile">

                    <div class="profile-photo">
                        <img src="PROFILE_IMAGE" alt="Fernando Pessoa">
                    </div>

                    <div class="profile-info">

                        <div class="username-row">

                            <h2>USERNAME</h2>

                            <span class="verified">✔</span>

                            <form action="/seguir" method="POST">
                                <button class="follow-btn" type="submit">
                                    FOLLOW_TEXT
                                </button>
                            </form>

                            <a href="/mensagens" class="message-btn">
                                Enviar mensagem
                            </a>

                            <button class="more-btn" type="button">•••</button>

                        </div>

                        <div class="statistics">

                            <span>
                                <strong>POST_COUNT</strong> publicações
                            </span>

                            <span>
                                <strong>FOLLOWER_COUNT</strong> seguidores
                            </span>

                            <span>
                                <strong>FOLLOWING_COUNT</strong> a seguir
                            </span>

                        </div>

                        <div class="biography">

                            <strong>NAME</strong>

                            <span class="category">Escritor(a)</span>

                            BIOGRAPHY

                            <a href="https://www.fernandopessoa.pt" target="_blank">
                                #Literatura #Poesia #FernandoPessoa
                            </a>

                        </div>

                    </div>

                </section>

                <section class="highlights">
                    <a class="highlight" href="/destaque?id=1">
                        <div class="highlight-circle"><img src="/imagens/fp1.jpg" alt="Obras de Fernando Pessoa"></div><p>Obras</p>
                    </a>
                    <a class="highlight" href="/destaque?id=2">
                        <div class="highlight-circle"><img src="/imagens/fp2.jpg" alt="Heterónimos"></div><p>Heterónimos</p>
                    </a>
                    <a class="highlight" href="/destaque?id=3">
                        <div class="highlight-circle"><img src="/imagens/fp3.jpg" alt="Poemas"></div><p>Poemas</p>
                    </a>
                    <a class="highlight" href="/destaque?id=4">
                        <div class="highlight-circle"><img src="/imagens/fp4.jpg" alt="Lisboa"></div><p>Lisboa</p>
                    </a>
                </section>

                <div class="profile-tabs">
                    <div class="tab active">▦ PUBLICAÇÕES</div>
                    <a class="tab" href="/reels">▶ REELS</a>
                    <div class="tab">▣ IDENTIFICADOS</div>
                </div>

                <section class="posts-grid">
                    POSTS
                </section>

                <footer>
                    Sobre · Ajuda · Privacidade · Termos · Português
                    <p>© 2026 INSTAGRAM - PROJETO ESCOLAR</p>
                </footer>

            </main>

            </body>
            </html>
            """);

        String resultado = html.toString();

        resultado = resultado.replace("PROFILE_IMAGE",
            escapar(perfil.getFotoPerfil()));

        resultado = resultado.replace("USERNAME",
            escapar(utilizador.getUsername()));

        resultado = resultado.replace("EMAIL",
            escapar(utilizador.getEmail()));

        resultado = resultado.replace("FOLLOW_TEXT",
            instagram.isSeguindo() ? "A seguir" : "Seguir");

        resultado = resultado.replace("POST_COUNT",
            String.valueOf(instagram.getPublicacoes().size()));

        resultado = resultado.replace("FOLLOWER_COUNT",
            formatarNumero(utilizador.getSeguidores()));

        resultado = resultado.replace("FOLLOWING_COUNT",
            formatarNumero(utilizador.getASeguir()));

        resultado = resultado.replace("NAME",
            escapar(utilizador.getNome()));

        resultado = resultado.replace("BIOGRAPHY",
            escapar(perfil.getBiografia()).replace("\n", "<br>"));

        resultado = resultado.replace("POSTS",
            gerarGrelhaPublicacoes());

        return resultado;
    }

    // --------------------------------------------------
    // GERAR GRELHA DE PUBLICAÇÕES
    // --------------------------------------------------

    private static String gerarGrelhaPublicacoes() {

        StringBuilder html = new StringBuilder();

        for (Publicacao publicacao : instagram.getPublicacoes()) {

            html.append("""
                <a class="post" href="/publicacao?id=ID">
                    <img src="IMAGE" alt="Publicação">
                    <div class="post-overlay">
                        <span>♡ LIKES gostos</span>
                        <span>💬 COMMENTS</span>
                    </div>
                </a>
                """.replace("ID", String.valueOf(publicacao.getId()))
                   .replace("IMAGE", escapar(publicacao.getImagemUrl()))
                   .replace("LIKES", formatarNumero(publicacao.getGostos()))
                   .replace("COMMENTS",
                       String.valueOf(publicacao.getComentarios().size())));
        }

        return html.toString();
    }

    // --------------------------------------------------
    // GERAR PÁGINA INDIVIDUAL DA PUBLICAÇÃO
    // --------------------------------------------------

    private static String gerarPaginaPublicacao(Publicacao publicacao) {

        Perfil perfil = instagram.getPerfil();

        StringBuilder comentarios = new StringBuilder();

        for (Comentario comentario : publicacao.getComentarios()) {

            comentarios.append("""
                <div class="comment">
                    <strong>USERNAME</strong>
                    <span>TEXT</span>
                </div>
                """.replace("USERNAME",
                    escapar(comentario.getAutor().getUsername()))
                   .replace("TEXT",
                    escapar(comentario.getTexto())));
        }

        if (comentarios.isEmpty()) {
            comentarios.append("<p class=\"empty-comments\">Ainda não existem comentários.</p>");
        }

        String textoGosto = instagram.temGosto(publicacao.getId())
            ? "♥"
            : "♡";

        String textoBotao = instagram.temGosto(publicacao.getId())
            ? "Retirar gosto"
            : "Gostar";

        return """
            <!DOCTYPE html>
            <html lang="pt">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Publicação - Instagram</title>
                <link rel="stylesheet" href="/style.css">
            </head>

            <body class="post-page">

                <a href="/" class="back-link">← Voltar ao perfil</a>

                <main class="single-post">

                    <div class="single-post-image">
                        <img src="IMAGE" alt="Publicação de Fernando Pessoa">
                    </div>

                    <div class="single-post-details">

                        <div class="modal-user">
                            <img class="small-avatar" src="PROFILE_IMAGE" alt="Fernando Pessoa">
                            <strong>USERNAME</strong>
                            <span class="verified">✔</span>
                        </div>

                        <div class="post-description">
                            <strong>USERNAME</strong>
                            <span>DESCRIPTION</span>
                        </div>

                        <div class="comments-list">
                            COMMENTS
                        </div>

                        <div class="post-interactions">

                            <form action="/gostar?id=POST_ID" method="POST">
                                <button class="like-button" type="submit">
                                    LIKE_SYMBOL
                                </button>
                            </form>

                            <strong>LIKE_COUNT gostos</strong>

                            <span class="like-status">LIKE_TEXT</span>

                        </div>

                        <form class="comment-form"
                              action="/comentar?id=POST_ID"
                              method="POST">

                            <input
                                type="text"
                                name="comentario"
                                placeholder="Adiciona um comentário..."
                                maxlength="500"
                                required
                            >

                            <button type="submit">Publicar</button>

                        </form>

                    </div>

                </main>

            </body>
            </html>
            """
            .replace("PROFILE_IMAGE", escapar(perfil.getFotoPerfil()))
            .replace("IMAGE", escapar(publicacao.getImagemUrl()))
            .replace("USERNAME", escapar(perfil.getUtilizador().getUsername()))
            .replace("DESCRIPTION", escapar(publicacao.getDescricao()))
            .replace("COMMENTS", comentarios.toString())
            .replace("POST_ID", String.valueOf(publicacao.getId()))
            .replace("LIKE_SYMBOL", textoGosto)
            .replace("LIKE_COUNT", formatarNumero(publicacao.getGostos()))
            .replace("LIKE_TEXT", textoBotao);
    }


    // --------------------------------------------------
    // MENSAGENS PRIVADAS (SIMULAÇÃO FICTÍCIA)
    // --------------------------------------------------

    private static void carregarMensagens() {
        if (!Files.exists(FICHEIRO_MENSAGENS)) return;
        Properties dados = new Properties();
        try (var in = Files.newInputStream(FICHEIRO_MENSAGENS)) {
            dados.load(in);
            int quantidade = Integer.parseInt(dados.getProperty("quantidade", "0"));
            for (int i = 0; i < quantidade; i++) {
                String autor = dados.getProperty("mensagem." + i + ".autor", "visitante");
                String codificado = dados.getProperty("mensagem." + i + ".texto", "");
                String texto = new String(Base64.getDecoder().decode(codificado), StandardCharsets.UTF_8);
                mensagens.add(new MensagemChat(autor, texto));
            }
            proximoIdMensagem = quantidade + 1;
        } catch (Exception e) {
            System.out.println("Não foi possível carregar o histórico de mensagens.");
        }
    }

    private static void guardarMensagens() {
        Properties dados = new Properties();
        dados.setProperty("quantidade", String.valueOf(mensagens.size()));
        for (int i = 0; i < mensagens.size(); i++) {
            MensagemChat m = mensagens.get(i);
            dados.setProperty("mensagem." + i + ".autor", m.autor);
            dados.setProperty("mensagem." + i + ".texto",
                Base64.getEncoder().encodeToString(m.texto.getBytes(StandardCharsets.UTF_8)));
        }
        try (OutputStream out = Files.newOutputStream(FICHEIRO_MENSAGENS)) {
            dados.store(out, "Conversa fictícia do projeto Instagram");
        } catch (IOException e) {
            System.out.println("Erro ao guardar mensagens.");
        }
    }

    private static String gerarRespostaPessoa(String texto) {
        String t = texto.toLowerCase(java.util.Locale.ROOT);
        if (t.contains("olá") || t.contains("ola") || t.contains("bom dia") || t.contains("boa tarde"))
            return "Saúdo-te, meu caro. É sempre curioso encontrar outra consciência disposta a conversar.";
        if (t.contains("poema") || t.contains("poesia") || t.contains("escrever"))
            return "A poesia nasce, tantas vezes, daquilo que sentimos sem conseguir explicar. Escreve, mesmo quando julgues não ter palavras.";
        if (t.contains("sonho"))
            return "Tenho em mim todos os sonhos do mundo — e talvez seja esse o nosso maior destino: sonhar para além do que somos.";
        if (t.contains("amor"))
            return "O amor é uma experiência que nos transforma. Às vezes amamos a pessoa; outras vezes, a ideia que dela construímos.";
        if (t.contains("lisboa"))
            return "Lisboa é feita de luz, ruas antigas e uma saudade que parece morar em cada esquina. Há cidades que também pensam.";
        if (t.contains("heterónimo") || t.contains("heteronimo") || t.contains("álvaro") || t.contains("alvaro") || t.contains("ricardo") || t.contains("caneiro"))
            return "Cada heterónimo é uma maneira diferente de sentir e olhar o mundo. Talvez sejamos todos feitos de várias vozes.";
        if (t.contains("obrigad"))
            return "Não tens de agradecer. Uma conversa vale sobretudo pelo que nos faz pensar.";
        if (t.contains("quem és") || t.contains("quem es"))
            return "Sou uma voz literária inspirada em Fernando Pessoa, neste pequeno mundo digital criado para o teu projeto.";
        if (t.contains("vida"))
            return "Viver é uma arte incerta. Por vezes, pensar demasiado sobre a vida impede-nos de simplesmente a viver.";
        String[] respostas = {
            "Interessante pensamento. Talvez a resposta esteja menos no mundo e mais na forma como o sentimos.",
            "Diz-me mais. Gosto de conversas que deixam espaço para a imaginação.",
            "Talvez não exista uma única verdade. Cada pessoa observa o mundo a partir da sua própria janela.",
            "Há ideias que merecem tempo. Vou ficar a pensar no que disseste."
        };
        return respostas[(mensagens.size() / 2) % respostas.length];
    }

    private static String gerarPaginaMensagens() {
        StringBuilder conversa = new StringBuilder();
        synchronized (mensagens) {
            for (MensagemChat m : mensagens) {
                conversa.append("<div class=\"chat-message ")
                    .append(m.autor.equals("visitante") ? "mine" : "theirs")
                    .append("\"><span>")
                    .append(m.autor.equals("visitante") ? "Tu" : "fernandopessoa")
                    .append("</span><p>").append(escapar(m.texto)).append("</p></div>");
            }
        }
        if (conversa.length() == 0) {
            conversa.append("<div class=\"chat-welcome\"><h2>Olá, viajante.</h2><p>Que pensamentos te trazem até aqui? Escreve-me.</p></div>");
        }
        return """
            <!DOCTYPE html><html lang="pt"><head><meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Mensagens - Fernando Pessoa</title><link rel="stylesheet" href="/style.css"></head>
            <body class="chat-page"><a href="/" class="back-link">← Voltar ao perfil</a>
            <main class="chat-shell"><header class="chat-header">
            <img src="/imagens/fp6.jpg" alt="Fernando Pessoa"><div><strong>fernandopessoa</strong>
            <small>Ativo agora · conversa fictícia</small></div></header>
            <section class="chat-history">CHAT</section>
            <form class="chat-form" action="/mensagens" method="POST">
            <input type="text" name="mensagem" maxlength="1000" placeholder="Enviar mensagem..." required>
            <button type="submit">Enviar</button></form>
            <p class="chat-disclaimer">Projeto escolar: respostas automáticas fictícias inspiradas na obra de Fernando Pessoa.</p>
            </main></body></html>
            """.replace("CHAT", conversa.toString());
    }

    // --------------------------------------------------
    // DESTAQUES COM CONTEÚDO PRÓPRIO, SEPARADO DO FEED
    // --------------------------------------------------

    private static String gerarPaginaDestaque(int id, int story) {
        String[] nomes = {"", "Obras", "Heterónimos", "Poemas", "Lisboa"};
        String[] introducoes = {"",
            "Livros, projetos e ideias que marcaram a escrita de Fernando Pessoa.",
            "As diferentes vozes que Pessoa criou para pensar e escrever o mundo.",
            "Versos sobre identidade, sonhos, inquietação e a condição humana.",
            "A cidade onde Pessoa viveu, caminhou e encontrou matéria para a sua literatura."};
        String[][] titulos = {
            {},
            {"Mensagem: Portugal em poema", "O Livro do Desassossego", "O Guardador de Rebanhos"},
            {"Alberto Caeiro: olhar a natureza", "Ricardo Reis: a serenidade clássica", "Álvaro de Campos: a modernidade"},
            {"Autopsicografia", "Tabacaria", "O olhar de Caeiro"},
            {"O Chiado", "A Brasileira", "A Baixa e o Tejo"}
        };
        String[][] textos = {
            {},
            {"Publicado em 1934, Mensagem é uma obra de poemas sobre a história, os símbolos e o destino de Portugal.",
             "Atribuído a Bernardo Soares, é uma obra fragmentária feita de pensamentos, observações e reflexões sobre o quotidiano.",
             "A obra atribuída a Alberto Caeiro celebra a natureza e a experiência direta das coisas, sem complicações."},
            {"Caeiro procura ver as coisas como elas são. A sua poesia valoriza a natureza, os sentidos e a simplicidade.",
             "Reis escreve com disciplina formal e influência clássica. Os seus versos refletem sobre o tempo, o destino e a serenidade.",
             "Campos é a voz da intensidade, das máquinas, da cidade e das emoções levadas ao limite."},
            {"Neste poema, Pessoa reflete sobre a criação poética e sobre a distância entre sentir e escrever.",
             "Neste poema de Álvaro de Campos, uma tabacaria de Lisboa torna-se ponto de partida para pensar a identidade e a existência.",
             "Caeiro convida-nos a olhar para o mundo sem procurar significados escondidos em tudo o que vemos."},
            {"O Chiado era um centro da vida cultural lisboeta e fazia parte dos percursos quotidianos de Pessoa.",
             "A Brasileira, no Chiado, tornou-se um dos lugares mais associados à memória pública do poeta.",
             "A Baixa e o Tejo fazem parte da paisagem de Lisboa que Pessoa conheceu e transformou em literatura."}
        };
        String[][] imagens = {
            {},
            {"/imagens/fp1.jpg", "/imagens/fp5.jpg", "/imagens/fp3.jpg"},
            {"/imagens/fp2.jpg", "/imagens/fp4.jpg", "/imagens/fp5.jpg"},
            {"/imagens/fp3.jpg", "/imagens/fp1.jpg", "/imagens/fp2.jpg"},
            {"/imagens/fp4.jpg", "/imagens/fp6.jpg", "/imagens/fp5.jpg"}
        };

        if (id < 1 || id > 4) return paginaErro("Destaque não encontrado.");
        int total = titulos[id].length;
        if (story < 1) story = 1;
        if (story > total) story = total;

        StringBuilder progresso = new StringBuilder();
        for (int i = 1; i <= total; i++) {
            progresso.append("<span class=\"story-progress-segment ")
                .append(i <= story ? "seen" : "").append("\"></span>");
        }

        String anterior = story > 1
            ? "/destaque?id=" + id + "&story=" + (story - 1)
            : "/destaque?id=" + id + "&story=" + total;
        String seguinte = story < total
            ? "/destaque?id=" + id + "&story=" + (story + 1)
            : (id < 4 ? "/destaque?id=" + (id + 1) + "&story=1" : "/");

        String html = """
            <!DOCTYPE html><html lang="pt"><head><meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>STORY_TITLE · Fernando Pessoa</title>
            <link rel="stylesheet" href="/style.css"></head>
            <body class="story-viewer-page">
              <a class="story-close" href="/" aria-label="Fechar">×</a>
              <main class="story-viewer">
                <img class="story-background" src="STORY_IMAGE" alt="">
                <div class="story-shade"></div>
                <header class="story-top">
                  <div class="story-progress">PROGRESS</div>
                  <div class="story-account">
                    <img src="/imagens/fp6.jpg" alt="Fernando Pessoa">
                    <div><strong>fernandopessoa</strong><small>DESTAQUE · STORY_NUMBER/3</small></div>
                    <span class="story-category">HIGHLIGHT_NAME</span>
                  </div>
                </header>
                <a class="story-hit story-hit-left" href="PREVIOUS" aria-label="História anterior"></a>
                <a class="story-hit story-hit-right" href="NEXT" aria-label="História seguinte"></a>
                <section class="story-copy">
                  <span>FERNANDO PESSOA</span>
                  <h1>STORY_TITLE</h1>
                  <p>STORY_TEXT</p>
                </section>
                <footer class="story-footer"><span>Uma pequena viagem pela vida e obra do poeta</span>
                  <a href="NEXT">Continuar →</a></footer>
              </main>
              <nav class="story-side-nav">
                <a href="PREVIOUS">‹</a><a href="NEXT">›</a>
              </nav>
            </body></html>
            """;
        return html.replace("STORY_TITLE", escapar(titulos[id][story - 1]))
            .replace("STORY_IMAGE", imagens[id][story - 1])
            .replace("PROGRESS", progresso.toString())
            .replace("STORY_NUMBER", String.valueOf(story))
            .replace("HIGHLIGHT_NAME", escapar(nomes[id]))
            .replace("STORY_TEXT", escapar(textos[id][story - 1]))
            .replace("PREVIOUS", anterior)
            .replace("NEXT", seguinte);
    }

    // --------------------------------------------------
    // REELS: VÍDEOS SOBRE A VIDA E A OBRA DE PESSOA
    // --------------------------------------------------

    private static String gerarPaginaReels() {
        return """
            <!DOCTYPE html><html lang="pt"><head><meta charset="UTF-8">
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <title>Reels - Fernando Pessoa</title><link rel="stylesheet" href="/style.css"></head>
            <body class="reels-page"><a href="/" class="back-link">← Voltar ao perfil</a>
            <main class="reels-shell">
                <header class="reels-heading"><span>▶ REELS</span><h1>Fernando Pessoa em vídeo</h1>
                <p>Pequenos vídeos para conhecer a vida, os heterónimos e a poesia de Fernando Pessoa.</p></header>
                <section class="reels-grid">
                    <article class="reel-card"><div class="reel-video"><iframe src="https://www.youtube-nocookie.com/embed/SZFR4F5uTBO" title="Fernando Pessoa - biografia, RTP Zig Zag" loading="lazy" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe></div><div class="reel-caption"><strong>Fernando Pessoa: biografia</strong><p>Uma introdução à vida do poeta, às suas ideias e aos primeiros heterónimos. Vídeo educativo da RTP Zig Zag.</p><a href="https://www.youtube.com/watch?v=SZFR4F5uTBO" target="_blank" rel="noopener">Ver no YouTube ↗</a></div></article>
                    <article class="reel-card"><div class="reel-video"><iframe src="https://www.youtube-nocookie.com/embed/VvxRnuE59K8" title="Will the real Fernando please stand up? TED-Ed" loading="lazy" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe></div><div class="reel-caption"><strong>Quem foi Fernando Pessoa?</strong><p>Uma animação sobre o poeta que criou várias identidades literárias e deu voz a diferentes maneiras de ver o mundo. TED-Ed, em inglês.</p><a href="https://www.youtube.com/watch?v=VvxRnuE59K8" target="_blank" rel="noopener">Ver no YouTube ↗</a></div></article>
                    <article class="reel-card"><div class="reel-video"><iframe src="https://www.youtube-nocookie.com/embed/1XDzFQQwG3k" title="Fernando Pessoa por João Villaret - O Guardador de Rebanhos" loading="lazy" allow="accelerometer; autoplay; clipboard-write; encrypted-media; gyroscope; picture-in-picture; web-share" allowfullscreen></iframe></div><div class="reel-caption"><strong>O Guardador de Rebanhos</strong><p>Uma interpretação de poemas de Alberto Caeiro, um dos heterónimos mais conhecidos de Pessoa.</p><a href="https://www.youtube.com/watch?v=1XDzFQQwG3k" target="_blank" rel="noopener">Ver no YouTube ↗</a></div></article>
                </section>
                <p class="reels-note">Os vídeos são alojados no YouTube e reproduzidos aqui através do leitor incorporado. É necessária ligação à Internet.</p>
            </main></body></html>
            """;
    }

    // --------------------------------------------------
    // PÁGINA DE ERRO
    // --------------------------------------------------

    private static String paginaErro(String mensagem) {

        return """
            <!DOCTYPE html>
            <html lang="pt">
            <head>
                <meta charset="UTF-8">
                <title>Erro</title>
                <link rel="stylesheet" href="/style.css">
            </head>
            <body class="error-page">
                <h1>Instagram</h1>
                <p>MESSAGE</p>
                <a href="/">Voltar ao perfil</a>
            </body>
            </html>
            """.replace("MESSAGE", escapar(mensagem));
    }

    // --------------------------------------------------
    // LER FORMULÁRIOS
    // --------------------------------------------------

    private static Map<String, String> lerFormulario(
        HttpExchange exchange
    ) throws IOException {

        String corpo = new String(
            exchange.getRequestBody().readAllBytes(),
            StandardCharsets.UTF_8
        );

        Map<String, String> dados = new HashMap<>();

        if (corpo.isBlank()) {
            return dados;
        }

        for (String parte : corpo.split("&")) {

            String[] campo = parte.split("=", 2);

            if (campo.length == 2) {

                String chave = URLDecoder.decode(
                    campo[0],
                    StandardCharsets.UTF_8
                );

                String valor = URLDecoder.decode(
                    campo[1],
                    StandardCharsets.UTF_8
                );

                dados.put(chave, valor);
            }
        }

        return dados;
    }

    // --------------------------------------------------
    // OBTER ID DA URL
    // --------------------------------------------------

    private static int obterId(HttpExchange exchange) {

        String query = exchange.getRequestURI().getRawQuery();

        if (query == null) {
            return -1;
        }

        for (String parte : query.split("&")) {

            String[] campo = parte.split("=", 2);

            if (campo.length == 2 && campo[0].equals("id")) {

                try {
                    return Integer.parseInt(campo[1]);
                } catch (NumberFormatException e) {
                    return -1;
                }
            }
        }

        return -1;
    }

    private static int obterParametro(HttpExchange exchange, String nome, int valorPorDefeito) {
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null) return valorPorDefeito;
        for (String parte : query.split("&")) {
            String[] campo = parte.split("=", 2);
            if (campo.length == 2 && campo[0].equals(nome)) {
                try { return Integer.parseInt(campo[1]); }
                catch (NumberFormatException e) { return valorPorDefeito; }
            }
        }
        return valorPorDefeito;
    }

    // --------------------------------------------------
    // REDIRECIONAR
    // --------------------------------------------------

    private static void redirecionar(
        HttpExchange exchange,
        String destino
    ) throws IOException {

        exchange.getResponseHeaders().set("Location", destino);
        exchange.sendResponseHeaders(303, -1);
        exchange.close();
    }

    // --------------------------------------------------
    // ENVIAR HTML
    // --------------------------------------------------

    private static void enviarHtml(
        HttpExchange exchange,
        String html
    ) throws IOException {

        byte[] dados = html.getBytes(StandardCharsets.UTF_8);

        exchange.getResponseHeaders().set(
            "Content-Type",
            "text/html; charset=UTF-8"
        );

        exchange.sendResponseHeaders(200, dados.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(dados);
        }
    }

    // --------------------------------------------------
    // ENVIAR FICHEIROS
    // --------------------------------------------------

    private static void enviarFicheiro(
        HttpExchange exchange,
        String caminho
    ) throws IOException {

        Path base = Path.of("site").toAbsolutePath().normalize();

        Path ficheiro = base.resolve(
            caminho.substring(1)
        ).normalize();

        if (!ficheiro.startsWith(base)
            || !Files.isRegularFile(ficheiro)) {

            enviarHtml(
                exchange,
                paginaErro("Ficheiro não encontrado.")
            );

            return;
        }

        String tipo = "application/octet-stream";

        if (caminho.endsWith(".css")) {
            tipo = "text/css; charset=UTF-8";
        } else if (caminho.endsWith(".jpg")
                || caminho.endsWith(".jpeg")) {
            tipo = "image/jpeg";
        } else if (caminho.endsWith(".png")) {
            tipo = "image/png";
        } else if (caminho.endsWith(".webp")) {
            tipo = "image/webp";
        }

        byte[] dados = Files.readAllBytes(ficheiro);

        exchange.getResponseHeaders().set("Content-Type", tipo);
        exchange.sendResponseHeaders(200, dados.length);

        try (OutputStream os = exchange.getResponseBody()) {
            os.write(dados);
        }
    }

    // --------------------------------------------------
    // FORMATAR NÚMEROS
    // --------------------------------------------------

    private static String formatarNumero(int numero) {
        return String.format(
            java.util.Locale.forLanguageTag("pt-PT"),
            "%,d",
            numero
        ).replace(',', ' ');
    }

    // --------------------------------------------------
    // ESCAPAR HTML
    // --------------------------------------------------

    private static String escapar(String texto) {

        if (texto == null) {
            return "";
        }

        return texto
            .replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
            .replace("\"", "&quot;")
            .replace("'", "&#39;");
    }
}