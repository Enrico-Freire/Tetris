package com.mycompany.tetris;
import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.Rectangle;
import java.util.Random;
import java.util.ArrayList;
import java.util.List;
class Board extends JPanel implements ActionListener {
    private final int BOARD_WIDTH = GameLayout.BOARD_COLUMNS;
    private int BOARD_HEIGHT = GameLayout.BOARD_ROWS;
    private final int SQUARE_SIZE = GameLayout.CELL_SIZE;
    private Timer timer;
    private boolean isFallingFinished = false;
    private boolean isStarted = false;
    private boolean inMenu = true;
    private boolean showingControls = false;
    private boolean showingOptions = false;
    private boolean controlsFromOptions = false;
    private boolean isPaused = false;
    // Variáveis da animação
    private boolean clearingLines = false;
    private int clearAnimationFrame = 0;
    private Timer clearTimer;
    private List<Integer> linesToClear = new ArrayList<>();
    private final GameStats stats = new GameStats();
    private final Sounds sounds = new Sounds();
    private int curX = 0;
    private int curY = 0;
    private Shape curPiece;
    private Shape nextPiece;
    private final PieceGenerator pieceGenerator = new PieceGenerator();
    private Shape.Tetrominoes[] board;
    // Elementos de Interface
    private JButton btnStart;
    private JButton btnRestart;
    private JButton btnResume;
    private JButton btnMainMenu;
    private JButton btnExit;
    private JButton btnOptions;
    private JButton btnOptionsControls;
    private JSlider sliderVolume;
    private JLabel labelVolume;
    private JButton btnMenuExit;
    private JButton btnBack;
    private JRadioButton rbFacil;
    private JRadioButton rbMedio;
    private JRadioButton rbDificil;
    private ButtonGroup groupDificuldade;
    private Random randomGenerator = new Random();
    // Configurações de Dificuldade
    private int delayAtual = 500;
    public Board() {
        // O tabuleiro mantém seu tamanho original; o espaço extra fica
        // reservado ao painel lateral de informações.
        setPreferredSize(new Dimension(1280, 800));
        setFocusable(true);
        curPiece = new Shape();
        timer = new Timer(delayAtual, this);
        board = new Shape.Tetrominoes[BOARD_WIDTH * BOARD_HEIGHT];
        addKeyListener(new TAdapter());
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                updateBoardHeight();
            }
        });
        clearBoard();
        setLayout(null);
        // Rádios de Dificuldade
        rbFacil = new JRadioButton("Fácil");
        rbFacil.setBounds(boardLeft() + 40, 220, 65, 30);
        configurarRadioDificuldade(rbFacil);
        rbFacil.setSelected(true);
        rbMedio = new JRadioButton("Médio");
        rbMedio.setBounds(boardLeft() + 110, 220, 70, 30);
        configurarRadioDificuldade(rbMedio);
        rbDificil = new JRadioButton("Difícil");
        rbDificil.setBounds(boardLeft() + 185, 220, 70, 30);
        configurarRadioDificuldade(rbDificil);
        groupDificuldade = new ButtonGroup();
        groupDificuldade.add(rbFacil);
        groupDificuldade.add(rbMedio);
        groupDificuldade.add(rbDificil);
        rbFacil.addActionListener(e -> atualizarEstiloDificuldades());
        rbMedio.addActionListener(e -> atualizarEstiloDificuldades());
        rbDificil.addActionListener(e -> atualizarEstiloDificuldades());
        atualizarEstiloDificuldades();
        add(rbFacil);
        add(rbMedio);
        add(rbDificil);
        // Botão START
        btnStart = new JButton("START");
        btnStart.setBounds(boardLeft() + 55, 320, 150, 45);
        btnStart.setFont(new Font("Arial", Font.BOLD, 16));
        btnStart.setBackground(GameTheme.ACCENT);
        btnStart.setForeground(new Color(25, 28, 36));
        btnStart.setBorderPainted(false);
        btnStart.setFocusPainted(false);
        btnStart.setFocusable(false);
        btnStart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnStart.setVisible(true);
        btnStart.addActionListener(e -> {
            configurarDificuldade();
            btnStart.setVisible(false);
            btnOptions.setVisible(false);
            btnMenuExit.setVisible(false);
            btnBack.setVisible(false);
            showingControls = false;
            rbFacil.setVisible(false);
            rbMedio.setVisible(false);
            rbDificil.setVisible(false);
            inMenu = false;
            startGame();
        });
        add(btnStart);
        // Botão OPÇÕES do menu principal
        btnOptions = new JButton("OPÇÕES");
        configurarBotaoMenu(btnOptions);
        btnOptions.addActionListener(e -> showOptionsScreen());
        add(btnOptions);
        // Controles ficam dentro da tela de opções
        btnOptionsControls = new JButton("CONTROLES");
        configurarBotaoMenu(btnOptionsControls);
        btnOptionsControls.addActionListener(e -> showControlsFromOptions());
        add(btnOptionsControls);
        sliderVolume = new JSlider(0, 100, sounds.getVolume());
        sliderVolume.setOpaque(false);
        sliderVolume.setFocusable(false);
        sliderVolume.addChangeListener(e -> {
            sounds.setVolume(sliderVolume.getValue());
            if (labelVolume != null) labelVolume.setText("Volume: " + sliderVolume.getValue() + "%");
        });
        sliderVolume.setVisible(false);
        add(sliderVolume);
        labelVolume = new JLabel("Volume: " + sounds.getVolume() + "%", SwingConstants.CENTER);
        labelVolume.setForeground(GameTheme.TEXT);
        labelVolume.setFont(new Font("Arial", Font.BOLD, 14));
        labelVolume.setVisible(false);
        add(labelVolume);
        // Botão SAIR do menu principal
        btnMenuExit = new JButton("SAIR");
        configurarBotaoMenu(btnMenuExit);
        btnMenuExit.addActionListener(e -> confirmarSaida());
        add(btnMenuExit);
        // Botão VOLTAR da tela de controles
        btnBack = new JButton("VOLTAR");
        configurarBotaoMenu(btnBack);
        btnBack.addActionListener(e -> showMainMenu());
        add(btnBack);
        // Botão RECOMEÇAR
        btnRestart = new JButton("Recomeçar");
        btnRestart.setBounds(boardLeft() + 55, 320, 150, 40);
        btnRestart.setFont(new Font("Arial", Font.BOLD, 14));
        btnRestart.setFocusable(false);
        btnRestart.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRestart.setVisible(false);
        btnRestart.addActionListener(e -> restartGame());
        add(btnRestart);
        // Botões do menu de pausa
        btnResume = new JButton("Continuar");
        configurarBotaoPausa(btnResume, 250);
        btnResume.addActionListener(e -> resumeGame());
        add(btnResume);
        btnMainMenu = new JButton("Menu principal");
        configurarBotaoPausa(btnMainMenu, 305);
        btnMainMenu.addActionListener(e -> returnToMainMenu());
        add(btnMainMenu);
        btnExit = new JButton("Sair do jogo");
        configurarBotaoPausa(btnExit, 360);
        btnExit.addActionListener(e -> confirmarSaida());
        add(btnExit);
        setPauseButtonsVisible(false);
        setMainMenuButtons(true);
        btnBack.setVisible(false);
        sounds.iniciarMusicaMenu();
        atualizarTemaComponentes();
    }
    private void configurarRadioDificuldade(JRadioButton radio) {
        radio.setFont(new Font("Arial", Font.BOLD, 13));
        radio.setOpaque(true);
        radio.setFocusable(false);
        radio.setHorizontalAlignment(SwingConstants.CENTER);
        radio.setHorizontalTextPosition(SwingConstants.CENTER);
        radio.setIcon(new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) { }
            @Override public int getIconWidth() { return 0; }
            @Override public int getIconHeight() { return 0; }
        });
        radio.setIconTextGap(0);
        radio.setMargin(new Insets(0, 0, 0, 0));
        radio.setBorder(new CompoundBorder(
                new LineBorder(new Color(75, 88, 108), 1, true),
                new EmptyBorder(5, 9, 5, 9)));
        radio.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
    private void atualizarEstiloDificuldades() {
        estilizarRadio(rbFacil, "Fácil");
        estilizarRadio(rbMedio, "Médio");
        estilizarRadio(rbDificil, "Difícil");
    }
    private void estilizarRadio(JRadioButton radio, String nome) {
        boolean selecionado = radio.isSelected();
        // Sem símbolo de seleção: evita que fontes sem suporte exibam um quadrado.
        // O fundo e a borda destacam visualmente a dificuldade ativa.
        radio.setText(nome);
        radio.setBackground(selecionado ? GameTheme.ACCENT : GameTheme.BUTTON);
        radio.setForeground(selecionado ? new Color(25, 28, 36) : GameTheme.TEXT);
        radio.setBorder(new CompoundBorder(
                new LineBorder(selecionado ? GameTheme.ACCENT : new Color(75, 88, 108), 2, true),
                new EmptyBorder(5, 9, 5, 9)));
    }
    private void configurarBotaoMenu(JButton button) {
        button.setFont(new Font("Arial", Font.BOLD, 15));
        button.setBackground(GameTheme.BUTTON);
        button.setForeground(GameTheme.TEXT);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setVisible(false);
    }
    private void atualizarTemaComponentes() {
        atualizarEstiloDificuldades();
        // O JLabel mantém a cor antiga quando o tema é alternado; atualize-a
        // junto com os demais componentes para preservar o contraste no tema claro.
        if (labelVolume != null) {
            labelVolume.setForeground(GameTheme.TEXT);
        }
        estilizarBotaoTema(btnStart, GameTheme.ACCENT, GameTheme.isLightTheme() ? Color.WHITE : new Color(25, 28, 36));
        estilizarBotaoTema(btnOptions, GameTheme.BUTTON, GameTheme.TEXT);
        estilizarBotaoTema(btnOptionsControls, GameTheme.BUTTON, GameTheme.TEXT);
        estilizarBotaoTema(btnMenuExit, GameTheme.BUTTON, GameTheme.TEXT);
        estilizarBotaoTema(btnBack, GameTheme.BUTTON, GameTheme.TEXT);
        estilizarBotaoTema(btnResume, GameTheme.BUTTON, GameTheme.TEXT);
        estilizarBotaoTema(btnMainMenu, GameTheme.BUTTON, GameTheme.TEXT);
        estilizarBotaoTema(btnExit, GameTheme.BUTTON, GameTheme.TEXT);
        estilizarBotaoTema(btnRestart, GameTheme.ACCENT, GameTheme.isLightTheme() ? Color.WHITE : new Color(25, 28, 36));
    }
    private void estilizarBotaoTema(JButton button, Color background, Color foreground) {
        if (button == null) return;
        button.setBackground(background);
        button.setForeground(foreground);
    }
    private void showOptionsScreen() {
        showingOptions = true;
        showingControls = false;
        setMainMenuButtons(false);
        btnOptionsControls.setVisible(true);
        sliderVolume.setVisible(true);
        labelVolume.setVisible(true);
        btnBack.setVisible(true);
        repaint();
    }
    private void showControlsFromOptions() {
        controlsFromOptions = true;
        showingOptions = false;
        showingControls = true;
        btnOptionsControls.setVisible(false);
        sliderVolume.setVisible(false);
        labelVolume.setVisible(false);
        btnBack.setVisible(true);
        repaint();
    }
    private void showMainMenu() {
        if (controlsFromOptions) {
            controlsFromOptions = false;
            showingControls = false;
            showingOptions = true;
            btnOptionsControls.setVisible(true);
            sliderVolume.setVisible(true);
            labelVolume.setVisible(true);
            btnBack.setVisible(true);
            repaint();
            return;
        }
        showingControls = false;
        showingOptions = false;
        inMenu = true;
        isStarted = false;
        isPaused = false;
        setPauseButtonsVisible(false);
        setMainMenuButtons(true);
        btnBack.setVisible(false);
        repaint();
        requestFocusInWindow();
    }
    private void setMainMenuButtons(boolean visible) {
        boolean menuPrincipal = visible && inMenu && !showingControls && !showingOptions;
        rbFacil.setVisible(menuPrincipal);
        rbMedio.setVisible(menuPrincipal);
        rbDificil.setVisible(menuPrincipal);
        btnStart.setVisible(menuPrincipal);
        btnOptions.setVisible(menuPrincipal);
        btnMenuExit.setVisible(menuPrincipal);
        if (!showingOptions) {
            btnOptionsControls.setVisible(false);
            sliderVolume.setVisible(false);
            labelVolume.setVisible(false);
        }
    }
    private void confirmarSaida() {
        Window janela = SwingUtilities.getWindowAncestor(this);
        JDialog dialogo = new JDialog(janela, "Confirmar saída", Dialog.ModalityType.APPLICATION_MODAL);
        dialogo.setUndecorated(true);
        dialogo.setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        JPanel painel = new JPanel(new BorderLayout(0, 18));
        painel.setBackground(GameTheme.PANEL);
        painel.setBorder(new CompoundBorder(
                new LineBorder(GameTheme.DIVIDER, 1, true),
                new EmptyBorder(22, 26, 22, 26)));
        JPanel cabecalho = new JPanel(new BorderLayout(12, 0));
        cabecalho.setOpaque(false);
        JLabel simbolo = new JLabel("!");
        simbolo.setHorizontalAlignment(SwingConstants.CENTER);
        simbolo.setFont(new Font("Arial", Font.BOLD, 22));
        simbolo.setForeground(GameTheme.BACKGROUND);
        simbolo.setOpaque(true);
        simbolo.setBackground(GameTheme.ACCENT);
        simbolo.setPreferredSize(new Dimension(42, 42));
        simbolo.setBorder(new LineBorder(GameTheme.ACCENT, 1, true));
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Sair do jogo?");
        titulo.setFont(new Font("Arial", Font.BOLD, 19));
        titulo.setForeground(GameTheme.TEXT);
        JLabel mensagem = new JLabel("Deseja realmente encerrar sua partida?");
        mensagem.setFont(new Font("Arial", Font.PLAIN, 13));
        mensagem.setForeground(GameTheme.MUTED);
        mensagem.setBorder(new EmptyBorder(6, 0, 0, 0));
        textos.add(titulo);
        textos.add(mensagem);
        cabecalho.add(simbolo, BorderLayout.WEST);
        cabecalho.add(textos, BorderLayout.CENTER);
        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        botoes.setOpaque(false);
        JButton cancelar = criarBotaoConfirmacao("CANCELAR", GameTheme.BUTTON, GameTheme.TEXT);
        JButton sair = criarBotaoConfirmacao("SAIR", new Color(190, 65, 65), Color.WHITE);
        botoes.add(cancelar);
        botoes.add(sair);
        painel.add(cabecalho, BorderLayout.CENTER);
        painel.add(botoes, BorderLayout.SOUTH);
        dialogo.setContentPane(painel);
        dialogo.getRootPane().setBorder(new LineBorder(GameTheme.DIVIDER, 1, true));
        dialogo.getRootPane().setDefaultButton(cancelar);
        cancelar.addActionListener(e -> dialogo.dispose());
        sair.addActionListener(e -> {
            dialogo.dispose();
            System.exit(0);
        });
        dialogo.pack();
        dialogo.setSize(390, 155);
        dialogo.setLocationRelativeTo(this);
        dialogo.setVisible(true);
    }
    private JButton criarBotaoConfirmacao(String texto, Color fundo, Color textoCor) {
        JButton botao = new JButton(texto);
        botao.setFont(new Font("Arial", Font.BOLD, 12));
        botao.setForeground(textoCor);
        botao.setBackground(fundo);
        botao.setOpaque(true);
        botao.setFocusPainted(false);
        botao.setBorderPainted(false);
        botao.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        botao.setPreferredSize(new Dimension(112, 36));
        botao.setBorder(new EmptyBorder(8, 14, 8, 14));
        return botao;
    }
    private void configurarBotaoPausa(JButton button, int y) {
        button.setBounds(boardLeft() + 45, y, 170, 42);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setBackground(GameTheme.BUTTON);
        button.setForeground(GameTheme.TEXT);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setFocusable(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.setVisible(false);
    }
    private void setPauseButtonsVisible(boolean visible) {
        btnResume.setVisible(visible);
        btnMainMenu.setVisible(visible);
        btnExit.setVisible(visible);
    }
    private void resumeGame() {
        if (!isPaused || !isStarted) {
            return;
        }
        isPaused = false;
        setPauseButtonsVisible(false);
        sounds.continuar();
        if (clearingLines && clearTimer != null) {
            clearTimer.start();
        } else {
            timer.start();
        }
        requestFocusInWindow();
        repaint();
    }
    private void returnToMainMenu() {
        sounds.pararTudo();
        sounds.iniciarMusicaMenu();
        timer.stop();
        if (clearTimer != null) {
            clearTimer.stop();
        }
        clearingLines = false;
        linesToClear.clear();
        isPaused = false;
        isStarted = false;
        isFallingFinished = false;
        inMenu = true;
        showingControls = false;
        showingOptions = false;
        controlsFromOptions = false;
        stats.resetCurrent();
        curPiece.setShape(Shape.Tetrominoes.NoShape);
        nextPiece = null;
        clearBoard();
        setPauseButtonsVisible(false);
        btnRestart.setVisible(false);
        setMainMenuButtons(true);
        btnBack.setVisible(false);
        repaint();
        requestFocusInWindow();
    }
    private void configurarDificuldade() {
        if (rbFacil.isSelected()) {
            delayAtual = 480;
            stats.setDifficulty("Fácil");
        } else if (rbMedio.isSelected()) {
            delayAtual = 275;
            stats.setDifficulty("Médio");
        } else if (rbDificil.isSelected()) {
            delayAtual = 155;
            stats.setDifficulty("Difícil");
        }
        timer.setDelay(delayAtual);
    }
    private int squareWidth() {
        return SQUARE_SIZE;
    }
    private int squareHeight() {
        return SQUARE_SIZE;
    }
    private Shape.Tetrominoes shapeAt(int x, int y) {
        return board[(y * BOARD_WIDTH) + x];
    }
    private void updateBoardHeight() {
        int availableHeight = Math.max(getHeight(), GameLayout.BOARD_ROWS * SQUARE_SIZE);
        // Reserva uma margem vertical maior para afastar o tabuleiro do topo
        // sem criar um espaço interno entre a primeira linha e a grade.
        int newRows = Math.max(GameLayout.BOARD_ROWS,
                (availableHeight - 80) / SQUARE_SIZE);
        if (newRows == BOARD_HEIGHT) {
            return;
        }
        Shape.Tetrominoes[] resized = new Shape.Tetrominoes[BOARD_WIDTH * newRows];
        java.util.Arrays.fill(resized, Shape.Tetrominoes.NoShape);
        if (board != null) {
            int rowsToCopy = Math.min(BOARD_HEIGHT, newRows);
            for (int row = 0; row < rowsToCopy; row++) {
                System.arraycopy(board, row * BOARD_WIDTH,
                        resized, row * BOARD_WIDTH, BOARD_WIDTH);
            }
        }
        board = resized;
        BOARD_HEIGHT = newRows;
        repaint();
    }
    public void startGame() {
        if (clearTimer != null) {
            clearTimer.stop();
        }
        clearingLines = false;
        linesToClear.clear();
        isStarted = true;
        isPaused = false;
        showingOptions = false;
        showingControls = false;
        controlsFromOptions = false;
        btnOptionsControls.setVisible(false);
        sliderVolume.setVisible(false);
        labelVolume.setVisible(false);
        setPauseButtonsVisible(false);
        isFallingFinished = false;
        stats.resetCurrent();
        clearBoard();
        sounds.iniciarMusica(rbFacil.isSelected() ? "Fácil" : (rbMedio.isSelected() ? "Médio" : "Difícil"));
        nextPiece = pieceGenerator.createPiece(rbFacil.isSelected(), rbDificil.isSelected());
        newPiece();
        timer.start();
        requestFocusInWindow();
    }
    private void restartGame() {
        sounds.pararTudo();
        sounds.iniciarMusicaMenu();
        timer.stop();
        if (clearTimer != null) {
            clearTimer.stop();
        }
        clearingLines = false;
        linesToClear.clear();
        isPaused = false;
        isStarted = false;
        isFallingFinished = false;
        btnRestart.setVisible(false);
        rbFacil.setVisible(true);
        rbMedio.setVisible(true);
        rbDificil.setVisible(true);
        inMenu = true;
        showingControls = false;
        showingOptions = false;
        controlsFromOptions = false;
        setMainMenuButtons(true);
        btnBack.setVisible(false);
        repaint();
    }
    private void gameOver() {
        sounds.pararTudo();
        timer.stop();
        if (clearTimer != null) {
            clearTimer.stop();
        }
        clearingLines = false;
        isStarted = false;
        isPaused = false;
        stats.updateRecord();
        setPauseButtonsVisible(false);
        btnRestart.setVisible(true);
        repaint();
    }
    @Override
    public void actionPerformed(ActionEvent e) {
        if (isPaused || clearingLines) {
            return;
        }
        if (isFallingFinished) {
            isFallingFinished = false;
            newPiece();
        } else {
            oneLineDown();
        }
    }
    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (inMenu) {
            if (showingControls) {
                ControlsScreen.draw((Graphics2D) g, getWidth(), getHeight(), stats.getHighScore());
            } else if (showingOptions) {
                drawOptionsScreen(g);
            } else {
                drawMenu(g);
            }
            return;
        }
        // Usa a mesma origem vertical para a grade, os blocos e as animações.
        int top = boardTop();
        drawGrid(g, top);
        Graphics boardGraphics = g.create();
        boardGraphics.translate(boardLeft(), 0);
        drawObjects(boardGraphics, top);
        boardGraphics.dispose();
        drawSidePanel(g);
    }
    @Override
    public void doLayout() {
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        int menuButtonWidth = Math.min(240, Math.max(180, getWidth() / 5));
        int menuButtonX = centerX - menuButtonWidth / 2;
        rbFacil.setBounds(centerX - 180, centerY + 10, 110, 38);
        rbMedio.setBounds(centerX - 55, centerY + 10, 110, 38);
        rbDificil.setBounds(centerX + 70, centerY + 10, 110, 38);
        btnStart.setBounds(menuButtonX, centerY + 65, menuButtonWidth, 46);
        btnOptions.setBounds(menuButtonX, centerY + 120, menuButtonWidth, 46);
        btnMenuExit.setBounds(menuButtonX, centerY + 175, menuButtonWidth, 46);
        btnOptionsControls.setBounds(menuButtonX, centerY + 205, menuButtonWidth, 46);
        sliderVolume.setBounds(centerX - 150, centerY + 85, 300, 40);
        labelVolume.setBounds(centerX - 150, centerY + 55, 300, 28);
        if (showingControls || showingOptions) {
            // Mantém o botão no canto superior esquerdo, fora do texto da tela.
            btnBack.setBounds(24, 24, 140, 42);
        } else {
            btnBack.setBounds(menuButtonX, centerY + 255, menuButtonWidth, 46);
        }
        int pauseX = centerX - 110;
        btnResume.setBounds(pauseX, centerY - 10, 220, 42);
        btnMainMenu.setBounds(pauseX, centerY + 42, 220, 42);
        btnExit.setBounds(pauseX, centerY + 94, 220, 42);
        btnRestart.setBounds(pauseX, centerY + 70, 220, 46);
    }
    private String dificuldadeAtual() {
        if (rbMedio.isSelected()) return "Médio";
        if (rbDificil.isSelected()) return "Difícil";
        return "Fácil";
    }
    private int boardLeft() {
        return GameLayout.boardLeft(getWidth());
    }
    private int boardTop() {
        return Math.max(8, (getHeight() - BOARD_HEIGHT * SQUARE_SIZE) / 2);
    }
    private void drawGrid(Graphics g, int top) {
        int boardPixelWidth = BOARD_WIDTH * SQUARE_SIZE;
        int boardPixelHeight = BOARD_HEIGHT * SQUARE_SIZE;
        int left = boardLeft();

        Graphics2D gridGraphics = (Graphics2D) g.create();
        // Evita que o antialiasing desloque visualmente as linhas de 1 px.
        gridGraphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_OFF);
        gridGraphics.setColor(GameTheme.BACKGROUND);
        gridGraphics.fillRect(0, 0, getWidth(), getHeight());
        gridGraphics.setColor(GameTheme.BOARD_BACKGROUND);
        gridGraphics.fillRoundRect(left - 5, top - 5, boardPixelWidth + 10,
                boardPixelHeight + 10, 10, 10);

        gridGraphics.setColor(GameTheme.GRID);
        for (int i = 0; i <= BOARD_WIDTH; i++) {
            int x = left + i * SQUARE_SIZE;
            gridGraphics.drawLine(x, top, x, top + boardPixelHeight);
        }
        for (int j = 0; j <= BOARD_HEIGHT; j++) {
            int y = top + j * SQUARE_SIZE;
            gridGraphics.drawLine(left, y, left + boardPixelWidth, y);
        }
        // Reforça o contorno para que a primeira e a última fileira
        // tenham exatamente o mesmo limite visual.
        gridGraphics.drawRect(left, top, boardPixelWidth, boardPixelHeight);
        gridGraphics.dispose();
    }
    private void drawSidePanel(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int leftWidth = boardLeft();
        int rightX = leftWidth + BOARD_WIDTH * SQUARE_SIZE;
        int rightWidth = getWidth() - rightX;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(GameTheme.PANEL);
        g2.fillRect(0, 0, leftWidth, getHeight());
        g2.fillRect(rightX, 0, rightWidth, getHeight());
        g2.setColor(GameTheme.DIVIDER);
        g2.drawLine(leftWidth - 1, 0, leftWidth - 1, getHeight());
        g2.drawLine(rightX, 0, rightX, getHeight());
        int leftCenter = leftWidth / 2;
        // O conteúdo mantém o mesmo alinhamento horizontal; apenas os Y foram reorganizados.
        g2.setColor(GameTheme.ACCENT);
        g2.setFont(new Font("Arial", Font.BOLD, 30));
        drawCentered(g2, "TETRIS", leftCenter, 92);
        int previewSize = Math.min(154, Math.max(118, leftWidth - 70));
        int previewX = leftCenter - previewSize / 2;
        int previewY = 126;
        g2.setColor(GameTheme.CARD);
        g2.fillRoundRect(previewX, previewY, previewSize, previewSize, 16, 16);
        g2.setColor(GameTheme.DIVIDER);
        g2.drawRoundRect(previewX, previewY, previewSize, previewSize, 16, 16);
        g2.setColor(GameTheme.MUTED);
        g2.setFont(new Font("Arial", Font.BOLD, 11));
        drawCentered(g2, "PRÓXIMA PEÇA", leftCenter, previewY + 20);
        drawNextPiecePreview(g2, new Rectangle(previewX + 12, previewY + 30,
                previewSize - 24, previewSize - 42));
        g2.setColor(GameTheme.MUTED);
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        drawCentered(g2, "CONTROLES", leftCenter, previewY + previewSize + 48);
        String[][] commands = {
            {"←  →", "Mover"},
            {"↑", "Girar"},
            {"↓", "Acelerar"},
            {"ESPAÇO", "Queda rápida"},
            {"P", "Pausar"},
            {"C", "Mudar tema"}
        };
        g2.setFont(new Font("Arial", Font.BOLD, 12));
        FontMetrics commandMetrics = g2.getFontMetrics();
        int keyWidth = 0;
        for (String[] command : commands) {
            keyWidth = Math.max(keyWidth, commandMetrics.stringWidth(command[0]));
        }
        g2.setFont(new Font("Arial", Font.PLAIN, 12));
        commandMetrics = g2.getFontMetrics();
        int descriptionWidth = 0;
        for (String[] command : commands) {
            descriptionWidth = Math.max(descriptionWidth, commandMetrics.stringWidth(command[1]));
        }
        int commandGap = 12;
        int commandStartX = leftCenter - (keyWidth + commandGap + descriptionWidth) / 2;
        int commandY = previewY + previewSize + 78;
        for (String[] command : commands) {
            g2.setFont(new Font("Arial", Font.BOLD, 12));
            g2.drawString(command[0], commandStartX + keyWidth
                    - g2.getFontMetrics().stringWidth(command[0]), commandY);
            g2.setFont(new Font("Arial", Font.PLAIN, 12));
            g2.drawString(command[1], commandStartX + keyWidth + commandGap, commandY);
            commandY += 28;
        }
        int cardWidth = Math.min(230, Math.max(150, rightWidth - 48));
        int cardX = rightX + (rightWidth - cardWidth) / 2;
        int blockHeight = 86;
        int totalHeight = blockHeight * 3 + 28;
        int firstY = Math.max(24, (getHeight() - totalHeight) / 2);
        g2.setColor(GameTheme.TEXT);
        g2.setFont(new Font("Arial", Font.BOLD, 15));
        drawCentered(g2, "ESTATÍSTICAS", rightX + rightWidth / 2, firstY - 22);
        drawInfoCard(g2, cardX, firstY, cardWidth, blockHeight,
                "PONTUAÇÃO", String.valueOf(stats.getScore()), GameTheme.BLUE);
        drawInfoCard(g2, cardX, firstY + blockHeight + 14, cardWidth, blockHeight,
                "RECORDE " + dificuldadeAtual().toUpperCase(), String.valueOf(stats.getHighScore()), GameTheme.ACCENT);
        drawInfoCard(g2, cardX, firstY + (blockHeight + 14) * 2, cardWidth, blockHeight,
                "LINHAS", String.valueOf(stats.getLines()), GameTheme.GREEN);
        g2.dispose();
    }
    private void drawNextPiecePreview(Graphics2D g, Rectangle area) {
        NextPiecePreview.draw(g, nextPiece, area, SQUARE_SIZE);
    }
    private void drawCentered(Graphics2D g, String text, int centerX, int baselineY) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baselineY);
    }
    private void drawInfoCard(Graphics2D g, int x, int y, int width,
                              int height, String label, String value, Color accent) {
        g.setColor(GameTheme.CARD);
        g.fillRoundRect(x, y, width, height, 14, 14);
        g.setColor(accent);
        g.fillRoundRect(x, y, 5, height, 5, 5);
        g.setColor(GameTheme.MUTED);
        g.setFont(new Font("Arial", Font.BOLD, 12));
        g.drawString(label, x + 16, y + 25);
        g.setFont(new Font("Arial", Font.BOLD, 30));
        // Usa a cor principal do tema para manter contraste também no modo claro.
        g.setColor(GameTheme.TEXT);
        g.drawString(value, x + 16, y + 65);
    }
    private void drawOptionsScreen(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color start = GameTheme.isLightTheme() ? new Color(248, 250, 254) : new Color(18, 22, 32);
        Color end = GameTheme.isLightTheme() ? new Color(220, 230, 243) : new Color(31, 38, 52);
        g2.setPaint(new GradientPaint(0, 0, start, getWidth(), getHeight(), end));
        g2.fillRect(0, 0, getWidth(), getHeight());
        int cx = getWidth() / 2, cy = getHeight() / 2;
        g2.setColor(GameTheme.ACCENT);
        g2.setFont(new Font("Arial", Font.BOLD, 54));
        drawCentered(g2, "OPÇÕES", cx, cy - 125);
        g2.setColor(GameTheme.TEXT);
        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        drawCentered(g2, "Ajuste o volume das músicas e dos efeitos sonoros", cx, cy - 65);
        g2.dispose();
    }
    private void drawMenu(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);
        Color gradientStart = GameTheme.isLightTheme()
                ? new Color(248, 250, 254) : new Color(18, 22, 32);
        Color gradientEnd = GameTheme.isLightTheme()
                ? new Color(220, 230, 243) : new Color(31, 38, 52);
        g2.setPaint(new GradientPaint(0, 0, gradientStart,
                getWidth(), getHeight(), gradientEnd));
        g2.fillRect(0, 0, getWidth(), getHeight());
        int centerX = getWidth() / 2;
        int centerY = getHeight() / 2;
        g2.setColor(GameTheme.ACCENT);
        g2.setFont(new Font("Arial", Font.BOLD, Math.min(76, Math.max(48, getWidth() / 18))));
        drawCentered(g2, "TETRIS", centerX, centerY - 115);
        g2.setColor(GameTheme.MUTED);
        g2.setFont(new Font("Arial", Font.BOLD, 13));
        drawCentered(g2, "ESCOLHA A DIFICULDADE", centerX, centerY - 5);
        g2.setFont(new Font("Arial", Font.BOLD, 14));
        int recordY = centerY + 245;
        drawCentered(g2,
                "FÁCIL: " + stats.getHighScore("Fácil")
                + "     MÉDIO: " + stats.getHighScore("Médio")
                + "     DIFÍCIL: " + stats.getHighScore("Difícil"),
                centerX, recordY);
        g2.setColor(GameTheme.MUTED);
        g2.setFont(new Font("Arial", Font.PLAIN, 13));
        drawCentered(g2, "TECLA C: TEMA " + (GameTheme.isLightTheme() ? "CLARO" : "ESCURO"),
                centerX, centerY + 280);
        g2.dispose();
    }
    private void drawObjects(Graphics g, int boardTop) {
        // Desenha as peças fixas
        for (int i = 0; i < BOARD_HEIGHT; ++i) {
            for (int j = 0; j < BOARD_WIDTH; ++j) {
                Shape.Tetrominoes shape =
                        shapeAt(j, BOARD_HEIGHT - i - 1);
                if (shape != Shape.Tetrominoes.NoShape) {
                    drawSquare(
                            g,
                            j * SQUARE_SIZE,
                            boardTop + i * SQUARE_SIZE,
                            shape
                    );
                }
            }
        }
        // Desenha a peça atual
        if (curPiece.getShape() != Shape.Tetrominoes.NoShape) {
            for (int i = 0; i < curPiece.getBlockCount(); ++i) {
                int x = curX + curPiece.x(i);
                int y = curY - curPiece.y(i);
                drawSquare(
                        g,
                        x * SQUARE_SIZE,
                        boardTop + (BOARD_HEIGHT - y - 1)
                                * SQUARE_SIZE,
                        curPiece.getShape()
                );
            }
        }
        // ANIMAÇÃO DE ELIMINAÇÃO: brilho que percorre a linha e a dissolve.
        if (clearingLines) {
            Graphics2D animationGraphics = (Graphics2D) g.create();
            int boardWidth = BOARD_WIDTH * SQUARE_SIZE;
            float progress = Math.min(1f, clearAnimationFrame / 12.0f);
            int sweepX = Math.round(boardWidth * progress);
            for (int line : linesToClear) {
                int y = boardTop + (BOARD_HEIGHT - line - 1) * SQUARE_SIZE;
                int alpha = Math.max(35, 190 - clearAnimationFrame * 12);
                animationGraphics.setColor(new Color(40, 170, 220, alpha));
                animationGraphics.fillRect(0, y, boardWidth, SQUARE_SIZE);
                int beamWidth = Math.max(24, SQUARE_SIZE * 2);
                int beamX = Math.max(0, Math.min(boardWidth - beamWidth, sweepX - beamWidth / 2));
                animationGraphics.setPaint(new GradientPaint(beamX, y, new Color(255, 255, 255, 245),
                        beamX + beamWidth, y, new Color(95, 210, 255, 35)));
                animationGraphics.fillRect(beamX, y, beamWidth, SQUARE_SIZE);
                animationGraphics.setColor(new Color(255, 255, 255, Math.max(30, 220 - clearAnimationFrame * 15)));
                animationGraphics.fillRect(0, y + SQUARE_SIZE / 2 - 2, sweepX, 4);
            }
            animationGraphics.dispose();
        }
        // Fundo e título do menu de pausa; os botões são componentes Swing.
        if (isPaused) {
            g.setColor(new Color(0, 0, 0, 190));
            g.fillRoundRect(20, boardTop() + (BOARD_HEIGHT * SQUARE_SIZE - 245) / 2, BOARD_WIDTH * SQUARE_SIZE - 40, 245, 18, 18);
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 28));
            FontMetrics fm = g.getFontMetrics();
            String msg = "PAUSADO";
            int msgX = (BOARD_WIDTH * SQUARE_SIZE - fm.stringWidth(msg)) / 2;
            g.drawString(msg, msgX, boardTop() + (BOARD_HEIGHT * SQUARE_SIZE) / 2 - 65);
        }
        // GAME OVER
        if (!isStarted && !inMenu) {
            g.setColor(new Color(0, 0, 0, 180));
            g.fillRect(0, 0, BOARD_WIDTH * SQUARE_SIZE, getHeight());
            g.setColor(Color.RED);
            g.setFont(new Font("Arial", Font.BOLD, 24));
            FontMetrics fm = g.getFontMetrics();
            int msgX = (BOARD_WIDTH * SQUARE_SIZE -
                    fm.stringWidth("GAME OVER")) / 2;
            g.drawString("GAME OVER", msgX, boardTop() + BOARD_HEIGHT * SQUARE_SIZE / 2);
            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.PLAIN, 14));
            FontMetrics fm2 = g.getFontMetrics();
            String scoreMsg = "Pontuação Final: " + stats.getScore();
            int scoreX = (BOARD_WIDTH * SQUARE_SIZE -
                    fm2.stringWidth(scoreMsg)) / 2;
            g.drawString(scoreMsg, scoreX, boardTop() + BOARD_HEIGHT * SQUARE_SIZE / 2 + 30);
        }
    }
    private void dropDown() {
        int newY = curY;
        while (newY > 0) {
            if (!tryMove(curPiece, curX, newY - 1)) {
                break;
            }
            --newY;
        }
        pieceDropped();
    }
    private void oneLineDown() {
        if (!tryMove(curPiece, curX, curY - 1)) {
            pieceDropped();
        }
    }
    private void clearBoard() {
        for (int i = 0;
                i < BOARD_WIDTH * BOARD_HEIGHT;
                ++i) {
            board[i] = Shape.Tetrominoes.NoShape;
        }
    }
    private void pieceDropped() {
        for (int i = 0; i < curPiece.getBlockCount(); ++i) {
            int x = curX + curPiece.x(i);
            int y = curY - curPiece.y(i);
            board[(y * BOARD_WIDTH) + x] =
                    curPiece.getShape();
        }
        atualizarMusicaDePerigo();
        removeFullLines();
        if (!isFallingFinished) {
            newPiece();
        }
    }
    private void newPiece() {
        if (nextPiece == null || nextPiece.getShape() == Shape.Tetrominoes.NoShape) {
            nextPiece = pieceGenerator.createPiece(rbFacil.isSelected(), rbDificil.isSelected());
        }
        curPiece.setShape(nextPiece.getShape());
        nextPiece = pieceGenerator.createPiece(rbFacil.isSelected(), rbDificil.isSelected());
        repaint();
        int minXInPiece = 0;
        int maxXInPiece = 0;
        for (int i = 0; i < curPiece.getBlockCount(); i++) {
            minXInPiece = Math.min(minXInPiece, curPiece.x(i));
            maxXInPiece = Math.max(maxXInPiece, curPiece.x(i));
        }
        int startRangeX = -minXInPiece;
        int endRangeX = BOARD_WIDTH - 1 - maxXInPiece;
        if (endRangeX >= startRangeX) {
            curX = startRangeX + randomGenerator.nextInt(
                    (endRangeX - startRangeX) + 1
            );
        } else {
            curX = BOARD_WIDTH / 2;
        }
        curY = BOARD_HEIGHT - 1 + curPiece.minY();
        if (!tryMove(curPiece, curX, curY)) {
            curPiece.setShape(Shape.Tetrominoes.NoShape);
            gameOver();
        }
    }
    private boolean tryMove(
            Shape newPiece,
            int newX,
            int newY) {
        for (int i = 0; i < newPiece.getBlockCount(); ++i) {
            int x = newX + newPiece.x(i);
            int y = newY - newPiece.y(i);
            if (x < 0 || x >= BOARD_WIDTH
                    || y < 0 || y >= BOARD_HEIGHT) {
                return false;
            }
            if (shapeAt(x, y) != Shape.Tetrominoes.NoShape) {
                return false;
            }
        }
        curPiece = newPiece;
        curX = newX;
        curY = newY;
        repaint();
        return true;
    }
    // MÉTODO DE ANIMAÇÃO E REMOÇÃO DAS LINHAS
    private void removeFullLines() {
        linesToClear.clear();
        // Identifica as linhas completas
        for (int i = 0; i < BOARD_HEIGHT; i++) {
            boolean lineIsFull = true;
            for (int j = 0; j < BOARD_WIDTH; j++) {
                if (shapeAt(j, i) ==
                        Shape.Tetrominoes.NoShape) {
                    lineIsFull = false;
                    break;
                }
            }
            if (lineIsFull) {
                linesToClear.add(i);
            }
        }
        // Se encontrou linhas completas
        if (!linesToClear.isEmpty()) {
            sounds.tocarLinhaCompleta();
            clearingLines = true;
            clearAnimationFrame = 0;
            isFallingFinished = true;
            curPiece.setShape(
                    Shape.Tetrominoes.NoShape
            );
            // Para a queda das peças
            timer.stop();
            // Cria o timer da animação
            clearTimer = new Timer(45, e -> {
                clearAnimationFrame++;
                repaint();
                // Finaliza a animação após 12 etapas
                if (clearAnimationFrame >= 12) {
                    clearTimer.stop();
                    // Remove as linhas completas
                    int writeRow = 0;
                    for (int readRow = 0;
                            readRow < BOARD_HEIGHT;
                            readRow++) {
                        if (!linesToClear.contains(readRow)) {
                            for (int j = 0;
                                    j < BOARD_WIDTH;
                                    j++) {
                                board[writeRow * BOARD_WIDTH + j] =
                                        board[readRow * BOARD_WIDTH + j];
                            }
                            writeRow++;
                        }
                    }
                    // Limpa as posições restantes
                    while (writeRow < BOARD_HEIGHT) {
                        for (int j = 0;
                                j < BOARD_WIDTH;
                                j++) {
                            board[writeRow * BOARD_WIDTH + j] =
                                    Shape.Tetrominoes.NoShape;
                        }
                        writeRow++;
                    }
                    // Atualiza a pontuação
                    stats.addClearedLines(linesToClear.size());
                    linesToClear.clear();
                    clearingLines = false;
                    atualizarMusicaDePerigo();
                    repaint();
                    // Continua somente se não estiver pausado
                    if (!isPaused && isStarted) {
                        timer.start();
                    }
                }
            });
            clearTimer.start();
        }
    }
    /**
     * Considera a partida em perigo quando existe algum bloco fixo nas
     * cinco fileiras superiores do tabuleiro (perto do limite de derrota).
     */
    private void atualizarMusicaDePerigo() {
        int primeiraLinhaDePerigo = Math.max(0, BOARD_HEIGHT - 5);
        boolean perigo = false;
        for (int linha = primeiraLinhaDePerigo; linha < BOARD_HEIGHT && !perigo; linha++) {
            for (int coluna = 0; coluna < BOARD_WIDTH; coluna++) {
                if (shapeAt(coluna, linha) != Shape.Tetrominoes.NoShape) {
                    perigo = true;
                    break;
                }
            }
        }
        sounds.definirZonaDePerigo(perigo);
    }

    private void drawSquare(
            Graphics g,
            int x,
            int y,
            Shape.Tetrominoes shape) {
        Color colors[] = {
            new Color(0, 0, 0),
            new Color(204, 102, 102),
            new Color(102, 204, 102),
            new Color(102, 102, 204),
            new Color(204, 204, 102),
            new Color(204, 102, 204),
            new Color(102, 204, 204),
            new Color(218, 170, 0), new Color(230, 110, 35),
            new Color(130, 190, 230), new Color(170, 110, 200),
            new Color(220, 180, 80)
        };
        Color color = colors[shape.ordinal()];
        g.setColor(color);
        g.fillRect(
                x + 1,
                y + 1,
                SQUARE_SIZE - 2,
                SQUARE_SIZE - 2
        );
        g.setColor(color.brighter());
        g.drawLine(
                x,
                y + SQUARE_SIZE - 1,
                x,
                y
        );
        g.drawLine(
                x,
                y,
                x + SQUARE_SIZE - 1,
                y
        );
        g.setColor(color.darker());
        g.drawLine(
                x + 1,
                y + SQUARE_SIZE - 1,
                x + SQUARE_SIZE - 1,
                y + SQUARE_SIZE - 1
        );
        g.drawLine(
                x + SQUARE_SIZE - 1,
                y + SQUARE_SIZE - 1,
                x + SQUARE_SIZE - 1,
                y + 1
        );
    }
    class TAdapter extends KeyAdapter {
        @Override
        public void keyPressed(KeyEvent e) {
            int keycode = e.getKeyCode();
            // TECLA C: alterna o tema em qualquer tela.
            if (keycode == KeyEvent.VK_C) {
                GameTheme.toggleTheme();
                atualizarTemaComponentes();
                repaint();
                return;
            }
            // TECLA P: PAUSAR E CONTINUAR
            if (keycode == KeyEvent.VK_P) {
                if (isStarted && !inMenu) {
                    isPaused = !isPaused;
                    setPauseButtonsVisible(isPaused);
                    if (isPaused) {
                        sounds.pausar();
                        timer.stop();
                        if (clearingLines && clearTimer != null) {
                            clearTimer.stop();
                        }
                    } else {
                        sounds.continuar();
                        if (clearingLines && clearTimer != null) {
                            clearTimer.start();
                        } else {
                            timer.start();
                        }
                    }
                    repaint();
                    if (!isPaused) {
                        requestFocusInWindow();
                    }
                }
                return;
            }
            // Bloqueia movimentos durante pausa ou animação
            if (!isStarted
                    || curPiece.getShape()
                    == Shape.Tetrominoes.NoShape
                    || inMenu
                    || isPaused
                    || clearingLines) {
                return;
            }
            switch (keycode) {
                case KeyEvent.VK_LEFT:
                    tryMove(curPiece, curX - 1, curY);
                    break;
                case KeyEvent.VK_RIGHT:
                    tryMove(curPiece, curX + 1, curY);
                    break;
                case KeyEvent.VK_DOWN:
                    oneLineDown();
                    break;
                case KeyEvent.VK_UP:
                    tryMove(
                            curPiece.rotateLeft(),
                            curX,
                            curY
                    );
                    break;
                case KeyEvent.VK_SPACE:
                    dropDown();
                    break;
            }
        }
    }
}
