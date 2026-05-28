# Smart Alarm — Despertador inteligente

Lógica interna (sin interfaz gráfica) de una aplicación de despertador inteligente
inspirada en los despertadores de un smartphone moderno, desarrollada en Java 21 con
diseño orientado a objetos.

---

## 1. Descripción del proyecto

Smart Alarm es la **lógica de negocio** de un sistema de alarmas inteligente. Permite
crear y gestionar múltiples alarmas con repetición semanal, sonidos personalizados,
posposición (snooze) y varias funcionalidades avanzadas. No incluye interfaz visual:
toda la interacción se comprueba mediante una clase `Main` que ejercita los 15 escenarios
funcionales del sistema.

## 2. Objetivos

- Modelar un dominio real (alarmas de smartphone) con orientación a objetos.
- Desacoplar la lógica de negocio de cualquier interfaz.
- Aplicar buenas prácticas: encapsulación, responsabilidad única y principios SOLID.
- Gestionar el desarrollo de forma incremental con Git y GitHub.

## 3. Tecnologías utilizadas

| Herramienta | Uso |
|-------------|-----|
| Java 21 (LTS) | Lenguaje principal |
| Maven | Build y gestión de dependencias |
| JUnit 5 | Tests unitarios |
| Git + GitHub | Control de versiones |
| Mermaid | Diagramas UML |

## 4. Instalación y ejecución

Requisitos previos: **JDK 21** y **Maven** instalados.

```bash
# Clonar el repositorio
git clone https://github.com/<usuario>/smart-alarm.git
cd smart-alarm

# Compilar
mvn compile

# Ejecutar la demo (Main)
mvn exec:java

# Ejecutar los tests
mvn test
```

> **Sin Maven:** también se puede compilar con javac directamente:
> ```bash
> javac --release 21 -d target/classes $(find src/main/java -name "*.java")
> java -cp target/classes com.despertador.Main
> ```

## 5. Estructura del proyecto

```
smart-alarm/
├── src/
│   ├── main/java/com/despertador/
│   │   ├── Main.java                    # Demo con 15 escenarios funcionales
│   │   ├── model/
│   │   │   ├── Alarm.java               # Entidad central
│   │   │   ├── SoundProfile.java        # Perfil de sonido y volumen
│   │   │   └── RepetitionConfig.java    # Repetición semanal (ONCE/DAILY/WEEKDAYS/WEEKENDS/CUSTOM)
│   │   ├── manager/
│   │   │   ├── AlarmManager.java        # Fachada: único punto de entrada externo
│   │   │   ├── Scheduler.java           # Detección de disparos y conflictos
│   │   │   ├── SnoozeManager.java       # Lógica de posposición con límite
│   │   │   └── UserPreferences.java     # Valores por defecto del usuario
│   │   ├── feature/
│   │   │   ├── CircadianMode.java       # Despertar progresivo con rampa de volumen
│   │   │   ├── VacationMode.java        # Suspensión temporal de todas las alarmas
│   │   │   ├── MathChallenge.java       # Reto matemático para apagar la alarma
│   │   │   ├── SleepStatistics.java     # Estadísticas de sueño y puntualidad
│   │   │   └── SleepRecord.java         # Registro de una sesión de sueño
│   │   └── util/
│   │       ├── AlarmCategory.java       # WORK / STUDY / SPORT / MEDICINE / PERSONAL
│   │       ├── RepetitionType.java      # ONCE / DAILY / WEEKDAYS / WEEKENDS / CUSTOM
│   │       └── Difficulty.java          # EASY / MEDIUM / HARD
│   └── test/java/com/despertador/       # Tests JUnit 5 (pendiente de ampliar)
├── docs/
│   ├── diagrams/
│   │   ├── class-diagram.md             # Diagrama de clases UML (Mermaid) + justificación
│   │   └── use-case-diagram.md          # Diagrama de casos de uso UML (Mermaid)
│   ├── use-cases/
│   │   └── use-cases.md                 # Especificación completa CU-01 a CU-04
│   └── ai/
│       └── ai-usage.md                  # Registro del uso de IA generativa
├── pom.xml
└── README.md
```

## 6. Diseño orientado a objetos

### Clases, responsabilidades y relaciones

