# Expense Tracker API

API REST para el control de gastos personales, construida con Spring Boot como repositorio de práctica de nivel trainee.

## El problema

Mucha gente llega a fin de mes sin saber en qué se fue su dinero. Los gastos pequeños y frecuentes (comida, transporte, suscripciones) se acumulan sin que nadie los registre, y el presupuesto mensual se rompe sin aviso.

Esta API permite a cada persona:

- Registrar sus gastos diarios con categoría, monto y fecha.
- Consultar cuánto ha gastado en un mes, el promedio diario y en qué categorías se concentra.
- Recibir una alerta cuando se acerca o supera su presupuesto mensual.

Con esa información puede corregir hábitos a tiempo, en lugar de descubrir el problema cuando el dinero ya se gastó.

## Stack

| Componente | Tecnología |
|---|---|
| Lenguaje | Java 21 |
| Framework | Spring Boot 4.2.x (MVC, imperativo) |
| Build | Gradle (wrapper incluido) |
| Persistencia | Spring Data JPA + PostgreSQL 17 |
| Pruebas | JUnit 5, Mockito, Testcontainers |

## Arquitectura en capas

```
src/main/java/co/com/pragma/expensetracker
  controller/   Entradas REST. Solo HTTP: validan, delegan y responden.
  service/      Lógica de negocio y algoritmos.
  repository/   Spring Data JPA y consultas nativas.
  model/        Entidades JPA y enums.
  dto/          Records de request y response.
  mapper/       Mapeo entre entidades y DTOs.
  exception/    Excepciones y manejador global de errores (RFC 7807).
  config/       Beans y configuración.
  util/         Utilidades compartidas.
```

## Cómo correrlo

Requisitos: JDK 21 y un motor de contenedores (Docker o Podman) para la base de datos y las pruebas.

1. Crea tu archivo de entorno a partir del ejemplo y define tu propia contraseña:

   ```powershell
   Copy-Item .env.example .env
   ```

2. Levanta PostgreSQL (queda en el puerto `5433` del host para no chocar con una instalación local en el `5432`):

   ```powershell
   docker compose up -d
   ```

3. Arranca la aplicación con la misma contraseña que pusiste en `.env`:

   ```powershell
   $env:DB_PASSWORD = "<tu-contraseña>"
   .\gradlew.bat bootRun
   ```

4. Verifica que esté arriba: <http://localhost:8080/actuator/health> debe responder `{"status":"UP"}`.

### Variables de entorno

| Variable | Descripción | Valor por defecto |
|---|---|---|
| `DB_PASSWORD` | Contraseña de la base de datos. Obligatoria. | Ninguno |
| `DB_USER` | Usuario de la base de datos | `expensetracker` |
| `DB_URL` | URL JDBC | `jdbc:postgresql://localhost:5433/expensetracker` |
| `DB_PORT` | Puerto del host que usa Docker Compose | `5433` |

## Pruebas

```powershell
.\gradlew.bat test
```

Las pruebas de integración usan Testcontainers y requieren que el motor de contenedores esté corriendo.

## Endpoints previstos

Base: `/api/v1`

| Recurso | Operaciones |
|---|---|
| `/users` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/expenses` | POST, GET, GET `/{id}`, PUT `/{id}`, DELETE `/{id}` |
| `/users/{id}/expense-summary?month=YYYY-MM` | GET: total, promedio, desglose por categoría y alerta de presupuesto |

Estado: `/users` ya está disponible. `/expenses` y el resumen se habilitan en las siguientes tareas.

## Documentación

- `docs/pruebas-funcionales.md`: casos de prueba funcionales (pendiente).
- `docs/debugging.md`: registro de depuración local (pendiente).
