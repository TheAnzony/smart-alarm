package com.despertador.manager;

import com.despertador.model.Alarm;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SnoozeManagerTest {

    private SnoozeManager snoozeManager;
    private Alarm alarm;

    @BeforeEach
    void setUp() {
        snoozeManager = new SnoozeManager(5, 3);
        alarm = new Alarm("Test", 7, 0);
    }

    @Test
    void firstSnoozeSucceeds() {
        assertTrue(snoozeManager.snooze(alarm));
        assertEquals(1, alarm.getSnoozeCount());
        assertTrue(alarm.isSnoozed());
    }

    @Test
    void snoozeUpToMaxSucceeds() {
        assertTrue(snoozeManager.snooze(alarm));
        assertTrue(snoozeManager.snooze(alarm));
        assertTrue(snoozeManager.snooze(alarm));
        assertEquals(3, alarm.getSnoozeCount());
    }

    @Test
    void snoozeAboveMaxFails() {
        snoozeManager.snooze(alarm);
        snoozeManager.snooze(alarm);
        snoozeManager.snooze(alarm);
        assertFalse(snoozeManager.snooze(alarm));
        assertEquals(3, alarm.getSnoozeCount()); // no incrementó
    }

    @Test
    void remainingDecreasesWithEachSnooze() {
        assertEquals(3, snoozeManager.getRemaining(alarm));
        snoozeManager.snooze(alarm);
        assertEquals(2, snoozeManager.getRemaining(alarm));
        snoozeManager.snooze(alarm);
        assertEquals(1, snoozeManager.getRemaining(alarm));
    }

    @Test
    void cancelSnoozeClearsState() {
        snoozeManager.snooze(alarm);
        assertTrue(alarm.isSnoozed());
        snoozeManager.cancelSnooze(alarm);
        assertFalse(alarm.isSnoozed());
        assertNull(alarm.getSnoozedUntil());
    }

    @Test
    void invalidDurationThrows() {
        assertThrows(IllegalArgumentException.class, () -> new SnoozeManager(0, 3));
        assertThrows(IllegalArgumentException.class, () -> new SnoozeManager(-5, 3));
    }

    @Test
    void invalidMaxThrows() {
        assertThrows(IllegalArgumentException.class, () -> new SnoozeManager(5, 0));
    }
}
