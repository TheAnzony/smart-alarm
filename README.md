# Smart Alarm — Despertador inteligente

Lógica interna (sin interfaz gráfica) de una aplicación de despertador inteligente
inspirada en los despertadores de un smartphone moderno, desarrollada en Java con
diseño orientado a objetos.

---

## 1. Descripción del proyecto

Smart Alarm es la **lógica de negocio** de un sistema de alarmas inteligente. Permite
crear y gestionar múltiples alarmas con repetición semanal, sonidos personalizados,
posposición (snooze) y varias funcionalidades avanzadas. No incluye interfaz visual:
toda la interacción se comprueba mediante una clase `Main`.

## 2. Objetivos

- Modelar un dominio real (alarmas de smartphone) con orientación a objetos.
- Desacoplar la lógica de negocio de cualquier interfaz.
- Aplicar buenas prácticas: encapsulación, responsabilidad única y principios SOLID.
- Gestionar el desarrollo de forma incremental con Git y GitHub.

## 3. Tecnologías utilizadas

- **Lenguaje:** Java 21 (LTS)
- **Gestor de dependencias / build:** Maven
- **Tests:** JUnit 5
- **Control de versiones:** Git + GitHub
- **Diagramas:** Mermaid

## 4. Instalación y ejecución

Requisitos previos: tener instalado **JDK 21** y **Maven**.

```bash
# Clonar el repositorio
git clone https://github.com/<usuario>/smart-alarm.git
cd smart-alarm

# Compilar
mvn compile

# Ejecutar la clase Main
mvn exec:java

# Ejecutar los tests
mvn test
```

## 5. Estructura del proyecto

```
smart-alarm/
├── src/
│   ├── main/java/com/despertador/
│   │   ├── Main.java              # Punto de entrada / pruebas manuales
│   │   ├── model/                 # Entidades: Alarm, SoundProfile, RepetitionConfig...
│   │   ├── manager/               # Orquestación: AlarmManager, Scheduler, SnoozeManager
│   │   ├── feature/               # Funcionalidades avanzadas: CircadianMode, VacationMode...
│   │   └── util/                  # Utilidades y enums auxiliares
│   └── test/java/com/despertador/ # Tests unitarios (JUnit 5)
├── docs/
│   ├── diagrams/                  # Diagramas UML (Mermaid)
│   ├── use-cases/                 # Especificación de casos de uso
│   └── ai/                        # Documentación del uso de IA
├── pom.xml
└── README.md
```

## 6. Diseño orientado a objetos

> _Sección pendiente: explicación de clases, relaciones y responsabilidades._

El sistema se articula en torno a `AlarmManager`, que actúa como fachada y delega
responsabilidades concretas en clases especializadas (`Scheduler`, `SnoozeManager`,
etc.), de modo que cada clase tiene una única responsabilidad.

## 7. Diagrama de clases UML

> _Sección pendiente: insertar diagrama Mermaid + justificación de clases,
> responsabilidades, relaciones, encapsulación y visibilidad._

Ver [`docs/diagrams/class-diagram.md`](docs/diagrams/class-diagram.md).

## 8. Diagrama de casos de uso UML

> _Sección pendiente: insertar diagrama + actores y relaciones include/extend._

Ver [`docs/diagrams/use-case-diagram.md`](docs/diagrams/use-case-diagram.md).

## 9. Especificación de casos de uso

> _Sección pendiente: especificación completa de cada caso de uso._

Ver [`docs/use-cases/`](docs/use-cases/).

## 10. Reflexión técnica

> _Sección pendiente: decisiones de diseño, problemas encontrados, mejoras futuras,
> deuda técnica y patrones aplicados._

## 11. Reflexión sobre IA

> _Sección pendiente: cómo ayudó la IA, cuándo falló, qué se aprendió y qué se
> validó manualmente._ Ver [`docs/ai/`](docs/ai/).

## 12. Autoevaluación

> _Sección pendiente: autoevaluación según los criterios de la práctica._

---

## Flujo de trabajo Git

- `main` — rama estable. Solo recibe merges desde `develop` al cerrar entregas.
- `develop` — rama de integración. Aquí se fusionan las features.
- `feature/*` — una rama por funcionalidad.

Cada feature: crear issue → rama `feature/...` → commits → Pull Request → merge en `develop`.
