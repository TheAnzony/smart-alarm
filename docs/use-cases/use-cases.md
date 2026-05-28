# Especificación de casos de uso

## CU-01 · Crear alarma

- **Objetivo:** dar de alta una nueva alarma con su hora, etiqueta y configuración básica.
- **Actor principal:** Usuario.
- **Precondiciones:** el sistema está operativo y el `AlarmManager` inicializado.
- **Flujo principal:**
  1. El usuario solicita crear una alarma.
  2. El sistema pide hora, minuto y nombre/etiqueta.
  3. El usuario introduce los datos y, opcionalmente, categoría, repetición semanal y perfil de sonido.
  4. El sistema valida los datos (hora 0-23, minuto 0-59).
  5. El sistema genera un identificador único y registra la alarma, activa por defecto.
  6. El sistema confirma la creación y devuelve la alarma.
- **Flujos alternativos:**
  - *4a. Datos inválidos:* el sistema rechaza la operación e informa del error; vuelve al paso 2.
  - *3a. Sin repetición:* la alarma se crea como evento único.
- **Postcondiciones:** existe una nueva alarma en la lista del `AlarmManager`, lista para ser evaluada por el `Scheduler`.
- **Reglas de negocio:**
  - RN-1: hora y minuto deben estar en rangos válidos.
  - RN-2: dos alarmas pueden coincidir en hora, pero el sistema debe poder detectar el conflicto.
  - RN-3: el identificador es único e inmutable durante toda la vida de la alarma.

---

## CU-02 · Posponer alarma (snooze) — «include» Detener alarma

- **Objetivo:** retrasar una alarma que está sonando un intervalo configurado.
- **Actor principal:** Usuario.
- **Precondiciones:** hay una alarma sonando en ese momento.
- **Flujo principal:**
  1. El usuario pulsa posponer mientras la alarma suena.
  2. El `SnoozeManager` comprueba que no se ha superado el número máximo de pospuestas.
  3. El sistema detiene temporalmente el sonido actual (caso de uso incluido: Detener alarma).
  4. El sistema reprograma la alarma para `hora_actual + duración_snooze`.
  5. El `SleepStatistics` registra una posposición para esa alarma.
- **Flujos alternativos:**
  - *2a. Máximo de pospuestas alcanzado:* el sistema no pospone y obliga a detener la alarma definitivamente.
- **Postcondiciones:** la alarma queda en estado pospuesta y volverá a sonar tras el intervalo; el contador de snooze aumenta.
- **Reglas de negocio:**
  - RN-4: el número de pospuestas por sesión está limitado (p. ej. máx. 3).
  - RN-5: la duración del snooze procede de `UserPreferences` salvo override.

---

## CU-03 · Detener alarma — extendido por «extend» Reto matemático

- **Objetivo:** apagar definitivamente una alarma que está sonando.
- **Actor principal:** Usuario.
- **Precondiciones:** hay una alarma sonando.
- **Flujo principal:**
  1. El usuario solicita detener la alarma.
  2. El sistema detiene el sonido.
  3. El sistema marca la sesión como finalizada y registra la hora real de apagado en `SleepStatistics`.
- **Flujos alternativos / puntos de extensión:**
  - *Punto de extensión (Reto matemático):* si la alarma tiene un `MathChallenge` configurado, antes del paso 2 el sistema genera una operación y exige la respuesta correcta. Si falla, la alarma sigue sonando y se repite el reto.
- **Postcondiciones:** la alarma deja de sonar; queda inactiva o reprogramada según su repetición semanal.
- **Reglas de negocio:**
  - RN-6: una alarma con repetición no se desactiva al detenerse; solo se reprograma para su próxima ocurrencia.
  - RN-7: con reto matemático activo, no se puede detener sin resolverlo.

---

## CU-04 · Disparar alarma (automático)

- **Objetivo:** hacer sonar una alarma cuando se cumple su hora programada.
- **Actor principal:** Scheduler (sistema).
- **Precondiciones:** existe al menos una alarma activa; el modo vacaciones no está vigente.
- **Flujo principal:**
  1. El `Scheduler` evalúa periódicamente las alarmas activas.
  2. Detecta que la hora actual coincide con la de una alarma cuyo día encaja con su `RepetitionConfig`.
  3. Si la alarma tiene `CircadianMode`, inicia el despertar progresivo; si no, reproduce el `SoundProfile` directamente.
  4. La alarma pasa a estado "sonando" y queda a la espera de Posponer o Detener.
- **Flujos alternativos:**
  - *1a. Modo vacaciones activo:* el `Scheduler` omite todas las alarmas mientras esté vigente.
  - *2a. Conflicto de alarmas:* si dos alarmas coinciden, el sistema aplica la política definida y registra el conflicto.
- **Postcondiciones:** la alarma está sonando y disponible para interacción del usuario.
- **Reglas de negocio:**
  - RN-8: durante el modo vacaciones ninguna alarma suena, pero las alarmas siguen existiendo y se reactivan al terminar.
  - RN-9: el despertar circadiano solo se aplica si la alarma lo tiene habilitado.
