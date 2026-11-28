package com.mycompany.tetris;

import java.util.Random;

/** Cria peças de acordo com a dificuldade selecionada. */
public final class PieceGenerator {
    private final Random random = new Random();

    public Shape createPiece(boolean easy, boolean hard) {
        Shape.Tetrominoes[] pieces;
        if (easy) {
            pieces = new Shape.Tetrominoes[] {
                Shape.Tetrominoes.LineShape, Shape.Tetrominoes.SquareShape,
                Shape.Tetrominoes.TShape, Shape.Tetrominoes.PShape
            };
        } else if (hard) {
            pieces = new Shape.Tetrominoes[] {
                Shape.Tetrominoes.ZShape, Shape.Tetrominoes.SShape,
                Shape.Tetrominoes.LineShape, Shape.Tetrominoes.TShape,
                Shape.Tetrominoes.SquareShape, Shape.Tetrominoes.LShape,
                Shape.Tetrominoes.MirroredLShape, Shape.Tetrominoes.PlusShape,
                Shape.Tetrominoes.PShape, Shape.Tetrominoes.WShape,
                Shape.Tetrominoes.LongShape
            };
        } else {
            pieces = new Shape.Tetrominoes[] {
                Shape.Tetrominoes.ZShape, Shape.Tetrominoes.SShape,
                Shape.Tetrominoes.LineShape, Shape.Tetrominoes.TShape,
                Shape.Tetrominoes.SquareShape, Shape.Tetrominoes.LShape,
                Shape.Tetrominoes.MirroredLShape, Shape.Tetrominoes.PShape,
                Shape.Tetrominoes.WShape
            };
        }
        Shape piece = new Shape();
        piece.setShape(pieces[random.nextInt(pieces.length)]);
        return piece;
    }
}
