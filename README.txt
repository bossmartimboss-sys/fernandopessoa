INSTAGRAM - FERNANDO PESSOA
==========================

REQUISITOS
- Java 25 (ou Java 17+)
- Visual Studio Code (opcional)
- Não precisa de Maven nem de JavaScript.

COMO EXECUTAR NO WINDOWS
1. Extrai a pasta fernandopessoainstagram-main.
2. Abre essa pasta no VS Code.
3. Abre o terminal na pasta que contém a pasta "src" e a pasta "site".
4. Compila:
   javac -d . src\*.java
5. Inicia:
   java fernandopessoainstagram.src.InstagramServer
6. Abre no navegador:
   http://localhost:8080

FUNCIONALIDADES
- Perfil e publicações de Fernando Pessoa.
- Gostos, comentários e seguidores guardados em dados-instagram.properties.
- Destaques independentes das publicações do feed.
- Mensagens privadas simuladas, com respostas automáticas inspiradas na obra de Fernando Pessoa.
- Histórico da conversa guardado em mensagens-instagram.properties.

NOTA
A conversa é uma simulação fictícia para um projeto escolar. Não é o Fernando Pessoa real nem um serviço de inteligência artificial.
Para parar o servidor, volta ao terminal e carrega em Ctrl+C.
