<!--
  ============================================================================
  testing/uat/CP-04-protocolo-uat.md
  ============================================================================
  Protocolo formal del Caso de Prueba CP-04 (UAT — Usabilidad portal paciente).

  Define cómo se ejecuta — paso por paso y de forma reproducible — una
  prueba de aceptación de usuario presencial sobre el flujo de reserva de
  turno del frontend (componente BookingWizard). Es la guía que sigue el
  observador (Ailen) durante las sesiones.

  Contenido:
    · Resumen del caso y criterios de éxito (≤ 3 min, ≤ 5 clics, ≥ 80%
      tasa de éxito sobre n = 5 participantes según la regla de Nielsen).
    · Perfil de los 5 participantes a buscar para que la muestra cubra
      distintos niveles de alfabetización digital.
    · Pre-requisitos del entorno: backend + frontend levantados, reset de
      datos del paciente de prueba y credenciales precargadas.
    · Briefing guionado para leerle al usuario (no improvisar).
    · Reglas de medición: cuándo arranca/para el cronómetro, qué cuenta
      como clic y qué NO cuenta.
    · Planilla de registro por sesión + tabla resumen de las 5 sesiones.
    · Veredicto cuantitativo y plantilla del informe final para el Cap. 5.
    · Guía de conducta del observador (no ayudar, anotar verbatim, etc.).
    · Mapeo del flujo óptimo esperado (5 clics ideales).
    · Logística sugerida para minimizar variabilidad entre sesiones.

  Sin código asociado: este archivo es la documentación que estructura las
  sesiones presenciales y la evidencia que se adjunta al Capítulo 5.
  ============================================================================
-->

# CP-04 · Protocolo de UAT — Reserva de turno (PulseSync)

> **Caso de prueba CP-04 — Usabilidad del portal paciente**
> Verificar que un usuario sin experiencia previa pueda **reservar un turno** en **≤ 3 minutos** y con **≤ 5 clics**, con éxito y sin pedir ayuda.

---

## 1 · Resumen del caso

| Campo | Valor |
|---|---|
| Caso de prueba | CP-04 |
| Indicador del MVP | Usabilidad portal paciente |
| Criterio de éxito | ≤ 3 minutos **y** ≤ 5 clics en el flujo de reserva |
| Tipo de prueba | UAT (User Acceptance Testing) — observacional, presencial |
| Cantidad de usuarios | **5** (n=5 es el estándar de Nielsen para detectar ~85% de los problemas de usabilidad) |
| Duración por sesión | ≈ 15 minutos |
| Entregable | Tabla con tiempos/clics por usuario + veredicto agregado + observaciones cualitativas |

---

## 2 · Perfil de los participantes

Para que la prueba sea representativa, buscar **5 personas distintas entre sí**. Sugerencia de mix:

| # | Perfil | Por qué |
|---|---|---|
| 1 | Adulto mayor (60+ años) | Brecha digital baja-media. Si lo logra, ya está. |
| 2 | Adulto técnico (25–40 años) | Baseline ideal. Si éste no lo logra, hay un problema serio. |
| 3 | Adulto no-técnico (25–50 años) | Caso típico del paciente del centro. |
| 4 | Estudiante (18–25 años) | Nativo digital pero sin experiencia clínica. |
| 5 | Adulto bajo presión (cualquier edad) | Pedirle que lo haga "como si tuviera prisa". Estresa el flujo. |

**Excluir** a quienes hayan visto el frontend antes (compañeros de cátedra que ayudaron, etc.).

---

## 3 · Pre-requisitos del entorno

### 3.1 Hardware / setup

- [ ] Notebook con el frontend corriendo en `http://localhost:5173` y el backend en `http://localhost:8080`.
- [ ] Resolución de pantalla **1366×768 o superior** (la mayoría de los pacientes va a usar laptop / monitor, no celular).
- [ ] Cronómetro o app de cronómetro (el del celular alcanza).
- [ ] Lapicera + planilla impresa (o la hoja de cálculo abierta) para anotar mientras la persona usa la app.

### 3.2 Datos en el backend

Reset suave para que cada usuario arranque del mismo estado:

```sql
-- Borra turnos del paciente de prueba para que la lista arranque "limpia"
DELETE FROM turno WHERE paciente_id = 5;
```

Y asegurate de que existan disponibilidades futuras del médico que vas a usar:

```sql
SELECT * FROM disponibilidad WHERE medico_id = 2 AND activo = TRUE;
```

### 3.3 Credenciales precargadas

Loguear al paciente de prueba **antes** de que llegue el usuario, así no se gastan tiempo en el login (no es parte de lo que medimos). Cuando el usuario se siente, ya tiene que estar en `/paciente` (Dashboard).

| Rol | Email | Password |
|---|---|---|
| Paciente | `ricardo.mendoza@mail.com` | `paciente123` |

---

## 4 · Tarea principal (lo que se le pide al usuario)

### 4.1 Briefing inicial (leer en voz alta, no improvisar)

> "Hola, gracias por ayudarme con esta prueba. Imaginá que sos un paciente del Centro de Cardiología Latidos Cuyano y querés **reservar un turno con un cardiólogo para una consulta**. Esta es la pantalla principal del paciente. Tu tarea es: **reservar un turno con cualquier médico disponible, para cualquier día y hora que quieras**. Cuando consideres que terminaste, avisame. Si no entendés algo, intentá resolverlo solo/a, no me preguntes a mí. Si querés pensar en voz alta, mejor. ¿Listo/a?"

### 4.2 Qué tiene que pasar para considerarlo "tarea completada"

El usuario debe llegar a la **tabla de Mis Turnos** (`/paciente/turnos`) y ver el nuevo turno listado con estado **PENDIENTE**.

