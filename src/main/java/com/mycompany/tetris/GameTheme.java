package com.mycompany.tetris;
import java.awt.Color;
/** Paleta dinâmica do jogo, alternável entre tema escuro e claro. */
public final class GameTheme {
    private static boolean lightTheme = false;
    public static Color BACKGROUND;
    public static Color PANEL;
    public static Color BOARD_BACKGROUND;
    public static Color GRID;
    public static Color DIVIDER;
    public static Color TEXT;
    public static Color MUTED;
    public static Color ACCENT;
    public static Color BLUE;
    public static Color GREEN;
    public static Color CARD;
    public static Color BUTTON;
    static { applyPalette(); }
    private GameTheme() { }
    public static boolean isLightTheme() { return lightTheme; }
    public static void toggleTheme() {
        lightTheme = !lightTheme;
        applyPalette();
    }
    private static void applyPalette() {
        if (lightTheme) {
            BACKGROUND = new Color(238, 243, 249);
            PANEL = new Color(224, 232, 242);
            BOARD_BACKGROUND = new Color(220, 230, 243);
            GRID = new Color(207, 217, 230);
            DIVIDER = new Color(184, 198, 216);
            TEXT = new Color(35, 47, 64);
            MUTED = new Color(91, 108, 130);
            ACCENT = new Color(218, 145, 20);
            BLUE = new Color(45, 126, 184);
            GREEN = new Color(39, 145, 103);
            CARD = new Color(250, 252, 255);
            BUTTON = new Color(210, 222, 236);
        } else {
            // Faixa superior e inferior ao redor do tabuleiro: cinza-azulado,
            // evitando o aspecto preto sem alterar o fundo interno da grade.
            BACKGROUND = new Color(35, 42, 56);
            PANEL = new Color(22, 27, 38);
            // Cor original do interior do tabuleiro, restaurada.
            BOARD_BACKGROUND = new Color(29, 34, 45);
            GRID = new Color(48, 56, 70);
            DIVIDER = new Color(53, 63, 80);
            TEXT = new Color(235, 239, 246);
            MUTED = new Color(166, 177, 195);
            ACCENT = new Color(238, 184, 42);
            BLUE = new Color(77, 166, 220);
            GREEN = new Color(83, 190, 139);
            CARD = new Color(38, 43, 55);
            BUTTON = new Color(43, 52, 68);
        }
    }
}
