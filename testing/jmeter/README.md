<!--
  ============================================================================
  testing/jmeter/README.md
  ============================================================================
  Guía operativa del Caso de Prueba CP-01 (Concurrencia de turnos).

  Documenta el ciclo completo del test de carga con Apache JMeter:
    1. Instalación de JMeter en Windows + pre-requisito de Java 17.
    2. Preparación del entorno (backend corriendo, datos del seed verificados
       en Postgres y elección de un slot dentro de la Disponibilidad activa
       del médico para no chocar contra la RN-03).
    3. Cómo correr el plan en modo GUI (sólo demo/debug) y en modo CLI
       non-GUI (modo "de verdad" que genera la evidencia para el Cap. 5).
    4. Criterio de aceptación e interpretación de resultados
       (1×201 + 49×409, 0% error, COUNT(*) = 1 en la tabla turno).
    5. Cómo resetear el entorno entre corridas.
    6. Troubleshooting de los errores más frecuentes (401, 403, 400, 409
       sin 201 y problemas de Java/JAVA_HOME).
    7. Frase de resumen pensada para la defensa del proyecto.

  Plan de prueba asociado: CP-01-concurrencia-turnos.jmx
  ============================================================================
-->

# CP-01 · Concurrencia de turnos (Apache JMeter)

> **Caso de prueba CP-01 — PulseSync**
> Verifica que **50 peticiones simultáneas** que intentan reservar el **mismo cupo** (`medicoId`, `fecha`, `hora`) terminen con **1 ganadora (201)** y **49 rechazadas (409)**, sin duplicados en la base.

---

## 1 · Instalar JMeter en Windows

JMeter es una aplicación Java standalone. No hay instalador: se descarga el ZIP y se descomprime.

### 1.1 Pre-requisito: Java 17 o superior

```powershell
java -version
```

Si no tenés Java, instalá **Eclipse Temurin 17** desde https://adoptium.net (ya lo tenés para el backend, así que probablemente ya está). Verificá que `JAVA_HOME` apunte a la carpeta de Java:

```powershell
echo $env:JAVA_HOME
```

### 1.2 Descargar JMeter

1. Entrá a https://jmeter.apache.org/download_jmeter.cgi
2. Bajá el binario: **apache-jmeter-5.6.3.zip** (sección *Binaries*).
3. Descomprimí el ZIP en un lugar fijo, por ejemplo:

   ```
   C:\Tools\apache-jmeter-5.6.3\
   ```

4. (Opcional) Agregá `C:\Tools\apache-jmeter-5.6.3\bin` al **PATH** del usuario para poder llamar `jmeter` desde cualquier carpeta:
   - Inicio → "Editar las variables de entorno del sistema" → *Variables de entorno* → *Path* → *Editar* → *Nuevo* → pegá la ruta.

### 1.3 Probar que arranca

```powershell
cd C:\Tools\apache-jmeter-5.6.3\bin
.\jmeter.bat
```

Tiene que abrirse la GUI de JMeter. Cerrala — la GUI sólo se usa para **diseñar** y para **demos en vivo**; para correr el test "de verdad" se usa CLI (ver §3.2).

---

## 2 · Preparar el entorno antes de correr CP-01

### 2.1 Backend corriendo

```powershell
cd D:\Documentos\UTN\05. Integrador\PROYECTO\pulsesync\backend
.\mvnw spring-boot:run
```

Esperá a ver `Started PulsesyncApplication in X.XXX seconds` en la consola.

### 2.2 Verificar que el seed se cargó

Conectate a Postgres con DBeaver y corré:

```sql
SELECT u.email, p.id AS persona_id, p.nombre, p.apellido
FROM usuario u
JOIN persona p ON p.usuario_id = u.id
ORDER BY u.id;
```

Tomá nota de:
- Un `medico_id` con disponibilidad cargada — por defecto el seed lo deja en **id = 2 o 3**.
- Un `paciente_id` cualquiera — por defecto **id = 4, 5, 6, 7 u 8** según el orden.

### 2.3 Elegir un slot DENTRO de la disponibilidad del médico

El backend valida que el horario caiga dentro de una `Disponibilidad` activa (RN-03). Verificá los días/horas configurados para tu médico de prueba:

```sql
SELECT dia_semana, hora_inicio, hora_fin
FROM disponibilidad
WHERE medico_id = 2 AND activo = TRUE;
```

Por defecto el seeder los deja con franja **08:00 – 14:00 de lunes a viernes**. Elegí una fecha **futura** que caiga en uno de esos días y una hora dentro del rango.

> Ejemplo: si hoy es lunes 2026-05-31, podés usar `FECHA=2026-12-14` (lunes futuro) y `HORA=10:00:00`.

### 2.4 Ajustar variables del plan

Abrí `CP-01-concurrencia-turnos.jmx` en JMeter (GUI), entrá al nodo **Variables del plan** y ajustá si hace falta:

| Variable | Default | Notas |
|---|---|---|
| `BASE_URL` | `http://localhost:8080` | Sólo cambiar si el backend corre en otro puerto. |
| `ADMIN_EMAIL` | `admin@latidoscuyano.com` | Del seeder. |
| `ADMIN_PASSWORD` | `admin123` | Del seeder. |
| `MEDICO_ID` | `2` | Confirmar contra DB. |
| `PACIENTE_ID` | `5` | Confirmar contra DB. |
| `CENTRO_ID` | `1` | Confirmar contra DB. |
| `FECHA` | `2026-12-14` | **Futuro**, día con disponibilidad activa. |
| `HORA` | `10:00:00` | Dentro de la franja de disponibilidad. |