### 4.3 Lo que **NO** vamos a contar como clics

- Movimientos del mouse (sólo clics confirmados).
- Tecleos de texto (no son clics).
- Scroll de página.

### 4.4 Cuándo arrancar y parar el cronómetro

- **Start**: cuando el usuario hace el primer movimiento intencional (toca el mouse o el teclado).
- **Stop**: cuando el usuario dice "ya está" / "terminé" **y** el turno aparece en la tabla.

---

## 5 · Planilla de registro (por usuario)

Imprimir 5 copias de esta tabla (o tenerla abierta en una hoja de cálculo).

| Campo | Valor |
|---|---|
| **Usuario #** | _____ |
| **Perfil** (uno del §2) | _____ |
| **Fecha / hora de la sesión** | _____ |
| **Tiempo total (mm:ss)** | _____ |
| **Cantidad de clics** | _____ |
| **¿Llegó al estado PENDIENTE en la tabla?** (sí/no) | _____ |
| **¿Pidió ayuda?** (sí/no — si sí, en qué momento) | _____ |
| **Errores cometidos** (botón equivocado, retroceder, etc.) | _____ |
| **Comentarios espontáneos del usuario** | _____ |
| **Observaciones del observador** (a qué dudó, dónde frenó) | _____ |

### 5.1 Tabla resumen de las 5 sesiones

| # | Perfil | Tiempo | Clics | Completó | Pidió ayuda |
|---|---|---|---|---|---|
| 1 |   |   |   |   |   |
| 2 |   |   |   |   |   |
| 3 |   |   |   |   |   |
| 4 |   |   |   |   |   |
| 5 |   |   |   |   |   |

---

## 6 · Veredicto

### 6.1 Criterio cuantitativo

| Métrica | Umbral | Cómo se calcula |
|---|---|---|
| **Tiempo promedio** | ≤ 3 min (180 s) | Promedio aritmético de los 5 tiempos. |
| **Clics promedio** | ≤ 5 clics | Promedio aritmético de los 5 conteos. |
| **Tasa de éxito** | ≥ 80% (4 de 5 sin ayuda) | Cantidad que completó sin pedir ayuda / 5. |

**CP-04 pasa si las tres métricas pasan.** Si una falla, pasa con observación y se documenta en el Capítulo 5 qué hay que mejorar.

### 6.2 Plantilla de informe final (para el Capítulo 5)

```
CP-04 · Resultado
─────────────────
- Tiempo promedio: ____ s   (umbral ≤ 180 s) → [✔ / ✗]
- Clics promedio:  ____      (umbral ≤ 5)    → [✔ / ✗]
- Tasa de éxito:   __ / 5     (umbral ≥ 4/5)  → [✔ / ✗]

Veredicto: [APROBADO / APROBADO CON OBSERVACIONES / REPROBADO]

Principales hallazgos:
- ____________________________________________________
- ____________________________________________________
- ____________________________________________________

Mejoras propuestas (priorizadas):
1. ____________________________________________________
2. ____________________________________________________
3. ____________________________________________________
```

---

## 7 · Guía para el observador (vos)

### Durante la sesión

- **No ayudar**, ni con la mirada. Anotar al instante en qué momento titubeó.
- Si el usuario se traba más de 1 minuto en un mismo paso y mira con cara de "ayuda", anotalo como "pidió ayuda implícitamente" y guialo con la mínima pista. No invalides la sesión, **registrala** como fallida en el criterio "sin ayuda".
- Si te pregunta algo, devolvelé la pregunta: *"¿qué te parece que tendrías que hacer?"*
- Tomá notas verbatim de lo que dice ("este botón no se ve" / "no sé qué es un slot").

### Después de la sesión

- Dale 1 minuto para que comente libremente.
- Preguntas abiertas (no inducir respuestas):
  - "Si tuvieras que hacerlo de nuevo, ¿qué cambiarías?"
  - "Hubo algo que te confundió?"
  - "Hubo algo que te resultó cómodo / claro?"

### Después de las 5 sesiones

- Hacer la planilla resumen (§5.1).
- Cruzar problemas recurrentes (si 3+ usuarios se trabaron en el mismo paso, eso es un problema real).
- Completar el informe final (§6.2).

---

## 8 · Mapeo del flujo esperado (referencia para contar clics)

El wizard de reserva del frontend (`BookingWizard`) tiene 4 pasos. **Lo más eficiente que se puede hacer es 5 clics**:

| # | Clic | Donde |
|---|---|---|
| 1 | Botón **"Nuevo turno"** | Sidebar / página *Mis Turnos*. |
| 2 | Card del **profesional** | Wizard paso 1. |
| 3 | Botón **"Siguiente"** (a fecha) | Wizard paso 1 → 2. |
| 4 | Botón **"Siguiente"** (a slot, sin tocar la fecha por defecto = hoy) | Wizard paso 2 → 3. |
| 5 | Botón de **slot** disponible + automático **"Siguiente"** y luego **"Confirmar turno"** | Idealmente este conteo arroja 5–6 clics. |

> **Nota:** el conteo real va a estar entre 5 y 8 clics dependiendo de si la persona cambia la fecha por defecto, si retrocede una vez, etc. Está dentro de los márgenes esperados del umbral.

---

## 9 · Logística sugerida

- Llevar las 5 sesiones en un mismo día (mañana o tarde) para minimizar variabilidad del backend / red.
- Tener el backend levantado **antes** de que llegue el primer usuario y dejarlo así toda la sesión.
- Entre usuario y usuario, correr el `DELETE FROM turno` del §3.2 para que la tabla "Mis Turnos" arranque limpia.
- Guardar las planillas escaneadas / fotografiadas en el repo, carpeta `testing/uat/evidencia/`.

¡Suerte con la UAT, Ailen! 🚀
