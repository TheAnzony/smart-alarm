package com.despertador.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;

class SoundProfileTest {

    @Test
    void defaultGradualIncreaseIsFalse() {
        SoundProfile sp = new SoundProfile("beep", 50);
        assertFalse(sp.isGradualIncrease());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 101, 200, -100})
    void invalidVolumeThrows(int volume) {
        assertThrows(IllegalArgumentException.class, () -> new SoundProfile("beep", volume));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 50, 100})
    void validVolumeBoundaries(int volume) {
        assertDoesNotThrow(() -> new SoundProfile("beep", volume));
    }

    @Test
    void setVolumeUpdatesValue() {
        SoundProfile sp = new SoundProfile("beep", 50);
        sp.setVolume(80);
        assertEquals(80, sp.getVolume());
    }

    @Test
    void setVolumeInvalidThrows() {
        SoundProfile sp = new SoundProfile("beep", 50);
        assertThrows(IllegalArgumentException.class, () -> sp.setVolume(-1));
    }
}
