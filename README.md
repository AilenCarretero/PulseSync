![PulseSync](frontend/public/pulsesync-banner.png)

# **Pulse**Sync

**PulseSync** es una plataforma web integral para la gestión de centros médicos especializados en cardiología. Permite administrar turnos, disponibilidad de profesionales, historias clínicas, estudios médicos y pagos, con flujos diferenciados para pacientes, médicos y personal administrativo.

> Proyecto Integrador Final · Tecnicatura en Programación · UTN Mendoza

## 📚 Tabla de contenido
**Descripción del proyecto**
  - [Descripción del proyecto](#-descripción)
  - [Arquitectura del proyecto](#️-arquitectura-del-proyecto)
  - [Tecnologías utilizadas](#️-tecnologías-utilizadas)
  - [Seguridad](#-seguridad)
  - [Integraciones](#-integraciones-externas)

**Guías de puesta en marcha**
  - [Levantar el proyecto **con Docker**](#-levantar-el-proyecto-con-docker)
  - [Levantar el proyecto **sin Docker**](#-levantar-el-proyecto-sin-docker)
  - [Configuración de las integraciones](#-guía-para-configurar-las-integraciones-de-n8n-y-mercado-pago)

**Pruebas y más información**
  - [Pruebas](#-pruebas)
  - [Autora](#-autora)
  - [Licencia](#-licencia)

---

## [📋](#-tabla-de-contenido) Descripción
El presente proyecto es un proyecto académico integrador de fin de grado que detalla el diseño, desarrollo e implementación de un sistema web integral orientado a la optimización operativa y clínica de centros cardiológicos especializados. La iniciativa surge como respuesta directa a ineficiencias críticas documentadas en la administración en salud privada, destacándose la fragmentación de las historias clínicas, la alta dependencia de canales analógicos y una tasa de ausentismo de pacientes estimada en un 25%.

PulseSync resuelve los problemas operativos típicos de un centro cardiológico ficticio (denominado Latidos Cuyanos): agendamiento de turnos sin choques de horario, control de disponibilidad por profesional, registro de historias clínicas y estudios complementarios en PDF, auditoría de operaciones sensibles y autenticación segura por roles.

El sistema garantiza integridad ACID bajo concurrencia mediante un índice único parcial en PostgreSQL (validado con JMeter en el caso de prueba CP-01), e implementa control de accesos por roles (ADMIN, MEDICO, PACIENTE) con tokens JWT.

## [🏗️](#-tabla-de-contenido) Arquitectura del proyecto

```
pulsesync/
├── backend/
│   ├── src/main/java/com/pulsesync/   → Código fuente (entidades, servicios, controllers, security)
│   ├── src/main/resources/
│   │   ├── application.properties     → Configuración Spring Boot
│   │   └── db/migration/              → Migraciones Flyway (V1, V2, V3, V4...)
│   ├── src/test/                      → Tests unitarios e integración
│   ├── .env.example                   → Plantilla de variables de entorno
│   └── pom.xml
│
├── frontend/
│   ├── src/                           → Componentes React, vistas y servicios
│   ├── .env.example                   → Plantilla de variables Vite
│   ├── package.json
│   └── vite.config.ts
│
└── testing/
    ├── jmeter/                        → Plan de carga CP-01 + guía
    └── uat/                           → Protocolo de pruebas de aceptación
```

## [🛠️](#-tabla-de-contenido) Tecnologías utilizadas

**Backend**
- Java 17 · Spring Boot 3.5 · Spring Security · Spring Data JPA
- PostgreSQL 15+ · Flyway (migraciones versionadas)
- JWT (JJWT) · Springdoc OpenAPI / Swagger UI
- Testcontainers · JUnit 5 · Maven

**Frontend**
- React 18 · TypeScript 5 · Vite 5
- React Router DOM · Recharts
- TailwindCSS · PostCSS

**Testing**
- Apache JMeter (pruebas de concurrencia / carga)
- Protocolo UAT documentado

## [🔐](#-tabla-de-contenido) Seguridad
El proyecto cuenta con las siguientes medidas de seguridad:

- Autenticación con **JWT** (access token + refresh token).
- Autorización basada en roles (`ADMIN`, `MEDICO`, `PACIENTE`) vía Spring Security.
- Auditoría de operaciones sensibles registrada en la tabla `log_auditoria`.
- Hibernate configurado con `ddl-auto=validate` — el esquema lo gobierna **exclusivamente Flyway**.
- Subida de adjuntos (PDFs de estudios) limitada a 10MB por archivo.

## [🔌](#-tabla-de-contenido) Integraciones externas

PulseSync delega lo asíncrono, lo programado y las integraciones con terceros en **n8n**, mientras el backend conserva las reglas de negocio y la integridad de los datos. Las integraciones cubiertas son:

- **n8n** — notificaciones por email (confirmación, cancelación, recordatorio,  resultado, comprobante), sincronización con **Google Calendar** y tareas programadas (recordatorio diario, marcar ausentes, liberar no confirmados). Workflows exportados en la raíz: `pulsesync-notificaciones.n8n.json` y `pulsesync-tareas-programadas.n8n.json`.
- **Mercado Pago** — Checkout Pro + webhook de acreditación.
- **WebSocket (STOMP)** — actualización en tiempo real de la agenda del admin y de la campana de notificaciones.

## [🐳](#-tabla-de-contenido) Levantar el proyecto con Docker

### **Requisitos previos**

Tener instalado **[Docker Desktop](https://www.docker.com/products/docker-desktop/)** (incluye Docker Compose). En Windows/Mac, dejalo abierto antes de continuar.

---
### 1. Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd pulsesync
```

### 2. Levantar todo con un solo comando

Desde la raíz del repo:

```bash
docker compose up --build
```

> Esto construye y arranca cuatro servicios: **PostgreSQL** + **backend** + **frontend** + **n8n**. La primera vez tarda unos minutos (descarga imágenes y compila el backend y el frontend); las siguientes son casi instantáneas. Está listo cuando ves en la consola que el backend quedó escuchando en el **puerto 8080**.

### 3. Abrir la aplicación

| Servicio          | URL                                          |
|-------------------|----------------------------------------------|
| **Portal web**    | http://localhost:3000                        |
| **API + Swagger** | http://localhost:8080/swagger-ui/index.html  |
| **n8n**           | http://localhost:5678                        |

> El backend crea el esquema con Flyway y **siembra datos de ejemplo** automáticamente en el primer arranque (centro médico, médicos, pacientes, turnos y precios). No hay que cargar nada a mano.

### 5. Ingresar al sistema

Usá cualquiera de los usuarios sembrados:

| Rol      | Email                          | Password      |
|----------|--------------------------------|---------------|
| ADMIN    | `admin@pulsesync.com`          | `admin123`    |
| MÉDICO   | `raquelmaldonado@pulsesync.com`| `medico123`   |
| PACIENTE | `emilianoburgos@example.com`   | `paciente123` |

### 6. Frenar y reiniciar

```bash
docker compose down        # frena los servicios (conserva los datos)
docker compose down -v     # frena y BORRA la base (vuelve a sembrar al próximo arranque)
docker compose up          # vuelve a levantar (sin --build si no cambiaste código)
```

> **Integraciones opcionales.** Las integraciones en Docker vienen desactivadas por defecto, para activarlas y configurarlas sigue la siguiente guía.

> **¿Algún puerto ocupado?** Si ya tenés algo corriendo en 3000, 8080, 5432 o 5678, frená ese proceso o cambiá el mapeo de puertos en `docker-compose.yml`.


## [🚀](#-tabla-de-contenido) Levantar el proyecto sin Docker

### **Requisitos previos**

Asegurate de tener instalado en tu entorno local:

- **JDK 17** (Eclipse Temurin recomendado)
- **Node.js 18+** y **npm**
- **PostgreSQL 15+** corriendo localmente
- **Git**
- *(Opcional)* **Docker** — necesario para los tests de integración con Testcontainers
- *(Opcional)* **Apache JMeter 5.6+** — para los casos de prueba de concurrencia

---

### 1. Clonar el repositorio

```bash
git clone <url-del-repositorio>
cd pulsesync
```

### 2. Configurar la base de datos

Creá la base de datos en tu PostgreSQL local. Flyway se encarga del resto: al arrancar el backend genera todas las tablas e índices automáticamente.

```sql
CREATE DATABASE pulsesync;
```

### 3. Levantar el backend
Abrí una terminal y ejecuta lo siguiente:

```bash
cd backend
cp .env.example .env          # Editá .env con tu password de PostgreSQL y generá una clave JWT_SECRET aleatoria
./mvnw spring-boot:run        # En caso de que uses Linux o Mac
./mvnw.cmd spring-boot:run    # En caso de que uses Windows
```

> **Backend:** [http://localhost:8080](http://localhost:8080).

> **SwaggerUI:** [http://localhost:8080/swagger-ui/index.html](http://localhost:8080/swagger-ui/index.html)

### 4. Levantar el frontend

Abrí otra terminal y ejecuta lo siguiente:

```bash
cd frontend
cp .env.example .env
npm install
npm run dev
```

> **Frontend:** [http://localhost:5173](http://localhost:5173).

### 5. Acceder al sistema

El backend incluye un *seeder* que carga usuarios de prueba al primer arranque:

| Rol      | Email                           | Password      |
|----------|---------------------------------|---------------|
| ADMIN    | `admin@pulsesync.com`           | `admin123`    |
| MÉDICO   | `raquelmaldonado@pulsesync.com` | `medico123`   |
| PACIENTE | `emilianoburgos@example.com`    | `paciente123` |

## [🔌](#-tabla-de-contenido) Guía para configurar las integraciones de **n8n** y **Mercado Pago**.

### **Requisitos previos**

- Tener el backend levantado en: [http://localhost:8080](http://localhost:8080).
- Tener el archivo `backend/.env`configurado (creado a partir de `backend/.env.example`).
- Tener instalado **n8n**. Se puede instalar con **npx** o con **Docker**.
  ```bash
  npx n8n                                                                   # npx
  docker run -it --rm -p 5678:5678 -v n8n_data:/home/node/.n8n n8nio/n8n    # Docker
  ```

  > **N8N:** [http://localhost:5678](http://localhost:5678)
- Tener [ngrok](https://ngrok.com/download) instalado (necesario para Mercado Pago).
- Tener una cuenta de Gmail con [App Password](https://myaccount.google.com/u/0/apppasswords) habilitado (para el envío de SMTP).
- Tener una cuenta de [Mercado Pago Developer](https://www.mercadopago.com.ar/developers/es) en modo **TEST**.

## [🤖](#-tabla-de-contenido) **n8n**

### 1. Importar los workflows en **n8n**.
1. Abrí **n8n**: [http://localhost:5678](http://localhost:5678)
2. Menú **⋮ → Import from File** (o *Workflows → Import*).
3. Importá ambos archivos `.json` ubicados en `infraestructure/n8n`.

### 2. Configurá el token compartido.
El backend y n8n se autentican con un **token compartido** que viaja en la cabecera `X-Webhook-Token`. Tiene que ser **el mismo valor** en los dos lados.

1. Generá un token aleatorio, por ejemplo:
   ```bash
   openssl rand -hex 24
   ```

2. En `backend/.env` poné ese valor en `N8N_WEBHOOK_SECRET` y activá la integración:
   ```env
   N8N_ENABLED=true
   N8N_WEBHOOK_URL=http://127.0.0.1:5678/webhook/pulsesync-notificacion
   N8N_WEBHOOK_SECRET=<el-token-que-generaste>
   ```

3. En n8n, en el **workflow de notificaciones**, abrí el nodo que valida el token (el `IF`/`Switch` que compara `X-Webhook-Token`) y pegá el mismo valor.

4. En el **workflow de tareas programadas**, cada nodo HTTP Request que llama al backend manda también `X-Webhook-Token`: poné ahí el mismo token.

### 3. Configurar el envío de email (**SMTP** / **Gmail**)

1. En tu cuenta de Google, activá **verificación en 2 pasos** y generá una **App Password** (Cuenta de Google → Seguridad → Contraseñas de aplicaciones).
2. En el workflow de notificaciones, en el nodo de envío de email (Send Email / SMTP), creá una credencial SMTP:
   - **Host:** `smtp.gmail.com`
   - **Port:** `465` (SSL) o `587` (TLS)
   - **User:** tu dirección de Gmail
   - **Password:** la **App Password** (no la contraseña normal de la cuenta)

### 4. Configurar **Google Calendar** (solo confirmaciones)

1. En el nodo de Google Calendar del workflow de notificaciones, creá una credencial [**Google Calendar OAuth2**](https://console.cloud.google.com/) y autorizá con tu cuenta de Google.
2. Seleccioná el calendario de destino donde se crearán los eventos al confirmar un turno.

### 5. Activar los workflows

> **Importante:** importar un workflow **no** lo activa. Hay que prender el toggle **Active** (arriba a la derecha de cada workflow) en **los dos**.

- Sin activar, el webhook de notificaciones solo responde en la *Test URL* (un solo disparo, hay que apretar "Listen for test event"). 
- Con **Active = ON** queda la *Production URL* permanente: `http://localhost:5678/webhook/pulsesync-notificacion`.
- Las tareas programadas solo corren con el workflow activo.

#### Rutas que usan los workflows

Para referencia, los endpoints involucrados:

| Dirección | URL | Quién llama |
|---|---|---|
| Backend → n8n | `POST http://127.0.0.1:5678/webhook/pulsesync-notificacion` | El listener `N8NNotificacionListener` tras confirmar/cancelar un turno. |
| n8n → Backend | `POST /api/v1/automatizaciones/recordatorios` | Schedule trigger (recordatorio del día). |
| n8n → Backend | `POST /api/v1/automatizaciones/liberar-no-confirmados` | Schedule trigger. |
| n8n → Backend | `POST /api/v1/automatizaciones/marcar-ausentes` | Schedule trigger. |

> En los nodos HTTP del workflow de tareas, si n8n corre en Docker, el backend del host se alcanza con [http://host.docker.internal:8080](http://host.docker.internal:8080). 

> Si n8n corre con npx en la misma máquina, podés usar [http://127.0.0.1:8080](http://127.0.0.1:8080).

## [💛](#-tabla-de-contenido) **Mercado Pago**
Se usa **Checkout Pro** (SDK oficial) + un **webhook** que acredita el pago.

### 1. Credenciales de **TEST**.

1. Entrá a https://www.mercadopago.com.ar/developers → **Tus integraciones** → creá una aplicación.
2. En **Credenciales de prueba** copiá el **Access Token** (empieza con `TEST-...`).
3. Creá **usuarios de prueba** (vendedor y comprador) desde el panel de *Cuentas de prueba*. Vas a pagar con el **comprador** y la app cobra con el **Access Token del vendedor**.

### 2. Exponer el webhook con **ngrok**

Mercado Pago necesita una URL **pública** para notificar la acreditación; tu `localhost` no le sirve. Acá es donde ngrok se encarga de crear un túnel público hacia tu backend:

```bash
ngrok http 8080
```

ngrok te da una URL tipo `https://xxxx-xx-xx.ngrok-free.app`. El webhook del backend es esa URL + `/api/v1/pagos/webhook/mercadopago`.

### 3. Variables en `backend/.env`

```env
MP_ACCESS_TOKEN=TEST-xxxxxxxxxxxxxxxx
MP_NOTIFICATION_URL=https://xxxx-xx-xx.ngrok-free.app/api/v1/pagos/webhook/mercadopago
MP_BACK_URL_BASE=http://localhost:5173
```

- `MP_ACCESS_TOKEN`: el Access Token de TEST del vendedor.
- `MP_NOTIFICATION_URL`: la URL pública de ngrok hacia el webhook.
- `MP_BACK_URL_BASE`: base del frontend para las pantallas de retorno (éxito/error/pendiente).

> Cada vez que reinicies **ngrok** te cambia el subdominio (en el plan gratis), por lo que hay que volver a actualizar `MP_NOTIFICATION_URL` y reiniciar el backend.

### 4. Probar el pago

1. Reservá un turno y elegí **Mercado Pago** como método.
2. El backend crea la preferencia (`POST /api/v1/pagos/{id}/mercadopago/preferencia`) y te redirige a Checkout Pro.
3. Pagá con el **usuario de prueba comprador** y una tarjeta de prueba de Mercado Pago.
4. MP llama al webhook → el backend acredita el pago y dispara la notificación (comprobante) vía n8n.

---

#### **Gotchas conocidos**
- **Usá `127.0.0.1`, no `localhost`, en `N8N_WEBHOOK_URL`.** En algunos entornos Windows/Java, `localhost` resuelve primero a IPv6 (`::1`) y la llamada al webhook de n8n falla o se cuelga. `127.0.0.1` fuerza IPv4 y evita el problema.
- **`legacy-peer-deps` en el frontend.** Si `npm install` falla por conflicto de peer dependencies, instalá con:

  ```bash
  npm install --legacy-peer-deps
  ```
- **Activar el workflow.** Si el email no llega, lo más probable es que el workflow de n8n esté importado pero **no activo** (toggle Active en OFF) o que el token de `X-Webhook-Token` no coincida entre backend y n8n.
- **ngrok gratis cambia de URL.** Tras reiniciar ngrok, actualizá `MP_NOTIFICATION_URL`.
- **n8n en Docker no ve `localhost` del host.** Usá `host.docker.internal` en los nodos HTTP que llaman al backend.


## [🧪](#-tabla-de-contenido) Pruebas

**Tests unitarios e integración (backend):**

```bash
cd backend
./mvnw test
```

**Caso de prueba CP-01 — Concurrencia de turnos (JMeter):**

```bash
cd testing/jmeter
jmeter -n -t CP-01-concurrencia-turnos.jmx -l resultados.jtl -e -o reporte-html
```

Ver `testing/jmeter/README.md` para la guía operativa completa y `testing/uat/CP-04-protocolo-uat.md` para el protocolo UAT.

---

## [👩‍💻](#-tabla-de-contenido) Autora

**Ailen Carretero** — Tecnicatura en Programación, UTN Mendoza

✉️ ailencarretero.dev@gmail.com

---

## [📄](#-tabla-de-contenido) Licencia

Proyecto académico desarrollado en el marco del Proyecto Integrador Final de la Tecnicatura en Programación (UTN-FRM).