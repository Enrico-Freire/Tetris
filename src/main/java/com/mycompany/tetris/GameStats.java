package com.mycompany.tetris;
import java.util.prefs.Preferences;
/** Mantém pontuação e recordes independentes para cada dificuldade. */
public final class GameStats {
    private static final Preferences PREFS = Preferences.userRoot().node("/com/mycompany/tetrissimplificadov2");
    private int score;
    private int lines;
    private String difficulty = "Fácil";
    public void setDifficulty(String difficulty) {
        this.difficulty = normalize(difficulty);
    }
    public void resetCurrent() {
        score = 0;
        lines = 0;
    }
    public void addClearedLines(int amount) {
        if (amount <= 0) return;
        lines += amount;
        score += amount * 10;
        updateRecord();
    }
    public void updateRecord() {
        String key = preferenceKey(difficulty);
        if (score > PREFS.getInt(key, 0)) {
            PREFS.putInt(key, score);
            try { PREFS.flush(); } catch (Exception ignored) { }
        }
    }
    public int getHighScore() {
        return getHighScore(difficulty);
    }
    public int getHighScore(String difficulty) {
        return PREFS.getInt(preferenceKey(normalize(difficulty)), 0);
    }
    public int getBestOverall() {
        return Math.max(getHighScore("Fácil"), Math.max(getHighScore("Médio"), getHighScore("Difícil")));
    }
    public int getScore() { return score; }
    public int getLines() { return lines; }
    private static String normalize(String value) {
        if (value == null) return "Fácil";
        if (value.equalsIgnoreCase("Medio") || value.equalsIgnoreCase("Médio")) return "Médio";
        if (value.equalsIgnoreCase("Dificil") || value.equalsIgnoreCase("Difícil")) return "Difícil";
        return "Fácil";
    }
    private static String preferenceKey(String difficulty) {
        if (difficulty.equals("Médio")) return "record_medio";
        if (difficulty.equals("Difícil")) return "record_dificil";
        return "record_facil";
    }
}
