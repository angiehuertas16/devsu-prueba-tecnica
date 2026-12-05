# Sistema bancario — Prueba técnica Devsu

Solución backend para la gestión de clientes, cuentas bancarias, movimientos y reportes de estado de cuenta, implementada mediante dos microservicios REST con comunicación asíncrona.

## Tecnologías

| Tecnología | Uso |
|---|---|
| Java 25 | Lenguaje de programación |
| Spring Boot 4.2.0 | Microservicios REST |
| Spring Data JPA / Hibernate | Persistencia y transacciones |
| PostgreSQL 18 | Base de datos relacional |
| RabbitMQ 4 | Comunicación asíncrona |
| Maven | Compilación y dependencias |
| Lombok | Reducción de código repetitivo |
| JUnit Jupiter y Mockito | Pruebas unitarias |
| Spring Boot Test | Pruebas de integración |
| Docker y Docker Compose | Despliegue |
| Postman | Pruebas funcionales de API |

## Arquitectura

```mermaid
flowchart LR
    P[Postman / Cliente HTTP] --> C[ms-cliente :8081]
    P --> A[ms-cuentas :8082]
    C --> R[RabbitMQ]
    R --> A
    C --> DB1[(Esquema clientes)]
    A --> DB2[(Esquema cuentas)]
    B[banco-common] -. dependencia .-> C
    B -. dependencia .-> A
```

- **ms-cliente:** gestión de personas y clientes, creación, consulta, actualización y desactivación lógica.
- **ms-cuentas:** gestión de cuentas, movimientos, saldos y reportes.
- **banco-common:** biblioteca Maven compartida con contratos de eventos, excepciones y respuestas de error. No es un microservicio independiente.

Se utiliza una instancia PostgreSQL con dos esquemas separados. Cada microservicio opera sobre sus propias tablas; la referencia de cliente en el esquema de cuentas se mantiene mediante eventos, sin consultas directas al esquema del otro servicio durante la operación normal.

### Organización por capas

- **Controller:** exposición de endpoints REST.
- **Service / ServiceImpl:** contratos, reglas de negocio y gestión transaccional.
- **Repository:** persistencia mediante Spring Data JPA y consultas SQL nativas parametrizadas.
- **Entity:** modelo de persistencia.
- **DTO / Mapper:** transformación de datos y control de la información expuesta.
- **Producer / Consumer / Config:** publicación, consumo y configuración de eventos RabbitMQ.

Se aplican los patrones Repository, Service Layer e inyección de dependencias por constructor, con separación de responsabilidades y manejo centralizado de excepciones.

## Modelo de datos

```mermaid
erDiagram
    CLIENTE ||..o{ CLIENTE_REFERENCIA : sincronizacion_logica
    CLIENTE_REFERENCIA ||..o{ CUENTA : asociacion_logica
    CUENTA ||--o{ MOVIMIENTO : contiene
```

| Esquema | Tabla | Responsabilidad |
|---|---|---|
| clientes | cliente | Datos personales y estado del cliente |
| cuentas | cliente_referencia | Proyección local de datos necesarios del cliente |
| cuentas | cuenta | Información de cuenta y saldos |
| cuentas | movimiento | Historial de operaciones financieras |

La clase abstracta `Persona` se implementa mediante `@MappedSuperclass`; `Cliente` hereda sus atributos y se persiste en una sola tabla. Las asociaciones entre microservicios son lógicas, no claves foráneas entre esquemas. La relación cuenta–movimiento sí cuenta con una clave foránea local.

El archivo `BaseDatos.sql` contiene la definición de esquemas, tablas, restricciones estructurales e índices. Las reglas de negocio se validan en Java.

## Comunicación asíncrona

```mermaid
sequenceDiagram
    participant C as ms-cliente
    participant D as PostgreSQL clientes
    participant R as RabbitMQ
    participant A as ms-cuentas
    participant P as PostgreSQL cuentas
    C->>D: Guardar o actualizar cliente
    D-->>C: Commit
    C->>R: ClienteEvent
    R->>A: Consumir evento
    A->>P: Guardar cliente_referencia
```

| Elemento | Configuración |
|---|---|
| Exchange | `cliente.exchange` |
| Cola | `cliente.queue` |
| Routing key | `cliente.actualizado` |
| Tipo de exchange | Direct |
| Formato | JSON |

El evento contiene `clienteId`, `identificacion`, `nombre` y `estado`. No incluye la contraseña. Se publica mediante `@TransactionalEventListener` en fase `AFTER_COMMIT`, evitando publicar cambios de transacciones revertidas. El consumidor actualiza la proyección local mediante JPA.

La sincronización es eventualmente consistente: antes de crear una cuenta debe haberse procesado el evento del cliente.

## Estructura del repositorio

```text
.
├── banco-common/
├── ms-cliente/
│   ├── src/
│   ├── pom.xml
│   ├── Dockerfile
│   └── .dockerignore
├── ms-cuentas/
│   ├── src/
│   ├── pom.xml
│   ├── Dockerfile
│   └── .dockerignore
├── BaseDatos.sql
├── docker-compose.yml
├── Postman.json
└── README.md
```

