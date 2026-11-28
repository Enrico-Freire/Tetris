# 🟦 Tetris

`Game Development | Java • Java Swing • Maven`

O Tetris é um jogo de quebra-cabeça desenvolvido em Java Swing, no qual o jogador deve organizar peças que caem pelo tabuleiro, formando linhas completas para eliminá-las e aumentar sua pontuação.

O projeto foi desenvolvido utilizando programação orientada a objetos, com organização em classes e compatibilidade com Maven e NetBeans.

---

### 🎮 Sobre o Projeto

O Tetris apresenta uma interface gráfica com diferentes menus, níveis de dificuldade e funcionalidades que proporcionam uma experiência interativa ao jogador.

O jogo possui um tabuleiro com 10 colunas e quantidade de linhas ajustada à altura da janela, além de um painel lateral que apresenta informações da partida.

---

### ✨ Funcionalidades

- **Menu principal:** opções START, CONTROLES e SAIR.
- **Sistema de controles:** tela dedicada à apresentação dos comandos, com opção para retornar ao menu principal.
- **Sistema de pausa:** menu com opções para continuar, voltar ao menu principal e sair.
- **Confirmação de saída:** confirmação estilizada tanto no menu principal quanto no menu de pausa.
- **Temas:** alternância entre tema escuro e claro pela tecla `C`, disponível no menu, na tela de controles e durante a partida.
- **Animação de linhas:** efeito de brilho e varredura horizontal durante a eliminação de linhas.
- **Níveis de dificuldade:** três opções disponíveis: Fácil, Médio e Difícil.
- **Prévia de peças:** visualização da próxima peça antes de sua entrada no tabuleiro.
- **Painel de informações:** exibição da pontuação, recorde e quantidade de linhas eliminadas.
- **Sistema de recordes:** pontuações independentes por dificuldade e salvas entre execuções.
- **Velocidade de queda:** variação de acordo com a dificuldade escolhida.

---

### 💻 Linguagens e Tecnologias

- **Java** — Linguagem utilizada no desenvolvimento da lógica e das funcionalidades do jogo.
- **Java Swing** — Biblioteca utilizada para criação da interface gráfica.
- **Maven** — Gerenciamento e organização do projeto.
- **NetBeans** — Ambiente de desenvolvimento compatível com o projeto.
- **JDK 21** — Versão necessária para executar o jogo.

---

### 📂 Organização do Projeto

- `Tetris` — Inicialização da janela principal em tela cheia.
- `Board` — Controla a partida, o tabuleiro, os comandos e a interface do jogo.
- `Shape` — Representa as peças e suas rotações.
- `PieceGenerator` — Gera peças conforme a dificuldade escolhida.
- `NextPiecePreview` — Desenha a miniatura da próxima peça.
- `GameStats` — Mantém pontuação, linhas e recordes independentes por dificuldade.
- `GameLayout` — Centraliza dimensões e cálculos de layout.
- `GameTheme` — Centraliza as cores da interface.
- `ControlsScreen` — Desenha a tela de controles.

---

### ⚙️ Níveis de Dificuldade

O jogo possui três níveis de dificuldade, cada um com uma velocidade de queda diferente:

| Dificuldade | Velocidade |
|---|---:|
| Fácil | 480 ms |
| Médio | 275 ms |
| Difícil | 155 ms |

---

### 🔊 Áudio do Jogo

Os sons são carregados pela classe `com.mycompany.tetris.Sounds`, a partir do diretório `src/main/resources/sounds/`.

Arquivos de áudio utilizados:

- `facil.wav` — Música suave em loop para a dificuldade Fácil.
- `medio.wav` — Música suave em loop para a dificuldade Média.
- `dificil.wav` — Música suave em loop para a dificuldade Difícil.
- `tenso.wav` — Música de alerta quando há blocos nas cinco fileiras superiores.
- `linha.wav` — Efeito sonoro reproduzido quando começa a animação de remoção de linhas.

Para trocar uma faixa, basta substituir o arquivo WAV, mantendo exatamente o mesmo nome.

---

### 🚀 Como Executar

1. Abra a pasta `Tetris` no NetBeans como um projeto Maven.
2. Certifique-se de possuir o JDK 21 instalado.
3. Execute a classe principal `com.mycompany.tetris.Tetris`.

**Requisito:** JDK 21.

---

### 📌 Objetivo

Desenvolver um jogo utilizando Java Swing, aplicando conceitos de programação orientada a objetos, organização em classes, criação de interfaces gráficas e desenvolvimento de funcionalidades interativas.
