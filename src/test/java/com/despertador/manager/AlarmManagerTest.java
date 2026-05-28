package com.despertador.manager;

import com.despertador.model.Alarm;
import com.despertador.util.AlarmCategory;
import com.despertador.util.RepetitionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class AlarmManagerTest {

    private AlarmManager manager;

    @BeforeEach
    void setUp() {
        manager = new AlarmManager();
    }

    @Test
    void createAlarmAddsToList() {
        manager.createAlarm("Trabajo", 7, 0);
        assertEquals(1, manager.getAllAlarms().size());
    }

    @Test
    void createAlarmWithCategoryIsActive() {
        Alarm alarm = manager.createAlarm("Gym", 6, 30, AlarmCategory.SPORT);
        assertTrue(alarm.isActive());
        assertEquals(AlarmCategory.SPORT, alarm.getCategory());
    }

    @Test
    void deleteAlarmRemovesFromList() {
        Alarm alarm = manager.createAlarm("Test", 8, 0);
        manager.deleteAlarm(alarm.getId());
        assertTrue(manager.getAllAlarms().isEmpty());
    }

    @Test
    void deleteNonExistentIdDoesNotThrow() {
        assertDoesNotThrow(() -> manager.deleteAlarm("id-inexistente-00000000"));
    }

    @Test
    void deactivateAlarmChangesState() {
        Alarm alarm = manager.createAlarm("Test", 9, 0);
        manager.deactivateAlarm(alarm.getId());
        assertFalse(alarm.isActive());
    }

    @Test
    void activateAlarmRestoresState() {
        Alarm alarm = manager.createAlarm("Test", 9, 0);
        manager.deactivateAlarm(alarm.getId());
        manager.activateAlarm(alarm.getId());
        assertTrue(alarm.isActive());
    }

    @Test
    void getActiveAlarmsExcludesInactive() {
        Alarm active   = manager.createAlarm("Activa",   7, 0);
        Alarm inactive = manager.createAlarm("Inactiva", 8, 0);
        manager.deactivateAlarm(inactive.getId());

        List<Alarm> activeList = manager.getActiveAlarms();
        assertEquals(1, activeList.size());
        assertEquals(active.getId(), activeList.get(0).getId());
    }

    @Test
    void conflictDetectedThroughManager() {
        manager.createAlarm("A", 7, 0);
        manager.createAlarm("B", 7, 2);
        assertFalse(manager.checkConflicts().isEmpty());
    }

    @Test
    void vacationModeBlocksTriggeredAlarms() {
        manager.createAlarm("Test", 7, 0);
        manager.enableVacationMode(LocalDate.now(), LocalDate.now().plusDays(1));
        assertTrue(manager.isVacationModeActive());
        assertEquals(0, manager.getTriggeredAlarms().size());
        manager.disableVacationMode();
    }

    @Test
    void snoozeReachesLimitAndFails() {
        Alarm alarm = manager.createAlarm("Test", 7, 0);
        assertTrue(manager.snoozeAlarm(alarm.getId()));
        assertTrue(manager.snoozeAlarm(alarm.getId()));
        assertTrue(manager.snoozeAlarm(alarm.getId()));
        assertFalse(manager.snoozeAlarm(alarm.getId())); // 4.º intento rechazado
    }

    @Test
    void stopAlarmOnceTypeSetsInactive() {
        Alarm alarm = manager.createAlarm("Once", 7, 0);
        // ONCE es la repetición por defecto
        manager.stopAlarm(alarm.getId());
        assertFalse(alarm.isActive());
    }

    @Test
    void stopAlarmWeekdaysKeepsActive() {
        Alarm alarm = manager.createAlarm("Diaria", 7, 0);
        manager.setRepetition(alarm.getId(), RepetitionType.WEEKDAYS);
        manager.stopAlarm(alarm.getId());
        assertTrue(alarm.isActive()); // debe seguir activa para el próximo día laborable
    }

    @Test
    void setRepetitionChangesConfig() {
        Alarm alarm = manager.createAlarm("Test", 7, 0);
        manager.setRepetition(alarm.getId(), RepetitionType.DAILY);
        assertEquals(RepetitionType.DAILY, alarm.getRepetitionConfig().getType());
    }
}
