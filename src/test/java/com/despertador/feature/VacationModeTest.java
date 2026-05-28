package com.despertador.feature;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class VacationModeTest {

    @Test
    void inactiveByDefault() {
        assertFalse(new VacationMode().isActive());
    }

    @Test
    void activateWithFutureDatesIsActive() {
        VacationMode vm = new VacationMode();
        vm.activate(LocalDate.now(), LocalDate.now().plusDays(7));
        assertTrue(vm.isActive());
    }

    @Test
    void deactivateStopsMode() {
        VacationMode vm = new VacationMode();
        vm.activate(LocalDate.now(), LocalDate.now().plusDays(7));
        vm.deactivate();
        assertFalse(vm.isActive());
    }

    @Test
    void endBeforeStartThrows() {
        VacationMode vm = new VacationMode();
        assertThrows(IllegalArgumentException.class,
                () -> vm.activate(LocalDate.now().plusDays(5), LocalDate.now()));
    }

    @Test
    void expiredVacationIsNotActive() {
        VacationMode vm = new VacationMode();
        // Fechas ya pasadas
        vm.activate(LocalDate.now().minusDays(10), LocalDate.now().minusDays(1));
        assertFalse(vm.isActive()); // auto-desactiva al consultar
    }

    @Test
    void futurVacationIsNotActiveYet() {
        VacationMode vm = new VacationMode();
        vm.activate(LocalDate.now().plusDays(5), LocalDate.now().plusDays(10));
        assertFalse(vm.isActive()); // aún no empieza
    }

    @Test
    void sameDayStartAndEndIsActive() {
        VacationMode vm = new VacationMode();
        vm.activate(LocalDate.now(), LocalDate.now());
        assertTrue(vm.isActive());
    }
}
