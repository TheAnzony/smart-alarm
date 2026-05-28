package com.despertador.feature;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalDouble;

/**
 * Perfil de sueño: acumula registros de sesiones y ofrece estadísticas
 * sobre horas dormidas, veces pospuestas y puntualidad.
 */
public class SleepStatistics {

    private final List<SleepRecord> records = new ArrayList<>();

    /** Abre un nuevo registro de sueño para una alarma concreta. */
    public SleepRecord startRecord(String alarmId, LocalDateTime bedTime,
                                   LocalDateTime scheduledWakeTime) {
        SleepRecord record = new SleepRecord(alarmId, bedTime, scheduledWakeTime);
        records.add(record);
        return record;
    }

    /** Cierra el registro al detectar que el usuario se ha levantado. */
    public void registerWakeUp(SleepRecord record, LocalDateTime wakeTime) {
        record.registerWakeUp(wakeTime);
        System.out.println("[ESTADÍSTICAS] " + record);
    }

    /** Registra una posposición en el registro más reciente de esa alarma. */
    public void registerSnooze(String alarmId) {
        getLastRecord(alarmId).ifPresent(r -> {
            r.incrementSnooze();
            System.out.println("[ESTADÍSTICAS] Snooze registrado para alarma " + alarmId.substring(0, Math.min(8, alarmId.length())));
        });
    }

    public double getAvgHoursSlept() {
        OptionalDouble avg = records.stream()
                .mapToDouble(SleepRecord::getHoursSlept)
                .filter(h -> h > 0)
                .average();
        return avg.orElse(0);
    }

    /**
     * Porcentaje de registros en los que el usuario se levantó a tiempo
     * (retraso ≤ 0 minutos respecto a la hora programada).
     */
    public double getPunctuality() {
        if (records.isEmpty()) return 100.0;
        long onTime = records.stream()
                .filter(r -> r.getActualWakeTime() != null)
                .filter(r -> r.getPunctualityMinutes() <= 0)
                .count();
        long withWakeUp = records.stream()
                .filter(r -> r.getActualWakeTime() != null)
                .count();
        if (withWakeUp == 0) return 100.0;
        return (onTime * 100.0) / withWakeUp;
    }

    public List<SleepRecord> getRecords() { return List.copyOf(records); }

    private java.util.Optional<SleepRecord> getLastRecord(String alarmId) {
        for (int i = records.size() - 1; i >= 0; i--) {
            if (records.get(i).getAlarmId().equals(alarmId)) {
                return java.util.Optional.of(records.get(i));
            }
        }
        return java.util.Optional.empty();
    }

    public void printSummary() {
        System.out.printf("[ESTADÍSTICAS] Registros: %d | Media horas: %.1f | Puntualidad: %.0f%%%n",
                records.size(), getAvgHoursSlept(), getPunctuality());
    }
}
