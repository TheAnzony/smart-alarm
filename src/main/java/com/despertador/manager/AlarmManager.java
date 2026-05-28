package com.despertador.manager;

import com.despertador.feature.CircadianMode;
import com.despertador.feature.MathChallenge;
import com.despertador.feature.SleepRecord;
import com.despertador.feature.SleepStatistics;
import com.despertador.feature.VacationMode;
import com.despertador.model.Alarm;
import com.despertador.model.RepetitionConfig;
import com.despertador.model.SoundProfile;
import com.despertador.util.AlarmCategory;
import com.despertador.util.Difficulty;
import com.despertador.util.RepetitionType;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Fachada del sistema de alarmas. Todo el código externo (Main, tests)
 * interactúa exclusivamente con esta clase, que coordina el resto de componentes.
 *
 * Responsabilidades:
 *  - CRUD de alarmas (crear, eliminar, activar, desactivar).
 *  - Delegar la detección de disparos y conflictos en Scheduler.
 *  - Delegar la posposición en SnoozeManager.
 *  - Gestionar VacationMode y SleepStatistics.
 */
public class AlarmManager {

    private final List<Alarm> alarms = new ArrayList<>();
    private final UserPreferences prefs;
    private final Scheduler scheduler;
    private final SnoozeManager snoozeManager;
    private final VacationMode vacationMode;
    private final SleepStatistics sleepStatistics;

