package com.despertador.manager;

import com.despertador.model.Alarm;
import com.despertador.model.RepetitionConfig;
import com.despertador.util.RepetitionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class SchedulerTest {

    private Scheduler scheduler;

    @BeforeEach
    void setUp() {
        scheduler = new Scheduler();
    }

    @Test
    void noConflictsWhenAlarmsAreFarApart() {
        Alarm a = new Alarm("A", 7, 0);
        Alarm b = new Alarm("B", 9, 0);
        List<String> conflicts = scheduler.detectConflicts(List.of(a, b));
        assertTrue(conflicts.isEmpty());
    }

    @Test
    void conflictDetectedWhenAlarmsWithin5Minutes() {
        Alarm a = new Alarm("Trabajo", 7, 0);
        Alarm b = new Alarm("Medicina", 7, 3);
        List<String> conflicts = scheduler.detectConflicts(List.of(a, b));
        assertEquals(1, conflicts.size());
        assertTrue(conflicts.get(0).contains("Trabajo"));
        assertTrue(conflicts.get(0).contains("Medicina"));
    }

    @Test
    void exactlyAtThresholdIsConflict() {
        // umbral es < 5 minutos; diferencia de 4 es conflicto
        Alarm a = new Alarm("A", 8, 0);
        Alarm b = new Alarm("B", 8, 4);
        assertFalse(scheduler.detectConflicts(List.of(a, b)).isEmpty());
    }

    @Test
    void exactlyAtThresholdBoundaryIsNotConflict() {
        // diferencia de 5 minutos: no es conflicto (< 5 es el criterio)
        Alarm a = new Alarm("A", 8, 0);
        Alarm b = new Alarm("B", 8, 5);
        assertTrue(scheduler.detectConflicts(List.of(a, b)).isEmpty());
    }

    @Test
    void inactiveAlarmsIgnoredInConflictDetection() {
        Alarm a = new Alarm("A", 7, 0);
        Alarm b = new Alarm("B", 7, 1);
        b.deactivate();
        assertTrue(scheduler.detectConflicts(List.of(a, b)).isEmpty());
    }

    @Test
    void getNextAlarmReturnsEmptyForNoAlarms() {
        Optional<Alarm> next = scheduler.getNextAlarm(List.of());
        assertTrue(next.isEmpty());
    }

    @Test
    void getNextAlarmIgnoresInactiveAlarms() {
        Alarm inactive = new Alarm("Inactiva", 6, 0);
        inactive.deactivate();
        Optional<Alarm> next = scheduler.getNextAlarm(List.of(inactive));
        assertTrue(next.isEmpty());
    }

    @Test
    void getNextAlarmReturnsSingleActiveAlarm() {
        Alarm alarm = new Alarm("Unica", 10, 0);
        alarm.setRepetitionConfig(new RepetitionConfig(RepetitionType.DAILY));
        Optional<Alarm> next = scheduler.getNextAlarm(List.of(alarm));
        assertTrue(next.isPresent());
        assertEquals("Unica", next.get().getName());
    }
}
