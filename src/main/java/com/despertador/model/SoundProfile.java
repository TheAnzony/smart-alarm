package com.despertador.model;

/**
 * Perfil de sonido de una alarma: nombre del sonido, volumen y si sube gradualmente.
 * El aumento gradual lo gestiona CircadianMode; aquí solo se almacena la preferencia.
 */
public class SoundProfile {

    private String soundName;
    private int volume;           // 0-100
    private boolean gradualIncrease;

    public SoundProfile(String soundName, int volume) {
        this(soundName, volume, false);
    }

    public SoundProfile(String soundName, int volume, boolean gradualIncrease) {
        this.soundName = soundName;
        setVolume(volume);
        this.gradualIncrease = gradualIncrease;
    }

    public void play() {
        System.out.println("[SONIDO] Reproduciendo '" + soundName + "' al " + volume + "% de volumen.");
    }

    public void stop() {
        System.out.println("[SONIDO] Detenido '" + soundName + "'.");
    }

    public void setVolume(int volume) {
        if (volume < 0 || volume > 100) {
            throw new IllegalArgumentException("El volumen debe estar entre 0 y 100.");
        }
        this.volume = volume;
    }

    public String getSoundName() { return soundName; }
    public void setSoundName(String soundName) { this.soundName = soundName; }

    public int getVolume() { return volume; }

    public boolean isGradualIncrease() { return gradualIncrease; }
    public void setGradualIncrease(boolean gradualIncrease) { this.gradualIncrease = gradualIncrease; }

    @Override
    public String toString() {
        return "SoundProfile{sound='" + soundName + "', volume=" + volume
                + ", gradual=" + gradualIncrease + "}";
    }
}
