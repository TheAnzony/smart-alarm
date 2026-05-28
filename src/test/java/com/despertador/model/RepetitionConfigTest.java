package com.despertador.model;

import com.despertador.util.RepetitionType;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;

import static org.junit.jupiter.api.Assertions.*;

class RepetitionConfigTest {

    @Test
    void onceShouldRingOnAnyDay() {
        RepetitionConfig config = new RepetitionConfig(RepetitionType.ONCE);
        for (DayOfWeek day : DayOfWeek.values()) {
            assertTrue(config.shouldRingOn(day), "ONCE debe sonar cualquier día: " + day);
        }
    }

    @Test
    void dailyShouldRingEveryDay() {
        RepetitionConfig config = new RepetitionConfig(RepetitionType.DAILY);
        for (DayOfWeek day : DayOfWeek.values()) {
            assertTrue(config.shouldRingOn(day));
        }
    }

    @Test
    void weekdaysRingsMonToFri() {
        RepetitionConfig config = new RepetitionConfig(RepetitionType.WEEKDAYS);
        assertTrue(config.shouldRingOn(DayOfWeek.MONDAY));
        assertTrue(config.shouldRingOn(DayOfWeek.FRIDAY));
        assertFalse(config.shouldRingOn(DayOfWeek.SATURDAY));
        assertFalse(config.shouldRingOn(DayOfWeek.SUNDAY));
    }

    @Test
    void weekendsRingsSatAndSun() {
        RepetitionConfig config = new RepetitionConfig(RepetitionType.WEEKENDS);
        assertTrue(config.shouldRingOn(DayOfWeek.SATURDAY));
        assertTrue(config.shouldRingOn(DayOfWeek.SUNDAY));
        assertFalse(config.shouldRingOn(DayOfWeek.MONDAY));
    }

    @Test
    void customRingsOnlyOnSpecifiedDays() {
        RepetitionConfig config = new RepetitionConfig(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY);
        assertTrue(config.shouldRingOn(DayOfWeek.MONDAY));
        assertTrue(config.shouldRingOn(DayOfWeek.WEDNESDAY));
        assertFalse(config.shouldRingOn(DayOfWeek.TUESDAY));
        assertFalse(config.shouldRingOn(DayOfWeek.THURSDAY));
    }

    @Test
    void getNextOccurrenceIsNotNull() {
        RepetitionConfig config = new RepetitionConfig(RepetitionType.DAILY);
        assertNotNull(config.getNextOccurrence());
    }
}
