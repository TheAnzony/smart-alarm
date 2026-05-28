package com.despertador.model;

import com.despertador.util.AlarmCategory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class AlarmTest {

    @Test
    void newAlarmIsActiveByDefault() {
        Alarm alarm = new Alarm("Test", 7, 0);
        assertTrue(alarm.isActive());
    }

    @Test
    void deactivateThenActivateResetsState() {
        Alarm alarm = new Alarm("Test", 7, 0);
        alarm.deactivate();
        assertFalse(alarm.isActive());
        alarm.activate();
        assertTrue(alarm.isActive());
    }

    @Test
    void idIsUniquePerInstance() {
        Alarm a1 = new Alarm("A", 6, 0);
        Alarm a2 = new Alarm("B", 6, 0);
        assertNotEquals(a1.getId(), a2.getId());
    }

    @ParameterizedTest
    @CsvSource({"-1, 0", "24, 0", "0, -1", "0, 60", "25, 61"})
    void invalidTimeThrows(int hour, int minute) {
        assertThrows(IllegalArgumentException.class, () -> new Alarm("X", hour, minute));
    }

    @ParameterizedTest
    @CsvSource({"0, 0", "23, 59", "12, 30"})
    void validTimeBoundaries(int hour, int minute) {
        assertDoesNotThrow(() -> new Alarm("X", hour, minute));
    }

    @Test
    void defaultCategoryIsPersonal() {
        Alarm alarm = new Alarm("Test", 8, 0);
        assertEquals(AlarmCategory.PERSONAL, alarm.getCategory());
    }

    @Test
    void snoozeStateTracking() {
        Alarm alarm = new Alarm("Test", 7, 0);
        assertFalse(alarm.isSnoozed());

        alarm.setSnoozedUntil(LocalDateTime.now().plusMinutes(5));
        alarm.incrementSnoozeCount();

        assertTrue(alarm.isSnoozed());
        assertEquals(1, alarm.getSnoozeCount());
    }

    @Test
    void activateResetsSnoozeCounter() {
        Alarm alarm = new Alarm("Test", 7, 0);
        alarm.incrementSnoozeCount();
        alarm.incrementSnoozeCount();
        alarm.activate();
        assertEquals(0, alarm.getSnoozeCount());
        assertNull(alarm.getSnoozedUntil());
    }

    @Test
    void expiredSnoozeIsNotSnoozed() {
        Alarm alarm = new Alarm("Test", 7, 0);
        alarm.setSnoozedUntil(LocalDateTime.now().minusMinutes(1));
        assertFalse(alarm.isSnoozed());
    }
}