| Clase | Responsabilidad |
|-------|----------------|
| `AlarmManager` | **Fachada.** Único punto de contacto para el código externo. Coordina todos los subsistemas. |
| `Alarm` | Entidad central. Almacena configuración y estado (activa, pospuesta, contador snooze). |
| `SoundProfile` | Perfil de audio: nombre del sonido, volumen 0-100, opción de subida gradual. |
| `RepetitionConfig` | Regla de repetición semanal; calcula si debe sonar un día concreto y la próxima fecha. |
| `Scheduler` | Sin estado. Opera sobre la lista de alarmas para detectar disparos y conflictos. |
| `SnoozeManager` | Aplica la política de snooze (duración y límite máximo) sobre cualquier alarma. |
| `UserPreferences` | Repositorio de valores por defecto (volumen, duración de snooze, sonido). |
| `CircadianMode` | Despertar progresivo: simula una rampa de volumen de `initialVolume` a `finalVolume`. |
| `VacationMode` | Suspende todas las alarmas entre dos fechas sin eliminarlas (RN-8). |
| `MathChallenge` | Genera operaciones matemáticas en tres niveles; bloquea el apagado hasta respuesta correcta. |
| `SleepStatistics` | Acumula `SleepRecord`s y calcula media de horas dormidas y porcentaje de puntualidad. |
| `SleepRecord` | Registro inmutable de una sesión: hora de acostarse, hora programada, hora real, snoozes. |

### Decisiones de diseño clave

**Patrón Fachada (`AlarmManager`):** todo el código externo solo habla con `AlarmManager`.
Esto permite cambiar la implementación interna sin afectar a los clientes.

**Composición vs. Agregación:** `Alarm` *posee* su `SoundProfile` y `RepetitionConfig`
(no existen sin la alarma → composición). `UserPreferences` y `AlarmCategory` existen
independientemente → agregación.

**Opcionalidad con `null`:** `CircadianMode` y `MathChallenge` son `null` por defecto en
cada `Alarm`. El `AlarmManager` comprueba `!= null` antes de usarlos, evitando
`NullPointerException` sin necesidad de un `Optional` de API pública.

**Encapsulación total:** todos los atributos son `private`. Los setters validan rangos
(hora 0-23, minuto 0-59, volumen 0-100) antes de asignar. El ID de `Alarm` es `final`
e inmutable (RN-3).

**SRP aplicado:** `Scheduler` no tiene estado; `SnoozeManager` no conoce la lógica de
alarmas en sí; `SleepStatistics` no depende de cómo suena una alarma.

## 7. Diagrama de clases UML

Ver la versión completa y justificada en [`docs/diagrams/class-diagram.md`](docs/diagrams/class-diagram.md).

```mermaid
classDiagram
    class AlarmManager {
        -List~Alarm~ alarms
        -UserPreferences prefs
        -VacationMode vacation
        +createAlarm(name, h, m) Alarm
        +deleteAlarm(id) void
        +activateAlarm(id) void
        +getNextActiveAlarms() List
        +checkConflicts() List
        +triggerAlarm(id) void
        +snoozeAlarm(id) boolean
        +stopAlarm(id) void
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
        +isSnoozed() boolean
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
        +getNextAlarm(alarms) Optional
        +detectConflicts(alarms) List
    }
    class SleepStatistics {
        -List~SleepRecord~ records
        +startRecord(id,bed,wake) SleepRecord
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

    AlarmManager "1" *-- "0..*" Alarm
    AlarmManager "1" *-- "1" Scheduler
    AlarmManager "1" *-- "1" SnoozeManager
    AlarmManager "1" *-- "1" VacationMode
    AlarmManager "1" *-- "1" SleepStatistics
    AlarmManager "1" o-- "1" UserPreferences
    Alarm "1" *-- "1" SoundProfile
    Alarm "1" *-- "1" RepetitionConfig
    Alarm "1" o-- "1" AlarmCategory
    Alarm "1" o-- "0..1" CircadianMode
    Alarm "1" o-- "0..1" MathChallenge
```

## 8. Diagrama de casos de uso UML

Ver [`docs/diagrams/use-case-diagram.md`](docs/diagrams/use-case-diagram.md).

**Actores:** Usuario (principal) · Scheduler (actor del sistema, secundario).

**Relaciones clave:**
- `«include»` Posponer → Detener: posponer siempre detiene el sonido antes de reprogramar.
- `«extend»` Reto matemático → Detener: solo ocurre si la alarma tiene un reto configurado.
- `«extend»` Modo circadiano → Disparar: solo cuando la alarma tiene `CircadianMode` activo.

## 9. Especificación de casos de uso

Ver la especificación completa en [`docs/use-cases/use-cases.md`](docs/use-cases/use-cases.md).

| ID | Nombre | Actor | Incluye / Extiende |
|----|--------|-------|--------------------|
| CU-01 | Crear alarma | Usuario | — |
| CU-02 | Posponer alarma (snooze) | Usuario | «include» CU-03 |
| CU-03 | Detener alarma | Usuario | «extend» Reto matemático |
| CU-04 | Disparar alarma | Scheduler | «extend» Modo circadiano |

## 10. Reflexión técnica

### Decisiones de diseño

