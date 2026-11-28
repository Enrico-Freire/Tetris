# Tetris

Jogo de Tetris desenvolvido em Java Swing, organizado em classes e compatível com Maven/NetBeans.

## Organização

- `Tetris`: inicialização da janela principal em tela cheia.
- `Board`: controla a partida, o tabuleiro, os comandos e a interface do jogo.
- `Shape`: representa as peças e suas rotações.
- `PieceGenerator`: gera peças conforme a dificuldade escolhida.
- `NextPiecePreview`: desenha a miniatura da próxima peça.
- `GameStats`: mantém pontuação, linhas e recordes independentes por dificuldade.
- `GameLayout`: centraliza dimensões e cálculos de layout.
- `GameTheme`: centraliza as cores da interface.
- `ControlsScreen`: desenha a tela de controles.

## Recursos

- Tabuleiro com 10 colunas e quantidade de linhas ajustada à altura da janela.
- Prévia da próxima peça e painel lateral com pontuação, recorde e linhas.
- Menu principal com as opções START, CONTROLES e SAIR.
- Tela de controles com opção para voltar ao menu principal.
- Menu de pausa com opções para continuar, voltar ao menu principal e sair.
- Confirmação de saída estilizada tanto no menu principal quanto no menu de pausa.
- Alternância entre tema escuro e tema claro pela tecla C, disponível no menu, na tela de controles e durante a partida.
- Animação de eliminação de linhas com efeito de brilho e varredura horizontal.
- Três níveis de dificuldade: Fácil, Médio e Difícil.
- Recordes separados por dificuldade e salvos entre execuções.
- Velocidade de queda: Fácil (480 ms), Médio (275 ms) e Difícil (155 ms).

## Como executar

Abra a pasta `Tetris` no NetBeans como projeto Maven e execute a classe principal `com.mycompany.tetris.Tetris`.

Requisito: JDK 21.


## Áudio do jogo

Os sons são carregados pela classe `com.mycompany.tetris.Sounds` a partir de
`src/main/resources/sounds/`. Os arquivos WAV incluídos são:

- `facil.wav`, `medio.wav` e `dificil.wav`: músicas suaves em loop por dificuldade;
- `tenso.wav`: música de alerta quando há blocos nas cinco fileiras superiores;
- `linha.wav`: efeito tocado quando começa a animação de remoção de linhas.

Para trocar uma faixa, substitua o WAV mantendo exatamente o mesmo nome.
