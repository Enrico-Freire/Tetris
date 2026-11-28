package com.mycompany.tetris;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
/** Desenha a miniatura da próxima peça no painel lateral. */
public final class NextPiecePreview {
    private static final Color[] PIECE_COLORS = {
        new Color(0, 0, 0), new Color(204, 102, 102),
        new Color(102, 204, 102), new Color(102, 102, 204),
        new Color(204, 204, 102), new Color(204, 102, 204),
        new Color(102, 204, 204), new Color(218, 170, 0),
        new Color(230, 110, 35), new Color(130, 190, 230),
        new Color(170, 110, 200), new Color(220, 180, 80)
    };
    private NextPiecePreview() { }
    public static void draw(Graphics2D graphics, Shape piece, Rectangle area, int preferredCellSize) {
        if (piece == null || piece.getShape() == Shape.Tetrominoes.NoShape) {
            return;
        }
        int minX = 10, maxX = -10, minY = 10, maxY = -10;
        for (int i = 0; i < piece.getBlockCount(); i++) {
            minX = Math.min(minX, piece.x(i));
            maxX = Math.max(maxX, piece.x(i));
            minY = Math.min(minY, piece.y(i));
            maxY = Math.max(maxY, piece.y(i));
        }
        int columns = maxX - minX + 1;
        int rows = maxY - minY + 1;
        int cell = Math.min(preferredCellSize,
                Math.min(area.width / columns, area.height / rows));
        int startX = area.x + (area.width - columns * cell) / 2;
        int startY = area.y + (area.height - rows * cell) / 2;
        for (int i = 0; i < piece.getBlockCount(); i++) {
            int x = startX + (piece.x(i) - minX) * cell;
            int y = startY + (maxY - piece.y(i)) * cell;
            drawSquare(graphics, x, y, cell, piece.getShape());
        }
    }
    private static void drawSquare(Graphics2D g, int x, int y, int size,
                                   Shape.Tetrominoes shape) {
        Color color = PIECE_COLORS[shape.ordinal()];
        g.setColor(color);
        g.fillRect(x + 1, y + 1, size - 2, size - 2);
        g.setColor(color.brighter());
        g.drawLine(x, y + size - 1, x, y);
        g.drawLine(x, y, x + size - 1, y);
        g.setColor(color.darker());
        g.drawLine(x + 1, y + size - 1, x + size - 1, y + size - 1);
        g.drawLine(x + size - 1, y + size - 1, x + size - 1, y + 1);
    }
}
