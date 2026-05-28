package com.despertador.model;

import com.despertador.feature.CircadianMode;
import com.despertador.feature.MathChallenge;
import com.despertador.util.AlarmCategory;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Entidad central del sistema. Representa una alarma con toda su configuración.
 * Atributos privados; acceso y mutación solo a través de métodos públicos validados.
 */
public class Alarm {

    private final String id;
    private String name;
    private int hour;
    private int minute;
    private boolean active;

    private AlarmCategory category;
    private SoundProfile soundProfile;
    private RepetitionConfig repetitionConfig;

    // Funcionalidades opcionales (null = no configuradas)
    private CircadianMode circadianMode;
    private MathChallenge mathChallenge;

    // Estado interno de snooze: hora hasta la que está pospuesta (null = no pospuesta)
    private LocalDateTime snoozedUntil;
    private int snoozeCount;

    // ──────────────────────────────────────────────────────────────────────────
    // Constructor
    // ──────────────────────────────────────────────────────────────────────────

    public Alarm(String name, int hour, int minute) {
        this(name, hour, minute, AlarmCategory.PERSONAL);
    }

    public Alarm(String name, int hour, int minute, AlarmCategory category) {
        validateTime(hour, minute);
        this.id = UUID.randomUUID().toString();
        this.name = name;
        this.hour = hour;
        this.minute = minute;
        this.active = true;
        this.category = category;
        this.soundProfile = new SoundProfile("default", 70);
        this.repetitionConfig = new RepetitionConfig(com.despertador.util.RepetitionType.ONCE);
        this.snoozeCount = 0;
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Activación / desactivación
    // ──────────────────────────────────────────────────────────────────────────

    public void activate() {
        this.active = true;
        this.snoozedUntil = null;
        this.snoozeCount = 0;
    }

    public void deactivate() {
        this.active = false;
        this.snoozedUntil = null;
    }

    public boolean isActive() { return active; }

    // ──────────────────────────────────────────────────────────────────────────
    // Snooze (estado gestionado por SnoozeManager, guardado aquí)
    // ──────────────────────────────────────────────────────────────────────────

    public void setSnoozedUntil(LocalDateTime until) { this.snoozedUntil = until; }
    public LocalDateTime getSnoozedUntil() { return snoozedUntil; }

    public void incrementSnoozeCount() { this.snoozeCount++; }
    public void resetSnoozeCount() { this.snoozeCount = 0; }
    public int getSnoozeCount() { return snoozeCount; }

    public boolean isSnoozed() {
        return snoozedUntil != null && LocalDateTime.now().isBefore(snoozedUntil);
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Validación
    // ──────────────────────────────────────────────────────────────────────────

    private void validateTime(int hour, int minute) {
        if (hour < 0 || hour > 23) {
            throw new IllegalArgumentException("Hora inválida: " + hour + ". Debe estar entre 0 y 23.");
        }
        if (minute < 0 || minute > 59) {
            throw new IllegalArgumentException("Minuto inválido: " + minute + ". Debe estar entre 0 y 59.");
        }
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Getters y setters
    // ──────────────────────────────────────────────────────────────────────────

    public String getId() { return id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getHour() { return hour; }
    public void setHour(int hour) { validateTime(hour, this.minute); this.hour = hour; }

    public int getMinute() { return minute; }
    public void setMinute(int minute) { validateTime(this.hour, minute); this.minute = minute; }

    public AlarmCategory getCategory() { return category; }
    public void setCategory(AlarmCategory category) { this.category = category; }

    public SoundProfile getSoundProfile() { return soundProfile; }
    public void setSoundProfile(SoundProfile soundProfile) { this.soundProfile = soundProfile; }

    public RepetitionConfig getRepetitionConfig() { return repetitionConfig; }
    public void setRepetitionConfig(RepetitionConfig repetitionConfig) { this.repetitionConfig = repetitionConfig; }

    public CircadianMode getCircadianMode() { return circadianMode; }
    public void setCircadianMode(CircadianMode circadianMode) { this.circadianMode = circadianMode; }

    public MathChallenge getMathChallenge() { return mathChallenge; }
    public void setMathChallenge(MathChallenge mathChallenge) { this.mathChallenge = mathChallenge; }

    // ──────────────────────────────────────────────────────────────────────────
    // Presentación
    // ──────────────────────────────────────────────────────────────────────────

    @Override
    public String toString() {
        return String.format("Alarm{id='%s', name='%s', time=%02d:%02d, active=%b, category=%s, repetition=%s}",
                id.substring(0, 8), name, hour, minute, active, category, repetitionConfig.getType());
    }
}
