package com.mycompany.tetris;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;

/** Controla as músicas, a trilha de perigo, os efeitos e o volume geral. */
public final class Sounds {
    private static final String PASTA = "/sounds/";
    private final Map<String, Clip> musicas = new HashMap<>();
    private Clip musicaAtual;
    private Clip efeitoLinha;
    private String dificuldadeAtual = "facil";
    private boolean zonaDePerigo;
    private boolean pausado;
    private int volume = 65;
    private long posicaoPausada;

    public Sounds() {
        efeitoLinha = carregar("linha.wav");
    }

    /** Música do menu. Continua ao abrir Opções ou Controles. */
    public void iniciarMusicaMenu() {
        dificuldadeAtual = "menu";
        zonaDePerigo = false;
        pausado = false;
        tocarMusica("menu");
    }

    public void iniciarMusica(String dificuldade) {
        dificuldadeAtual = normalizarDificuldade(dificuldade);
        zonaDePerigo = false;
        pausado = false;
        tocarMusicaAtual();
    }

    public void definirZonaDePerigo(boolean ativa) {
        if (zonaDePerigo == ativa) return;
        zonaDePerigo = ativa;
        if (!pausado) tocarMusicaAtual();
    }

    public void tocarLinhaCompleta() {
        if (efeitoLinha == null) efeitoLinha = carregar("linha.wav");
        tocarEfeito(efeitoLinha);
    }

    public int getVolume() { return volume; }

    /** Volume geral de 0 a 100, aplicado também às músicas já carregadas. */
    public void setVolume(int novoVolume) {
        volume = Math.max(0, Math.min(100, novoVolume));
        for (Clip clip : musicas.values()) aplicarVolume(clip);
        aplicarVolume(efeitoLinha);
    }

    public void pausar() {
        if (pausado) return;
        pausado = true;
        if (musicaAtual != null && musicaAtual.isRunning()) {
            posicaoPausada = musicaAtual.getMicrosecondPosition();
            musicaAtual.stop();
        }
    }

    public void continuar() {
        if (!pausado) return;
        pausado = false;
        if (musicaAtual != null) {
            long duracao = musicaAtual.getMicrosecondLength();
            if (duracao > 0 && posicaoPausada >= duracao) posicaoPausada = 0;
            musicaAtual.setMicrosecondPosition(posicaoPausada);
            musicaAtual.loop(Clip.LOOP_CONTINUOUSLY);
        } else {
            tocarMusicaAtual();
        }
    }

    public void pararMusica() {
        pausado = false;
        posicaoPausada = 0;
        if (musicaAtual != null) {
            musicaAtual.stop();
            musicaAtual.setMicrosecondPosition(0);
        }
    }

    public void pararTudo() {
        pararMusica();
        if (efeitoLinha != null) {
            efeitoLinha.stop();
            efeitoLinha.setFramePosition(0);
        }
    }

    private void tocarMusicaAtual() {
        if (pausado) return;
        tocarMusica(zonaDePerigo ? "tenso" : dificuldadeAtual);
    }

    private void tocarMusica(String nome) {
        if (pausado) return;
        Clip proxima = obterMusica(nome);
        if (proxima == null) return;
        if (musicaAtual == proxima && musicaAtual.isRunning()) return;
        if (musicaAtual != null) {
            musicaAtual.stop();
            musicaAtual.setFramePosition(0);
        }
        musicaAtual = proxima;
        aplicarVolume(musicaAtual);
        musicaAtual.setFramePosition(0);
        musicaAtual.loop(Clip.LOOP_CONTINUOUSLY);
    }

    private Clip obterMusica(String nome) {
        Clip clip = musicas.get(nome);
        if (clip == null) {
            clip = carregar(nome + ".wav");
            if (clip != null) musicas.put(nome, clip);
        }
        return clip;
    }

    private Clip carregar(String arquivo) {
        URL url = Sounds.class.getResource(PASTA + arquivo);
        if (url == null) {
            System.err.println("Som não encontrado: " + PASTA + arquivo);
            return null;
        }
        try (AudioInputStream audio = AudioSystem.getAudioInputStream(url)) {
            Clip clip = AudioSystem.getClip();
            clip.open(audio);
            aplicarVolume(clip);
            return clip;
        } catch (Exception ex) {
            System.err.println("Não foi possível carregar o som " + arquivo + ": " + ex.getMessage());
            return null;
        }
    }

    private void aplicarVolume(Clip clip) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) return;
        FloatControl ganho = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        if (volume == 0) {
            ganho.setValue(ganho.getMinimum());
        } else {
            float decibeis = (float) (20.0 * Math.log10(volume / 100.0));
            ganho.setValue(Math.max(ganho.getMinimum(), Math.min(ganho.getMaximum(), decibeis)));
        }
    }

    private void tocarEfeito(Clip clip) {
        if (clip == null) return;
        aplicarVolume(clip);
        if (clip.isRunning()) clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    private String normalizarDificuldade(String dificuldade) {
        if (dificuldade == null) return "facil";
        String valor = dificuldade.trim().toLowerCase();
        if (valor.equals("médio") || valor.equals("medio")) return "medio";
        if (valor.equals("difícil") || valor.equals("dificil")) return "dificil";
        return "facil";
    }
}
