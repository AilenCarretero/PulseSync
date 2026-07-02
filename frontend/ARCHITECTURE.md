# Frontend · Feature-Sliced Design (FSD estricto)

Plan de reestructuración del frontend de **PulseSync** hacia [Feature-Sliced Design](https://feature-sliced.design/) con capas, slices, segmentos y *Public API* por slice.

> **Estado**: propuesta para revisión. Nada se mueve hasta que apruebes este documento.

---

## 1. Conceptos de FSD aplicados

### 1.1 Capas (de más abstracta a más concreta)

| # | Capa | Para qué sirve | Puede importar de |
|---|------|----------------|--------------------|
| 6 | `app/` | Bootstrap: render root, providers, router, estilos globales | todas las inferiores |
| 5 | `pages/` | Vistas montadas en rutas; arman widgets + features | widgets, features, entities, shared |
| 4 | `widgets/` | Bloques de UI compuestos, autocontenidos (ej. AppShell, Sidebar) | features, entities, shared |
| 3 | `features/` | Acciones del usuario (login, reservar turno, cancelar, subir estudio) | entities, shared |
| 2 | `entities/` | Modelos de dominio (Patient, Doctor, Appointment, Study, …) | shared |
| 1 | `shared/` | Código sin lógica de negocio: UI kit, http, utils, config | *(nada de arriba)* |

**Regla de oro**: una capa solo importa de capas **inferiores**, nunca de su misma capa ni de superiores. Imports horizontales entre slices del mismo nivel se hacen vía el patrón `@x` (Public API extendida) o se elevan a una capa superior.

### 1.2 Slices y segmentos

Dentro de cada capa (excepto `shared` y `app`) hay **slices** (carpetas por dominio). Dentro de cada slice hay **segmentos** técnicos:

- `ui/` — componentes React.
- `model/` — estado, contextos, hooks, tipos del dominio.
- `api/` — funciones que hablan con el backend.
- `lib/` — helpers internos al slice.
- `config/` — constantes propias del slice.

Cada slice expone su **Public API** en un `index.ts` raíz. Las capas superiores **solo** importan desde ese `index.ts`, nunca desde archivos internos.

```ts
// ✅ permitido
import { Paciente, pacientesApi } from "@/entities/patient";

// ❌ prohibido (rompe encapsulación del slice)
import { Paciente } from "@/entities/patient/model/types";
```

### 1.3 Alias de path

Se agrega el alias `@/*` en `tsconfig.json` y `vite.config.ts` apuntando a `src/`. Reemplaza los `../../../` actuales.

---

## 2. Estructura objetivo

```
frontend/
├── index.html
├── package.json
├── postcss.config.js
├── tailwind.config.ts
├── tsconfig.json                ← agrega "paths": { "@/*": ["./src/*"] }
├── vite.config.ts               ← agrega resolve.alias "@" → ./src
└── src/
    ├── app/
    │   ├── providers/
    │   │   ├── with-router.tsx           (envuelve <BrowserRouter>)
    │   │   ├── with-auth.tsx             (envuelve <AuthProvider>)
    │   │   ├── with-toast.tsx            (envuelve <ToastProvider>)
    │   │   ├── with-search.tsx           (envuelve <SearchProvider>)
    │   │   └── index.tsx                 (compone todos los providers)
    │   ├── router/
    │   │   ├── AppRouter.tsx             (top-level <Routes>; antes App.tsx)
    │   │   ├── portals/
    │   │   │   ├── PatientPortal.tsx     (sub-routes del paciente)
    │   │   │   ├── DoctorPortal.tsx
    │   │   │   └── AdminPortal.tsx
    │   │   └── index.ts
    │   ├── styles/
    │   │   └── index.css                 (antes styles.css)
    │   ├── main.tsx                      (entry point; antes src/main.tsx)
    │   └── vite-env.d.ts
    │
    ├── pages/
    │   ├── login/
    │   │   ├── ui/LoginPage.tsx
    │   │   └── index.ts
    │   ├── register/
    │   │   ├── ui/RegisterPage.tsx
    │   │   └── index.ts
    │   ├── patient/
    │   │   ├── dashboard/        (ui/PatientDashboardPage.tsx)
    │   │   ├── appointments/     (ui/PatientAppointmentsPage.tsx)
    │   │   ├── history/          (ui/PatientHistoryPage.tsx)
    │   │   ├── profile/          (ui/PatientProfilePage.tsx)
    │   │   └── booking/          (ui/BookingWizardPage.tsx)
    │   ├── doctor/
    │   │   ├── dashboard/        (ui/DoctorDashboardPage.tsx)
    │   │   ├── agenda/           (ui/DoctorAgendaPage.tsx)
    │   │   ├── patients/         (ui/DoctorPatientsPage.tsx)
    │   │   ├── pending/          (ui/DoctorPendingPage.tsx)
    │   │   └── patient-chart/    (ui/PatientChartPage.tsx)
    │   └── admin/
    │       ├── dashboard/        (ui/AdminDashboardPage.tsx)
    │       ├── appointments/     (ui/AdminTurnosPage.tsx)
    │       ├── patients/         (ui/AdminPacientesPage.tsx)
    │       └── doctors/          (ui/AdminMedicosPage.tsx)
    │
    ├── widgets/
    │   └── app-shell/
    │       ├── ui/
    │       │   ├── AppShell.tsx          (cuerpo del Layout)
    │       │   ├── Sidebar.tsx
    │       │   └── Topbar.tsx
    │       ├── model/types.ts            (NavItem)
    │       └── index.ts
    │
    ├── features/
    │   ├── auth/
    │   │   ├── session/                  (AuthContext + useAuth + tokens)
    │   │   │   ├── api/auth.api.ts       (login, register, refresh, me)
    │   │   │   ├── model/
    │   │   │   │   ├── AuthContext.tsx
    │   │   │   │   ├── types.ts          (LoginResponse, TokenResponse, RegisterRequest)
    │   │   │   │   └── home-path.ts      (homePathForRol)
    │   │   │   └── index.ts
    │   │   ├── protected-route/
    │   │   │   ├── ui/ProtectedRoute.tsx
    │   │   │   └── index.ts
    │   │   └── logout/                   (botón salir + handler, opcional)
    │   ├── search/                       (SearchContext del topbar)
    │   │   ├── model/SearchContext.tsx
    │   │   └── index.ts
    │   ├── book-appointment/             (BookingWizard reusable, si se separa)
    │   ├── cancel-appointment/
    │   ├── create-clinical-note/         (ClinicalNoteForm)
    │   │   ├── ui/ClinicalNoteForm.tsx
    │   │   └── index.ts
    │   ├── upload-study/
    │   └── download-study/               (descarga PDF de estudio)
    │
    ├── entities/
    │   ├── user/                         (Usuario, Rol)
    │   │   ├── api/usuario.api.ts        (usuariosApi)
    │   │   ├── model/types.ts            (Usuario, Rol)
    │   │   └── index.ts
    │   ├── patient/                      (Paciente)
    │   │   ├── api/paciente.api.ts       (pacientesApi)
    │   │   ├── model/types.ts            (Paciente)
    │   │   └── index.ts
    │   ├── doctor/                       (Medico)
    │   │   ├── api/medico.api.ts         (medicosApi)
    │   │   ├── model/types.ts            (Medico, ProfesionalDemandado)
    │   │   └── index.ts
    │   ├── person/                       (Persona — abstracción Paciente/Médico)
    │   │   └── model/types.ts            (Persona)
    │   ├── appointment/                  (Turno)
    │   │   ├── api/turno.api.ts          (turnosApi)
    │   │   ├── model/types.ts            (Turno, EstadoTurno, TipoTurno,
    │   │   │                              TurnosPorDia, TurnosPorEspecialidad, PicoHorario)
    │   │   ├── lib/labels.ts             (estadoTurnoLabel, estadoTurnoBadge,
    │   │   │                              tipoTurnoLabel, ESTADOS_TURNO, TIPOS_TURNO)
    │   │   └── index.ts
    │   ├── clinical-history/             (HistoriaClinica)
    │   │   ├── api/historia.api.ts       (historiasApi)
    │   │   ├── model/types.ts            (HistoriaClinica)
    │   │   └── index.ts
    │   ├── study/                        (Estudio)
    │   │   ├── api/estudio.api.ts        (estudiosApi)
    │   │   ├── model/types.ts            (Estudio, TipoEstudio)
    │   │   ├── lib/labels.ts             (tipoEstudioLabel, TIPOS_ESTUDIO)
    │   │   └── index.ts
    │   ├── report/                       (Informe)
    │   │   ├── api/informe.api.ts        (informesApi)
    │   │   ├── model/types.ts            (Informe)
    │   │   └── index.ts
    │   ├── availability/                 (Disponibilidad)
    │   │   ├── api/disponibilidad.api.ts (disponibilidadesApi)
    │   │   ├── model/types.ts            (Disponibilidad, SlotDisponible, DiaSemana)
    │   │   ├── lib/labels.ts             (diaSemanaLabel, DIAS_SEMANA)
    │   │   └── index.ts
    │   ├── medical-center/               (CentroMedico)
    │   │   ├── api/centro.api.ts         (centrosApi)
    │   │   ├── model/types.ts            (CentroMedico)
    │   │   └── index.ts
    │   ├── address/                      (Direccion — usado por varios)
    │   │   └── model/types.ts            (Direccion)
    │   └── payment/                      (Pago)
    │       └── model/types.ts            (Pago, EstadoPago, MetodoPago, ProveedorPago)
    │
    └── shared/
        ├── api/
        │   ├── http.ts                   (request / http.get/post/put/patch/del/upload/download)
        │   ├── error.ts                  (ApiError)
        │   ├── tokens.ts                 (setAuthTokens, clearAuthTokens, getAccessToken)
        │   ├── types/
        │   │   └── genero.ts             (enum Genero — cross-entidad)
        │   └── index.ts
        ├── config/
        │   ├── env.ts                    (API_URL)
        │   ├── app.ts                    (APP_NAME, APP_SUBTITLE)
        │   └── index.ts
        ├── lib/
        │   ├── date/
        │   │   ├── format.ts             (formatFecha, formatFechaLarga, formatHora,
        │   │   │                          formatFechaHora, hoyISO, sumarDiasISO,
        │   │   │                          calcularEdad, esFuturo)
        │   │   └── index.ts
        │   ├── format/
        │   │   ├── money.ts              (formatMoneda)
        │   │   ├── initials.ts           (iniciales)
        │   │   └── index.ts
        │   ├── file/
        │   │   ├── download.ts           (descargarBlob)
        │   │   └── index.ts
        │   ├── hooks/
        │   │   ├── useAsync.ts
        │   │   └── index.ts
        │   └── labels/
        │       ├── genero.ts             (generoLabel, GENEROS)
        │       └── index.ts
        └── ui/
            ├── icons/
            │   ├── icons.tsx             (todos los IconXxx)
            │   └── index.ts
            ├── modal/
            │   ├── Modal.tsx
            │   ├── ConfirmDialog.tsx
            │   └── index.ts
            ├── form/
            │   ├── Field.tsx
            │   ├── TextInput.tsx
            │   ├── Select.tsx
            │   ├── TextArea.tsx
            │   └── index.ts
            ├── feedback/
            │   ├── Loading.tsx
            │   ├── EmptyState.tsx
            │   ├── ErrorAlert.tsx
            │   ├── Badge.tsx
            │   ├── toast/                (ToastProvider + useToast)
            │   │   ├── ToastProvider.tsx
            │   │   ├── useToast.ts
            │   │   └── index.ts
            │   └── index.ts
            └── index.ts
```

---

## 3. Mapeo archivo por archivo (viejo → nuevo)

| Origen | Destino |
|--------|---------|
| `src/main.tsx` | `src/app/main.tsx` |
| `src/App.tsx` | `src/app/router/AppRouter.tsx` |
| `src/styles.css` | `src/app/styles/index.css` |
| `src/vite-env.d.ts` | `src/app/vite-env.d.ts` |
| `src/config.ts` (API_URL) | `src/shared/config/env.ts` |
| `src/config.ts` (APP_NAME, APP_SUBTITLE) | `src/shared/config/app.ts` |
| `src/api/client.ts` (http, request, downloadBlob) | `src/shared/api/http.ts` |
| `src/api/client.ts` (ApiError) | `src/shared/api/error.ts` |
| `src/api/client.ts` (setAuthTokens / clearAuthTokens / getAccessToken) | `src/shared/api/tokens.ts` |
| `src/api/types.ts` → `Usuario`, `Rol` | `src/entities/user/model/types.ts` |
| `src/api/types.ts` → `Paciente` | `src/entities/patient/model/types.ts` |
| `src/api/types.ts` → `Medico`, `ProfesionalDemandado` | `src/entities/doctor/model/types.ts` |
| `src/api/types.ts` → `Persona` | `src/entities/person/model/types.ts` |
| `src/api/types.ts` → `Turno`, `EstadoTurno`, `TipoTurno`, `TurnosPorDia`, `TurnosPorEspecialidad`, `PicoHorario` | `src/entities/appointment/model/types.ts` |
| `src/api/types.ts` → `HistoriaClinica` | `src/entities/clinical-history/model/types.ts` |
| `src/api/types.ts` → `Estudio`, `TipoEstudio` | `src/entities/study/model/types.ts` |
| `src/api/types.ts` → `Informe` | `src/entities/report/model/types.ts` |
| `src/api/types.ts` → `Disponibilidad`, `SlotDisponible`, `DiaSemana` | `src/entities/availability/model/types.ts` |
| `src/api/types.ts` → `CentroMedico` | `src/entities/medical-center/model/types.ts` |
| `src/api/types.ts` → `Direccion` | `src/entities/address/model/types.ts` |
| `src/api/types.ts` → `Pago`, `EstadoPago`, `MetodoPago`, `ProveedorPago` | `src/entities/payment/model/types.ts` |
| `src/api/types.ts` → `Genero` | `src/shared/api/types/genero.ts` |
| `src/api/types.ts` → `LoginResponse`, `TokenResponse`, `RegisterRequest` | `src/features/auth/session/model/types.ts` |
| `src/api/endpoints.ts` → `authApi` | `src/features/auth/session/api/auth.api.ts` |
| `src/api/endpoints.ts` → `usuariosApi` | `src/entities/user/api/usuario.api.ts` |
| `src/api/endpoints.ts` → `pacientesApi` | `src/entities/patient/api/paciente.api.ts` |
| `src/api/endpoints.ts` → `medicosApi` | `src/entities/doctor/api/medico.api.ts` |
| `src/api/endpoints.ts` → `turnosApi` | `src/entities/appointment/api/turno.api.ts` |
| `src/api/endpoints.ts` → `historiasApi` | `src/entities/clinical-history/api/historia.api.ts` |
| `src/api/endpoints.ts` → `estudiosApi` | `src/entities/study/api/estudio.api.ts` |
| `src/api/endpoints.ts` → `informesApi` | `src/entities/report/api/informe.api.ts` |
| `src/api/endpoints.ts` → `disponibilidadesApi` | `src/entities/availability/api/disponibilidad.api.ts` |
| `src/api/endpoints.ts` → `centrosApi` | `src/entities/medical-center/api/centro.api.ts` |
| `src/auth/AuthContext.tsx` (AuthProvider, useAuth) | `src/features/auth/session/model/AuthContext.tsx` |
| `src/auth/AuthContext.tsx` (homePathForRol) | `src/features/auth/session/model/home-path.ts` |
| `src/auth/ProtectedRoute.tsx` | `src/features/auth/protected-route/ui/ProtectedRoute.tsx` |
| `src/components/Layout.tsx` (cuerpo, `NavItem`) | `src/widgets/app-shell/ui/AppShell.tsx` + `Sidebar.tsx` + `Topbar.tsx` + `model/types.ts` |
| `src/components/SearchContext.tsx` | `src/features/search/model/SearchContext.tsx` |
| `src/components/Toast.tsx` | `src/shared/ui/feedback/toast/{ToastProvider.tsx, useToast.ts}` |
| `src/components/icons.tsx` | `src/shared/ui/icons/icons.tsx` |
| `src/components/ui.tsx` → `Loading`, `EmptyState`, `Badge`, `ErrorAlert` | `src/shared/ui/feedback/{Loading,EmptyState,Badge,ErrorAlert}.tsx` |
| `src/components/ui.tsx` → `Modal`, `ConfirmDialog` | `src/shared/ui/modal/{Modal,ConfirmDialog}.tsx` |
| `src/components/ui.tsx` → `Field`, `TextInput`, `Select`, `TextArea` | `src/shared/ui/form/{Field,TextInput,Select,TextArea}.tsx` |
| `src/lib/format.ts` → fechas | `src/shared/lib/date/format.ts` |
| `src/lib/format.ts` → `formatMoneda`, `iniciales` | `src/shared/lib/format/{money,initials}.ts` |
| `src/lib/format.ts` → `descargarBlob` | `src/shared/lib/file/download.ts` |
| `src/lib/useAsync.ts` | `src/shared/lib/hooks/useAsync.ts` |
| `src/lib/labels.ts` → `estadoTurno*`, `tipoTurnoLabel`, `ESTADOS_TURNO`, `TIPOS_TURNO` | `src/entities/appointment/lib/labels.ts` |
| `src/lib/labels.ts` → `tipoEstudioLabel`, `TIPOS_ESTUDIO` | `src/entities/study/lib/labels.ts` |
| `src/lib/labels.ts` → `diaSemanaLabel`, `DIAS_SEMANA` | `src/entities/availability/lib/labels.ts` |
| `src/lib/labels.ts` → `generoLabel`, `GENEROS` | `src/shared/lib/labels/genero.ts` |
| `src/pages/Login.tsx` | `src/pages/login/ui/LoginPage.tsx` |
| `src/pages/Register.tsx` | `src/pages/register/ui/RegisterPage.tsx` |
| `src/pages/patient/PatientPortal.tsx` | `src/app/router/portals/PatientPortal.tsx` |
| `src/pages/patient/PatientDashboard.tsx` | `src/pages/patient/dashboard/ui/PatientDashboardPage.tsx` |
| `src/pages/patient/PatientAppointments.tsx` | `src/pages/patient/appointments/ui/PatientAppointmentsPage.tsx` |
| `src/pages/patient/PatientHistory.tsx` | `src/pages/patient/history/ui/PatientHistoryPage.tsx` |
| `src/pages/patient/PatientProfile.tsx` | `src/pages/patient/profile/ui/PatientProfilePage.tsx` |
| `src/pages/patient/BookingWizard.tsx` | `src/pages/patient/booking/ui/BookingWizardPage.tsx` |
| `src/pages/doctor/DoctorPortal.tsx` | `src/app/router/portals/DoctorPortal.tsx` |
| `src/pages/doctor/DoctorDashboard.tsx` | `src/pages/doctor/dashboard/ui/DoctorDashboardPage.tsx` |
| `src/pages/doctor/DoctorAgenda.tsx` | `src/pages/doctor/agenda/ui/DoctorAgendaPage.tsx` |
| `src/pages/doctor/DoctorPatients.tsx` | `src/pages/doctor/patients/ui/DoctorPatientsPage.tsx` |
| `src/pages/doctor/DoctorPending.tsx` | `src/pages/doctor/pending/ui/DoctorPendingPage.tsx` |
| `src/pages/doctor/PatientChart.tsx` | `src/pages/doctor/patient-chart/ui/PatientChartPage.tsx` |
| `src/pages/doctor/ClinicalNoteForm.tsx` | `src/features/create-clinical-note/ui/ClinicalNoteForm.tsx` |
| `src/pages/admin/AdminPortal.tsx` | `src/app/router/portals/AdminPortal.tsx` |
| `src/pages/admin/AdminDashboard.tsx` | `src/pages/admin/dashboard/ui/AdminDashboardPage.tsx` |
| `src/pages/admin/AdminTurnos.tsx` | `src/pages/admin/appointments/ui/AdminTurnosPage.tsx` |
| `src/pages/admin/AdminPacientes.tsx` | `src/pages/admin/patients/ui/AdminPacientesPage.tsx` |
| `src/pages/admin/AdminMedicos.tsx` | `src/pages/admin/doctors/ui/AdminMedicosPage.tsx` |

---

## 4. Public APIs (ejemplos clave)

### `src/shared/api/index.ts`

```ts
export { http } from "./http";
export { ApiError } from "./error";
export { setAuthTokens, clearAuthTokens, getAccessToken } from "./tokens";
export type { Genero } from "./types/genero";
```

### `src/entities/appointment/index.ts`

```ts
export { turnosApi } from "./api/turno.api";
export type {
  Turno,
  EstadoTurno,
  TipoTurno,
  TurnosPorDia,
  TurnosPorEspecialidad,
  PicoHorario,
} from "./model/types";
export {
  estadoTurnoLabel,
  estadoTurnoBadge,
  tipoTurnoLabel,
  ESTADOS_TURNO,
  TIPOS_TURNO,
} from "./lib/labels";
```

### `src/features/auth/session/index.ts`

```ts
export { AuthProvider, useAuth } from "./model/AuthContext";
export { homePathForRol } from "./model/home-path";
export { authApi } from "./api/auth.api";
export type {
  LoginResponse,
  TokenResponse,
  RegisterRequest,
} from "./model/types";
```

### `src/widgets/app-shell/index.ts`

```ts
export { AppShell } from "./ui/AppShell";
export type { NavItem } from "./model/types";
```

---

## 5. Cross-imports entre entidades (regla `@x`)

Algunos endpoints atraviesan entidades: por ejemplo, `historiasApi.estudios(id)` devuelve `Estudio[]`. En FSD estricto, entidades hermanas **no** se importan directamente. Dos opciones:

**Opción A · Pragmática (recomendada para este proyecto):**
Permitir que `entities/clinical-history` importe `entities/study` **solo a través del Public API** (`@/entities/study`). Documentar la dependencia en el `index.ts` o un comentario.

**Opción B · `@x` estricto:**
En `entities/study/@x/clinical-history.ts` exponer únicamente los símbolos que `clinical-history` puede consumir. Importar como `import type { Estudio } from "@/entities/study/@x/clinical-history"`.

Mi recomendación: **A** para simplificar — es el patrón habitual en proyectos medianos.

---

## 6. Cambios de configuración

### `tsconfig.json`

```json
{
  "compilerOptions": {
    "baseUrl": ".",
    "paths": {
      "@/*": ["./src/*"]
    }
    // ...resto sin tocar
  }
}
```

### `vite.config.ts`

```ts
import path from "node:path";

export default defineConfig({
  plugins: [react()],
  resolve: {
    alias: {
      "@": path.resolve(__dirname, "./src"),
    },
  },
  // ...resto sin tocar
});
```

### `index.html`
Actualizar `src="/src/main.tsx"` → `src="/src/app/main.tsx"`.

---

## 7. Orden de migración sugerido

El orden importa: se migra de **abajo hacia arriba** para no romper imports.

1. **Crear alias `@/*`** en `tsconfig.json` y `vite.config.ts`.
2. **Capa `shared`**: mover `config`, `api/client.ts`, `lib/format.ts`, `lib/useAsync.ts`, `components/icons.tsx`, `components/ui.tsx`, `components/Toast.tsx`, `lib/labels.ts` (parte general). Generar `index.ts` por carpeta.
3. **Capa `entities`**: dividir `api/types.ts` y `api/endpoints.ts` por entidad. Mover labels específicos. Crear Public APIs.
4. **Capa `features`**: mover `auth/`, `SearchContext`, `ClinicalNoteForm`. Reescribir imports.
5. **Capa `widgets`**: extraer `Layout` → `AppShell`/`Sidebar`/`Topbar`.
6. **Capa `pages`**: renombrar archivos a `*Page.tsx`, agruparlos en carpetas con `ui/` + `index.ts`.
7. **Capa `app`**: mover `main.tsx`, `App.tsx` (a `router/AppRouter.tsx`), portales a `app/router/portals/`, providers compuestos.
8. **Actualizar `index.html`** con el nuevo path del entry.
9. **Borrar archivos viejos** una vez verificado que `npm run lint` y `npm run build` pasan.
10. **Smoke test manual**: login paciente/médico/admin, listar turnos, navegación.

---

## 8. Reglas de import — resumen rápido

```
shared    ←  entities, features, widgets, pages, app
entities  ←  features, widgets, pages, app
features  ←  widgets, pages, app
widgets   ←  pages, app
pages     ←  app
```

Siempre vía el `index.ts` de cada slice. Si un archivo necesita romper la regla → señal de que pertenece a una capa superior.

---

## 9. Decisiones pendientes (te toca)

1. **¿Confirmás la opción A (cross-entity import vía Public API)?** o querés `@x` estricto.
2. **¿Los nombres de archivo de páginas con sufijo `Page`** (`LoginPage.tsx`) o sin sufijo (`Login.tsx`)? El sufijo evita colisiones con widgets/features homónimos.
3. **`BookingWizard`** — ¿lo dejamos como página entera (más simple) o lo extraemos como feature reusable?
4. **`features/auth/login-form` y `register-form`** — ¿los creamos como features separadas del page, o el page contiene el form directamente? Hoy el form está embebido en `Login.tsx` / `Register.tsx`.

Una vez aprobado este documento, ejecuto la migración respetando el orden de la sección 7.
