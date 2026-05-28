package com.despertador.feature;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

/**
 * Registro de una sesión de sueño: cuándo se acostó el usuario,
 * a qué hora sonó la alarma y a qué hora se levantó realmente.
 */
public class SleepRecord {

    private final String alarmId;
    private final LocalDateTime bedTime;
    private final LocalDateTime scheduledWakeTime;
    private LocalDateTime actualWakeTime;
    private int snoozeCount;

    public SleepRecord(String alarmId, LocalDateTime bedTime, LocalDateTime scheduledWakeTime) {
        this.alarmId = alarmId;
        this.bedTime = bedTime;
        this.scheduledWakeTime = scheduledWakeTime;
        this.snoozeCount = 0;
    }

    public void registerWakeUp(LocalDateTime wakeTime) {
        this.actualWakeTime = wakeTime;
    }

    public void incrementSnooze() { this.snoozeCount++; }

    /** Horas dormidas entre bedTime y actualWakeTime. */
    public double getHoursSlept() {
        if (actualWakeTime == null) return 0;
        return ChronoUnit.MINUTES.between(bedTime, actualWakeTime) / 60.0;
    }

    /**
     * Minutos de retraso respecto a la hora programada (positivo = tarde,
     * negativo = antes de lo programado).
     */
    public long getPunctualityMinutes() {
        if (actualWakeTime == null) return 0;
        return ChronoUnit.MINUTES.between(scheduledWakeTime, actualWakeTime);
    }

    public String getAlarmId() { return alarmId; }
    public LocalDateTime getBedTime() { return bedTime; }
    public LocalDateTime getScheduledWakeTime() { return scheduledWakeTime; }
    public LocalDateTime getActualWakeTime() { return actualWakeTime; }
    public int getSnoozeCount() { return snoozeCount; }

    @Override
    public String toString() {
        String shortId = alarmId.substring(0, Math.min(8, alarmId.length()));
        return String.format("SleepRecord{alarm='%s', slept=%.1fh, snoozes=%d, punctuality=%+dmin}",
                shortId, getHoursSlept(), snoozeCount, getPunctualityMinutes());
    }
}
