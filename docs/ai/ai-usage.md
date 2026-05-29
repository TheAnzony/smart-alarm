# Documentación del uso de IA

Este documento recoge cómo he usado herramientas de IA generativa durante el
desarrollo de Smart Alarm, con qué prompts, qué código se generó y una reflexión
crítica sobre la experiencia.

## Herramientas utilizadas

| Herramienta | Para qué la usé |
|-------------|-----------------|
| ChatGPT (versión chat) | Fase inicial: lluvia de ideas sobre las clases, diseño del diagrama UML y redacción de los primeros casos de uso. |
| Claude Code (CLI) | Implementación del código Java a partir del diseño, generación de la batería de tests JUnit, redacción del README y depuración de errores de compilación/ejecución. |

## Prompts utilizados (ejemplos reales)

1. *"Estoy desarrollando la lógica interna (sin interfaz gráfica) de un despertador
   inteligente en Java 21 con Maven… Primer paso: crear la rama
   `feature/alarm-management` e implementar las clases del paquete `model` y el
   `AlarmManager` básico, siguiendo el diagrama de clases que está en
   `docs/diagrams/class-diagram.md`."*
   — **Resultado:** se generaron `Alarm`, `SoundProfile`, `RepetitionConfig`, los
   enums y el `AlarmManager` como fachada, respetando atributos y métodos del UML.

2. *"Créame los JUnit, estudia si es necesario crear una nueva rama."*
   — **Resultado:** se creó la rama `feature/tests` y 9 clases de test (107 tests).
   Al ejecutarlos afloró un bug real en `SleepRecord.toString()`.

3. *"Que es lo que queda por hacer entonces?"* / *"Crees que falta algo por hacer?"*
   — **Resultado:** la IA auditó el proyecto contra la lista de entregables y detectó
   que faltaba subir a GitHub, las capturas y este propio documento, además de una
   incoherencia entre el diagrama de casos de uso y la especificación.

## Código generado por IA

| Archivo / fragmento | ¿Generado, modificado o corregido? | Notas |
|---------------------|-------------------------------------|-------|
| `model/Alarm.java` | Generado por IA, revisado por mí | Validación de hora/minuto y la inmutabilidad del `id` (RN-3) las repasé manualmente. |
| `model/SoundProfile.java` | Generado por IA | Validación de volumen 0-100 en el setter. |
| `model/RepetitionConfig.java` | Generado por IA | El `switch` exhaustivo por `RepetitionType` y el cálculo de `getNextOccurrence()`. |
| `manager/AlarmManager.java` | Generado por IA, revisado por mí | Comprobé que actúa como única fachada y que `triggerAlarm` aplica circadiano vs. sonido normal. |
| `manager/Scheduler.java` | Generado por IA | Umbral de conflicto (< 5 min); lo validé con un test de frontera (4 min sí, 5 min no). |
| `manager/SnoozeManager.java` | Generado por IA | Verifiqué a mano que el contador rechaza el 4.º intento. |
| `feature/CircadianMode.java` | Generado por IA | Rampa de volumen simulada por pasos. |
| `feature/VacationMode.java` | Generado por IA | Auto-desactivación al pasar la fecha de fin. |
| `feature/MathChallenge.java` | Generado por IA, **corregido por mí** | El primer intento dejó `getAnswer()` con visibilidad de paquete y rompía la compilación del `Main`; lo cambié a `public`. |
| `feature/SleepStatistics.java` y `SleepRecord.java` | Generado por IA, **corregido tras los tests** | Tenían `substring(0, 8)` fijo que lanzaba `StringIndexOutOfBoundsException` con IDs cortos; corregido con `Math.min(8, length)`. |
| `Main.java` (demo de 15 escenarios) | Generado por IA | Sirve como prueba manual del sistema completo. |
| Tests JUnit (9 clases, 107 tests) | Generados por IA | Los ejecuté y revisé uno a uno; fueron los que destaparon el bug del `substring`. |
| `README.md` | Generado por IA, revisado por mí | Ajusté que reflejara mis decisiones de diseño reales. |

## Reflexión crítica

- **Ventajas:**
  - Acelera enormemente el código repetitivo (getters/setters, validaciones,
    constructores, plantillas de test) y me dejó concentrarme en el diseño.
  - Mantiene la coherencia con el diagrama UML cuando se le da como referencia.
  - Buena para detectar tareas pendientes y huecos en los entregables.

- **Limitaciones:**
  - No "entiende" las reglas de negocio: hay que verificar que cada decisión
    (límite de snooze, umbral de conflicto, repetición ONCE vs. WEEKDAYS) hace lo
    que el enunciado pide, no solo que compila.
  - A veces toma decisiones de visibilidad o de tipos que no encajan con el resto
    del proyecto y que solo se ven al compilar/ejecutar.

- **Riesgos:**
  - Aceptar código sin leerlo: parecía correcto pero contenía un bug
    (`substring(0, 8)`) que solo saltó al ejecutar los tests con datos reales.
  - Dependencia excesiva: si no entiendo el código generado, no puedo defenderlo
    ni mantenerlo.

- **Errores encontrados:**
  1. `getAnswer()` con visibilidad de paquete en `MathChallenge` → fallo de
     compilación al usarlo desde `Main`.
  2. `substring(0, 8)` en `SleepRecord`/`SleepStatistics` → excepción en runtime
     con IDs de menos de 8 caracteres (detectado por los tests).
  3. `javac -source 21 -target 21` generaba un warning de módulos; se corrigió a
     `--release 21`.
  4. La consola de Windows mostraba `?` en lugar de tildes y flechas por la
     codificación (se soluciona con `chcp 65001` o `-Dfile.encoding=UTF-8`).

- **Cómo validé el código:**
  - Compilación con `javac --release 21` y posteriormente con `mvn compile`.
  - Ejecución de la clase `Main` revisando que los 15 escenarios dieran la salida
    esperada (conflicto detectado, snooze rechazado al 4.º intento, vacaciones
    bloqueando disparos, etc.).
  - Batería de **107 tests JUnit 5** (`mvn test` → BUILD SUCCESS, 0 fallos), que
    fue la que destapó el bug del `substring`.
  - Revisión manual de las reglas de negocio frente al enunciado.
