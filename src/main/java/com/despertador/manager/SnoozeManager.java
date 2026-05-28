package com.despertador.manager;

import com.despertador.model.Alarm;

import java.time.LocalDateTime;

/**
 * Gestiona la posposición de alarmas. Conoce la política de límite de snoozes
 * y la duración; delega el estado concreto en cada Alarm.
 */
public class SnoozeManager {

    private final int snoozeDurationMin;
    private final int maxSnoozes;

    public SnoozeManager(int snoozeDurationMin, int maxSnoozes) {
        if (snoozeDurationMin <= 0) throw new IllegalArgumentException("Duración debe ser positiva.");
        if (maxSnoozes <= 0) throw new IllegalArgumentException("Máximo de snoozes debe ser positivo.");
        this.snoozeDurationMin = snoozeDurationMin;
        this.maxSnoozes = maxSnoozes;
    }

    /**
     * Pospone la alarma si no se ha superado el límite.
     * @return true si se pospuso; false si ya se alcanzó el máximo.
     */
    public boolean snooze(Alarm alarm) {
        if (alarm.getSnoozeCount() >= maxSnoozes) {
            System.out.println("[SNOOZE] Límite de " + maxSnoozes + " pospuestas alcanzado para '" + alarm.getName() + "'.");
            return false;
        }
        LocalDateTime until = LocalDateTime.now().plusMinutes(snoozeDurationMin);
        alarm.setSnoozedUntil(until);
        alarm.incrementSnoozeCount();
        System.out.printf("[SNOOZE] '%s' pospuesta %d min (intento %d/%d). Suena a las %02d:%02d%n",
                alarm.getName(), snoozeDurationMin, alarm.getSnoozeCount(), maxSnoozes,
                until.getHour(), until.getMinute());
        return true;
    }

    public void cancelSnooze(Alarm alarm) {
        alarm.setSnoozedUntil(null);
        System.out.println("[SNOOZE] Snooze cancelado para '" + alarm.getName() + "'.");
    }

    public int getRemaining(Alarm alarm) {
        return maxSnoozes - alarm.getSnoozeCount();
    }

    public int getSnoozeDurationMin() { return snoozeDurationMin; }
    public int getMaxSnoozes() { return maxSnoozes; }
}