## Instalación y ejecución

### Requisitos

- JDK 25.
- Maven disponible en PATH.
- Docker Desktop o Docker Engine con Docker Compose.
- Postman (opcional, para probar la API).

### 1. Compilar los proyectos

Desde la raíz del repositorio, ejecutar en orden:

```bash
cd banco-common
mvn clean install -DskipTests
cd ../ms-cliente
mvn clean package -DskipTests
cd ../ms-cuentas
mvn clean package -DskipTests
cd ..
```

La biblioteca común debe instalarse primero en el repositorio local de Maven. Los Dockerfiles utilizan los JAR ejecutables generados en `target/`, por lo que la compilación es necesaria antes de construir las imágenes.

### 2. Levantar el entorno completo

Desde la raíz del repositorio:

```bash
docker compose config --quiet
docker compose up -d --build
docker compose ps
```

Docker Compose inicia PostgreSQL, RabbitMQ y los dos microservicios. Las comprobaciones de salud de PostgreSQL y RabbitMQ permiten ordenar el arranque de las aplicaciones.

| Servicio | Acceso desde el equipo anfitrión |
|---|---|
| ms-cliente | http://localhost:8081 |
| ms-cuentas | http://localhost:8082 |
| PostgreSQL | localhost:5433 |
| RabbitMQ AMQP | localhost:5672 |
| RabbitMQ Management | http://localhost:15672 |

Base de datos: `bancodb`. Usuario: `banco_user`. Las credenciales de demostración están definidas en la configuración del entorno. RabbitMQ utiliza el usuario configurado en Docker Compose.

PostgreSQL ejecuta `BaseDatos.sql` durante la primera inicialización del volumen. Los datos del PostgreSQL local no se copian automáticamente al contenedor. Los puertos 8081, 8082, 5433, 5672 y 15672 deben estar disponibles.

### 3. Consultar logs

```bash
docker compose logs --tail=40 ms-cliente ms-cuentas
```

### 4. Detener el entorno

```bash
docker compose down
```

Los volúmenes conservan los datos. Para reiniciar completamente el entorno de demostración puede utilizarse `docker compose down -v`, teniendo presente que elimina los datos persistidos de este Compose.

## API REST

Todas las solicitudes con cuerpo utilizan `Content-Type: application/json`.

### Clientes — puerto 8081

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/clientes` | Crear cliente |
| POST | `/clientes/consultar` | Consultar por identificación |
| PUT | `/clientes` | Actualizar cliente |
| PATCH | `/clientes/desactivar` | Desactivación lógica |

### Cuentas — puerto 8082

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/cuentas` | Crear cuenta |
| POST | `/cuentas/consultar` | Consultar por número de cuenta |
| GET | `/cuentas` | Listar cuentas |
| PUT | `/cuentas` | Actualizar cuenta |

### Movimientos — puerto 8082

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/movimientos` | Registrar depósito o retiro |
| POST | `/movimientos/consultar` | Consultar movimiento por ID |
| POST | `/movimientos/cuenta` | Consultar historial de una cuenta |
| PUT | `/movimientos` | Actualizar movimiento y recalcular saldos |

### Reportes — puerto 8082

| Método | Endpoint | Descripción |
|---|---|---|
| POST | `/reportes` | Estado de cuenta por cliente y rango de fechas |

Se utiliza POST para consultas con identificadores personales o financieros, evitando incluirlos en la URL. Esta decisión difiere de la convención GET sugerida para reportes en el enunciado. No sustituye HTTPS ni controles de acceso.

## Flujo de prueba funcional

Importar `Postman.json` en Postman. También pueden utilizarse los siguientes ejemplos con datos ficticios.

### Crear cliente

`POST http://localhost:8081/clientes`

```json
{
  "nombre": "Jose Lema",
  "genero": "MASCULINO",
  "edad": 30,
  "identificacion": "1234567890",
  "direccion": "Bogota",
  "telefono": "3001234567",
  "contrasena": "1234",
  "estado": true
}
```

Verificar la sincronización y obtener el ID generado:

```bash
docker exec banco-postgres psql -U banco_user -d bancodb -c "SELECT cliente_id, identificacion, estado FROM cuentas.cliente_referencia;"
```

### Crear cuenta

`POST http://localhost:8082/cuentas`

```json
{
  "numeroCuenta": "478758",
  "tipoCuenta": "AHORROS",
  "saldoInicial": 2000.00,
  "estado": true,
  "clienteId": 1
}
```

Reemplazar `clienteId` por el ID obtenido en el paso anterior.

### Registrar depósito

`POST http://localhost:8082/movimientos`

```json
{
  "tipoMovimiento": "DEPOSITO",
  "valor": 600.00,
  "cuenta": { "numeroCuenta": "478758" }
}
```

Saldo esperado: 2600.00.

### Registrar retiro

`POST http://localhost:8082/movimientos`

