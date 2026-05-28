package com.despertador.model;

import com.despertador.util.RepetitionType;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.Set;

/**
 * Configuración de repetición semanal de una alarma.
 * ONCE: suena solo el día de creación.
 * DAILY/WEEKDAYS/WEEKENDS: se calculan automáticamente los días.
 * CUSTOM: el usuario especifica exactamente qué días.
 */
public class RepetitionConfig {

    private RepetitionType type;
    private Set<DayOfWeek> days;

    public RepetitionConfig(RepetitionType type) {
        this.type = type;
        this.days = resolveDays(type);
    }

    /** Constructor para RepetitionType.CUSTOM con días explícitos. */
    public RepetitionConfig(DayOfWeek... customDays) {
        this.type = RepetitionType.CUSTOM;
        this.days = EnumSet.copyOf(Arrays.asList(customDays));
    }

    private Set<DayOfWeek> resolveDays(RepetitionType type) {
        return switch (type) {
            case DAILY   -> EnumSet.allOf(DayOfWeek.class);
            case WEEKDAYS -> EnumSet.of(
                    DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                    DayOfWeek.THURSDAY, DayOfWeek.FRIDAY);
            case WEEKENDS -> EnumSet.of(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY);
            default      -> EnumSet.noneOf(DayOfWeek.class); // ONCE / CUSTOM vacío
        };
    }

    public boolean shouldRingOn(DayOfWeek day) {
        if (type == RepetitionType.ONCE) {
            return true; // se evalúa una sola vez; el Scheduler controla el consumo
        }
        return days.contains(day);
    }

    /** Devuelve la próxima fecha a partir de hoy en que debe sonar. */
    public LocalDate getNextOccurrence() {
        LocalDate today = LocalDate.now();
        if (type == RepetitionType.ONCE) {
            return today;
        }
        for (int i = 0; i < 7; i++) {
            LocalDate candidate = today.plusDays(i);
            if (days.contains(candidate.getDayOfWeek())) {
                return candidate;
            }
        }
        return today; // no debería ocurrir si days no está vacío
    }

    public RepetitionType getType() { return type; }

    public Set<DayOfWeek> getDays() { return days; }

    public void setDays(Set<DayOfWeek> days) {
        this.type = RepetitionType.CUSTOM;
        this.days = days;
    }

    @Override
    public String toString() {
        return "RepetitionConfig{type=" + type + ", days=" + days + "}";
    }
}
