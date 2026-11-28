package com.mycompany.tetris;
/** Dimensões fixas do tabuleiro e cálculos de centralização responsiva. */
public final class GameLayout {
    public static final int BOARD_COLUMNS = 10;
    public static final int BOARD_ROWS = 22;
    public static final int CELL_SIZE = 26;
    private GameLayout() { }
    public static int boardWidth() { return BOARD_COLUMNS * CELL_SIZE; }
    public static int boardHeight() { return BOARD_ROWS * CELL_SIZE; }
    public static int rowsForScreenHeight(int height) {
        return Math.max(BOARD_ROWS, (Math.max(height, boardHeight()) - 24) / CELL_SIZE);
    }
    public static int boardLeft(int availableWidth) {
        return Math.max(0, (availableWidth - boardWidth()) / 2);
    }
    public static int boardTop(int availableHeight) {
        return Math.max(0, (availableHeight - boardHeight()) / 2);
    }
}