- **Fachada sobre acceso directo:** centralizar todo en `AlarmManager` simplifica los tests
  y facilita cambios internos. Contrapartida: la clase crece si el sistema escala.
- **`null` para opcionales vs. `Optional`:** se prefirió `null` para atributos opcionales
  de `Alarm` porque `Optional` en campos es un antipatrón en Java serializable.
- **`Scheduler` sin estado:** permite instanciarlo como singleton y evita condiciones de
  carrera si en el futuro se usaran hilos.

### Problemas encontrados

- **Conflicto de módulos con javac:** la opción `-source 21 -target 21` no localiza los
  módulos del sistema; se resolvió usando `--release 21`.
- **Encoding en consola Windows:** los caracteres UTF-8 (tildes, `→`) se muestran como
  `?` en la consola de Windows por defecto. Se resuelve añadiendo `-Dfile.encoding=UTF-8`
  a la JVM o cambiando la codificación de la consola con `chcp 65001`.

### Mejoras futuras / deuda técnica

- Añadir tests unitarios con JUnit 5 para cada clase (cobertura ~80 %).
- Persistencia ligera con JSON (Gson/Jackson) para guardar las alarmas entre ejecuciones.
- Hilo real en `Scheduler` (polling cada 30 s) para disparar alarmas sin necesidad de
  llamar a `triggerAlarm` manualmente.
- Implementar la interfaz `Comparable<Alarm>` para ordenación natural por hora.

### Patrones aplicados

| Patrón | Dónde |
|--------|-------|
| Facade | `AlarmManager` |
| Strategy (parcial) | `RepetitionConfig` delega `shouldRingOn` en el tipo |
| Value Object | `SoundProfile`, `RepetitionConfig` |

## 11. Reflexión sobre IA

Ver el registro completo en [`docs/ai/ai-usage.md`](docs/ai/ai-usage.md).

**Herramienta usada:** Claude (claude.ai y Claude Code).

**Qué aportó la IA:**
- Generación inicial de las clases de modelo siguiendo el diagrama UML diseñado previamente.
- Sugerencias de validación de rangos (hora, minuto, volumen).
- Estructura de `switch` exhaustivo con `sealed` para el `RepetitionType`.

**Cuándo falló / limitaciones detectadas:**
- El primer intento de `MathChallenge` tenía `getAnswer()` con visibilidad de paquete,
  lo que impedía su uso desde `Main`; fue necesario revisar la visibilidad manualmente.
- La IA no detecta problemas de encoding Windows por defecto (caracteres `→` en consola).
- Sugirió usar `-source 21 -target 21` en javac, que genera un warning; se corrigió a
  `--release 21` tras verificar la documentación oficial.

**Qué se validó manualmente:**
- Toda la lógica de snooze: se comprobó que el contador llega exactamente a 3 y rechaza
  el cuarto intento.
- El cálculo de conflictos: se usaron alarmas a 3 min de diferencia (Trabajo 7:00,
  Medicina 7:03) para confirmar que el umbral de 5 min funciona.
- La desactivación automática de `VacationMode` cuando pasa la fecha de fin.
- Que `RepetitionType.ONCE` desactiva la alarma al detenerse, pero `WEEKDAYS` no.

**Aprendizaje:** la IA acelera la escritura de código repetitivo (getters/setters,
validaciones básicas), pero no sustituye el razonamiento sobre las reglas de negocio
ni la verificación de comportamientos concretos.

## 12. Autoevaluación

| Criterio | Peso | Autoevaluación |
|----------|------|----------------|
| Diseño orientado a objetos | 25% | Fachada, SRP, encapsulación completa, composición/agregación correctas |
| Calidad del código | 20% | Nombres claros, sin duplicidad, validaciones en setters |
| Uso correcto de Git/GitHub | 15% | 7 ramas feature, commits descriptivos con prefijos convencionales |
| Diagramas UML | 15% | Diagrama de clases y casos de uso en Mermaid, justificados |
| Especificación de casos de uso | 10% | CU-01 a CU-04 con plantilla completa y reglas de negocio |
| Documentación README | 10% | Todas las secciones obligatorias cubiertas |
| Reflexión sobre IA | 5% | Prompts reales, errores encontrados, validación manual documentada |

---

## Flujo de trabajo Git

```
main ←─── develop ←─── feature/alarm-management
                  ←─── feature/scheduler
                  ←─── feature/snooze
                  ←─── feature/vacation-mode
                  ←─── feature/circadian-mode
                  ←─── feature/sleep-statistics
                  ←─── feature/math-challenge
                  ←─── feature/main-demo
```

- `main` — rama estable. Solo recibe merges desde `develop` al cerrar entregas.
- `develop` — rama de integración continua.
- `feature/*` — una rama por funcionalidad; ciclo: issue → rama → commits → merge.
