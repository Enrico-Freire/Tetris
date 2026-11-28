package com.mycompany.tetris;
import java.util.Random;

class Shape {
    enum Tetrominoes {
        NoShape, ZShape, SShape, LineShape, TShape, SquareShape,
        LShape, MirroredLShape, PlusShape, PShape, WShape, LongShape
    }

    private Tetrominoes pieceShape;
    private int[][] coords;

    public Shape() { setShape(Tetrominoes.NoShape); }

    public void setShape(Tetrominoes shape) {
        int[][][] table = {
            {{0, 0}, {0, 0}, {0, 0}, {0, 0}},
            {{0, -1}, {0, 0}, {-1, 0}, {-1, 1}},
            {{0, -1}, {0, 0}, {1, 0}, {1, 1}},
            {{0, -1}, {0, 0}, {0, 1}, {0, 2}},
            {{-1, 0}, {0, 0}, {1, 0}, {0, 1}},
            {{0, 0}, {1, 0}, {0, 1}, {1, 1}},
            {{-1, -1}, {0, -1}, {0, 0}, {0, 1}},
            {{1, -1}, {0, -1}, {0, 0}, {0, 1}},
            {{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}},
            {{-1, -1}, {0, -1}, {1, -1}, {-1, 0}, {0, 0}},
            {{-1, 1}, {0, 1}, {0, 0}, {1, 0}, {1, -1}},
            {{0, -2}, {0, -1}, {0, 0}, {0, 1}, {0, 2}}
        };
        coords = new int[table[shape.ordinal()].length][2];
        for (int i = 0; i < coords.length; i++) {
            coords[i][0] = table[shape.ordinal()][i][0];
            coords[i][1] = table[shape.ordinal()][i][1];
        }
        pieceShape = shape;
    }

    private void setX(int index, int x) { coords[index][0] = x; }
    private void setY(int index, int y) { coords[index][1] = y; }
    public int x(int index) { return coords[index][0]; }
    public int y(int index) { return coords[index][1]; }
    public int getBlockCount() { return coords.length; }
    public Tetrominoes getShape() { return pieceShape; }

    public void setRandomShape() {
        Tetrominoes[] values = Tetrominoes.values();
        setShape(values[1 + new Random().nextInt(values.length - 1)]);
    }

    public int minY() {
        int min = coords[0][1];
        for (int[] coord : coords) min = Math.min(min, coord[1]);
        return min;
    }

    public Shape rotateLeft() {
        if (pieceShape == Tetrominoes.SquareShape) return this;
        Shape result = new Shape();
        result.pieceShape = pieceShape;
        result.coords = new int[coords.length][2];
        for (int i = 0; i < coords.length; i++) {
            result.setX(i, y(i));
            result.setY(i, -x(i));
        }
        return result;
    }
}
