package com.mycompany.tetris;
import java.awt.EventQueue;
import javax.swing.JFrame;
import javax.swing.UIManager;
public class Tetris extends JFrame {
    public Tetris() {
        initUI();
    }
    private void initUI() {
        setTitle("Tetris");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new java.awt.Dimension(900, 650));
        setContentPane(new Board());
        setResizable(true);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
    }
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Mantém o tema padrão caso o tema do sistema não esteja disponível.
            }
            Tetris game = new Tetris();
            game.setVisible(true);
        });
    }
}
