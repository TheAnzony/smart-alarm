package com.despertador.util;

public enum RepetitionType {
    /** La alarma suena una sola vez. */
    ONCE,
    /** Todos los días. */
    DAILY,
    /** Solo de lunes a viernes. */
    WEEKDAYS,
    /** Solo sábado y domingo. */
    WEEKENDS,
    /** Días concretos definidos por el usuario. */
    CUSTOM
}
