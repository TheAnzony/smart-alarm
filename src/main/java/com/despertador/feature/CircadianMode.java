package com.despertador.feature;

import com.despertador.model.SoundProfile;

/**
 * Despertar circadiano: sube el volumen de forma gradual durante un periodo
 * configurable para imitar un amanecer progresivo.
 */
public class CircadianMode {

    private int rampDurationMin;  // minutos que dura la subida
    private int initialVolume;    // volumen inicial (0-100)
    private int finalVolume;      // volumen final (0-100)
    private boolean running;

    public CircadianMode(int rampDurationMin, int initialVolume, int finalVolume) {
        if (rampDurationMin <= 0) throw new IllegalArgumentException("La rampa debe durar al menos 1 minuto.");
        if (initialVolume < 0 || initialVolume > 100 || finalVolume < 0 || finalVolume > 100) {
            throw new IllegalArgumentException("El volumen debe estar entre 0 y 100.");
        }
        this.rampDurationMin = rampDurationMin;
        this.initialVolume = initialVolume;
        this.finalVolume = finalVolume;
        this.running = false;
    }

    /**
     * Inicia la secuencia de despertar progresivo sobre un SoundProfile.
     * La simulación imprime los pasos en consola (sin hilo real, para no depender de UI).
     */
    public void startGradualWake(SoundProfile soundProfile) {
        running = true;
        System.out.println("[CIRCADIANO] Iniciando despertar gradual: " + rampDurationMin
                + " min, volumen " + initialVolume + "% → " + finalVolume + "%");

        int steps = 5;
        int volumeStep = (finalVolume - initialVolume) / steps;
        int currentVolume = initialVolume;

        for (int i = 1; i <= steps; i++) {
            currentVolume = (i == steps) ? finalVolume : initialVolume + volumeStep * i;
            System.out.printf("[CIRCADIANO] Paso %d/%d — volumen %d%%%n", i, steps, currentVolume);
        }
        soundProfile.setVolume(finalVolume);
        soundProfile.play();
    }

    public void stop() {
        running = false;
        System.out.println("[CIRCADIANO] Despertar gradual detenido.");
    }

    public boolean isActive() { return running; }

    public int getRampDurationMin() { return rampDurationMin; }
    public void setRampDurationMin(int rampDurationMin) { this.rampDurationMin = rampDurationMin; }

    public int getInitialVolume() { return initialVolume; }
    public void setInitialVolume(int initialVolume) { this.initialVolume = initialVolume; }

    public int getFinalVolume() { return finalVolume; }
    public void setFinalVolume(int finalVolume) { this.finalVolume = finalVolume; }
}
