package com.despertador;

import com.despertador.feature.SleepRecord;
import com.despertador.manager.AlarmManager;
import com.despertador.model.Alarm;
import com.despertador.util.AlarmCategory;
import com.despertador.util.Difficulty;
import com.despertador.util.RepetitionType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Demo de la lógica del despertador inteligente.
 * Ejercita todas las funcionalidades implementadas sin interfaz gráfica.
 */
public class Main {

    public static void main(String[] args) {
        AlarmManager manager = new AlarmManager();

        separator("1. CREAR ALARMAS");
        Alarm trabajo = manager.createAlarm("Trabajo", 7, 0, AlarmCategory.WORK);
        Alarm gym     = manager.createAlarm("Gym",     6, 30, AlarmCategory.SPORT);
        Alarm medicina = manager.createAlarm("Medicina", 7, 3, AlarmCategory.MEDICINE);

        separator("2. CONFIGURAR REPETICIÓN");
        manager.setRepetition(trabajo.getId(), RepetitionType.WEEKDAYS);
        manager.setRepetition(gym.getId(),     RepetitionType.CUSTOM);
        // gym: personalizado (lunes, miércoles, viernes)
        gym.setRepetitionConfig(new com.despertador.model.RepetitionConfig(
                java.time.DayOfWeek.MONDAY, java.time.DayOfWeek.WEDNESDAY, java.time.DayOfWeek.FRIDAY));

        separator("3. CONFIGURAR SONIDOS");
        manager.setSoundProfile(trabajo.getId(), "office-beep", 80);
        manager.setSoundProfile(gym.getId(),     "energetic",   90);

        separator("4. MODO CIRCADIANO (en alarma de trabajo)");
        manager.enableCircadianMode(trabajo.getId(), 10, 20, 80);

        separator("5. RETO MATEMÁTICO (en alarma de medicina)");
        manager.enableMathChallenge(medicina.getId(), Difficulty.EASY);

        separator("6. LISTAR TODAS LAS ALARMAS");
        manager.printAllAlarms();

        separator("7. DETECTAR CONFLICTOS (trabajo 7:00 y medicina 7:03 → conflicto)");
        manager.checkConflicts();

        separator("8. PRÓXIMA ALARMA ACTIVA");
        List<Alarm> next = manager.getNextActiveAlarms();
        next.forEach(a -> System.out.println("  Próxima: " + a.getName() +
                String.format(" (%02d:%02d)", a.getHour(), a.getMinute())));

        separator("9. DISPARAR ALARMA (simulación)");
        manager.triggerAlarm(trabajo.getId());

        separator("10. SNOOZE");
        manager.snoozeAlarm(trabajo.getId());
        manager.snoozeAlarm(trabajo.getId());
        manager.snoozeAlarm(trabajo.getId());
        manager.snoozeAlarm(trabajo.getId()); // debe rechazarse (límite 3)

        separator("11. DETENER ALARMA");
        manager.stopAlarm(trabajo.getId());

        separator("12. DISPARAR ALARMA CON RETO MATEMÁTICO");
        manager.triggerAlarm(medicina.getId());
        // Simulamos respuesta del usuario
        if (medicina.getMathChallenge() != null) {
            String question = medicina.getMathChallenge().generateQuestion();
            System.out.println("  Pregunta: " + question);
            int correctAnswer = medicina.getMathChallenge().getAnswer();
            System.out.println("  Respuesta incorrecta: " + medicina.getMathChallenge().checkAnswer(99));
            System.out.println("  Respuesta correcta:   " + medicina.getMathChallenge().checkAnswer(correctAnswer));
        }

        separator("13. MODO VACACIONES");
        manager.enableVacationMode(LocalDate.now(), LocalDate.now().plusDays(7));
        System.out.println("  Vacaciones activas: " + manager.isVacationModeActive());
        List<Alarm> triggered = manager.getTriggeredAlarms(); // debe devolver []
        System.out.println("  Alarmas disparadas en vacaciones: " + triggered.size());
        manager.disableVacationMode();

        separator("14. ESTADÍSTICAS DE SUEÑO");
        String trabajoId = trabajo.getId();
        SleepRecord record = manager.startSleepRecord(
                trabajoId,
                LocalDateTime.now().minusHours(8),
                LocalDateTime.now());
        manager.snoozeAlarm(trabajoId); // registra un snooze en stats
        manager.registerWakeUp(record, LocalDateTime.now().plusMinutes(10));
        manager.printSleepSummary();

        separator("15. DESACTIVAR Y ELIMINAR ALARMA");
        manager.deactivateAlarm(gym.getId());
        manager.deleteAlarm(gym.getId());
        manager.printAllAlarms();
    }

    private static void separator(String title) {
        System.out.println("\n══════════════════════════════════════════════════");
        System.out.println("  " + title);
        System.out.println("══════════════════════════════════════════════════");
    }
}
