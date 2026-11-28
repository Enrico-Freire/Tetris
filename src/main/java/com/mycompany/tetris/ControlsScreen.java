package com.mycompany.tetris;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
/** Desenha a tela dedicada com a lista completa de comandos do jogo. */
public final class ControlsScreen {
    private ControlsScreen() { }
    public static void draw(Graphics2D original, int width, int height, int highScore) {
        Graphics2D g = (Graphics2D) original.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        Color gradientStart = GameTheme.isLightTheme()
                ? new Color(248, 250, 254) : new Color(18, 22, 32);
        Color gradientEnd = GameTheme.isLightTheme()
                ? new Color(220, 230, 243) : new Color(31, 38, 52);
        g.setPaint(new GradientPaint(0, 0, gradientStart, width, height, gradientEnd));
        g.fillRect(0, 0, width, height);
        int centerX = width / 2;
        int centerY = height / 2;
        g.setColor(GameTheme.ACCENT);
        g.setFont(new Font("Arial", Font.BOLD, Math.min(58, Math.max(40, width / 24))));
        centered(g, "CONTROLES", centerX, centerY - 190);
        int panelWidth = Math.min(620, width - 48);
        int panelHeight = 350;
        int x = centerX - panelWidth / 2;
        int y = centerY - 155;
        g.setColor(GameTheme.CARD);
        g.fillRoundRect(x, y, panelWidth, panelHeight, 20, 20);
        String[][] controls = {
            {"←  /  →", "Mover a peça para esquerda ou direita"},
            {"↑", "Girar a peça"},
            {"↓", "Acelerar a descida"},
            {"ESPAÇO", "Queda rápida até a base"},
            {"P", "Pausar ou continuar a partida"},
            {"C", "Alternar entre tema claro e escuro"}
        };
        int rowY = y + 52;
        for (String[] control : controls) {
            g.setColor(GameTheme.ACCENT);
            g.setFont(new Font("Arial", Font.BOLD, 17));
            g.drawString(control[0], x + 34, rowY);
            g.setColor(GameTheme.TEXT);
            g.setFont(new Font("Arial", Font.PLAIN, 16));
            g.drawString(control[1], x + 170, rowY);
            rowY += 49;
        }
        g.setColor(GameTheme.MUTED);
        g.setFont(new Font("Arial", Font.PLAIN, 14));
        centered(g, "Recorde atual: " + highScore, centerX, y + panelHeight + 42);
        centered(g, "Complete linhas para marcar pontos e aumente seu recorde!",
                centerX, y + panelHeight + 72);
        centered(g, "Tema atual: " + (GameTheme.isLightTheme() ? "CLARO" : "ESCURO")
                + "  •  Pressione C para alternar", centerX, y + panelHeight + 100);
        g.dispose();
    }
    private static void centered(Graphics2D g, String text, int centerX, int baselineY) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(text, centerX - fm.stringWidth(text) / 2, baselineY);
    }
}
