package com.despertador.manager;

import com.despertador.model.Alarm;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Evalúa qué alarmas deben dispararse y detecta conflictos de horario.
 * No tiene estado propio: opera sobre la lista de alarmas que le pasa AlarmManager.
 */
public class Scheduler {

    private static final int CONFLICT_THRESHOLD_MIN = 5;

    /**
     * Devuelve las alarmas que deben sonar en este momento.
     * Una alarma "dispara" si: está activa, no está pospuesta, y su hora:minuto
     * coincide con el minuto actual Y su repetición incluye el día actual.
     */
    public List<Alarm> getTriggered(List<Alarm> alarms) {
        LocalDateTime now = LocalDateTime.now();
        List<Alarm> triggered = new ArrayList<>();
        for (Alarm a : alarms) {
            if (!a.isActive()) continue;
            if (a.isSnoozed()) {
                // Comprueba si el snooze ya expiró
                if (now.isBefore(a.getSnoozedUntil())) continue;
                a.setSnoozedUntil(null); // snooze expirado → dispara
            }
            if (a.getHour() == now.getHour() && a.getMinute() == now.getMinute()
                    && a.getRepetitionConfig().shouldRingOn(now.getDayOfWeek())) {
                triggered.add(a);
            }
        }
        return triggered;
    }

    /**
     * Devuelve la próxima alarma activa que va a sonar (la más cercana en el tiempo).
     */
    public Optional<Alarm> getNextAlarm(List<Alarm> alarms) {
        LocalDateTime now = LocalDateTime.now();
        return alarms.stream()
                .filter(Alarm::isActive)
                .filter(a -> !a.isSnoozed())
                .min(Comparator.comparingLong(a -> minutesUntil(a, now)));
    }

    /**
     * Detecta pares de alarmas cuyas horas están separadas menos de CONFLICT_THRESHOLD_MIN minutos.
     */
    public List<String> detectConflicts(List<Alarm> alarms) {
        List<String> conflicts = new ArrayList<>();
        List<Alarm> active = alarms.stream().filter(Alarm::isActive).toList();

        for (int i = 0; i < active.size(); i++) {
            for (int j = i + 1; j < active.size(); j++) {
                Alarm a = active.get(i);
                Alarm b = active.get(j);
                int diff = Math.abs(toMinutes(a) - toMinutes(b));
                if (diff < CONFLICT_THRESHOLD_MIN) {
                    conflicts.add(String.format("CONFLICTO: '%s' (%02d:%02d) y '%s' (%02d:%02d) — %d min de diferencia",
                            a.getName(), a.getHour(), a.getMinute(),
                            b.getName(), b.getHour(), b.getMinute(), diff));
                }
            }
        }
        return conflicts;
    }

    private int toMinutes(Alarm a) {
        return a.getHour() * 60 + a.getMinute();
    }

    private long minutesUntil(Alarm a, LocalDateTime now) {
        int alarmMinutes = a.getHour() * 60 + a.getMinute();
        int nowMinutes = now.getHour() * 60 + now.getMinute();
        int diff = alarmMinutes - nowMinutes;
        if (diff < 0) diff += 24 * 60; // la alarma es mañana
        return diff;
    }
}