    public AlarmManager() {
        this.prefs = new UserPreferences();
        this.scheduler = new Scheduler();
        this.snoozeManager = new SnoozeManager(prefs.getDefaultSnoozeDurationMin(), 3);
        this.vacationMode = new VacationMode();
        this.sleepStatistics = new SleepStatistics();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // CRUD de alarmas
    // ──────────────────────────────────────────────────────────────────────────

    public Alarm createAlarm(String name, int hour, int minute) {
        return createAlarm(name, hour, minute, AlarmCategory.PERSONAL);
    }

    public Alarm createAlarm(String name, int hour, int minute, AlarmCategory category) {
        Alarm alarm = new Alarm(name, hour, minute, category);
        alarm.setSoundProfile(prefs.getDefaultSound());
        alarms.add(alarm);
        System.out.println("[MANAGER] Alarma creada: " + alarm);
        return alarm;
    }

    public void deleteAlarm(String id) {
        boolean removed = alarms.removeIf(a -> a.getId().equals(id));
        if (removed) System.out.println("[MANAGER] Alarma eliminada: " + id.substring(0, 8));
        else System.out.println("[MANAGER] No se encontró la alarma: " + id.substring(0, 8));
    }

    public void activateAlarm(String id) {
        findById(id).ifPresentOrElse(a -> {
            a.activate();
            System.out.println("[MANAGER] Alarma activada: '" + a.getName() + "'");
        }, () -> System.out.println("[MANAGER] Alarma no encontrada: " + id.substring(0, 8)));
    }

    public void deactivateAlarm(String id) {
        findById(id).ifPresentOrElse(a -> {
            a.deactivate();
            System.out.println("[MANAGER] Alarma desactivada: '" + a.getName() + "'");
        }, () -> System.out.println("[MANAGER] Alarma no encontrada: " + id.substring(0, 8)));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Configuración de alarmas individuales
    // ──────────────────────────────────────────────────────────────────────────

    public void setRepetition(String id, RepetitionType type) {
        findById(id).ifPresent(a -> a.setRepetitionConfig(new RepetitionConfig(type)));
    }

    public void setSoundProfile(String id, String soundName, int volume) {
        findById(id).ifPresent(a -> a.setSoundProfile(new SoundProfile(soundName, volume)));
    }

    public void enableCircadianMode(String id, int rampMin, int initVol, int finalVol) {
        findById(id).ifPresent(a -> a.setCircadianMode(new CircadianMode(rampMin, initVol, finalVol)));
    }

    public void disableCircadianMode(String id) {
        findById(id).ifPresent(a -> a.setCircadianMode(null));
    }

    public void enableMathChallenge(String id, Difficulty difficulty) {
        findById(id).ifPresent(a -> a.setMathChallenge(new MathChallenge(difficulty)));
    }

    public void disableMathChallenge(String id) {
        findById(id).ifPresent(a -> a.setMathChallenge(null));
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Consultas
    // ──────────────────────────────────────────────────────────────────────────

    public List<Alarm> getNextActiveAlarms() {
        Optional<Alarm> next = scheduler.getNextAlarm(alarms);
        return next.map(List::of).orElseGet(List::of);
    }

    public List<String> checkConflicts() {
        List<String> conflicts = scheduler.detectConflicts(alarms);
        if (conflicts.isEmpty()) System.out.println("[MANAGER] No se detectaron conflictos.");
        else conflicts.forEach(c -> System.out.println("[MANAGER] " + c));
        return conflicts;
    }

    public List<Alarm> getTriggeredAlarms() {
        if (vacationMode.isActive()) {
            System.out.println("[MANAGER] Modo vacaciones activo — no se disparan alarmas.");
            return List.of();
        }
        return scheduler.getTriggered(alarms);
    }

    public List<Alarm> getAllAlarms() { return List.copyOf(alarms); }

    public List<Alarm> getActiveAlarms() {
        return alarms.stream().filter(Alarm::isActive).toList();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Snooze y detención
    // ──────────────────────────────────────────────────────────────────────────

    public boolean snoozeAlarm(String id) {
        return findById(id)
                .map(a -> {
                    boolean snoozed = snoozeManager.snooze(a);
                    if (snoozed) sleepStatistics.registerSnooze(a.getId());
                    return snoozed;
                })
                .orElse(false);
    }

    public void stopAlarm(String id) {
        findById(id).ifPresent(a -> {
            a.getSoundProfile().stop();
            snoozeManager.cancelSnooze(a);
            a.resetSnoozeCount();
            // Si es repetición única, desactiva; si tiene días, queda activa para la próxima.
            if (a.getRepetitionConfig().getType() == RepetitionType.ONCE) {
                a.deactivate();
            }
            System.out.println("[MANAGER] Alarma detenida: '" + a.getName() + "'");
        });
    }

    /**
     * Dispara una alarma manualmente (para demos/tests sin esperar la hora real).
     * Aplica CircadianMode si está configurado, o reproduce el sonido directamente.
     */
    public void triggerAlarm(String id) {
        findById(id).ifPresent(a -> {
            if (!a.isActive()) {
                System.out.println("[MANAGER] La alarma '" + a.getName() + "' está inactiva.");
                return;
            }
            System.out.println("[MANAGER] ¡ALARMA! '" + a.getName() + "' — " +
                    String.format("%02d:%02d", a.getHour(), a.getMinute()));
            if (a.getCircadianMode() != null) {
                a.getCircadianMode().startGradualWake(a.getSoundProfile());
            } else {
                a.getSoundProfile().play();
            }
            if (a.getMathChallenge() != null) {
                System.out.println("[MANAGER] Reto matemático: " + a.getMathChallenge().generateQuestion());
            }
        });
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Modo vacaciones
    // ──────────────────────────────────────────────────────────────────────────

    public void enableVacationMode(LocalDate start, LocalDate end) {
        vacationMode.activate(start, end);
    }

    public void disableVacationMode() {
        vacationMode.deactivate();
    }

    public boolean isVacationModeActive() {
        return vacationMode.isActive();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Estadísticas de sueño
    // ──────────────────────────────────────────────────────────────────────────

    public SleepRecord startSleepRecord(String alarmId, LocalDateTime bedTime,
                                        LocalDateTime scheduledWakeTime) {
        return sleepStatistics.startRecord(alarmId, bedTime, scheduledWakeTime);
    }

    public void registerWakeUp(SleepRecord record, LocalDateTime wakeTime) {
        sleepStatistics.registerWakeUp(record, wakeTime);
    }

    public void printSleepSummary() {
        sleepStatistics.printSummary();
    }

    // ──────────────────────────────────────────────────────────────────────────
    // Utilidades
    // ──────────────────────────────────────────────────────────────────────────

    private Optional<Alarm> findById(String id) {
        return alarms.stream().filter(a -> a.getId().equals(id)).findFirst();
    }

    public UserPreferences getPrefs() { return prefs; }

    public void printAllAlarms() {
        if (alarms.isEmpty()) {
            System.out.println("[MANAGER] No hay alarmas registradas.");
            return;
        }
        System.out.println("[MANAGER] Lista de alarmas:");
        alarms.forEach(a -> System.out.println("  " + a));
    }
}