```json
{
  "tipoMovimiento": "RETIRO",
  "valor": -575.00,
  "cuenta": { "numeroCuenta": "478758" }
}
```

Saldo esperado: 2025.00.

### Validar saldo insuficiente

Enviar un retiro de `-5000.00` a la misma cuenta. Resultado esperado: HTTP 400, sin modificar el saldo ni registrar el retiro.

```json
{
  "codigo": "NEG005",
  "mensaje": "Saldo no disponible",
  "status": 400
}
```

### Generar reporte

`POST http://localhost:8082/reportes`

```json
{
  "identificacion": "1234567890",
  "fechaInicio": "2026-12-01",
  "fechaFin": "2026-12-31"
}
```

Ajustar las fechas al período en que se ejecuten los movimientos. El reporte se obtiene mediante una consulta SQL nativa con JOIN, incluye cuentas sin movimientos y considera la fecha final completa. Devuelve una estructura plana, con una fila por movimiento; `saldoMovimiento` representa el saldo histórico y `saldoDisponible` el saldo actual de la cuenta. Un cliente sin cuentas o inexistente produce una lista vacía.

## Reglas de negocio y consistencia

- Identificación del cliente y número de cuenta únicos.
- Desactivación lógica de clientes, sin eliminación física.
- Creación de cuentas asociadas a clientes activos sincronizados.
- Importes monetarios representados con `BigDecimal` y precisión de dos decimales.
- Depósitos positivos y retiros negativos; no se permiten movimientos de valor cero.
- Validación de saldo suficiente y estado activo de la cuenta.
- Registro del movimiento y actualización del saldo dentro de una misma transacción.
- Bloqueo de cuenta mediante `SELECT ... FOR UPDATE` para serializar operaciones concurrentes sobre el saldo.
- Recálculo de saldos históricos al actualizar movimientos, con reversión transaccional si se incumplen las reglas de saldo.
- Consultas parametrizadas e índices sobre cliente de cuenta y cuenta/fecha de movimiento.

## Manejo de excepciones

La biblioteca `banco-common` centraliza los errores mediante `CustomException`, `TipoError`, `ErrorDTO` y `GlobalExceptionHandler`. Se utilizan códigos de negocio y estados HTTP para proporcionar respuestas consistentes, incluyendo errores de registros duplicados, recursos inexistentes, saldo insuficiente y persistencia.

## Pruebas

Se implementaron y ejecutaron durante el desarrollo 28 pruebas unitarias y una prueba de integración.

| Clase | Pruebas unitarias |
|---|---:|
| ClienteServiceImplTest | 9 |
| CuentaServiceImplTest | 8 |
| MovimientoServiceImplTest | 11 |
| Total | 28 |

Las pruebas unitarias utilizan Mockito para aislar repositorios, mappers y publicación de eventos. No requieren una base de datos ni un broker activos.

Desde la raíz del repositorio, después de instalar `banco-common`:

```bash
cd ms-cliente
mvn test -Dtest=ClienteServiceImplTest
cd ../ms-cuentas
mvn test -Dtest=CuentaServiceImplTest,MovimientoServiceImplTest
```

### Integración

`MovimientoIntegrationTest` comprueba el registro de un depósito y la actualización del saldo mediante Spring Boot y PostgreSQL reales. Utiliza una transacción de prueba con rollback.

La prueba actual requiere PostgreSQL y RabbitMQ disponibles según los `application.properties` locales, el esquema inicializado y una cuenta activa con número `478758`. No crea automáticamente estos datos. Si se utiliza Docker para la infraestructura, configurar las propiedades de conexión de la ejecución de prueba de acuerdo con los puertos y credenciales de Compose.

Desde `ms-cuentas`:

```bash
mvn test -Dtest=MovimientoIntegrationTest
```

Además, se validó manualmente con Postman el flujo de creación de cliente, sincronización asíncrona, creación de cuenta, registro de movimientos y reporte, incluyendo la ejecución de los microservicios dentro de Docker.

## Alcance y mejoras futuras

La solución está orientada a una prueba técnica reproducible. Para un entorno productivo se contemplan las siguientes mejoras:

- Autenticación, autorización, HTTPS y gestión segura de secretos. Las credenciales y contraseñas de demostración no deben reutilizarse en producción; las contraseñas de clientes requieren almacenamiento mediante hash seguro.
- Transactional Outbox, reintentos controlados, dead-letter queues y versionado de eventos para mejorar la entrega y consistencia ante fallos del broker.
- Bases de datos físicamente independientes por microservicio y permisos diferenciados.
- Testcontainers y datos de prueba autocontenidos para integración reproducible.
- Operaciones compensatorias y auditoría inmutable en lugar de modificar movimientos financieros históricos en producción.
- Paginación, observabilidad y métricas operativas para cargas mayores.

## Entregables

- Código fuente de los dos microservicios y biblioteca común.
- Script `BaseDatos.sql`.
- Colección Postman.
- Dockerfiles y Docker Compose.
- Pruebas unitarias y de integración.
- Documentación de instalación y uso.
