package com.despertador.feature;

import java.time.LocalDate;

/**
 * Modo vacaciones: suspende todas las alarmas durante un rango de fechas.
 * Las alarmas no se eliminan ni desactivan individualmente; el Scheduler
 * consulta este modo antes de disparar cualquier alarma (RN-8).
 */
public class VacationMode {

    private boolean active;
    private LocalDate startDate;
    private LocalDate endDate;

    public VacationMode() {
        this.active = false;
    }

    public void activate(LocalDate start, LocalDate end) {
        if (end.isBefore(start)) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la de inicio.");
        }
        this.startDate = start;
        this.endDate = end;
        this.active = true;
        System.out.println("[VACACIONES] Modo vacaciones activado: " + start + " → " + end);
    }

    public void deactivate() {
        this.active = false;
        System.out.println("[VACACIONES] Modo vacaciones desactivado.");
    }

    /**
     * Comprueba si el modo vacaciones está activo para la fecha dada.
     * También desactiva automáticamente si la fecha ya ha pasado.
     */
    public boolean isActive() {
        if (!active) return false;
        LocalDate today = LocalDate.now();
        if (today.isAfter(endDate)) {
            deactivate();
            return false;
        }
        return !today.isBefore(startDate);
    }

    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }

    @Override
    public String toString() {
        return "VacationMode{active=" + active + ", start=" + startDate + ", end=" + endDate + "}";
    }
}
