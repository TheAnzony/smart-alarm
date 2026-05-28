package com.despertador.manager;

import com.despertador.model.SoundProfile;

/**
 * Preferencias globales del usuario. Actúa como repositorio de valores
 * por defecto que el resto del sistema puede consultar.
 */
public class UserPreferences {

    private int defaultVolume;
    private int defaultSnoozeDurationMin;
    private String defaultSoundName;

    public UserPreferences() {
        this.defaultVolume = 70;
        this.defaultSnoozeDurationMin = 5;
        this.defaultSoundName = "default";
    }

    public SoundProfile getDefaultSound() {
        return new SoundProfile(defaultSoundName, defaultVolume);
    }

    public int getDefaultVolume() { return defaultVolume; }
    public void setDefaultVolume(int defaultVolume) {
        if (defaultVolume < 0 || defaultVolume > 100) {
            throw new IllegalArgumentException("Volumen debe estar entre 0 y 100.");
        }
        this.defaultVolume = defaultVolume;
    }

    public int getDefaultSnoozeDurationMin() { return defaultSnoozeDurationMin; }
    public void setDefaultSnoozeDurationMin(int minutes) {
        if (minutes <= 0) throw new IllegalArgumentException("La duración del snooze debe ser positiva.");
        this.defaultSnoozeDurationMin = minutes;
    }

    public String getDefaultSoundName() { return defaultSoundName; }
    public void setDefaultSoundName(String defaultSoundName) { this.defaultSoundName = defaultSoundName; }
}
