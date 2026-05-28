package com.despertador.feature;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

class SleepStatisticsTest {

    private SleepStatistics stats;

    @BeforeEach
    void setUp() {
        stats = new SleepStatistics();
    }

    @Test
    void noRecordsReturnsZeroAvg() {
        assertEquals(0.0, stats.getAvgHoursSlept());
    }

    @Test
    void noRecordsReturns100Punctuality() {
        assertEquals(100.0, stats.getPunctuality());
    }

    @Test
    void avgHoursCalculatedCorrectly() {
        LocalDateTime bed  = LocalDateTime.now().minusHours(8);
        LocalDateTime wake = LocalDateTime.now();
        SleepRecord record = stats.startRecord("alarm-1", bed, wake);
        stats.registerWakeUp(record, wake);

        assertEquals(8.0, stats.getAvgHoursSlept(), 0.1);
    }

    @Test
    void punctualityIsZeroWhenAlwaysLate() {
        LocalDateTime scheduled = LocalDateTime.now();
        LocalDateTime actual    = scheduled.plusMinutes(15); // 15 min tarde
        LocalDateTime bed       = scheduled.minusHours(8);

        SleepRecord record = stats.startRecord("alarm-1", bed, scheduled);
        stats.registerWakeUp(record, actual);

        assertEquals(0.0, stats.getPunctuality());
    }

    @Test
    void punctualityIs100WhenAlwaysOnTime() {
        LocalDateTime scheduled = LocalDateTime.now();
        LocalDateTime actual    = scheduled.minusMinutes(5); // 5 min antes
        LocalDateTime bed       = scheduled.minusHours(8);

        SleepRecord record = stats.startRecord("alarm-1", bed, scheduled);
        stats.registerWakeUp(record, actual);

        assertEquals(100.0, stats.getPunctuality());
    }

    @Test
    void registerSnoozeIncrementsCount() {
        LocalDateTime now = LocalDateTime.now();
        SleepRecord record = stats.startRecord("alarm-1", now.minusHours(8), now);
        stats.registerSnooze("alarm-1");
        stats.registerSnooze("alarm-1");

        assertEquals(2, record.getSnoozeCount());
    }

    @Test
    void multipleRecordsAvgIsCorrect() {
        LocalDateTime t1bed  = LocalDateTime.now().minusHours(8);
        LocalDateTime t1wake = LocalDateTime.now();
        SleepRecord r1 = stats.startRecord("a1", t1bed, t1wake);
        stats.registerWakeUp(r1, t1wake); // 8h

        LocalDateTime t2bed  = LocalDateTime.now().minusHours(6);
        LocalDateTime t2wake = LocalDateTime.now();
        SleepRecord r2 = stats.startRecord("a2", t2bed, t2wake);
        stats.registerWakeUp(r2, t2wake); // 6h

        assertEquals(7.0, stats.getAvgHoursSlept(), 0.1); // media = 7h
    }
}