Guardá el plan (Ctrl+S).

---

## 3 · Correr el test

### 3.1 GUI (sólo para demo / debugging — no para evidencia)

1. Abrí JMeter, *File → Open* → seleccioná `CP-01-concurrencia-turnos.jmx`.
2. Hacé clic en **Run** (▶ verde) o `Ctrl+R`.
3. Mirá los listeners:
   - **View Results Tree**: cada request con su código de respuesta.
   - **Aggregate Report**: métricas agregadas (samples, error %, throughput).
   - **Summary Report**: idem pero más sintético.

> ⚠️ La doc de JMeter dice claramente: **"Don't use GUI mode for load testing"**. Sirve para diseñar/probar el plan, no para sacar números confiables.

### 3.2 CLI (modo "non-GUI" — para la evidencia del Capítulo 5)

Desde la carpeta del plan:

```powershell
cd "D:\Documentos\UTN\05. Integrador\PROYECTO\pulsesync\testing\jmeter"
jmeter -n -t CP-01-concurrencia-turnos.jmx -l resultados.jtl -e -o reporte-html
```

Qué hace cada flag:

- `-n` → non-GUI mode.
- `-t archivo.jmx` → plan a correr.
- `-l resultados.jtl` → log de resultados (CSV con todos los samples).
- `-e -o reporte-html` → genera un dashboard HTML completo en `reporte-html/`.

Cuando termine, abrí `reporte-html/index.html` en el browser: tenés gráficos, percentiles, distribución de códigos de respuesta, throughput, etc. **Esa carpeta es la evidencia para el Capítulo 5.**

---

## 4 · Interpretar los resultados (criterio de aceptación)

### 4.1 Esperado

| Métrica | Valor esperado | Por qué |
|---|---|---|
| Total de samples | **50** | 50 hilos × 1 iteración. |
| Respuestas **201** (Created) | **1** | Una sola petición logró agendar. |
| Respuestas **409** (Conflict) | **49** | Las 49 restantes chocaron contra el índice único parcial. |
| Cualquier otro código (400, 500, etc.) | **0** | Si aparece, hay un bug. |
| Error % en el Summary Report | **0%** | El plan tiene un Response Assertion que acepta **201 ó 409** como pass. |

### 4.2 Verificación final en la base

Después de correr el test, contá los turnos efectivamente creados:

```sql
SELECT COUNT(*) AS turnos_activos
FROM turno
WHERE medico_id = 2
  AND fecha = '2026-12-14'
  AND hora  = '10:00:00'
  AND estado_turno <> 'CANCELADO';
```

**Debe devolver exactamente `1`.** Eso confirma la integridad ACID.

### 4.3 Para la evidencia del Capítulo 5

Mínimo guardá:

1. Captura del **Summary Report** mostrando 50 samples / 0% error.
2. Captura del **View Results Tree** mostrando 1×201 + 49×409 (filtrá por código si hace falta).
3. Captura del dashboard HTML (`reporte-html/index.html`) — ese se ve muy profesional.
4. Captura del `SELECT COUNT(*)` devolviendo `1` en DBeaver.

---

## 5 · Resetear entre corridas

Si querés correr el test varias veces, primero hay que liberar el slot. Tenés dos opciones:

### Opción A — Cambiar la hora en cada corrida

Editar `HORA` en las variables del plan (`10:00:00` → `10:30:00` → `11:00:00` …). Cero impacto en la DB.

### Opción B — Borrar el turno ganador

```sql
DELETE FROM turno
WHERE medico_id = 2
  AND fecha = '2026-12-14'
  AND hora  = '10:00:00';
```

> ⚠️ Esto borra TODOS los turnos del slot. En tu base de desarrollo está bien; **nunca** en producción.

---

## 6 · Troubleshooting

| Síntoma | Causa probable | Solución |
|---|---|---|
| Todos los samples devuelven **401** | Falló el login del SetupThreadGroup. | Verificá usuario/contraseña de admin y que el backend esté arriba. Mirá `View Results Tree` del SetupThreadGroup. |
| Todos los samples devuelven **403** | El admin no tiene permiso o el token expiró antes. | Verificá que el endpoint `/turnos/agendar` permita ADMIN en `SecurityConfig`. |
| Todos los samples devuelven **400** (`HorarioNoDisponibleException` o similar) | La fecha/hora no cae dentro de la disponibilidad del médico, o la fecha es pasada. | Revisá §2.3. |
| Todos los samples devuelven **409** sin ninguna 201 | Ya hay un turno activo en ese slot de una corrida previa. | Hacé §5 (resetear). |
| El plan no arranca: "Could not find class" | Falta Java 17 o `JAVA_HOME` mal configurado. | `java -version` y ajustar `JAVA_HOME`. |

---

## 7 · Resumen para la defensa

> *"CP-01 valida la integridad ACID bajo concurrencia. Lancé 50 hilos simultáneos contra el mismo cupo con Apache JMeter en modo non-GUI. El backend resolvió la carrera con un índice único parcial en Postgres (Flyway V2): exactamente una petición devolvió 201 Created y las 49 restantes devolvieron 409 Conflict, sin filas duplicadas en la tabla `turno`. El dashboard HTML de JMeter y la consulta `SELECT COUNT(*)` son la evidencia."*
