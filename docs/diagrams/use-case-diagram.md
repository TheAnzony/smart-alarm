# Diagrama de casos de uso UML

```mermaid
flowchart LR
    usuario(["Usuario"])
    scheduler(["Scheduler (sistema)"])

    subgraph sistema["Sistema de alarmas inteligente"]
        crear(["Crear alarma"])
        eliminar(["Eliminar alarma"])
        activar(["Activar alarma"])
        consultar(["Consultar próximas"])
        posponer(["Posponer alarma"])
        detener(["Detener alarma"])
        vacaciones(["Modo vacaciones"])
        circadiano(["Modo circadiano"])
        estadisticas(["Ver estadísticas"])
        reto(["Reto matemático"])
        disparar(["Disparar alarma"])
    end

    usuario --- crear
    usuario --- eliminar
    usuario --- activar
    usuario --- consultar
    usuario --- posponer
    usuario --- detener
    usuario --- vacaciones
    usuario --- estadisticas
    scheduler --- disparar

    posponer -. include .-> detener
    reto -. extend .-> detener
    circadiano -. extend .-> activar
```

> Nota: UML no tiene un tipo nativo de "use case diagram" en Mermaid; se representa
> con `flowchart`. Las elipses son los casos de uso, el recuadro es la frontera del
> sistema y las líneas discontinuas son las relaciones include/extend.

## Actores

- **Usuario** (principal): inicia la mayoría de los casos de uso.
- **Scheduler** (secundario, del sistema): dispara las alarmas automáticamente al
  llegar la hora, sin intervención directa del usuario.

## Relaciones

- **`«include»` Posponer → Detener:** posponer incluye siempre el comportamiento de
  detener temporalmente la alarma (flujo común reutilizado).
- **`«extend»` Reto matemático → Detener:** variación opcional que solo ocurre si la
  alarma tiene un reto configurado.
- **`«extend»` Modo circadiano → Activar:** el despertar progresivo extiende la
  activación normal solo cuando está habilitado.
