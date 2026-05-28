# Diagrama de clases UML

```mermaid
classDiagram
    class AlarmManager {
        -List~Alarm~ alarms
        -UserPreferences prefs
        -VacationMode vacation
        +createAlarm(name, h, m) Alarm
        +deleteAlarm(id) void
        +activate(id) void
        +getNextActiveAlarms() List
        +checkConflicts() List
    }
    class Alarm {
        -String id
        -String name
        -int hour
        -int minute
        -boolean active
        -AlarmCategory category
        +activate() void
        +deactivate() void
        +isActive() boolean
    }
    class SoundProfile {
        -String soundName
        -int volume
        -boolean gradualIncrease
        +play() void
        +stop() void
        +setVolume(v) void
    }
    class RepetitionConfig {
        -RepetitionType type
        -Set~DayOfWeek~ days
        +shouldRingOn(day) boolean
        +getNextOccurrence() LocalDate
    }
    class SnoozeManager {
        -int snoozeDurationMin
        -int maxSnoozes
        +snooze(alarm) boolean
        +cancelSnooze(alarm) void
        +getRemaining(alarm) int
    }
    class CircadianMode {
        -int rampDurationMin
        -int initialVolume
        -int finalVolume
        +startGradualWake(s) void
        +isActive() boolean
    }
    class Scheduler {
        +getTriggered(alarms) List
        +getNextAlarm(alarms) Alarm
        +detectConflicts(alarms) List
    }
    class SleepStatistics {
        -List~SleepRecord~ records
        +registerSleep(bed, wake) void
        +registerSnooze(id) void
        +getAvgHoursSlept() double
        +getPunctuality() double
    }
    class MathChallenge {
        -Difficulty difficulty
        -int answer
        +generateQuestion() String
        +checkAnswer(n) boolean
    }
    class VacationMode {
        -boolean active
        -LocalDate startDate
        -LocalDate endDate
        +activate(start, end) void
        +deactivate() void
        +isActive() boolean
    }
    class UserPreferences {
        -int defaultVolume
        -int defaultSnoozeDuration
        +getDefaultSound() SoundProfile
    }
    class AlarmCategory {
        <<enumeration>>
        WORK
        STUDY
        SPORT
        MEDICINE
        PERSONAL
    }

    AlarmManager "1" *-- "0..*" Alarm : manages
    AlarmManager "1" *-- "1" Scheduler : uses
    AlarmManager "1" *-- "1" SnoozeManager : uses
    AlarmManager "1" *-- "1" VacationMode : has
    AlarmManager "1" *-- "1" SleepStatistics : tracks
    AlarmManager "1" o-- "1" UserPreferences : configured by
    Alarm "1" *-- "1" SoundProfile : has
    Alarm "1" *-- "1" RepetitionConfig : has
    Alarm "1" o-- "1" AlarmCategory : tagged as
    Alarm "1" o-- "0..1" CircadianMode : may use
    Alarm "1" o-- "0..1" MathChallenge : may require
```

## Justificación

- **`AlarmManager` como fachada:** el `Main` solo interactúa con él; nunca toca las
  clases internas directamente. Esto desacopla responsabilidades.
- **Composición (`*--`):** el "todo" posee a la "parte" y esta no existe sin él.
  Un `Alarm` posee su `SoundProfile` y su `RepetitionConfig`.
- **Agregación (`o--`):** la "parte" puede existir por su cuenta, como
  `UserPreferences` o `AlarmCategory`.
- **Multiplicidad `0..1`** en `CircadianMode` y `MathChallenge`: son funcionalidades
  opcionales por alarma.
- **Encapsulación:** todos los atributos son privados (`-`) para garantizar la
  coherencia interna; el acceso se realiza por métodos públicos (`+`) que validan.
